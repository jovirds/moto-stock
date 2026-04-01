
export interface SaleResponse {
  id: number;
  customerId: number;
  customerName: string;
  userId: number;
  totalAmount: number;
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