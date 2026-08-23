import { api } from "./api";
import type {
  PageResponse,
  ProductRequest,
  ProductResponse,
} from "@/types/product";

export async function listProducts(
  page = 0,
  size = 10,
  search = "",
): Promise<PageResponse<ProductResponse>> {
  const { data } = await api.get<PageResponse<ProductResponse>>("/products", {
    params: { page, size, search },
  });
  return data;
}

export async function getProductById(id: number): Promise<ProductResponse> {
  const { data } = await api.get<ProductResponse>(`/products/${id}`);
  return data;
}

export async function listLowStockProducts(
  page = 0,
  size = 10,
): Promise<PageResponse<ProductResponse>> {
  const { data } = await api.get<PageResponse<ProductResponse>>(
    "/products/low-stock",
    {
      params: { page, size },
    },
  );
  return data;
}

export async function listProductsByCategory(
  categoryId: number,
  page = 0,
  size = 10,
): Promise<PageResponse<ProductResponse>> {
  const { data } = await api.get<PageResponse<ProductResponse>>(
    `/products/category/${categoryId}`,
    {
      params: { page, size },
    },
  );
  return data;
}

export async function createProduct(
  payload: ProductRequest,
): Promise<ProductResponse> {
  const { data } = await api.post<ProductResponse>("/products", payload);
  return data;
}

export async function updateProduct(
  id: number,
  payload: ProductRequest,
): Promise<ProductResponse> {
  const { data } = await api.put<ProductResponse>(`/products/${id}`, payload);
  return data;
}

export async function deleteProduct(id: number): Promise<void> {
  await api.delete(`/products/${id}`);
}
