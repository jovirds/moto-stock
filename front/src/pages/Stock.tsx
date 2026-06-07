import { useEffect, useMemo, useState } from "react";
import type { FormEvent } from "react";
import {
  ArrowDownCircle,
  ArrowUpCircle,
  Boxes,
  Plus,
  Search,
} from "lucide-react";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Separator } from "@/components/ui/separator";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import {
  Table,
  TableHeader,
  TableRow,
  TableHead,
  TableBody,
  TableCell,
} from "@/components/ui/table";
import { Textarea } from "@/components/ui/textarea";
import { getApiErrorMessage } from "@/lib/api-error";
import { listProducts } from "@/services/productService";
import {
  createStockMovement,
  listStockMovements,
} from "@/services/stockMovementService";
import type { ProductResponse } from "@/types/product";
import type {
  MovementType,
  StockMovementResponse,
} from "@/types/stockMovement";

export function Stock() {
  const [movements, setMovements] = useState<StockMovementResponse[]>([]);
  const [products, setProducts] = useState<ProductResponse[]>([]);
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [open, setOpen] = useState(false);
  const [productId, setProductId] = useState("");
  const [movementType, setMovementType] = useState<MovementType>("ENTRY");
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const totalStockUnits = useMemo(() => {
    return products.reduce((total, product) => total + product.stockQuantity, 0);
  }, [products]);

  const lowStockCount = useMemo(() => {
    return products.filter(
      (product) =>
        product.stockQuantity > 0 && product.stockQuantity <= product.minStock,
    ).length;
  }, [products]);

  const outOfStockCount = useMemo(() => {
    return products.filter((product) => product.stockQuantity === 0).length;
  }, [products]);

  const filteredMovements = useMemo(() => {
    const term = search.trim().toLowerCase();

    if (!term) {
      return movements;
    }

    return movements.filter((movement) =>
      [
        movement.productName,
        movement.movementType === "ENTRY" ? "entrada" : "saída",
        movement.movementType === "ENTRY" ? "entrada" : "saida",
        movement.observation,
        String(movement.quantity),
      ]
        .filter(Boolean)
        .some((value) => value.toLowerCase().includes(term)),
    );
  }, [movements, search]);

  async function loadStockData() {
    const [movementData, productPage] = await Promise.all([
      listStockMovements(),
      listProducts(0, 100),
    ]);

    setMovements(movementData);
    setProducts(productPage.content);
  }

  useEffect(() => {
    async function loadData() {
      try {
        setLoading(true);
        setErrorMessage(null);
        await loadStockData();
      } catch (error) {
        setErrorMessage(getApiErrorMessage(error));
      } finally {
        setLoading(false);
      }
    }

    loadData();
  }, []);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();

    const form = event.currentTarget;
    const formData = new FormData(form);

    try {
      setSaving(true);
      setErrorMessage(null);

      await createStockMovement({
        productId: Number(productId),
        movementType,
        quantity: Number(formData.get("quantity") || 0),
        observation: String(formData.get("observation") || ""),
      });

      await loadStockData();

      form.reset();
      setProductId("");
      setMovementType("ENTRY");
      setOpen(false);
    } catch (error) {
      setErrorMessage(getApiErrorMessage(error));
    } finally {
      setSaving(false);
    }
  }

  function formatMovementType(type: MovementType) {
    return type === "ENTRY" ? "Entrada" : "Saída";
  }

  function formatDate(date: string) {
    return new Date(date).toLocaleDateString("pt-BR");
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Estoque</h1>
          <p className="text-sm text-muted-foreground">
            Registre movimentações de estoque e acompanhe o histórico de entradas e saídas.
          </p>
        </div>

        <Dialog open={open} onOpenChange={setOpen}>
          <DialogTrigger asChild>
            <Button className="bg-orange-500 hover:bg-orange-600 gap-2 cursor-pointer">
              <Plus className="h-4 w-4" />
              Nova Movimentação
            </Button>
          </DialogTrigger>

          <DialogContent className="sm:max-w-[520px] bg-card border-border p-0 overflow-hidden">
            <DialogHeader className="p-6 pb-2">
              <DialogTitle className="text-xl font-semibold text-foreground">
                Nova Movimentação
              </DialogTitle>
            </DialogHeader>

            <Separator className="bg-border/50" />

            <form className="p-6 space-y-5" onSubmit={handleSubmit}>
              <div className="space-y-1.5">
                <Label className="text-xs font-medium text-muted-foreground">
                  Produto *
                </Label>
                <Select value={productId} onValueChange={setProductId} required>
                  <SelectTrigger className="h-9 border-border text-sm">
                    <SelectValue placeholder="Selecione..." />
                  </SelectTrigger>
                  <SelectContent className="bg-popover border-border">
                    {products.map((product) => (
                      <SelectItem key={product.id} value={String(product.id)}>
                        {product.name}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>

              <div className="space-y-1.5">
                <Label className="text-xs font-medium text-muted-foreground">
                  Tipo *
                </Label>
                <Select
                  value={movementType}
                  onValueChange={(value) =>
                    setMovementType(value as MovementType)
                  }
                >
                  <SelectTrigger className="h-9 border-border text-sm">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent className="bg-popover border-border">
                    <SelectItem value="ENTRY">Entrada</SelectItem>
                    <SelectItem value="EXIT">Saída</SelectItem>
                  </SelectContent>
                </Select>
              </div>

              <div className="space-y-1.5">
                <Label
                  htmlFor="quantity"
                  className="text-xs font-medium text-muted-foreground"
                >
                  Quantidade *
                </Label>
                <Input
                  id="quantity"
                  name="quantity"
                  type="number"
                  min={1}
                  placeholder="Ex: 10"
                  className="h-9 border-border"
                  required
                />
              </div>

              <div className="space-y-1.5">
                <Label
                  htmlFor="observation"
                  className="text-xs font-medium text-muted-foreground"
                >
                  Observação *
                </Label>
                <Textarea
                  id="observation"
                  name="observation"
                  placeholder="Ex: Entrada inicial de estoque..."
                  className="border-border resize-none"
                  rows={3}
                  required
                />
              </div>

              <Button
                className="w-full bg-orange-500 hover:bg-orange-600 mt-6 cursor-pointer"
                disabled={saving || !productId}
                type="submit"
              >
                {saving ? "Salvando..." : "Salvar"}
              </Button>
            </form>
          </DialogContent>
        </Dialog>
      </div>

      {errorMessage && (
        <div className="rounded-md border border-red-500/40 bg-red-500/10 px-4 py-3 text-sm text-red-200">
          {errorMessage}
        </div>
      )}

      <div className="grid grid-cols-1 gap-4 md:grid-cols-3">
        <Card className="border-border bg-card">
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">
              Unidades em estoque
            </CardTitle>
            <Boxes className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <p className="text-2xl font-semibold">
              {loading ? "..." : totalStockUnits}
            </p>
          </CardContent>
        </Card>

        <Card className="border-border bg-card">
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Estoque baixo</CardTitle>
            <ArrowDownCircle className="h-4 w-4 text-red-400" />
          </CardHeader>
          <CardContent>
            <p className="text-2xl font-semibold">
              {loading ? "..." : lowStockCount}
            </p>
          </CardContent>
        </Card>

        <Card className="border-border bg-card">
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Sem estoque</CardTitle>
            <ArrowUpCircle className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <p className="text-2xl font-semibold">
              {loading ? "..." : outOfStockCount}
            </p>
          </CardContent>
        </Card>
      </div>

      <div className="relative w-full max-w-sm">
        <Search className="absolute left-3 top-2.5 h-4 w-4 text-muted-foreground" />
        <Input
          placeholder="Buscar por produto, tipo ou observação..."
          className="pl-9 h-9 border-border"
          value={search}
          onChange={(event) => setSearch(event.target.value)}
        />
      </div>

      <div className="rounded-md border border-border bg-card">
        <Table>
          <TableHeader>
            <TableRow className="border-border/50 hover:bg-transparent">
              <TableHead className="font-bold">Produto</TableHead>
              <TableHead className="font-bold">Tipo</TableHead>
              <TableHead className="font-bold">Quantidade</TableHead>
              <TableHead className="font-bold">Observação</TableHead>
              <TableHead className="font-bold">Data</TableHead>
            </TableRow>
          </TableHeader>

          <TableBody>
            {loading ? (
              <TableRow className="border-0 hover:bg-transparent">
                <TableCell
                  colSpan={5}
                  className="h-64 text-center text-muted-foreground"
                >
                  Carregando movimentações...
                </TableCell>
              </TableRow>
            ) : filteredMovements.length === 0 ? (
              <TableRow className="border-0 hover:bg-transparent">
                <TableCell
                  colSpan={5}
                  className="h-64 text-center text-muted-foreground"
                >
                  Nenhuma movimentação encontrada
                </TableCell>
              </TableRow>
            ) : (
              filteredMovements.map((movement) => (
                <TableRow key={movement.id} className="border-border/50">
                  <TableCell>{movement.productName}</TableCell>
                  <TableCell>{formatMovementType(movement.movementType)}</TableCell>
                  <TableCell>{movement.quantity}</TableCell>
                  <TableCell>{movement.observation}</TableCell>
                  <TableCell>{formatDate(movement.createdAt)}</TableCell>
                </TableRow>
              ))
            )}
          </TableBody>
        </Table>
      </div>
    </div>
  );
}