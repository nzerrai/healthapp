/// <reference types="cypress" />

/**
 * Cypress support file for E2E tests
 * Story 2.5: Extraction Dashboard
 */

beforeEach(() => {
  // Mock API responses by default
  cy.intercept('GET', '**/api/v1/foods/stats', {
    statusCode: 200,
    body: {
      totalFoods: 7421,
      foodsBySource: {
        CNF: 5234,
        COFID: 2987,
        CIQUAL: 0,
        USDA: 0,
        PFAF: 0,
        DUKE: 0,
      },
      qualityMetrics: {
        energyCoverage: 94,
        nutrientCoverage: 89,
      },
      deduplicationStats: {
        duplicatesDetected: 156,
        merged: 156,
        totalUnique: 7421,
      },
      lastExtractionDate: new Date().toISOString(),
    },
  }).as('getStats');

  cy.intercept('GET', '**/api/v1/foods*', {
    statusCode: 200,
    body: {
      data: [
        {
          id: 1,
          name: 'Apple, raw',
          source: 'CIQUAL',
          energyKcal: 52,
          extractionDate: '2026-02-09',
        },
        {
          id: 2,
          name: 'Banana, raw',
          source: 'CNF',
          energyKcal: 89,
          extractionDate: '2026-02-09',
        },
        {
          id: 3,
          name: 'Broccoli, raw',
          source: 'COFID',
          energyKcal: 34,
          extractionDate: '2026-02-09',
        },
        {
          id: 4,
          name: 'Carrot, raw',
          source: 'CNF',
          energyKcal: 41,
          extractionDate: '2026-02-09',
        },
        {
          id: 5,
          name: 'Chicken, roasted',
          source: 'USDA',
          energyKcal: 165,
          extractionDate: '2026-02-09',
        },
        {
          id: 6,
          name: 'Egg, boiled',
          source: 'CNF',
          energyKcal: 155,
          extractionDate: '2026-02-09',
        },
        {
          id: 7,
          name: 'Milk, whole',
          source: 'COFID',
          energyKcal: 61,
          extractionDate: '2026-02-09',
        },
        {
          id: 8,
          name: 'Rice, white cooked',
          source: 'CIQUAL',
          energyKcal: 130,
          extractionDate: '2026-02-09',
        },
        {
          id: 9,
          name: 'Spinach, raw',
          source: 'CNF',
          energyKcal: 23,
          extractionDate: '2026-02-09',
        },
        {
          id: 10,
          name: 'Tomato, raw',
          source: 'COFID',
          energyKcal: 18,
          extractionDate: '2026-02-09',
        },
      ],
      pagination: {
        total: 7421,
        limit: 10,
        offset: 0,
        hasMore: true,
      },
    },
  }).as('getFoods');
});

// Custom commands
Cypress.Commands.add('tab', () => {
  cy.focused().trigger('keydown', { keyCode: 9, which: 9 });
});

declare global {
  namespace Cypress {
    interface Chainable {
      tab(): Chainable<void>;
    }
  }
}
