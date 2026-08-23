import { api } from "./api";
import { fetchAllPages } from "@/lib/pagination";
import type { SaleRequest, SaleResponse } from "@/types/sale";
import type { PageResponse } from "@/types/product";

export async function listSalesPage(
  page = 0,
  size = 20,
): Promise<PageResponse<SaleResponse>> {
  const { data } = await api.get<PageResponse<SaleResponse>>("/sales", {
    params: { page, size, sort: "createdAt,desc" },
  });
  return data;
}

export async function listSales(): Promise<SaleResponse[]> {
  return fetchAllPages<SaleResponse>("/sales");
}

export async function getSaleById(id: number): Promise<SaleResponse> {
  const { data } = await api.get<SaleResponse>(`/sales/${id}`);
  return data;
}

export async function listSalesByCustomer(
  customerId: number,
): Promise<SaleResponse[]> {
  return fetchAllPages<SaleResponse>(`/sales/customer/${customerId}`);
}

export async function listSalesByUser(userId: number): Promise<SaleResponse[]> {
  return fetchAllPages<SaleResponse>(`/sales/user/${userId}`);
}

export async function createSale(payload: SaleRequest): Promise<SaleResponse> {
  const { data } = await api.post<SaleResponse>("/sales", payload);
  return data;
}

export async function cancelSale(id: number): Promise<void> {
  await api.patch(`/sales/${id}/cancel`);
}
