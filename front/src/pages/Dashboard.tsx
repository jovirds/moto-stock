import { useEffect, useMemo, useState } from "react";
import { AlertTriangle, DollarSign, Package, ShoppingCart } from "lucide-react";
import { MetricCard } from "@/components/dashboard/MetricCard";
import { SalesChart } from "@/components/dashboard/SalesChart";
import { getApiErrorMessage } from "@/lib/api-error";
import { listProducts } from "@/services/productService";
import { listSales } from "@/services/saleService";
import type { ProductResponse } from "@/types/product";
import type { SaleResponse } from "@/types/sale";

function formatCurrency(value: number) {
  return value.toLocaleString("pt-BR", {
    style: "currency",
    currency: "BRL",
  });
}

function isSameDay(date: Date, compareDate: Date) {
  return (
    date.getDate() === compareDate.getDate() &&
    date.getMonth() === compareDate.getMonth() &&
    date.getFullYear() === compareDate.getFullYear()
  );
}

function isSameMonth(date: Date, compareDate: Date) {
  return (
    date.getMonth() === compareDate.getMonth() &&
    date.getFullYear() === compareDate.getFullYear()
  );
}

function getLastSevenDaysSales(sales: SaleResponse[]) {
  return Array.from({ length: 7 }).map((_, index) => {
    const date = new Date();
    date.setDate(date.getDate() - (6 - index));
    date.setHours(0, 0, 0, 0);

    const nextDate = new Date(date);
    nextDate.setDate(date.getDate() + 1);

    const count = sales.filter((sale) => {
      const saleDate = new Date(sale.createdAt);
      return saleDate >= date && saleDate < nextDate;
    }).length;

    return {
      name: date.toLocaleDateString("pt-BR", { weekday: "short" }),
      vendas: count,
    };
  });
}

export function Dashboard() {
  const [products, setProducts] = useState<ProductResponse[]>([]);
  const [sales, setSales] = useState<SaleResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  useEffect(() => {
    async function loadDashboardData() {
      try {
        setLoading(true);
        setErrorMessage(null);

        const [productPage, saleList] = await Promise.all([
          listProducts(0, 200),
          listSales(),
        ]);

        setProducts(productPage.content);
        setSales(saleList);
      } catch (error) {
        setErrorMessage(getApiErrorMessage(error));
      } finally {
        setLoading(false);
      }
    }

    loadDashboardData();
  }, []);

  const criticalStockCount = useMemo(() => {
    return products.filter(
      (product) =>
        product.stockQuantity > 0 && product.stockQuantity <= product.minStock,
    ).length;
  }, [products]);

  const todaySalesCount = useMemo(() => {
    const today = new Date();

    return sales.filter((sale) => {
      const saleDate = new Date(sale.createdAt);
      return isSameDay(saleDate, today);
    }).length;
  }, [sales]);

  const monthlyRevenue = useMemo(() => {
    const today = new Date();

    return sales
      .filter((sale) => {
        const saleDate = new Date(sale.createdAt);
        return isSameMonth(saleDate, today);
      })
      .reduce((total, sale) => total + sale.totalAmount, 0);
  }, [sales]);

  const recentSales = useMemo(() => getLastSevenDaysSales(sales), [sales]);

  return (
    <div className="space-y-6 animate-fade-in">
      <div>
        <h2 className="text-2xl font-bold tracking-tight text-foreground">Dashboard</h2>
        <p className="mt-1 text-sm text-muted-foreground">
          Acompanhe os principais indicadores de vendas e estoque.
        </p>
      </div>

      {errorMessage && (
        <div className="rounded-md border border-red-500/40 bg-red-500/10 px-4 py-3 text-sm text-red-200">
          {errorMessage}
        </div>
      )}

      <div className="grid grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-4">
        <MetricCard
          title="Total de produtos"
          value={loading ? "..." : String(products.length)}
          icon={Package}
          borderColor="border-l-primary"
        />

        <MetricCard
          title="Estoque crítico"
          value={loading ? "..." : String(criticalStockCount)}
          icon={AlertTriangle}
          borderColor="border-l-red-500"
          description="itens abaixo do mínimo"
        />

        <MetricCard
          title="Vendas hoje"
          value={loading ? "..." : String(todaySalesCount)}
          icon={ShoppingCart}
          borderColor="border-l-green-500"
        />

        <MetricCard
          title="Faturamento do mês"
          value={loading ? "..." : formatCurrency(monthlyRevenue)}
          icon={DollarSign}
          borderColor="border-l-yellow-500"
        />
      </div>

      <div className="rounded-xl">
        <SalesChart data={recentSales} loading={loading} />
      </div>
    </div>
  );
}
