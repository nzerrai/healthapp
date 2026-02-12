package com.healthapp.adapter.outbound.datasource.usda.mapper;

import com.healthapp.adapter.outbound.datasource.usda.dto.UsadFoodComponentResponse;
import com.healthapp.domain.model.FoodPhytochemical;
import com.healthapp.domain.model.Phytochemical;
import com.healthapp.domain.port.outbound.PhytochemicalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Unit tests for UsadPhytochemicalMapper.
 * Story 1.4: USDA FoodData Central Source Adapter - AC#3
 * Tests phytochemical extraction from USDA food components.
 */
@ExtendWith(MockitoExtension.class)
class UsadPhytochemicalMapperTest {

    @Mock
    private PhytochemicalRepository phytochemicalRepository;

    private UsadPhytochemicalMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new UsadPhytochemicalMapper(phytochemicalRepository);
    }

    @Test
    void shouldExtractBioactiveCompounds() {
        // Given: Food components including phytochemicals
        UsadFoodComponentResponse betaCarotene = new UsadFoodComponentResponse();
        betaCarotene.setName("Beta-carotene");
        betaCarotene.setGramWeight(0.005); // 5mg per 100g
        betaCarotene.setIsRefuse(false);

        UsadFoodComponentResponse lycopene = new UsadFoodComponentResponse();
        lycopene.setName("Lycopene");
        lycopene.setGramWeight(0.003); // 3mg per 100g
        lycopene.setIsRefuse(false);

        UsadFoodComponentResponse refuse = new UsadFoodComponentResponse();
        refuse.setName("Refuse (skin)");
        refuse.setIsRefuse(true);

        List<UsadFoodComponentResponse> components = List.of(betaCarotene, lycopene, refuse);

        // Mock repository
        Phytochemical mockBetaCarotene = new Phytochemical(1L, "BETA_CAROTENE", "Beta-carotene", null, null);
        Phytochemical mockLycopene = new Phytochemical(2L, "LYCOPENE", "Lycopene", null, null);

        when(phytochemicalRepository.findByCode("BETA_CAROTENE")).thenReturn(Optional.of(mockBetaCarotene));
        when(phytochemicalRepository.findByCode("LYCOPENE")).thenReturn(Optional.of(mockLycopene));

        // When: Extracting phytochemicals
        LocalDateTime extractionDate = LocalDateTime.now();
        List<FoodPhytochemical> result = mapper.extractPhytochemicals(components, "USDA", extractionDate);

        // Then: Should extract 2 phytochemicals (skip refuse)
        assertThat(result).hasSize(2);

        FoodPhytochemical first = result.get(0);
        assertThat(first.getPhytochemical().getName()).isEqualTo("Beta-carotene");
        assertThat(first.getAmount()).isEqualTo(0.005);
        assertThat(first.getUnit()).isEqualTo("g");
        assertThat(first.getSource()).isEqualTo("USDA");

        FoodPhytochemical second = result.get(1);
        assertThat(second.getPhytochemical().getName()).isEqualTo("Lycopene");
        assertThat(second.getAmount()).isEqualTo(0.003);
    }

    @Test
    void shouldIdentifyPhytochemicalsByPattern() {
        // Given: Various food component names
        UsadFoodComponentResponse quercetin = new UsadFoodComponentResponse();
        quercetin.setName("Quercetin");
        quercetin.setGramWeight(0.001);

        UsadFoodComponentResponse flavonoid = new UsadFoodComponentResponse();
        flavonoid.setName("Total Flavonoids");
        flavonoid.setGramWeight(0.010);

        UsadFoodComponentResponse nonPhyto = new UsadFoodComponentResponse();
        nonPhyto.setName("Water");
        nonPhyto.setGramWeight(85.0);

        List<UsadFoodComponentResponse> components = List.of(quercetin, flavonoid, nonPhyto);

        // Mock repository
        when(phytochemicalRepository.findByCode(any())).thenReturn(Optional.empty());
        when(phytochemicalRepository.save(any())).thenAnswer(invocation -> {
            Phytochemical p = invocation.getArgument(0);
            return new Phytochemical(1L, p.getCode(), p.getName(), p.getDescription(), null);
        });

        // When: Extracting phytochemicals
        List<FoodPhytochemical> result = mapper.extractPhytochemicals(components, "USDA", LocalDateTime.now());

        // Then: Should identify quercetin and flavonoid, skip water
        assertThat(result).hasSize(2);
    }

    @Test
    void shouldHandlePercentageWeight() {
        // Given: Component with percentage weight instead of gram weight
        UsadFoodComponentResponse carotene = new UsadFoodComponentResponse();
        carotene.setName("Carotene, beta");
        carotene.setPctWeight(0.5); // 0.5% by weight
        carotene.setGramWeight(null);

        List<UsadFoodComponentResponse> components = List.of(carotene);

        // Mock repository
        when(phytochemicalRepository.findByCode(any())).thenReturn(Optional.empty());
        when(phytochemicalRepository.save(any())).thenAnswer(invocation -> {
            Phytochemical p = invocation.getArgument(0);
            return new Phytochemical(1L, p.getCode(), p.getName(), null, null);
        });

        // When: Extracting phytochemicals
        List<FoodPhytochemical> result = mapper.extractPhytochemicals(components, "USDA", LocalDateTime.now());

        // Then: Should use percentage with % unit
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAmount()).isEqualTo(0.5);
        assertThat(result.get(0).getUnit()).isEqualTo("%");
    }

    @Test
    void shouldSkipComponentsWithNoAmount() {
        // Given: Component with no amount data
        UsadFoodComponentResponse noAmount = new UsadFoodComponentResponse();
        noAmount.setName("Lutein + zeaxanthin");
        noAmount.setGramWeight(null);
        noAmount.setPctWeight(null);

        List<UsadFoodComponentResponse> components = List.of(noAmount);

        // When: Extracting phytochemicals
        List<FoodPhytochemical> result = mapper.extractPhytochemicals(components, "USDA", LocalDateTime.now());

        // Then: Should skip (no amount data)
        assertThat(result).isEmpty();
    }

    @Test
    void shouldGenerateCodeFromName() {
        // Given: Phytochemical name "Beta-carotene, total"
        UsadFoodComponentResponse component = new UsadFoodComponentResponse();
        component.setName("Beta-carotene, total");
        component.setGramWeight(0.002);

        List<UsadFoodComponentResponse> components = List.of(component);

        // Mock repository
        when(phytochemicalRepository.findByCode(any())).thenReturn(Optional.empty());
        when(phytochemicalRepository.save(any())).thenAnswer(invocation -> {
            Phytochemical p = invocation.getArgument(0);
            // Verify code generation: "Beta-carotene, total" → "BETA_CAROTENE_TOTAL"
            assertThat(p.getCode()).isEqualTo("BETA_CAROTENE_TOTAL");
            return new Phytochemical(1L, p.getCode(), p.getName(), null, null);
        });

        // When: Extracting phytochemicals
        mapper.extractPhytochemicals(components, "USDA", LocalDateTime.now());

        // Then: Code generation verified in mock assertion
    }

    @Test
    void shouldReuseExistingPhytochemical() {
        // Given: Component for phytochemical that already exists
        UsadFoodComponentResponse component = new UsadFoodComponentResponse();
        component.setName("Lycopene");
        component.setGramWeight(0.004);

        List<UsadFoodComponentResponse> components = List.of(component);

        // Mock repository: phytochemical already exists
        Phytochemical existing = new Phytochemical(10L, "LYCOPENE", "Lycopene", "Existing", null);
        when(phytochemicalRepository.findByCode("LYCOPENE")).thenReturn(Optional.of(existing));

        // When: Extracting phytochemicals
        List<FoodPhytochemical> result = mapper.extractPhytochemicals(components, "USDA", LocalDateTime.now());

        // Then: Should reuse existing phytochemical (ID=10)
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPhytochemical().getId()).isEqualTo(10L);
        assertThat(result.get(0).getPhytochemical().getName()).isEqualTo("Lycopene");
    }

    /**
     * Parameterized tests for 15 phytochemical patterns.
     * Tests that the mapper correctly identifies various bioactive compounds using actual
     * names that match the PHYTOCHEMICAL_PATTERNS regex patterns defined in UsadPhytochemicalMapper.
     * Story 1.4: Code Review Issue #3 - Comprehensive pattern coverage
     *
     * Note: Pattern names must match the regex patterns in UsadPhytochemicalMapper:
     * - ".*carotene.*", ".*lycopene.*", ".*lutein.*", ".*zeaxanthin.*", ".*cryptoxanthin.*"
     * - ".*quercetin.*", ".*kaempferol.*", ".*myricetin.*", ".*anthocyanidin.*"
     * - ".*flavonoid.*", ".*polyphenol.*", ".*isoflavone.*", ".*resveratrol.*"
     * - ".*catechin.*", ".*proanthocyanidin.*"
     */
    @ParameterizedTest
    @ValueSource(strings = {
        "Quercetin",                        // Pattern: .*quercetin.*
        "Kaempferol",                       // Pattern: .*kaempferol.*
        "Flavonoids, total",                // Pattern: .*flavonoid.*
        "Flavonoid content",                // Pattern: .*flavonoid.*
        "Beta-carotene",                    // Pattern: .*carotene.*
        "Lycopene",                         // Pattern: .*lycopene.*
        "Carotene, alpha",                  // Pattern: .*carotene.*
        "Lutein + zeaxanthin",              // Pattern: .*lutein.* (matches Lutein part)
        "Resveratrol",                      // Pattern: .*resveratrol.*
        "Anthocyanidin",                    // Pattern: .*anthocyanidin.*
        "Anthocyanidins, total",            // Pattern: .*anthocyanidin.*
        "Polyphenol content",               // Pattern: .*polyphenol.*
        "Catechin, total",                  // Pattern: .*catechin.*
        "Proanthocyanidin",                 // Pattern: .*proanthocyanidin.*
        "Isoflavone"                        // Pattern: .*isoflavone.*
    })
    void shouldExtractAllPhytochemicalPatterns(String compoundName) {
        // Given: Food component with phytochemical name
        UsadFoodComponentResponse component = new UsadFoodComponentResponse();
        component.setName(compoundName);
        component.setGramWeight(0.001);
        component.setIsRefuse(false);

        List<UsadFoodComponentResponse> components = List.of(component);

        // Mock repository
        when(phytochemicalRepository.findByCode(any())).thenReturn(Optional.empty());
        when(phytochemicalRepository.save(any())).thenAnswer(invocation -> {
            Phytochemical p = invocation.getArgument(0);
            return new Phytochemical(1L, p.getCode(), p.getName(), p.getDescription(), null);
        });

        // When: Extracting phytochemicals
        List<FoodPhytochemical> result = mapper.extractPhytochemicals(components, "USDA", LocalDateTime.now());

        // Then: Should recognize compound as phytochemical (not skip it)
        assertThat(result)
            .as("Should extract '%s' as a phytochemical", compoundName)
            .hasSize(1);

        FoodPhytochemical foodPhyto = result.get(0);
        assertThat(foodPhyto.getPhytochemical().getName()).isEqualTo(compoundName);
        assertThat(foodPhyto.getAmount()).isEqualTo(0.001);
        assertThat(foodPhyto.getUnit()).isEqualTo("g");
    }
}
