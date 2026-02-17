describe('Raw Materials CRUD', () => {
  beforeEach(() => {
    cy.cleanDatabase();
    cy.visit('/raw-materials');
  });

  it('should display empty state', () => {
    cy.contains('Raw Materials').should('be.visible');
    cy.contains('No raw materials found').should('be.visible');
  });

  it('should create a new raw material', () => {
    cy.contains('button', 'New Raw Material').click();
    cy.get('label').contains('Name').parent().find('input').type('LDPE Resin');
    cy.get('label').contains('Stock Quantity').parent().find('input').type('5000');
    cy.contains('button', 'Save').click();

    cy.contains('Raw material created successfully').should('be.visible');
    cy.contains('LDPE Resin').should('be.visible');
    cy.contains('5,000').should('be.visible');
  });

  it('should edit an existing raw material', () => {
    cy.createRawMaterial('Old Resin', 100);
    cy.visit('/raw-materials');

    cy.contains('Old Resin').should('be.visible');
    cy.get('[data-testid="EditIcon"]').first().click();

    cy.get('label').contains('Name').parent().find('input').clear().type('Updated Resin');
    cy.get('label').contains('Stock Quantity').parent().find('input').clear().type('9999');
    cy.contains('button', 'Save').click();

    cy.contains('Raw material updated successfully').should('be.visible');
    cy.contains('Updated Resin').should('be.visible');
    cy.contains('9,999').should('be.visible');
  });

  it('should delete a raw material', () => {
    cy.createRawMaterial('To Delete', 50);
    cy.visit('/raw-materials');

    cy.contains('To Delete').should('be.visible');
    cy.get('[data-testid="DeleteIcon"]').first().click();

    cy.contains('Are you sure you want to delete this raw material?').should('be.visible');
    cy.contains('button', 'Delete').click();

    cy.contains('Raw material deleted successfully').should('be.visible');
    cy.contains('To Delete').should('not.exist');
  });
});
