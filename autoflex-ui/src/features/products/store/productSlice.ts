import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { productService } from '../services/productService';
import type { Product, ProductRawMaterial } from '../../../shared/types';

interface ProductState {
  items: Product[];
  selectedProduct: Product | null;
  productRawMaterials: ProductRawMaterial[];
  loading: boolean;
  error: string | null;
}

const initialState: ProductState = {
  items: [],
  selectedProduct: null,
  productRawMaterials: [],
  loading: false,
  error: null,
};

export const fetchProducts = createAsyncThunk('products/fetchAll', async () => {
  const response = await productService.getAll();
  return response.data;
});

export const createProduct = createAsyncThunk(
  'products/create',
  async (data: Omit<Product, 'id'>) => {
    const response = await productService.create(data);
    return response.data;
  }
);

export const updateProduct = createAsyncThunk(
  'products/update',
  async ({ id, data }: { id: number; data: Omit<Product, 'id'> }) => {
    const response = await productService.update(id, data);
    return response.data;
  }
);

export const deleteProduct = createAsyncThunk('products/delete', async (id: number) => {
  await productService.delete(id);
  return id;
});

export const fetchProductRawMaterials = createAsyncThunk(
  'products/fetchRawMaterials',
  async (productId: number) => {
    const response = await productService.getRawMaterials(productId);
    return response.data;
  }
);

export const addProductRawMaterial = createAsyncThunk(
  'products/addRawMaterial',
  async ({
    productId,
    data,
  }: {
    productId: number;
    data: { rawMaterialId: number; quantityNeeded: number };
  }) => {
    const response = await productService.addRawMaterial(productId, data);
    return response.data;
  }
);

export const updateProductRawMaterial = createAsyncThunk(
  'products/updateRawMaterial',
  async ({
    productId,
    id,
    data,
  }: {
    productId: number;
    id: number;
    data: { rawMaterialId: number; quantityNeeded: number };
  }) => {
    const response = await productService.updateRawMaterial(productId, id, data);
    return response.data;
  }
);

export const removeProductRawMaterial = createAsyncThunk(
  'products/removeRawMaterial',
  async ({ productId, id }: { productId: number; id: number }) => {
    await productService.removeRawMaterial(productId, id);
    return id;
  }
);

const productSlice = createSlice({
  name: 'products',
  initialState,
  reducers: {
    setSelectedProduct: (state, action) => {
      state.selectedProduct = action.payload;
    },
    clearProductRawMaterials: (state) => {
      state.productRawMaterials = [];
    },
  },
  extraReducers: (builder) => {
    builder
      // Fetch all
      .addCase(fetchProducts.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchProducts.fulfilled, (state, action) => {
        state.loading = false;
        state.items = action.payload;
      })
      .addCase(fetchProducts.rejected, (state, action) => {
        state.loading = false;
        state.error = action.error.message || 'Failed to fetch products';
      })
      // Create
      .addCase(createProduct.fulfilled, (state, action) => {
        state.items.push(action.payload);
      })
      // Update
      .addCase(updateProduct.fulfilled, (state, action) => {
        const index = state.items.findIndex((p) => p.id === action.payload.id);
        if (index !== -1) state.items[index] = action.payload;
      })
      // Delete
      .addCase(deleteProduct.fulfilled, (state, action) => {
        state.items = state.items.filter((p) => p.id !== action.payload);
      })
      // Product Raw Materials
      .addCase(fetchProductRawMaterials.fulfilled, (state, action) => {
        state.productRawMaterials = action.payload;
      })
      .addCase(addProductRawMaterial.fulfilled, (state, action) => {
        state.productRawMaterials.push(action.payload);
      })
      .addCase(updateProductRawMaterial.fulfilled, (state, action) => {
        const index = state.productRawMaterials.findIndex((p) => p.id === action.payload.id);
        if (index !== -1) state.productRawMaterials[index] = action.payload;
      })
      .addCase(removeProductRawMaterial.fulfilled, (state, action) => {
        state.productRawMaterials = state.productRawMaterials.filter(
          (p) => p.id !== action.payload
        );
      });
  },
});

export const { setSelectedProduct, clearProductRawMaterials } = productSlice.actions;
export default productSlice.reducer;
