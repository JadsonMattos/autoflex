import { describe, it, expect } from 'vitest';
import productReducer, {
  setSelectedProduct,
  clearProductRawMaterials,
  fetchProducts,
  createProduct,
  updateProduct,
  deleteProduct,
  fetchProductRawMaterials,
  addProductRawMaterial,
  removeProductRawMaterial,
} from './productSlice';

const initialState = {
  items: [],
  selectedProduct: null,
  productRawMaterials: [],
  loading: false,
  error: null,
};

describe('productSlice', () => {
  it('should return the initial state', () => {
    expect(productReducer(undefined, { type: 'unknown' })).toEqual(initialState);
  });

  describe('reducers', () => {
    it('should set selected product', () => {
      const product = { id: 1, name: 'Test', value: 100 };
      const state = productReducer(initialState, setSelectedProduct(product));
      expect(state.selectedProduct).toEqual(product);
    });

    it('should clear product raw materials', () => {
      const stateWithMaterials = {
        ...initialState,
        productRawMaterials: [
          { id: 1, productId: 1, rawMaterialId: 1, rawMaterialName: 'Resin', quantityNeeded: 10 },
        ],
      };
      const state = productReducer(stateWithMaterials, clearProductRawMaterials());
      expect(state.productRawMaterials).toEqual([]);
    });
  });

  describe('extraReducers', () => {
    it('should handle fetchProducts.pending', () => {
      const state = productReducer(initialState, fetchProducts.pending(''));
      expect(state.loading).toBe(true);
      expect(state.error).toBeNull();
    });

    it('should handle fetchProducts.fulfilled', () => {
      const products = [
        { id: 1, name: 'Product A', value: 100 },
        { id: 2, name: 'Product B', value: 200 },
      ];
      const state = productReducer(initialState, fetchProducts.fulfilled(products, ''));
      expect(state.loading).toBe(false);
      expect(state.items).toEqual(products);
    });

    it('should handle fetchProducts.rejected', () => {
      const error = new Error('Network error');
      const state = productReducer(
        initialState,
        fetchProducts.rejected(error, '')
      );
      expect(state.loading).toBe(false);
      expect(state.error).toBe('Network error');
    });

    it('should handle createProduct.fulfilled', () => {
      const newProduct = { id: 3, name: 'New Product', value: 150 };
      const state = productReducer(initialState, createProduct.fulfilled(newProduct, '', { name: 'New Product', value: 150 }));
      expect(state.items).toContainEqual(newProduct);
    });

    it('should handle updateProduct.fulfilled', () => {
      const stateWithItems = {
        ...initialState,
        items: [{ id: 1, name: 'Old Name', value: 50 }],
      };
      const updated = { id: 1, name: 'Updated', value: 99 };
      const state = productReducer(
        stateWithItems,
        updateProduct.fulfilled(updated, '', { id: 1, data: { name: 'Updated', value: 99 } })
      );
      expect(state.items[0].name).toBe('Updated');
      expect(state.items[0].value).toBe(99);
    });

    it('should handle deleteProduct.fulfilled', () => {
      const stateWithItems = {
        ...initialState,
        items: [
          { id: 1, name: 'A', value: 10 },
          { id: 2, name: 'B', value: 20 },
        ],
      };
      const state = productReducer(stateWithItems, deleteProduct.fulfilled(1, '', 1));
      expect(state.items).toHaveLength(1);
      expect(state.items[0].id).toBe(2);
    });

    it('should handle fetchProductRawMaterials.fulfilled', () => {
      const materials = [
        { id: 1, productId: 1, rawMaterialId: 1, rawMaterialName: 'Resin', quantityNeeded: 10 },
      ];
      const state = productReducer(
        initialState,
        fetchProductRawMaterials.fulfilled(materials, '', 1)
      );
      expect(state.productRawMaterials).toEqual(materials);
    });

    it('should handle addProductRawMaterial.fulfilled', () => {
      const newPrm = { id: 1, productId: 1, rawMaterialId: 2, rawMaterialName: 'Ink', quantityNeeded: 5 };
      const state = productReducer(
        initialState,
        addProductRawMaterial.fulfilled(newPrm, '', { productId: 1, data: { rawMaterialId: 2, quantityNeeded: 5 } })
      );
      expect(state.productRawMaterials).toContainEqual(newPrm);
    });

    it('should handle removeProductRawMaterial.fulfilled', () => {
      const stateWithPrm = {
        ...initialState,
        productRawMaterials: [
          { id: 1, productId: 1, rawMaterialId: 1, rawMaterialName: 'Resin', quantityNeeded: 10 },
          { id: 2, productId: 1, rawMaterialId: 2, rawMaterialName: 'Ink', quantityNeeded: 5 },
        ],
      };
      const state = productReducer(
        stateWithPrm,
        removeProductRawMaterial.fulfilled(1, '', { productId: 1, id: 1 })
      );
      expect(state.productRawMaterials).toHaveLength(1);
      expect(state.productRawMaterials[0].id).toBe(2);
    });
  });
});
