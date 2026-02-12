package com.healthapp.adapter.outbound.datasource;

import com.healthapp.adapter.outbound.datasource.dukes.dto.DukesCompoundResponse;
import com.healthapp.adapter.outbound.datasource.dukes.dto.PlantAssociation;
import com.healthapp.adapter.outbound.datasource.dukes.mapper.DukesPhytochemicalMapper;
import com.healthapp.adapter.outbound.datasource.pfaf.dto.PfafPhytochemicalData;
import com.healthapp.adapter.outbound.datasource.pfaf.dto.PfafPlantResponse;
import com.healthapp.adapter.outbound.datasource.pfaf.mapper.PfafPhytochemicalMapper;
import com.healthapp.domain.model.Food;
import com.healthapp.domain.model.Phytochemical;
import com.healthapp.domain.port.outbound.PhytochemicalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Performance tests for botanical adapters.
 * Tests processing speed with large datasets.
 * Story 1.6: PFAF & Duke's Source Adapters
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Botanical Adapters Performance Tests")
class BotanicalAdaptersPerformanceTest {

    @Mock
    private PhytochemicalRepository phytochemicalRepository;

    private PfafPhytochemicalMapper pfafPhytochemicalMapper;
    private DukesPhytochemicalMapper dukesPhytochemicalMapper;

    @BeforeEach
    void setUp() {
        pfafPhytochemicalMapper = new PfafPhytochemicalMapper(phytochemicalRepository);
        dukesPhytochemicalMapper = new DukesPhytochemicalMapper(phytochemicalRepository);

        // Mock phytochemical repository
        when(phytochemicalRepository.findByCode(any())).thenReturn(Optional.empty());
        when(phytochemicalRepository.save(any())).thenAnswer(invocation -> {
            Phytochemical phyto = invocation.getArgument(0);
            phyto.setId((long) (Math.random() * 10000)); // Simulate ID assignment
            return phyto;
        });
    }

    @Test
    @DisplayName("Should process 1000 PFAF plants in under 5 seconds")
    void shouldProcess1000PfafPlantsQuickly() {
        // Arrange
        List<PfafPlantResponse> plants = generatePfafPlants(1000);
        long startTime = System.currentTimeMillis();

        // Act
        int phytochemicalCount = 0;
        for (PfafPlantResponse plant : plants) {
            var phytos = pfafPhytochemicalMapper.extractPhytochemicals(
                plant.getPhytochemicals(), "PFAF", java.time.LocalDateTime.now()
            );
            phytochemicalCount += phytos.size();
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        // Assert
        System.out.println(String.format("Processed 1000 PFAF plants with %d phytochemicals in %d ms",
            phytochemicalCount, duration));
        assertTrue(duration < 5000, "Should process 1000 plants in under 5 seconds");
    }

    @Test
    @DisplayName("Should process 500 Duke's compounds in under 5 seconds")
    void shouldProcess500DukesCompoundsQuickly() {
        // Arrange
        List<DukesCompoundResponse> compounds = generateDukesCompounds(500);
        long startTime = System.currentTimeMillis();

        // Act
        int totalFoodCount = 0;
        for (DukesCompoundResponse compound : compounds) {
            var phyto = dukesPhytochemicalMapper.extractPhytochemical(
                compound, "DUKE", compound.getPlants().get(0).getConcentration(),
                compound.getPlants().get(0).getUnit(), java.time.LocalDateTime.now()
            );
            if (phyto != null) {
                totalFoodCount++;
            }
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        // Assert
        System.out.println(String.format("Processed 500 Duke's compounds in %d ms", duration));
        assertTrue(duration < 5000, "Should process 500 compounds in under 5 seconds");
    }

    @Test
    @DisplayName("Should handle memory efficiently with large datasets")
    void shouldHandleMemoryEfficientlyWithLargeDatasets() {
        // Arrange
        Runtime runtime = Runtime.getRuntime();
        long memBefore = runtime.totalMemory() - runtime.freeMemory();

        List<PfafPlantResponse> plants = generatePfafPlants(2000);

        // Act
        for (PfafPlantResponse plant : plants) {
            pfafPhytochemicalMapper.extractPhytochemicals(
                plant.getPhytochemicals(), "PFAF", java.time.LocalDateTime.now()
            );
        }

        long memAfter = runtime.totalMemory() - runtime.freeMemory();
        long memUsed = (memAfter - memBefore) / (1024 * 1024); // Convert to MB

        // Assert
        System.out.println(String.format("Memory used for 2000 plants: %d MB", memUsed));
        assertTrue(memUsed < 500, "Should use less than 500MB for 2000 plants");
    }

    @Test
    @DisplayName("Should index phytochemicals for O(1) lookup")
    void shouldIndexPhytochemicalsEfficiently() {
        // Arrange
        List<PfafPlantResponse> plants = generatePfafPlants(100);
        java.util.Map<String, Integer> phytochemicalIndex = new java.util.HashMap<>();

        long startTime = System.currentTimeMillis();

        // Act
        for (PfafPlantResponse plant : plants) {
            var phytos = pfafPhytochemicalMapper.extractPhytochemicals(
                plant.getPhytochemicals(), "PFAF", java.time.LocalDateTime.now()
            );
            for (var phyto : phytos) {
                String code = phyto.getPhytochemical().getCode();
                phytochemicalIndex.put(code, phytochemicalIndex.getOrDefault(code, 0) + 1);
            }
        }

        long endTime = System.currentTimeMillis();

        // Assert
        System.out.println(String.format("Indexed %d unique phytochemicals in %d ms",
            phytochemicalIndex.size(), endTime - startTime));
        assertTrue(phytochemicalIndex.size() > 0);
        assertTrue(endTime - startTime < 1000, "Indexing should be fast");
    }

    // Helper methods
    private List<PfafPlantResponse> generatePfafPlants(int count) {
        List<PfafPlantResponse> plants = new ArrayList<>();
        String[] commonNames = {"Nettle", "Sage", "Thyme", "Oregano", "Mint"};
        String[] scientificNames = {"Urtica dioica", "Salvia officinalis", "Thymus vulgaris",
            "Origanum vulgare", "Mentha piperita"};

        for (int i = 0; i < count; i++) {
            PfafPlantResponse plant = new PfafPlantResponse();
            plant.setId((long) i);
            plant.setCommonName(commonNames[i % commonNames.length]);
            plant.setScientificName(scientificNames[i % scientificNames.length] + i);
            plant.setPhytochemicals(Arrays.asList(
                new PfafPhytochemicalData("Beta-carotene", 5.2, "mg", "antioxidant", "high", null),
                new PfafPhytochemicalData("Quercetin", 3.1, "mg", "antioxidant", "high", null),
                new PfafPhytochemicalData("Luteolin", 2.8, "mg", "antioxidant", "medium", null)
            ));
            plants.add(plant);
        }
        return plants;
    }

    private List<DukesCompoundResponse> generateDukesCompounds(int count) {
        List<DukesCompoundResponse> compounds = new ArrayList<>();
        String[] compoundNames = {"Quercetin", "Luteolin", "Kaempferol", "Beta-carotene", "Lycopene"};
        String[] scientificNames = {"Urtica dioica", "Allium sativum", "Camellia sinensis",
            "Rosa canina", "Hypericum perforatum"};

        for (int i = 0; i < count; i++) {
            DukesCompoundResponse compound = new DukesCompoundResponse();
            compound.setId((long) i);
            compound.setCompoundName(compoundNames[i % compoundNames.length]);
            compound.setChemicalFormula("C15H10O" + (i % 7));
            compound.setActivity("Antioxidant");
            compound.setPlants(java.util.Arrays.asList(
                new PlantAssociation(scientificNames[i % scientificNames.length],
                    "Plant " + i, (double) (i % 10), "mg", null)
            ));
            compounds.add(compound);
        }
        return compounds;
    }
}
