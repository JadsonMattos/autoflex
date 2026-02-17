import api from '../../../shared/services/api';
import type { Product, ProductRawMaterial } from '../../../shared/types';

export const productService = {
  getAll: () => api.get<Product[]>('/products'),
  getById: (id: number) => api.get<Product>(`/products/${id}`),
  create: (data: Omit<Product, 'id'>) => api.post<Product>('/products', data),
  update: (id: number, data: Omit<Product, 'id'>) => api.put<Product>(`/products/${id}`, data),
  delete: (id: number) => api.delete(`/products/${id}`),

  // Product Raw Materials
  getRawMaterials: (productId: number) =>
    api.get<ProductRawMaterial[]>(`/products/${productId}/raw-materials`),
  addRawMaterial: (productId: number, data: { rawMaterialId: number; quantityNeeded: number }) =>
    api.post<ProductRawMaterial>(`/products/${productId}/raw-materials`, data),
  updateRawMaterial: (productId: number, id: number, data: { rawMaterialId: number; quantityNeeded: number }) =>
    api.put<ProductRawMaterial>(`/products/${productId}/raw-materials/${id}`, data),
  removeRawMaterial: (productId: number, id: number) =>
    api.delete(`/products/${productId}/raw-materials/${id}`),
};
