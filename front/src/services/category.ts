import { api } from "./api";
import type { CategoryRequest, CategoryResponse } from "@/types/category";

export async function listCategories(): Promise<CategoryResponse[]> {
  const { data } = await api.get<CategoryResponse[]>("/categories");
  return data;
}

export async function getCategoryById(id: number): Promise<CategoryResponse> {
  const { data } = await api.get<CategoryResponse>(`/categories/${id}`);
  return data;
}

export async function getCategoryByName(name: string): Promise<CategoryResponse> {
  const { data } = await api.get<CategoryResponse>(`/categories/name/${encodeURIComponent(name)}`);
  return data;
}

export async function createCategory(payload: CategoryRequest): Promise<CategoryResponse> {
  const { data } = await api.post<CategoryResponse>("/categories", payload);
  return data;
}

export async function updateCategory(id: number, payload: CategoryRequest): Promise<CategoryResponse> {
  const { data } = await api.put<CategoryResponse>(`/categories/${id}`, payload);
  return data;
}

export async function deleteCategory(id: number): Promise<void> {
  await api.delete(`/categories/${id}`);
}
