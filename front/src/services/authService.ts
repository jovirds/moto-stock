import { api } from "./api";
import { clearToken, getToken, setToken, TOKEN_STORAGE_KEY } from "@/lib/auth-storage";
import type { LoginRequest, LoginResponse, RegisterRequest, UserResponse } from "@/types/auth";

export { TOKEN_STORAGE_KEY };

export async function login(payload: LoginRequest): Promise<LoginResponse> {
  const { data } = await api.post<LoginResponse>("/auth/login", payload);
  setToken(data.token);
  return data;
}

export async function register(payload: RegisterRequest): Promise<UserResponse> {
  const { data } = await api.post<UserResponse>("/auth/register", payload);
  return data;
}

export function logout(): void {
  clearToken();
}

export function getStoredToken(): string | null {
  return getToken();
}
