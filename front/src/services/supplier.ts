import { api } from "./api";
import { fetchAllPages } from "@/lib/pagination";
import type { SupplierRequest, SupplierResponse } from "@/types/supplier";
import type { PageResponse } from "@/types/product";

export async function listSuppliersPage(
  page = 0,
  size = 20,
  search = "",
): Promise<PageResponse<SupplierResponse>> {
  const { data } = await api.get<PageResponse<SupplierResponse>>("/suppliers", {
    params: { page, size, sort: "createdAt,desc", search },
  });
  return data;
}

export async function listSuppliers(): Promise<SupplierResponse[]> {
  return fetchAllPages<SupplierResponse>("/suppliers");
}

export async function getSupplierById(id: number): Promise<SupplierResponse> {
  const { data } = await api.get<SupplierResponse>(`/suppliers/${id}`);
  return data;
}

export async function createSupplier(
  payload: SupplierRequest,
): Promise<SupplierResponse> {
  const { data } = await api.post<SupplierResponse>("/suppliers", payload);
  return data;
}

export async function updateSupplier(
  id: number,
  payload: SupplierRequest,
): Promise<SupplierResponse> {
  const { data } = await api.put<SupplierResponse>(`/suppliers/${id}`, payload);
  return data;
}

export async function deleteSupplier(id: number): Promise<void> {
  await api.delete(`/suppliers/${id}`);
}
