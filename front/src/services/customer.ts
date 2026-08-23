import { api } from "./api";
import { fetchAllPages } from "@/lib/pagination";
import type { CustomerRequest, CustomerResponse } from "@/types/customer";
import type { PageResponse } from "@/types/product";

export async function listCustomersPage(
  page = 0,
  size = 20,
  search = "",
): Promise<PageResponse<CustomerResponse>> {
  const { data } = await api.get<PageResponse<CustomerResponse>>("/customers", {
    params: { page, size, sort: "createdAt,desc", search },
  });
  return data;
}

export async function listCustomers(): Promise<CustomerResponse[]> {
  return fetchAllPages<CustomerResponse>("/customers");
}

export async function getCustomerById(id: number): Promise<CustomerResponse> {
  const { data } = await api.get<CustomerResponse>(`/customers/${id}`);
  return data;
}

export async function getCustomerByCpf(cpf: string): Promise<CustomerResponse> {
  const { data } = await api.get<CustomerResponse>(
    `/customers/cpf/${encodeURIComponent(cpf)}`,
  );
  return data;
}

export async function createCustomer(
  payload: CustomerRequest,
): Promise<CustomerResponse> {
  const { data } = await api.post<CustomerResponse>("/customers", payload);
  return data;
}

export async function updateCustomer(
  id: number,
  payload: CustomerRequest,
): Promise<CustomerResponse> {
  const { data } = await api.put<CustomerResponse>(`/customers/${id}`, payload);
  return data;
}

export async function deleteCustomer(id: number): Promise<void> {
  await api.delete(`/customers/${id}`);
}
