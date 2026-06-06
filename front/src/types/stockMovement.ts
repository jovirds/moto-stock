
export type MovementType = "ENTRY" | "EXIT" | "ADJUSTMENT";

export interface StockMovementRequest {
  productId: number;
  movementType: MovementType;
  quantity: number;
  observation: string;
  userId?: number;
}

export interface StockMovementResponse {
  id: number;
  productId: number;
  productName: string;
  movementType: MovementType;
  quantity: number;
  observation: string;
  userId: number;
  createdAt: string;
  updatedAt: string;
}
