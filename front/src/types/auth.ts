
export type AppRole = "ADMIN" | "EMPLOYEE" | "MANAGER";


export interface LoginRequest {
  email: string;
  password: string;
}

export interface UserRequest {
  name: string;
  email: string;
  password: string;
  role: AppRole;
}

export interface RegisterRequest {
  name: string;
  email: string;
  password: string;
}

export interface UserResponse {
  id: number;
  name: string;
  email: string;
  role: AppRole;
  createdAt: string;
  updatedAt: string;
}

export interface LoginResponse {
  token: string;
  type: string;
}
