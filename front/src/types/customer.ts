export interface CustomerRequest {
  name: string;
  cpf: string;
  email: string;
  phone: string;
}

export interface CustomerResponse {
  id: number;
  name: string;
  cpf: string;
  email: string;
  phone: string;
  createdAt: string;
  updatedAt: string;
}
