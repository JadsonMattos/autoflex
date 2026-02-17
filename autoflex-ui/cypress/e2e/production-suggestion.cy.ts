describe('Production Suggestion', () => {
  beforeEach(() => {
    cy.cleanDatabase();
  });

  it('should show empty state when no data', () => {
    cy.visit('/production');
    cy.contains('Production Suggestion').should('be.visible');
    cy.contains('No products can be produced with the current stock').should('be.visible');
  });

  it('should calculate production suggestion prioritizing highest value', () => {
    // Create products
    let expensiveId: number;
    let cheapId: number;
    let resinId: number;
    let inkId: number;

    cy.createProduct('Expensive Product', 500).then((res) => {
      expensiveId = res.body.id;
    });
    cy.createProduct('Cheap Product', 50).then((res) => {
      cheapId = res.body.id;
    });
    cy.createRawMaterial('Resin', 1000).then((res) => {
      resinId = res.body.id;
    });
    cy.createRawMaterial('Ink', 100).then((res) => {
      inkId = res.body.id;
    });

    // Associate: Expensive needs 10 Resin + 5 Ink
    cy.then(() => {
      cy.associateRawMaterial(expensiveId, resinId, 10);
      cy.associateRawMaterial(expensiveId, inkId, 5);
      // Cheap needs 20 Resin (no ink)
      cy.associateRawMaterial(cheapId, resinId, 20);
    });

    cy.visit('/production');

    // Expensive first: Resin 1000/10=100, Ink 100/5=20 → min=20
    // After: Resin=800, Ink=0
    // Cheap: Resin 800/20=40 → 40
    cy.contains('Expensive Product').should('be.visible');
    cy.contains('Cheap Product').should('be.visible');

    // Grand total: 20*500 + 40*50 = 10000 + 2000 = 12000
    cy.contains('Total Production Value').should('be.visible');
    cy.contains('$12,000.00').should('be.visible');
  });

  it('should show empty when insufficient stock', () => {
    let productId: number;
    let materialId: number;

    cy.createProduct('Product A', 100).then((res) => {
      productId = res.body.id;
    });
    cy.createRawMaterial('Resin', 0).then((res) => {
      materialId = res.body.id;
    });

    cy.then(() => {
      cy.associateRawMaterial(productId, materialId, 10);
    });

    cy.visit('/production');
    cy.contains('No products can be produced with the current stock').should('be.visible');
  });

  it('should refresh suggestion when clicking Refresh', () => {
    cy.visit('/production');
    cy.contains('No products can be produced with the current stock').should('be.visible');

    // Create data via API while on the page
    let productId: number;
    let materialId: number;
    cy.createProduct('New Product', 200).then((res) => {
      productId = res.body.id;
    });
    cy.createRawMaterial('New Material', 500).then((res) => {
      materialId = res.body.id;
    });
    cy.then(() => {
      cy.associateRawMaterial(productId, materialId, 10);
    });

    cy.contains('button', 'Refresh').click();
    cy.contains('New Product').should('be.visible');
  });
});
