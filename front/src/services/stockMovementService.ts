import { api } from "./api";
import type { StockMovementRequest, StockMovementResponse } from "@/types/stockMovement";

export async function listStockMovements(): Promise<StockMovementResponse[]> {
  const { data } = await api.get<StockMovementResponse[]>("/stock-movements");
  return data;
}

export async function getStockMovementById(id: number): Promise<StockMovementResponse> {
  const { data } = await api.get<StockMovementResponse>(`/stock-movements/${id}`);
  return data;
}

export async function listStockMovementsByProduct(productId: number): Promise<StockMovementResponse[]> {
  const { data } = await api.get<StockMovementResponse[]>(`/stock-movements/product/${productId}`);
  return data;
}

export async function createStockMovement(
  payload: StockMovementRequest,
): Promise<StockMovementResponse> {
  const { data } = await api.post<StockMovementResponse>("/stock-movements", payload);
  return data;
}
