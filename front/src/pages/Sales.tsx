import { useEffect, useState } from "react";
import { DataList } from "@/components/common/DataList";
import { listSales } from "@/services/saleService";
import type { SaleResponse } from "@/types/sale";

export function Sales() {
  const [sales, setSales] = useState<SaleResponse[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    listSales()
      .then(setSales)
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold tracking-tight">Vendas</h1>
        <p className="text-sm text-muted-foreground">Vendas registradas no backend.</p>
      </div>

      <DataList
        columns={[
          { key: "id", header: "ID", render: (sale) => sale.id },
          { key: "customer", header: "Cliente", render: (sale) => sale.customerName },
          {
            key: "total",
            header: "Total",
            render: (sale) =>
              sale.totalAmount.toLocaleString("pt-BR", {
                style: "currency",
                currency: "BRL",
              }),
          },
          {
            key: "createdAt",
            header: "Data",
            render: (sale) => new Date(sale.createdAt).toLocaleDateString("pt-BR"),
          },
        ]}
        data={sales}
        emptyMessage="Nenhuma venda encontrada"
        getKey={(sale) => sale.id}
        loading={loading}
        loadingMessage="Carregando vendas..."
      />
    </div>
  );
}
