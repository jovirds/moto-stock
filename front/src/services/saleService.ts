import { api } from "./api";
import type { SaleRequest, SaleResponse } from "@/types/sale";

export async function listSales(): Promise<SaleResponse[]> {
  const { data } = await api.get<SaleResponse[]>("/sales");
  return data;
}

export async function getSaleById(id: number): Promise<SaleResponse> {
  const { data } = await api.get<SaleResponse>(`/sales/${id}`);
  return data;
}

export async function listSalesByCustomer(customerId: number): Promise<SaleResponse[]> {
  const { data } = await api.get<SaleResponse[]>(`/sales/customer/${customerId}`);
  return data;
}

export async function listSalesByUser(userId: number): Promise<SaleResponse[]> {
  const { data } = await api.get<SaleResponse[]>(`/sales/user/${userId}`);
  return data;
}

export async function createSale(payload: SaleRequest): Promise<SaleResponse> {
  const { data } = await api.post<SaleResponse>("/sales", payload);
  return data;
}

export async function cancelSale(id: number, userId: number): Promise<void> {
  await api.patch(`/sales/${id}/cancel`, null, {
    params: { userId },
  });
}
