package com.healthapp.adapter.outbound.datasource.canadian.mapper;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for CofidNutrientMapper.
 * Story 1.5: CNF & CoFID Adapters - AC#1
 *
 * Validates:
 * - UK nutrient code mapping to INFOODS standards
 * - Wildcard value detection (N, *, N/A)
 * - Numeric value parsing with safe null handling
 * - Data quality validation (A, B grades)
 */
@DisplayName("CofidNutrientMapper Tests")
class CofidNutrientMapperTest {

    private final CofidNutrientMapper mapper = new CofidNutrientMapper();

    // ===== Nutrient Code Mapping Tests =====

    @Test
    @DisplayName("Should map UK ENERC code to INFOODS ENERC_KCAL")
    void testMapEnergyKcalCode() {
        String result = mapper.mapToInfoodsCode("ENERC");
        assertEquals("ENERC_KCAL", result);
    }

    @Test
    @DisplayName("Should map UK PROT code to INFOODS PROT")
    void testMapProteinCode() {
        String result = mapper.mapToInfoodsCode("PROT");
        assertEquals("PROT", result);
    }

    @Test
    @DisplayName("Should map UK FAT code to INFOODS FAT")
    void testMapFatCode() {
        String result = mapper.mapToInfoodsCode("FAT");
        assertEquals("FAT", result);
    }

    @Test
    @DisplayName("Should map UK FIBTG code to INFOODS FIBTG")
    void testMapFiberCode() {
        String result = mapper.mapToInfoodsCode("FIBTG");
        assertEquals("FIBTG", result);
    }

    @Test
    @DisplayName("Should handle unmapped codes gracefully")
    void testUnmappedCodeReturnsOriginal() {
        String result = mapper.mapToInfoodsCode("UNKNOWN_CODE");
        assertEquals("UNKNOWN_CODE", result);
    }

    @Test
    @DisplayName("Should handle null code gracefully")
    void testNullCodeReturnsNull() {
        String result = mapper.mapToInfoodsCode(null);
        assertNull(result);
    }

    @Test
    @DisplayName("Should handle empty code gracefully")
    void testEmptyCodeReturnsNull() {
        String result = mapper.mapToInfoodsCode("");
        assertNull(result);
    }

    // ===== Wildcard Detection Tests =====

    @ParameterizedTest
    @ValueSource(strings = {"N", "n", "*", "N/A", "n/a", "   N   "})
    @DisplayName("Should detect wildcard values (N, *, N/A with case variations)")
    void testWildcardDetection(String wildcardValue) {
        assertTrue(mapper.isWildcardValue(wildcardValue),
                "Should recognize '" + wildcardValue + "' as wildcard");
    }

    @Test
    @DisplayName("Should detect null as wildcard")
    void testNullIsWildcard() {
        assertTrue(mapper.isWildcardValue(null));
    }

    @Test
    @DisplayName("Should detect empty string as wildcard")
    void testEmptyStringIsWildcard() {
        assertTrue(mapper.isWildcardValue(""));
    }

    @Test
    @DisplayName("Should detect whitespace-only string as wildcard")
    void testWhitespaceIsWildcard() {
        assertTrue(mapper.isWildcardValue("   "));
    }

    @ParameterizedTest
    @ValueSource(strings = {"10.5", "0", "123.45", "-10.5"})
    @DisplayName("Should not detect numeric values as wildcards")
    void testNumericValuesNotWildcards(String numericValue) {
        assertFalse(mapper.isWildcardValue(numericValue),
                "Should not recognize '" + numericValue + "' as wildcard");
    }

    // ===== Numeric Parsing Tests =====

    @Test
    @DisplayName("Should parse valid double value")
    void testParseValidDouble() {
        Double result = mapper.parseNumericValue("42.5");
        assertEquals(42.5, result);
    }

    @Test
    @DisplayName("Should parse integer value as double")
    void testParseInteger() {
        Double result = mapper.parseNumericValue("100");
        assertEquals(100.0, result);
    }

    @Test
    @DisplayName("Should parse negative value")
    void testParseNegativeValue() {
        Double result = mapper.parseNumericValue("-15.5");
        assertEquals(-15.5, result);
    }

    @Test
    @DisplayName("Should return null for wildcard N")
    void testParseWildcardN() {
        assertNull(mapper.parseNumericValue("N"));
    }

    @Test
    @DisplayName("Should return null for wildcard *")
    void testParseWildcardAsterisk() {
        assertNull(mapper.parseNumericValue("*"));
    }

    @Test
    @DisplayName("Should return null for wildcard N/A")
    void testParseWildcardNA() {
        assertNull(mapper.parseNumericValue("N/A"));
    }

    @Test
    @DisplayName("Should return null for null input")
    void testParseNullValue() {
        assertNull(mapper.parseNumericValue(null));
    }

    @Test
    @DisplayName("Should return null for empty string")
    void testParseEmptyString() {
        assertNull(mapper.parseNumericValue(""));
    }

    @Test
    @DisplayName("Should return null for invalid format")
    void testParseInvalidFormat() {
        assertNull(mapper.parseNumericValue("not-a-number"));
    }

    @Test
    @DisplayName("Should handle whitespace in numeric parsing")
    void testParseWithWhitespace() {
        Double result = mapper.parseNumericValue("  42.5  ");
        assertEquals(42.5, result);
    }

    // ===== Data Quality Validation Tests =====

    @Test
    @DisplayName("Should recognize quality A as good")
    void testQualityAIsGood() {
        assertTrue(mapper.isGoodDataQuality("A"));
    }

    @Test
    @DisplayName("Should recognize quality B as good")
    void testQualityBIsGood() {
        assertTrue(mapper.isGoodDataQuality("B"));
    }

    @Test
    @DisplayName("Should recognize quality C as not good")
    void testQualityCIsNotGood() {
        assertFalse(mapper.isGoodDataQuality("C"));
    }

    @Test
    @DisplayName("Should handle lowercase quality codes")
    void testQualityLowercaseAIsGood() {
        assertTrue(mapper.isGoodDataQuality("a"));
    }

    @Test
    @DisplayName("Should handle quality with whitespace")
    void testQualityWithWhitespace() {
        assertTrue(mapper.isGoodDataQuality("  A  "));
    }

    @Test
    @DisplayName("Should treat null quality as not good")
    void testNullQualityIsNotGood() {
        assertFalse(mapper.isGoodDataQuality(null));
    }

    @Test
    @DisplayName("Should treat empty quality as not good")
    void testEmptyQualityIsNotGood() {
        assertFalse(mapper.isGoodDataQuality(""));
    }

    // ===== Mapping Table Tests =====

    @Test
    @DisplayName("Should return immutable mapping table")
    void testGetMappingTable() {
        var mappingTable = mapper.getMappingTable();
        assertNotNull(mappingTable);
        assertFalse(mappingTable.isEmpty());
        assertTrue(mappingTable.containsKey("PROT"));
        assertEquals("PROT", mappingTable.get("PROT"));
    }

    @Test
    @DisplayName("Should return different instances on each call (immutable)")
    void testGetMappingTableReturnsNewInstance() {
        var table1 = mapper.getMappingTable();
        var table2 = mapper.getMappingTable();
        assertNotSame(table1, table2, "Should return new instance each time");
    }
}
