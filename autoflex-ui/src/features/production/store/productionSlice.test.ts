import { describe, it, expect } from 'vitest';
import productionReducer, { fetchProductionSuggestion } from './productionSlice';

const initialState = {
  suggestion: null,
  loading: false,
  error: null,
};

describe('productionSlice', () => {
  it('should return the initial state', () => {
    expect(productionReducer(undefined, { type: 'unknown' })).toEqual(initialState);
  });

  describe('fetchProductionSuggestion', () => {
    it('should handle pending', () => {
      const state = productionReducer(initialState, fetchProductionSuggestion.pending(''));
      expect(state.loading).toBe(true);
      expect(state.error).toBeNull();
    });

    it('should handle fulfilled', () => {
      const suggestion = {
        items: [
          {
            productId: 1,
            productName: 'Premium Package',
            productValue: 250,
            quantity: 40,
            totalValue: 10000,
          },
        ],
        grandTotal: 10000,
      };
      const state = productionReducer(
        initialState,
        fetchProductionSuggestion.fulfilled(suggestion, '')
      );
      expect(state.loading).toBe(false);
      expect(state.suggestion).toEqual(suggestion);
      expect(state.suggestion?.items).toHaveLength(1);
      expect(state.suggestion?.grandTotal).toBe(10000);
    });

    it('should handle rejected', () => {
      const error = new Error('API down');
      const state = productionReducer(
        initialState,
        fetchProductionSuggestion.rejected(error, '')
      );
      expect(state.loading).toBe(false);
      expect(state.error).toBe('API down');
    });

    it('should replace existing suggestion on new fulfilled', () => {
      const oldState = {
        ...initialState,
        suggestion: { items: [], grandTotal: 0 },
      };
      const newSuggestion = {
        items: [
          {
            productId: 2,
            productName: 'Standard',
            productValue: 100,
            quantity: 20,
            totalValue: 2000,
          },
        ],
        grandTotal: 2000,
      };
      const state = productionReducer(
        oldState,
        fetchProductionSuggestion.fulfilled(newSuggestion, '')
      );
      expect(state.suggestion?.grandTotal).toBe(2000);
      expect(state.suggestion?.items).toHaveLength(1);
    });
  });
});
