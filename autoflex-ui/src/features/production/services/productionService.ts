import api from '../../../shared/services/api';
import type { ProductionSuggestion } from '../../../shared/types';

export const productionService = {
  getSuggestion: () => api.get<ProductionSuggestion>('/production/suggestion'),
};
