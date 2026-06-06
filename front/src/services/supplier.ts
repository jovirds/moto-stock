import { api } from "./api";
import type { SupplierRequest, SupplierResponse } from "@/types/supplier";

export async function listSuppliers(): Promise<SupplierResponse[]> {
  const { data } = await api.get<SupplierResponse[]>("/suppliers");
  return data;
}

export async function getSupplierById(id: number): Promise<SupplierResponse> {
  const { data } = await api.get<SupplierResponse>(`/suppliers/${id}`);
  return data;
}

export async function createSupplier(payload: SupplierRequest): Promise<SupplierResponse> {
  const { data } = await api.post<SupplierResponse>("/suppliers", payload);
  return data;
}

export async function updateSupplier(id: number, payload: SupplierRequest): Promise<SupplierResponse> {
  const { data } = await api.put<SupplierResponse>(`/suppliers/${id}`, payload);
  return data;
}

export async function deleteSupplier(id: number): Promise<void> {
  await api.delete(`/suppliers/${id}`);
}
