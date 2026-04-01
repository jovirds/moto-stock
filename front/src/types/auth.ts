
export type AppRole = "ADMIN" | "EMPLOYEE" | "MANAGER" ;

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