import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { rawMaterialService } from '../services/rawMaterialService';
import type { RawMaterial } from '../../../shared/types';

interface RawMaterialState {
  items: RawMaterial[];
  loading: boolean;
  error: string | null;
}

const initialState: RawMaterialState = {
  items: [],
  loading: false,
  error: null,
};

export const fetchRawMaterials = createAsyncThunk('rawMaterials/fetchAll', async () => {
  const response = await rawMaterialService.getAll();
  return response.data;
});

export const createRawMaterial = createAsyncThunk(
  'rawMaterials/create',
  async (data: Omit<RawMaterial, 'id'>) => {
    const response = await rawMaterialService.create(data);
    return response.data;
  }
);

export const updateRawMaterial = createAsyncThunk(
  'rawMaterials/update',
  async ({ id, data }: { id: number; data: Omit<RawMaterial, 'id'> }) => {
    const response = await rawMaterialService.update(id, data);
    return response.data;
  }
);

export const deleteRawMaterial = createAsyncThunk('rawMaterials/delete', async (id: number) => {
  await rawMaterialService.delete(id);
  return id;
});

const rawMaterialSlice = createSlice({
  name: 'rawMaterials',
  initialState,
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchRawMaterials.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchRawMaterials.fulfilled, (state, action) => {
        state.loading = false;
        state.items = action.payload;
      })
      .addCase(fetchRawMaterials.rejected, (state, action) => {
        state.loading = false;
        state.error = action.error.message || 'Failed to fetch raw materials';
      })
      .addCase(createRawMaterial.fulfilled, (state, action) => {
        state.items.push(action.payload);
      })
      .addCase(updateRawMaterial.fulfilled, (state, action) => {
        const index = state.items.findIndex((rm) => rm.id === action.payload.id);
        if (index !== -1) state.items[index] = action.payload;
      })
      .addCase(deleteRawMaterial.fulfilled, (state, action) => {
        state.items = state.items.filter((rm) => rm.id !== action.payload);
      });
  },
});

export default rawMaterialSlice.reducer;
