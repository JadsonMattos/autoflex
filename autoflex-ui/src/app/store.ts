import { configureStore } from '@reduxjs/toolkit';
import productReducer from '../features/products/store/productSlice';
import rawMaterialReducer from '../features/raw-materials/store/rawMaterialSlice';
import productionReducer from '../features/production/store/productionSlice';

export const store = configureStore({
  reducer: {
    products: productReducer,
    rawMaterials: rawMaterialReducer,
    production: productionReducer,
  },
});

export type RootState = ReturnType<typeof store.getState>;
export type AppDispatch = typeof store.dispatch;
