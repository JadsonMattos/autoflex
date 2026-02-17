import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { productionService } from '../services/productionService';
import type { ProductionSuggestion } from '../../../shared/types';

interface ProductionState {
  suggestion: ProductionSuggestion | null;
  loading: boolean;
  error: string | null;
}

const initialState: ProductionState = {
  suggestion: null,
  loading: false,
  error: null,
};

export const fetchProductionSuggestion = createAsyncThunk(
  'production/fetchSuggestion',
  async () => {
    const response = await productionService.getSuggestion();
    return response.data;
  }
);

const productionSlice = createSlice({
  name: 'production',
  initialState,
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchProductionSuggestion.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchProductionSuggestion.fulfilled, (state, action) => {
        state.loading = false;
        state.suggestion = action.payload;
      })
      .addCase(fetchProductionSuggestion.rejected, (state, action) => {
        state.loading = false;
        state.error = action.error.message || 'Failed to fetch production suggestion';
      });
  },
});

export default productionSlice.reducer;
