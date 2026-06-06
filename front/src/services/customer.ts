import { api } from "./api";
import type { CustomerRequest, CustomerResponse } from "@/types/customer";

export async function listCustomers(): Promise<CustomerResponse[]> {
  const { data } = await api.get<CustomerResponse[]>("/customers");
  return data;
}

export async function getCustomerById(id: number): Promise<CustomerResponse> {
  const { data } = await api.get<CustomerResponse>(`/customers/${id}`);
  return data;
}

export async function getCustomerByCpf(cpf: string): Promise<CustomerResponse> {
  const { data } = await api.get<CustomerResponse>(`/customers/cpf/${encodeURIComponent(cpf)}`);
  return data;
}

export async function createCustomer(payload: CustomerRequest): Promise<CustomerResponse> {
  const { data } = await api.post<CustomerResponse>("/customers", payload);
  return data;
}

export async function updateCustomer(id: number, payload: CustomerRequest): Promise<CustomerResponse> {
  const { data } = await api.put<CustomerResponse>(`/customers/${id}`, payload);
  return data;
}

export async function deleteCustomer(id: number): Promise<void> {
  await api.delete(`/customers/${id}`);
}
