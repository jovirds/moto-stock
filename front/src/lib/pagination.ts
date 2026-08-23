import { api } from "@/services/api";
import type { PageResponse } from "@/types/product";

const PAGE_SIZE = 100;

export async function fetchAllPages<T>(url: string): Promise<T[]> {
  const results: T[] = [];
  let page = 0;

  while (true) {
    const { data } = await api.get<PageResponse<T>>(url, {
      params: { page, size: PAGE_SIZE },
    });
    const content = data.content ?? [];
    results.push(...content);

    const totalPages = data.page?.totalPages ?? data.totalPages ?? 1;
    if (content.length === 0 || page + 1 >= totalPages) {
      return results;
    }

    page += 1;
  }
}
