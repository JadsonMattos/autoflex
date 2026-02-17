describe('Products CRUD', () => {
  beforeEach(() => {
    cy.cleanDatabase();
    cy.visit('/products');
  });

  it('should display empty state', () => {
    cy.contains('Products').should('be.visible');
    cy.contains('No products found').should('be.visible');
  });

  it('should create a new product', () => {
    cy.contains('button', 'New Product').click();
    cy.get('label').contains('Name').parent().find('input').type('Premium Package');
    cy.get('label').contains('Value').parent().find('input').type('250');
    cy.contains('button', 'Save').click();

    cy.contains('Product created successfully').should('be.visible');
    cy.contains('Premium Package').should('be.visible');
    cy.contains('$250.00').should('be.visible');
  });

  it('should edit an existing product', () => {
    cy.createProduct('Old Product', 100);
    cy.visit('/products');

    cy.contains('Old Product').should('be.visible');
    cy.get('[data-testid="EditIcon"]').first().click();

    cy.get('label').contains('Name').parent().find('input').clear().type('Updated Product');
    cy.get('label').contains('Value').parent().find('input').clear().type('999');
    cy.contains('button', 'Save').click();

    cy.contains('Product updated successfully').should('be.visible');
    cy.contains('Updated Product').should('be.visible');
    cy.contains('$999.00').should('be.visible');
  });

  it('should delete a product', () => {
    cy.createProduct('To Delete', 50);
    cy.visit('/products');

    cy.contains('To Delete').should('be.visible');
    cy.get('[data-testid="DeleteIcon"]').first().click();

    cy.contains('Are you sure you want to delete this product?').should('be.visible');
    cy.contains('button', 'Delete').click();

    cy.contains('Product deleted successfully').should('be.visible');
    cy.contains('To Delete').should('not.exist');
  });

  it('should cancel delete dialog', () => {
    cy.createProduct('Keep Me', 75);
    cy.visit('/products');

    cy.get('[data-testid="DeleteIcon"]').first().click();
    cy.contains('button', 'Cancel').click();

    cy.contains('Keep Me').should('be.visible');
  });
});
