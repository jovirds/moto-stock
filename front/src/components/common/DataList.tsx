import type { ReactNode } from "react";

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
    <div className="rounded-md border border-border bg-card">
      <div className="grid border-b border-border px-4 py-3 text-sm font-medium" style={{ gridTemplateColumns: `repeat(${columns.length}, minmax(0, 1fr))` }}>
        {columns.map((column) => (
          <span key={column.key}>{column.header}</span>
        ))}
      </div>

      {loading ? (
        <div className="px-4 py-10 text-center text-muted-foreground">{loadingMessage}</div>
      ) : data.length === 0 ? (
        <div className="px-4 py-10 text-center text-muted-foreground">{emptyMessage}</div>
      ) : (
        data.map((item) => (
          <div
            key={getKey(item)}
            className="grid border-b border-border/50 px-4 py-3 text-sm last:border-0"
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
