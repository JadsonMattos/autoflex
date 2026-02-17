export interface Product {
  id: number;
  name: string;
  value: number;
}

export interface RawMaterial {
  id: number;
  name: string;
  stockQuantity: number;
}

export interface ProductRawMaterial {
  id: number;
  productId: number;
  rawMaterialId: number;
  rawMaterialName: string;
  quantityNeeded: number;
}

export interface ProductionSuggestionItem {
  productId: number;
  productName: string;
  productValue: number;
  quantity: number;
  totalValue: number;
}

export interface ProductionSuggestion {
  items: ProductionSuggestionItem[];
  grandTotal: number;
}

export interface ApiError {
  error?: string;
  errors?: string[];
}
