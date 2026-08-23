import { api } from "./api";
import { fetchAllPages } from "@/lib/pagination";
import type {
  StockMovementRequest,
  StockMovementResponse,
} from "@/types/stockMovement";
import type { PageResponse } from "@/types/product";

export async function listStockMovementsPage(
  page = 0,
  size = 20,
): Promise<PageResponse<StockMovementResponse>> {
  const { data } = await api.get<PageResponse<StockMovementResponse>>(
    "/stock-movements",
    { params: { page, size, sort: "createdAt,desc" } },
  );
  return data;
}

export async function listStockMovements(): Promise<StockMovementResponse[]> {
  return fetchAllPages<StockMovementResponse>("/stock-movements");
}

export async function getStockMovementById(
  id: number,
): Promise<StockMovementResponse> {
  const { data } = await api.get<StockMovementResponse>(
    `/stock-movements/${id}`,
  );
  return data;
}

export async function listStockMovementsByProduct(
  productId: number,
): Promise<StockMovementResponse[]> {
  return fetchAllPages<StockMovementResponse>(
    `/stock-movements/product/${productId}`,
  );
}

export async function createStockMovement(
  payload: StockMovementRequest,
): Promise<StockMovementResponse> {
  const { data } = await api.post<StockMovementResponse>(
    "/stock-movements",
    payload,
  );
  return data;
}
