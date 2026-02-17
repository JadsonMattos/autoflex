describe('Product Composition (Product-RawMaterial Association)', () => {
  let productId: number;
  let materialId: number;

  beforeEach(() => {
    cy.cleanDatabase();
    // Create test data via API
    cy.createProduct('Premium Package', 250).then((res) => {
      productId = res.body.id;
    });
    cy.createRawMaterial('LDPE Resin', 5000).then((res) => {
      materialId = res.body.id;
    });
    cy.createRawMaterial('Ink Pigment', 1000);
    cy.visit('/products');
  });

  it('should open composition dialog', () => {
    cy.get('[data-testid="SettingsIcon"]').first().click();
    cy.contains('Composition: Premium Package').should('be.visible');
    cy.contains('No raw materials associated').should('be.visible');
  });

  it('should add a raw material to a product via API and verify list', () => {
    // Associate via API and verify it shows in the dialog
    cy.then(() => {
      cy.associateRawMaterial(productId, materialId, 25);
    });

    cy.get('[data-testid="SettingsIcon"]').first().click();
    cy.contains('Composition: Premium Package').should('be.visible');

    // Verify the association is displayed
    cy.contains('LDPE Resin').should('be.visible');
    cy.contains('25').should('be.visible');
  });

  it('should remove a raw material from a product', () => {
    // Associate via API first
    cy.then(() => {
      cy.associateRawMaterial(productId, materialId, 25);
    });
    cy.visit('/products');

    cy.get('[data-testid="SettingsIcon"]').first().click();
    cy.contains('Composition: Premium Package').should('be.visible');

    // Wait for association to load
    cy.contains('LDPE Resin').should('be.visible');

    // Click delete inside the dialog, use force to bypass any overlay issues
    cy.get('.MuiDialog-root [data-testid="DeleteIcon"]').first().click({ force: true });
    cy.contains('Raw material removed').should('be.visible');
  });
});
