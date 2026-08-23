import { useEffect, useMemo, useState } from "react";
import { Plus, Search, Trash2, XCircle } from "lucide-react";
import { AsyncAutocomplete } from "@/components/common/AsyncAutocomplete";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import {
  Table,
  TableHeader,
  TableRow,
  TableHead,
  TableBody,
  TableCell,
} from "@/components/ui/table";
import { getApiErrorMessage } from "@/lib/api-error";
import { PaginationControls } from "@/components/common/PaginationControls";
import { listCustomers, listCustomersPage } from "@/services/customer";
import { listProducts } from "@/services/productService";
import { cancelSale, createSale, listSalesPage } from "@/services/saleService";
import type { CustomerResponse } from "@/types/customer";
import type { ProductResponse } from "@/types/product";
import type { SaleRequest, SaleResponse } from "@/types/sale";

type SaleFormItem = {
  productId: string;
  quantity: number;
};

const emptyItem: SaleFormItem = {
  productId: "",
  quantity: 1,
};

function formatCurrency(value: number) {
  return value.toLocaleString("pt-BR", {
    style: "currency",
    currency: "BRL",
  });
}

export function Sales() {
  const [sales, setSales] = useState<SaleResponse[]>([]);
  const [customers, setCustomers] = useState<CustomerResponse[]>([]);
  const [products, setProducts] = useState<ProductResponse[]>([]);
  const [search, setSearch] = useState("");
  const [selectedCustomerId, setSelectedCustomerId] = useState("none");
  const [items, setItems] = useState<SaleFormItem[]>([{ ...emptyItem }]);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [cancelingId, setCancelingId] = useState<number | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [formError, setFormError] = useState<string | null>(null);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  async function loadData(nextPage = page) {
    try {
      setLoading(true);
      setErrorMessage(null);

      const [salesData, customersData, productsData] = await Promise.all([
        listSalesPage(nextPage),
        listCustomers(),
        listProducts(0, 200),
      ]);

      setSales(salesData.content);
      setPage(salesData.page?.number ?? salesData.number ?? nextPage);
      setTotalPages(salesData.page?.totalPages ?? salesData.totalPages ?? 0);
      setTotalElements(
        salesData.page?.totalElements ??
          salesData.totalElements ??
          salesData.content.length,
      );
      setCustomers(customersData);
      setProducts(productsData.content);
    } catch (error) {
      setErrorMessage(getApiErrorMessage(error));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadData(0);
  }, []);

  const productsById = useMemo(() => {
    return new Map(products.map((product) => [String(product.id), product]));
  }, [products]);

  const filteredSales = useMemo(() => {
    const term = search.trim().toLowerCase();

    if (!term) {
      return sales;
    }

    return sales.filter((sale) =>
      [
        String(sale.id),
        sale.customerName,
        String(sale.userId),
        String(sale.totalAmount),
        sale.isActive ? "ativa" : "cancelada",
      ]
        .filter(Boolean)
        .some((value) => value.toLowerCase().includes(term)),
    );
  }, [sales, search]);

  const salePreviewTotal = useMemo(() => {
    return items.reduce((total, item) => {
      const product = productsById.get(item.productId);
      const quantity = Number(item.quantity);

      if (!product || !Number.isFinite(quantity) || quantity <= 0) {
        return total;
      }

      return total + product.salePrice * quantity;
    }, 0);
  }, [items, productsById]);

  function resetForm() {
    setSelectedCustomerId("none");
    setItems([{ ...emptyItem }]);
    setFormError(null);
  }

  function updateItem(index: number, nextItem: Partial<SaleFormItem>) {
    setItems((currentItems) =>
      currentItems.map((item, itemIndex) =>
        itemIndex === index ? { ...item, ...nextItem } : item,
      ),
    );
  }

  function addItem() {
    setItems((currentItems) => [...currentItems, { ...emptyItem }]);
  }

  function removeItem(index: number) {
    setItems((currentItems) =>
      currentItems.length === 1
        ? [{ ...emptyItem }]
        : currentItems.filter((_, itemIndex) => itemIndex !== index),
    );
  }

  async function handleCreateSale(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setFormError(null);

    const normalizedItems = items.map((item) => ({
      productId: Number(item.productId),
      quantity: Number(item.quantity),
    }));

    const hasInvalidItem = normalizedItems.some(
      (item) =>
        !Number.isInteger(item.productId) ||
        item.productId <= 0 ||
        !Number.isInteger(item.quantity) ||
        item.quantity <= 0,
    );

    if (hasInvalidItem) {
      setFormError(
        "Selecione um produto e informe uma quantidade maior que zero.",
      );
      return;
    }

    const payload: SaleRequest = {
      customerId:
        selectedCustomerId === "none" ? null : Number(selectedCustomerId),
      items: normalizedItems,
    };

    try {
      setSaving(true);
      await createSale(payload);
      await loadData();
      resetForm();
      setDialogOpen(false);
    } catch (error) {
      setFormError(getApiErrorMessage(error));
    } finally {
      setSaving(false);
    }
  }

  async function handleCancelSale(sale: SaleResponse) {
    if (!sale.isActive) {
      return;
    }

    const confirmed = window.confirm(
      `Cancelar a venda #${sale.id}? O estoque dos itens será devolvido.`,
    );

    if (!confirmed) {
      return;
    }

    try {
      setCancelingId(sale.id);
      setErrorMessage(null);
      await cancelSale(sale.id);
      await loadData();
    } catch (error) {
      setErrorMessage(getApiErrorMessage(error));
    } finally {
      setCancelingId(null);
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Vendas</h1>
          <p className="text-sm text-muted-foreground">
            Registre vendas reais e acompanhe a baixa automática do estoque.
          </p>
        </div>

        <Dialog
          open={dialogOpen}
          onOpenChange={(open) => {
            setDialogOpen(open);
            if (!open) {
              resetForm();
            }
          }}
        >
          <DialogTrigger asChild>
            <Button>
              <Plus className="h-4 w-4" />
              Nova venda
            </Button>
          </DialogTrigger>

          <DialogContent className="max-h-[90vh] overflow-y-auto sm:max-w-3xl">
            <form onSubmit={handleCreateSale} className="space-y-5">
              <DialogHeader>
                <DialogTitle>Nova venda</DialogTitle>
                <DialogDescription>
                  Selecione o cliente quando houver cadastro e adicione os itens
                  vendidos.
                </DialogDescription>
              </DialogHeader>

              {formError && (
                <div className="rounded-md border border-red-500/40 bg-red-500/10 px-4 py-3 text-sm text-red-200">
                  {formError}
                </div>
              )}

              <div className="space-y-2">
                <Label>Cliente</Label>
                <AsyncAutocomplete
                  value={selectedCustomerId === "none" ? "" : selectedCustomerId}
                  selectedLabel={
                    customers.find((customer) => String(customer.id) === selectedCustomerId)?.name
                  }
                  placeholder="Buscar cliente..."
                  loadOptions={async (search) => {
                    const page = await listCustomersPage(0, 20, search);
                    return page.content.map((customer) => ({
                      value: String(customer.id),
                      label: customer.name,
                    }));
                  }}
                  onChange={(value) => setSelectedCustomerId(value || "none")}
                />
                <Button
                  type="button"
                  variant="ghost"
                  size="sm"
                  onClick={() => setSelectedCustomerId("none")}
                >
                  Venda avulsa
                </Button>
              </div>

              <div className="space-y-3">
                <div className="flex items-center justify-between gap-3">
                  <Label>Itens da venda</Label>
                  <Button type="button" variant="outline" size="sm" onClick={addItem}>
                    <Plus className="h-4 w-4" />
                    Item
                  </Button>
                </div>

                <div className="space-y-3">
                  {items.map((item, index) => {
                    const selectedProduct = productsById.get(item.productId);
                    const lineTotal =
                      selectedProduct && item.quantity > 0
                        ? selectedProduct.salePrice * item.quantity
                        : 0;

                    return (
                      <div
                        key={`${item.productId}-${index}`}
                        className="grid gap-3 rounded-md border border-border bg-card p-3 sm:grid-cols-[1fr_120px_120px_auto] sm:items-end"
                      >
                        <div className="space-y-2">
                          <Label>Produto</Label>
                          <AsyncAutocomplete
                            value={item.productId}
                            selectedLabel={selectedProduct?.name}
                            placeholder="Buscar produto..."
                            loadOptions={async (search) => {
                              const page = await listProducts(0, 20, search);
                              return page.content.map((product) => ({
                                value: String(product.id),
                                label: `${product.name} - Estoque ${product.stockQuantity}`,
                              }));
                            }}
                            onChange={(value) => updateItem(index, { productId: value })}
                          />
                        </div>
                        <div className="space-y-2">
                          <Label>Quantidade</Label>
                          <Input
                            min={1}
                            step={1}
                            type="number"
                            value={item.quantity}
                            onChange={(event) =>
                              updateItem(index, {
                                quantity: Number(event.target.value),
                              })
                            }
                          />
                        </div>

                        <div className="space-y-2">
                          <Label>Total</Label>
                          <div className="flex h-9 items-center rounded-md border border-border px-3 text-sm">
                            {formatCurrency(lineTotal)}
                          </div>
                        </div>

                        <Button
                          type="button"
                          variant="ghost"
                          size="icon"
                          onClick={() => removeItem(index)}
                          aria-label="Remover item"
                        >
                          <Trash2 className="h-4 w-4" />
                        </Button>
                      </div>
                    );
                  })}
                </div>
              </div>

              <div className="rounded-md border border-border bg-muted/30 p-4">
                <p className="text-sm text-muted-foreground">Total previsto</p>
                <p className="text-2xl font-semibold">
                  {formatCurrency(salePreviewTotal)}
                </p>
              </div>

              <DialogFooter>
                <Button
                  type="button"
                  variant="outline"
                  onClick={() => setDialogOpen(false)}
                >
                  Cancelar
                </Button>
                <Button type="submit" disabled={saving}>
                  {saving ? "Salvando..." : "Registrar venda"}
                </Button>
              </DialogFooter>
            </form>
          </DialogContent>
        </Dialog>
      </div>

      {errorMessage && (
        <div className="rounded-md border border-red-500/40 bg-red-500/10 px-4 py-3 text-sm text-red-200">
          {errorMessage}
        </div>
      )}

      <div className="relative w-full max-w-sm">
        <Search className="absolute left-3 top-2.5 h-4 w-4 text-muted-foreground" />
        <Input
          placeholder="Buscar por ID, cliente ou status..."
          className="h-9 border-border pl-9"
          value={search}
          onChange={(event) => setSearch(event.target.value)}
        />
      </div>

      <div className="rounded-md border border-border bg-card">
        <Table>
          <TableHeader>
            <TableRow className="border-border/50 hover:bg-transparent">
              <TableHead className="font-bold">ID</TableHead>
              <TableHead className="font-bold">Cliente</TableHead>
              <TableHead className="font-bold">Status</TableHead>
              <TableHead className="font-bold">Total</TableHead>
              <TableHead className="font-bold">Data</TableHead>
              <TableHead className="font-bold">Itens</TableHead>
              <TableHead className="w-[120px] text-right font-bold">
                Ações
              </TableHead>
            </TableRow>
          </TableHeader>

          <TableBody>
            {loading ? (
              <TableRow className="border-0 hover:bg-transparent">
                <TableCell
                  colSpan={7}
                  className="h-64 text-center text-muted-foreground"
                >
                  Carregando vendas...
                </TableCell>
              </TableRow>
            ) : filteredSales.length === 0 ? (
              <TableRow className="border-0 hover:bg-transparent">
                <TableCell
                  colSpan={7}
                  className="h-64 text-center text-muted-foreground"
                >
                  Nenhuma venda encontrada
                </TableCell>
              </TableRow>
            ) : (
              filteredSales.map((sale) => (
                <TableRow key={sale.id} className="border-border/50">
                  <TableCell>#{sale.id}</TableCell>

                  <TableCell>{sale.customerName || "Venda Avulsa"}</TableCell>

                  <TableCell>
                    <Badge
                      variant={sale.isActive ? "secondary" : "destructive"}
                    >
                      {sale.isActive ? "Ativa" : "Cancelada"}
                    </Badge>
                  </TableCell>

                  <TableCell>{formatCurrency(sale.totalAmount)}</TableCell>

                  <TableCell>
                    {new Date(sale.createdAt).toLocaleDateString("pt-BR")}
                  </TableCell>

                  <TableCell>{sale.items?.length ?? 0}</TableCell>

                  <TableCell className="text-right">
                    <Button
                      size="sm"
                      variant="destructive"
                      disabled={!sale.isActive || cancelingId === sale.id}
                      onClick={() => handleCancelSale(sale)}
                    >
                      <XCircle className="h-4 w-4" />
                      Cancelar
                    </Button>
                  </TableCell>
                </TableRow>
              ))
            )}
          </TableBody>
        </Table>
        <PaginationControls
          page={page}
          totalPages={totalPages}
          totalElements={totalElements}
          loading={loading}
          onPageChange={loadData}
        />
      </div>
    </div>
  );
}
