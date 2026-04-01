export interface ProductResponse {
  id?: number;
  name: string;
  description: string;
  brand: string;
  compatibleModel: string;
  barcode: string;
  SKU: string; 
  costPrice: number;
  salePrice: number;
  stockQuantity: number;
  minStock: number;
  isActive: boolean; 
  categoryId: number;
  supplierId: number;
  createdAt: string;
  updatedAt: string;
}