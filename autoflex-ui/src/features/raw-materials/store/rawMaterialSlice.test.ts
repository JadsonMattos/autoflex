import { describe, it, expect } from 'vitest';
import rawMaterialReducer, {
  fetchRawMaterials,
  createRawMaterial,
  updateRawMaterial,
  deleteRawMaterial,
} from './rawMaterialSlice';

const initialState = {
  items: [],
  loading: false,
  error: null,
};

describe('rawMaterialSlice', () => {
  it('should return the initial state', () => {
    expect(rawMaterialReducer(undefined, { type: 'unknown' })).toEqual(initialState);
  });

  describe('extraReducers', () => {
    it('should handle fetchRawMaterials.pending', () => {
      const state = rawMaterialReducer(initialState, fetchRawMaterials.pending(''));
      expect(state.loading).toBe(true);
      expect(state.error).toBeNull();
    });

    it('should handle fetchRawMaterials.fulfilled', () => {
      const materials = [
        { id: 1, name: 'Resin', stockQuantity: 500 },
        { id: 2, name: 'Ink', stockQuantity: 200 },
      ];
      const state = rawMaterialReducer(initialState, fetchRawMaterials.fulfilled(materials, ''));
      expect(state.loading).toBe(false);
      expect(state.items).toEqual(materials);
    });

    it('should handle fetchRawMaterials.rejected', () => {
      const error = new Error('Fetch failed');
      const state = rawMaterialReducer(initialState, fetchRawMaterials.rejected(error, ''));
      expect(state.loading).toBe(false);
      expect(state.error).toBe('Fetch failed');
    });

    it('should handle createRawMaterial.fulfilled', () => {
      const newMaterial = { id: 3, name: 'Pigment', stockQuantity: 100 };
      const state = rawMaterialReducer(
        initialState,
        createRawMaterial.fulfilled(newMaterial, '', { name: 'Pigment', stockQuantity: 100 })
      );
      expect(state.items).toContainEqual(newMaterial);
    });

    it('should handle updateRawMaterial.fulfilled', () => {
      const stateWithItems = {
        ...initialState,
        items: [{ id: 1, name: 'Old Resin', stockQuantity: 100 }],
      };
      const updated = { id: 1, name: 'LDPE Resin', stockQuantity: 999 };
      const state = rawMaterialReducer(
        stateWithItems,
        updateRawMaterial.fulfilled(updated, '', { id: 1, data: { name: 'LDPE Resin', stockQuantity: 999 } })
      );
      expect(state.items[0].name).toBe('LDPE Resin');
      expect(state.items[0].stockQuantity).toBe(999);
    });

    it('should handle deleteRawMaterial.fulfilled', () => {
      const stateWithItems = {
        ...initialState,
        items: [
          { id: 1, name: 'Resin', stockQuantity: 500 },
          { id: 2, name: 'Ink', stockQuantity: 200 },
        ],
      };
      const state = rawMaterialReducer(stateWithItems, deleteRawMaterial.fulfilled(1, '', 1));
      expect(state.items).toHaveLength(1);
      expect(state.items[0].id).toBe(2);
    });
  });
});
