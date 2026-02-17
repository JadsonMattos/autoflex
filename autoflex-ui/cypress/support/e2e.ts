// ***********************************************************
// This file is processed and loaded automatically before your test files.
//
// You can read more here:
// https://on.cypress.io/configuration
// ***********************************************************

// Custom commands
Cypress.Commands.add('createProduct', (name: string, value: number) => {
  cy.request('POST', 'http://localhost:8080/api/products', { name, value });
});

Cypress.Commands.add('createRawMaterial', (name: string, stockQuantity: number) => {
  cy.request('POST', 'http://localhost:8080/api/raw-materials', { name, stockQuantity });
});

Cypress.Commands.add('associateRawMaterial', (productId: number, rawMaterialId: number, quantityNeeded: number) => {
  cy.request('POST', `http://localhost:8080/api/products/${productId}/raw-materials`, {
    rawMaterialId,
    quantityNeeded,
  });
});

Cypress.Commands.add('cleanDatabase', () => {
  cy.request('GET', 'http://localhost:8080/api/products').then((res) => {
    for (const product of res.body) {
      cy.request('GET', `http://localhost:8080/api/products/${product.id}/raw-materials`).then(
        (prmRes) => {
          for (const prm of prmRes.body) {
            cy.request('DELETE', `http://localhost:8080/api/products/${product.id}/raw-materials/${prm.id}`);
          }
        }
      );
      cy.request('DELETE', `http://localhost:8080/api/products/${product.id}`);
    }
  });
  cy.request('GET', 'http://localhost:8080/api/raw-materials').then((res) => {
    for (const material of res.body) {
      cy.request('DELETE', `http://localhost:8080/api/raw-materials/${material.id}`);
    }
  });
});

// Type declarations for custom commands - using module augmentation
export {};
declare global {
  // eslint-disable-next-line @typescript-eslint/no-namespace
  namespace Cypress {
    interface Chainable {
      createProduct(name: string, value: number): Chainable<Cypress.Response<unknown>>;
      createRawMaterial(name: string, stockQuantity: number): Chainable<Cypress.Response<unknown>>;
      associateRawMaterial(productId: number, rawMaterialId: number, quantityNeeded: number): Chainable<Cypress.Response<unknown>>;
      cleanDatabase(): Chainable<void>;
    }
  }
}
