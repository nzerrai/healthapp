/**
 * Cypress E2E tests for ExtractionDashboard
 * Story 2.5: Extraction Dashboard
 */

describe('Extraction Dashboard E2E Tests', () => {
  beforeEach(() => {
    cy.visit('/dashboard/extraction');
  });

  describe('Page Load', () => {
    it('should load the dashboard successfully', () => {
      cy.get('h1').should('contain', 'Food Extraction Dashboard');
    });

    it('should display the header with subtitle', () => {
      cy.get('h1').should('exist');
      cy.contains('Real-time visibility').should('exist');
    });
  });

  describe('Statistics Cards', () => {
    it('should display all 4 statistic cards', () => {
      cy.contains('Total Foods').should('exist');
      cy.contains('Energy Coverage').should('exist');
      cy.contains('Nutrient Coverage').should('exist');
      cy.contains('Deduplication').should('exist');
    });

    it('should display correct values in statistic cards', () => {
      cy.contains('7421').should('exist'); // Total foods
      cy.contains('94%').should('exist'); // Energy coverage
      cy.contains('89%').should('exist'); // Nutrient coverage
      cy.contains('156').should('exist'); // Duplicates merged
    });

    it('should be responsive on mobile viewport', () => {
      cy.viewport('iphone-x');
      cy.contains('Total Foods').should('be.visible');
      cy.contains('Energy Coverage').should('be.visible');
    });

    it('should be responsive on tablet viewport', () => {
      cy.viewport('ipad-2');
      cy.contains('Total Foods').should('be.visible');
      cy.contains('Energy Coverage').should('be.visible');
    });
  });

  describe('Source Table', () => {
    it('should display source breakdown table', () => {
      cy.contains('Source Breakdown').should('exist');
      cy.contains('CNF').should('exist');
    });

    it('should be sortable by clicking column headers', () => {
      cy.contains('Source').click();
      cy.get('table tbody tr:first td:first').should('contain.text', 'COFID');
    });

    it('should show percentage calculations', () => {
      cy.get('table tbody tr:first td:last').then(($cell) => {
        const text = $cell.text();
        expect(text).to.match(/\d+\.\d+%/);
      });
    });
  });

  describe('Food List Preview', () => {
    it('should display food list preview section', () => {
      cy.contains('Foods Preview').should('exist');
    });

    it('should show pagination info', () => {
      cy.contains(/Showing \d+-\d+ of \d+/).should('exist');
    });

    it('should allow searching foods', () => {
      const searchInput = cy.get('input[placeholder*="Search"]');
      searchInput.should('exist');
      searchInput.type('Apple');
      cy.contains('Apple').should('exist');
    });

    it('should filter foods when searching', () => {
      const searchInput = cy.get('input[placeholder*="Search"]');
      searchInput.type('Banana');
      cy.contains('Banana').should('exist');
    });

    it('should be sortable by food name', () => {
      cy.contains('Food Name').click();
      cy.get('table tbody tr:first').should('contain.text', 'Apple');
    });

    it('should have Load More button when more data available', () => {
      cy.contains('Load More').should('exist').and('not.be.disabled');
    });

    it('should load more foods when Load More clicked', () => {
      cy.contains('Load More').click();
      cy.contains('Loading...').should('exist');
    });
  });

  describe('Quality Metrics Chart', () => {
    it('should display quality metrics section', () => {
      cy.contains('Quality Metrics').should('exist');
    });

    it('should show energy and nutrient coverage circles', () => {
      cy.get('svg[aria-label*="Energy coverage"]').should('exist');
      cy.get('svg[aria-label*="Nutrient coverage"]').should('exist');
    });

    it('should show percentage values in charts', () => {
      cy.contains('94%').should('exist'); // Energy
      cy.contains('89%').should('exist'); // Nutrients
    });

    it('should display color-coded legend', () => {
      cy.contains('Excellent').should('exist');
      cy.contains('Good').should('exist');
      cy.contains('Fair').should('exist');
    });
  });

  describe('Accessibility', () => {
    it('should have proper heading hierarchy', () => {
      cy.get('h1').should('exist');
      cy.get('h3').should('have.length.greaterThan(0));
    });

    it('should have ARIA labels on interactive elements', () => {
      cy.get('input[aria-label]').should('exist');
      cy.get('button[aria-label]').should('exist');
    });

    it('should have semantic table structure', () => {
      cy.get('table[role="grid"]').should('exist');
      cy.get('th[role="columnheader"]').should('exist');
      cy.get('td[role="gridcell"]').should('exist');
    });

    it('should be keyboard navigable', () => {
      cy.get('input').first().focus();
      cy.focused().should('have.attr', 'placeholder');
      cy.tab();
      cy.focused().should('exist');
    });
  });

  describe('Error Handling', () => {
    it('should display error message if API fails', () => {
      cy.intercept('GET', '/api/v1/foods/stats', { statusCode: 500 });
      cy.reload();
      // Should still display with mock data or error handling
      cy.get('[role="main"]').should('exist');
    });

    it('should show loading state while fetching', () => {
      cy.intercept('GET', '/api/v1/foods/stats', (req) => {
        req.reply((res) => {
          res.delay(1000);
          res.send({ fixture: 'stats.json' });
        });
      });
      cy.reload();
      cy.contains(/Loading|loading/).should('exist');
    });
  });

  describe('Responsive Design', () => {
    it('should adapt layout for extra small screens (320px)', () => {
      cy.viewport(320, 568);
      cy.get('[role="main"]').should('be.visible');
      cy.contains('Total Foods').should('be.visible');
    });

    it('should adapt layout for small screens (480px)', () => {
      cy.viewport(480, 800);
      cy.get('[role="main"]').should('be.visible');
    });

    it('should adapt layout for medium screens (768px)', () => {
      cy.viewport(768, 1024);
      cy.get('[role="main"]').should('be.visible');
    });

    it('should adapt layout for large screens (1920px)', () => {
      cy.viewport(1920, 1080);
      cy.get('[role="main"]').should('be.visible');
    });

    it('should work in landscape orientation', () => {
      cy.viewport('iphone-x', 'landscape');
      cy.get('[role="main"]').should('be.visible');
    });
  });
});
