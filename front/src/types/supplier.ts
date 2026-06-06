export interface SupplierRequest {
  name: string;
  cnpj: string;
  email: string;
  phone: string;
  address: string;
}

export interface SupplierResponse {
  id: number;
  name: string;
  cnpj: string;
  email: string;
  phone: string;
  address: string;
  createdAt: string;
  updatedAt: string;
}
