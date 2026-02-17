import api from '../../../shared/services/api';
import type { RawMaterial } from '../../../shared/types';

export const rawMaterialService = {
  getAll: () => api.get<RawMaterial[]>('/raw-materials'),
  getById: (id: number) => api.get<RawMaterial>(`/raw-materials/${id}`),
  create: (data: Omit<RawMaterial, 'id'>) => api.post<RawMaterial>('/raw-materials', data),
  update: (id: number, data: Omit<RawMaterial, 'id'>) =>
    api.put<RawMaterial>(`/raw-materials/${id}`, data),
  delete: (id: number) => api.delete(`/raw-materials/${id}`),
};
