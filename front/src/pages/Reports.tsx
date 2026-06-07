import { useEffect, useMemo, useState } from "react";
import {
  AlertTriangle,
  Boxes,
  Layers,
  Package,
  ShoppingCart,
  Truck,
  Users,
} from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import { MetricCard } from "@/components/dashboard/MetricCard";
import { getApiErrorMessage } from "@/lib/api-error";
import { listCategories } from "@/services/category";
import { listCustomers } from "@/services/customer";
import { listProducts } from "@/services/productService";
import { listSales } from "@/services/saleService";
import { listStockMovements } from "@/services/stockMovementService";
import { listSuppliers } from "@/services/supplier";
import type { CategoryResponse } from "@/types/category";
import type { CustomerResponse } from "@/types/customer";
import type { ProductResponse } from "@/types/product";
import type { SaleResponse } from "@/types/sale";
import type {
  MovementType,
  StockMovementResponse,
} from "@/types/stockMovement";
import type { SupplierResponse } from "@/types/supplier";

function formatCurrency(value: number) {
  return value.toLocaleString("pt-BR", {
    style: "currency",
    currency: "BRL",
  });
}

function formatDate(value: string) {
  return new Date(value).toLocaleDateString("pt-BR");
}

function formatMovementType(type: MovementType) {
  return type === "ENTRY" ? "Entrada" : "Saída";
}

function getMovementBadgeVariant(type: MovementType) {
  return type === "ENTRY" ? "default" : "destructive";
}

export function Reports() {
  const [products, setProducts] = useState<ProductResponse[]>([]);
  const [categories, setCategories] = useState<CategoryResponse[]>([]);
  const [suppliers, setSuppliers] = useState<SupplierResponse[]>([]);
  const [customers, setCustomers] = useState<CustomerResponse[]>([]);
  const [sales, setSales] = useState<SaleResponse[]>([]);
  const [movements, setMovements] = useState<StockMovementResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [warningMessage, setWarningMessage] = useState<string | null>(null);

  useEffect(() => {
  async function loadReportsData() {
    try {
      setLoading(true);
      setErrorMessage(null);
      setWarningMessage(null);

      const [
        productResult,
        categoryResult,
        supplierResult,
        customerResult,
        saleResult,
        movementResult,
      ] = await Promise.allSettled([
        listProducts(0, 200),
        listCategories(),
        listSuppliers(),
        listCustomers(),
        listSales(),
        listStockMovements(),
      ]);

      let hasPartialError = false;

      if (productResult.status === "fulfilled") {
        setProducts(productResult.value.content);
      } else {
        hasPartialError = true;
        setProducts([]);
      }

      if (categoryResult.status === "fulfilled") {
        setCategories(categoryResult.value);
      } else {
        hasPartialError = true;
        setCategories([]);
      }

      if (supplierResult.status === "fulfilled") {
        setSuppliers(supplierResult.value);
      } else {
        hasPartialError = true;
        setSuppliers([]);
      }

      if (customerResult.status === "fulfilled") {
        setCustomers(customerResult.value);
      } else {
        hasPartialError = true;
        setCustomers([]);
      }

      if (saleResult.status === "fulfilled") {
        setSales(saleResult.value);
      } else {
        hasPartialError = true;
        setSales([]);
      }

      if (movementResult.status === "fulfilled") {
        setMovements(movementResult.value);
      } else {
        hasPartialError = true;
        setMovements([]);
      }

      if (hasPartialError) {
        setWarningMessage(
          "Alguns dados não puderam ser carregados no momento.",
        );
      }
    } catch (error) {
      setErrorMessage(getApiErrorMessage(error));
    } finally {
      setLoading(false);
    }
  }

  loadReportsData();
}, []);

  const lowStockProducts = useMemo(() => {
    return products.filter(
      (product) =>
        product.stockQuantity > 0 && product.stockQuantity <= product.minStock,
    );
  }, [products]);

  const outOfStockProducts = useMemo(() => {
    return products.filter((product) => product.stockQuantity === 0);
  }, [products]);

  const totalStockUnits = useMemo(() => {
    return products.reduce((total, product) => total + product.stockQuantity, 0);
  }, [products]);

  const stockValue = useMemo(() => {
    return products.reduce(
      (total, product) => total + product.stockQuantity * product.costPrice,
      0,
    );
  }, [products]);

  const totalRevenue = useMemo(() => {
    return sales.reduce((total, sale) => total + sale.totalAmount, 0);
  }, [sales]);

  const averageTicket = useMemo(() => {
    if (sales.length === 0) {
      return 0;
    }

    return totalRevenue / sales.length;
  }, [sales.length, totalRevenue]);

  const latestSales = useMemo(() => {
    return [...sales]
      .sort((a, b) => Date.parse(b.createdAt) - Date.parse(a.createdAt))
      .slice(0, 5);
  }, [sales]);

  const latestMovements = useMemo(() => {
    return [...movements]
      .sort((a, b) => Date.parse(b.createdAt) - Date.parse(a.createdAt))
      .slice(0, 5);
  }, [movements]);

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold tracking-tight">Relatórios</h1>
        <p className="text-sm text-muted-foreground">
           Acompanhe indicadores de estoque, vendas, clientes e fornecedores em tempo real.
        </p>
      </div>

      {errorMessage && (
      <div className="rounded-md border border-red-500/40 bg-red-500/10 px-4 py-3 text-sm text-red-200">
        {errorMessage}
      </div>
      )}

    {warningMessage && (
      <div className="rounded-md border border-yellow-500/40 bg-yellow-500/10 px-4 py-3 text-sm text-yellow-200">
        {warningMessage}
      </div>
      )}

      <div className="grid grid-cols-1 gap-6 md:grid-cols-2 xl:grid-cols-4">
        <MetricCard
          title="Produtos"
          value={loading ? "..." : String(products.length)}
          icon={Package}
          borderColor="border-l-primary"
        />

        <MetricCard
          title="Categorias"
          value={loading ? "..." : String(categories.length)}
          icon={Layers}
          borderColor="border-l-blue-500"
        />

        <MetricCard
          title="Fornecedores"
          value={loading ? "..." : String(suppliers.length)}
          icon={Truck}
          borderColor="border-l-yellow-500"
        />

        <MetricCard
          title="Clientes"
          value={loading ? "..." : String(customers.length)}
          icon={Users}
          borderColor="border-l-green-500"
        />

        <MetricCard
          title="Vendas"
          value={loading ? "..." : String(sales.length)}
          icon={ShoppingCart}
          borderColor="border-l-emerald-500"
        />

        <MetricCard
          title="Estoque baixo"
          value={loading ? "..." : String(lowStockProducts.length)}
          icon={AlertTriangle}
          borderColor="border-l-red-500"
        />

        <MetricCard
          title="Sem estoque"
          value={loading ? "..." : String(outOfStockProducts.length)}
          icon={Boxes}
          borderColor="border-l-zinc-500"
        />

        <MetricCard
          title="Valor em estoque"
          value={loading ? "..." : formatCurrency(stockValue)}
          icon={Package}
          borderColor="border-l-orange-500"
        />
      </div>

      <Card className="border-border bg-card">
        <CardHeader>
          <CardTitle className="text-base">Resumo geral</CardTitle>
        </CardHeader>

        <CardContent className="grid grid-cols-1 gap-4 text-sm md:grid-cols-4">
          <div>
            <p className="text-muted-foreground">Unidades em estoque</p>
            <p className="text-2xl font-semibold">
              {loading ? "..." : totalStockUnits}
            </p>
          </div>

          <div>
            <p className="text-muted-foreground">Faturamento registrado</p>
            <p className="text-2xl font-semibold">
              {loading ? "..." : formatCurrency(totalRevenue)}
            </p>
          </div>

          <div>
            <p className="text-muted-foreground">Ticket médio</p>
            <p className="text-2xl font-semibold">
              {loading ? "..." : formatCurrency(averageTicket)}
            </p>
          </div>

          <div>
            <p className="text-muted-foreground">Movimentações</p>
            <p className="text-2xl font-semibold">
              {loading ? "..." : movements.length}
            </p>
          </div>
        </CardContent>
      </Card>

      <div className="grid grid-cols-1 gap-6 xl:grid-cols-2">
        <Card className="border-border bg-card">
          <CardHeader>
            <CardTitle className="text-base">
              Produtos com estoque baixo
            </CardTitle>
          </CardHeader>

          <CardContent>
            <Table>
              <TableHeader>
                <TableRow className="border-border/50 hover:bg-transparent">
                  <TableHead className="font-bold">Produto</TableHead>
                  <TableHead className="font-bold">SKU</TableHead>
                  <TableHead className="font-bold">Estoque</TableHead>
                  <TableHead className="font-bold">Mínimo</TableHead>
                </TableRow>
              </TableHeader>

              <TableBody>
                {loading ? (
                  <TableRow className="border-0 hover:bg-transparent">
                    <TableCell
                      colSpan={4}
                      className="h-24 text-center text-muted-foreground"
                    >
                      Carregando produtos...
                    </TableCell>
                  </TableRow>
                ) : lowStockProducts.length === 0 ? (
                  <TableRow className="border-0 hover:bg-transparent">
                    <TableCell
                      colSpan={4}
                      className="h-24 text-center text-muted-foreground"
                    >
                      Nenhum produto com estoque baixo
                    </TableCell>
                  </TableRow>
                ) : (
                  lowStockProducts.map((product) => (
                    <TableRow key={product.id} className="border-border/50">
                      <TableCell>{product.name}</TableCell>
                      <TableCell>{product.SKU}</TableCell>
                      <TableCell>{product.stockQuantity}</TableCell>
                      <TableCell>{product.minStock}</TableCell>
                    </TableRow>
                  ))
                )}
              </TableBody>
            </Table>
          </CardContent>
        </Card>

        <Card className="border-border bg-card">
          <CardHeader>
            <CardTitle className="text-base">
              Produtos sem estoque
            </CardTitle>
          </CardHeader>

          <CardContent>
            <Table>
              <TableHeader>
                <TableRow className="border-border/50 hover:bg-transparent">
                  <TableHead className="font-bold">Produto</TableHead>
                  <TableHead className="font-bold">SKU</TableHead>
                  <TableHead className="font-bold">Status</TableHead>
                </TableRow>
              </TableHeader>

              <TableBody>
                {loading ? (
                  <TableRow className="border-0 hover:bg-transparent">
                    <TableCell
                      colSpan={3}
                      className="h-24 text-center text-muted-foreground"
                    >
                      Carregando produtos...
                    </TableCell>
                  </TableRow>
                ) : outOfStockProducts.length === 0 ? (
                  <TableRow className="border-0 hover:bg-transparent">
                    <TableCell
                      colSpan={3}
                      className="h-24 text-center text-muted-foreground"
                    >
                      Nenhum produto sem estoque
                    </TableCell>
                  </TableRow>
                ) : (
                  outOfStockProducts.map((product) => (
                    <TableRow key={product.id} className="border-border/50">
                      <TableCell>{product.name}</TableCell>
                      <TableCell>{product.SKU}</TableCell>
                      <TableCell>
                        <Badge variant="destructive">Sem estoque</Badge>
                      </TableCell>
                    </TableRow>
                  ))
                )}
              </TableBody>
            </Table>
          </CardContent>
        </Card>
      </div>

      <div className="grid grid-cols-1 gap-6 xl:grid-cols-2">
        <Card className="border-border bg-card">
          <CardHeader>
            <CardTitle className="text-base">Últimas vendas</CardTitle>
          </CardHeader>

          <CardContent>
            <Table>
              <TableHeader>
                <TableRow className="border-border/50 hover:bg-transparent">
                  <TableHead className="font-bold">ID</TableHead>
                  <TableHead className="font-bold">Cliente</TableHead>
                  <TableHead className="font-bold">Total</TableHead>
                  <TableHead className="font-bold">Data</TableHead>
                </TableRow>
              </TableHeader>

              <TableBody>
                {loading ? (
                  <TableRow className="border-0 hover:bg-transparent">
                    <TableCell
                      colSpan={4}
                      className="h-24 text-center text-muted-foreground"
                    >
                      Carregando vendas...
                    </TableCell>
                  </TableRow>
                ) : latestSales.length === 0 ? (
                  <TableRow className="border-0 hover:bg-transparent">
                    <TableCell
                      colSpan={4}
                      className="h-24 text-center text-muted-foreground"
                    >
                      Nenhuma venda encontrada
                    </TableCell>
                  </TableRow>
                ) : (
                  latestSales.map((sale) => (
                    <TableRow key={sale.id} className="border-border/50">
                      <TableCell>#{sale.id}</TableCell>
                      <TableCell>{sale.customerName || "Venda Avulsa"}</TableCell>
                      <TableCell>{formatCurrency(sale.totalAmount)}</TableCell>
                      <TableCell>{formatDate(sale.createdAt)}</TableCell>
                    </TableRow>
                  ))
                )}
              </TableBody>
            </Table>
          </CardContent>
        </Card>

        <Card className="border-border bg-card">
          <CardHeader>
            <CardTitle className="text-base">
              Últimas movimentações de estoque
            </CardTitle>
          </CardHeader>

          <CardContent>
            <Table>
              <TableHeader>
                <TableRow className="border-border/50 hover:bg-transparent">
                  <TableHead className="font-bold">Produto</TableHead>
                  <TableHead className="font-bold">Tipo</TableHead>
                  <TableHead className="font-bold">Qtd</TableHead>
                  <TableHead className="font-bold">Data</TableHead>
                </TableRow>
              </TableHeader>

              <TableBody>
                {loading ? (
                  <TableRow className="border-0 hover:bg-transparent">
                    <TableCell
                      colSpan={4}
                      className="h-24 text-center text-muted-foreground"
                    >
                      Carregando movimentações...
                    </TableCell>
                  </TableRow>
                ) : latestMovements.length === 0 ? (
                  <TableRow className="border-0 hover:bg-transparent">
                    <TableCell
                      colSpan={4}
                      className="h-24 text-center text-muted-foreground"
                    >
                      Nenhuma movimentação encontrada
                    </TableCell>
                  </TableRow>
                ) : (
                  latestMovements.map((movement) => (
                    <TableRow key={movement.id} className="border-border/50">
                      <TableCell>{movement.productName}</TableCell>
                      <TableCell>
                        <Badge variant={getMovementBadgeVariant(movement.movementType)}>
                          {formatMovementType(movement.movementType)}
                        </Badge>
                      </TableCell>
                      <TableCell>{movement.quantity}</TableCell>
                      <TableCell>{formatDate(movement.createdAt)}</TableCell>
                    </TableRow>
                  ))
                )}
              </TableBody>
            </Table>
          </CardContent>
        </Card>
      </div>
    </div>
  );
}
