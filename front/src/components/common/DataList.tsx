import type { ReactNode } from "react";
import { Skeleton } from "@/components/ui/skeleton";

type Column<T> = {
  key: string;
  header: string;
  render: (item: T) => ReactNode;
};

type DataListProps<T> = {
  columns: Column<T>[];
  data: T[];
  emptyMessage: string;
  getKey: (item: T) => string | number;
  loading: boolean;
  loadingMessage: string;
};

export function DataList<T>({
  columns,
  data,
  emptyMessage,
  getKey,
  loading,
  loadingMessage,
}: DataListProps<T>) {
  return (
    <div className="overflow-hidden rounded-md border border-border bg-card">
      <div
        className="grid border-b border-border bg-secondary/40 px-4 py-3 text-sm font-medium text-muted-foreground"
        style={{ gridTemplateColumns: `repeat(${columns.length}, minmax(0, 1fr))` }}
      >
        {columns.map((column) => (
          <span key={column.key}>{column.header}</span>
        ))}
      </div>

      {loading ? (
        <div className="space-y-2 p-4" aria-label={loadingMessage}>
          {Array.from({ length: 5 }).map((_, index) => (
            <Skeleton key={index} className="h-10 w-full" />
          ))}
        </div>
      ) : data.length === 0 ? (
        <div className="px-4 py-10 text-center text-muted-foreground">{emptyMessage}</div>
      ) : (
        data.map((item) => (
          <div
            key={getKey(item)}
            className="grid border-b border-border/50 px-4 py-3 text-sm transition-colors last:border-0 hover:bg-accent/40"
            style={{ gridTemplateColumns: `repeat(${columns.length}, minmax(0, 1fr))` }}
          >
            {columns.map((column) => (
              <span key={column.key}>{column.render(item)}</span>
            ))}
          </div>
        ))
      )}
    </div>
  );
}
