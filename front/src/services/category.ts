import { api } from "./api";
import type { CategoryRequest, CategoryResponse } from "@/types/category";
import { fetchAllPages } from "@/lib/pagination";
import type { PageResponse } from "@/types/product";

export async function listCategoriesPage(
  page = 0,
  size = 20,
  search = "",
): Promise<PageResponse<CategoryResponse>> {
  const { data } = await api.get<PageResponse<CategoryResponse>>(
    "/categories",
    {
      params: { page, size, sort: "createdAt,desc", search },
    },
  );
  return data;
}

export async function listCategories(): Promise<CategoryResponse[]> {
  return fetchAllPages<CategoryResponse>("/categories");
}

export async function getCategoryById(id: number): Promise<CategoryResponse> {
  const { data } = await api.get<CategoryResponse>(`/categories/${id}`);
  return data;
}

export async function getCategoryByName(
  name: string,
): Promise<CategoryResponse> {
  const { data } = await api.get<CategoryResponse>(
    `/categories/name/${encodeURIComponent(name)}`,
  );
  return data;
}

export async function createCategory(
  payload: CategoryRequest,
): Promise<CategoryResponse> {
  const { data } = await api.post<CategoryResponse>("/categories", payload);
  return data;
}

export async function updateCategory(
  id: number,
  payload: CategoryRequest,
): Promise<CategoryResponse> {
  const { data } = await api.put<CategoryResponse>(
    `/categories/${id}`,
    payload,
  );
  return data;
}

export async function deleteCategory(id: number): Promise<void> {
  await api.delete(`/categories/${id}`);
}
