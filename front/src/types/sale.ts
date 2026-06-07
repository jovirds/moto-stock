
export interface SaleItemRequest {
  productId: number;
  quantity: number;
}

export interface SaleRequest {
  customerId?: number | null;
  items: SaleItemRequest[];
}

export interface SaleResponse {
  id: number;
  customerId: number | null;
  customerName: string;
  userId: number;
  totalAmount: number;
  isActive: boolean;
  createdAt: string;
  items: SaleItemResponse[];
}

export interface SaleItemResponse {
  id: number;
  productId: number;
  productName: string;
  quantity: number;
  unitPrice: number;
  subTotal: number;
}
