import { useEffect, useState } from "react";
import type { FormEvent } from "react";
import { ArrowDownCircle, ArrowUpCircle, Boxes, Plus } from "lucide-react";
import { DataList } from "@/components/common/DataList";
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
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Textarea } from "@/components/ui/textarea";
import { getApiErrorMessage } from "@/lib/api-error";
import { listProducts } from "@/services/productService";
import { createStockMovement, listStockMovements } from "@/services/stockMovementService";
import type { ProductResponse } from "@/types/product";
import type { MovementType, StockMovementResponse } from "@/types/stockMovement";

export function Stock() {
  const [movements, setMovements] = useState<StockMovementResponse[]>([]);
  const [products, setProducts] = useState<ProductResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [open, setOpen] = useState(false);
  const [productId, setProductId] = useState("");
  const [movementType, setMovementType] = useState<MovementType>("ENTRY");
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const totalStockUnits = products.reduce((total, product) => total + product.stockQuantity, 0);
  const lowStockCount = products.filter(
    (product) => product.stockQuantity > 0 && product.stockQuantity <= product.minStock,
  ).length;
  const outOfStockCount = products.filter((product) => product.stockQuantity === 0).length;

  async function loadStockData() {
    const [movementData, productPage] = await Promise.all([
      listStockMovements(),
      listProducts(0, 100),
    ]);
    setMovements(movementData);
    setProducts(productPage.content);
  }

  useEffect(() => {
    loadStockData()
      .catch((error) => setErrorMessage(getApiErrorMessage(error)))
      .finally(() => setLoading(false));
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

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Estoque</h1>
          <p className="text-sm text-muted-foreground">
            Registre entradas e saídas usando o usuário autenticado pelo token.
          </p>
        </div>

        <Dialog open={open} onOpenChange={setOpen}>
          <DialogTrigger asChild>
            <Button className="bg-orange-500 hover:bg-orange-600 gap-2">
              <Plus className="h-4 w-4" />
              Nova Movimentação
            </Button>
          </DialogTrigger>
          <DialogContent className="bg-card border-border">
            <DialogHeader>
              <DialogTitle>Nova Movimentação</DialogTitle>
            </DialogHeader>
            <form className="space-y-4" onSubmit={handleSubmit}>
              <div className="space-y-1.5">
                <Label>Produto</Label>
                <Select value={productId} onValueChange={setProductId} required>
                  <SelectTrigger>
                    <SelectValue placeholder="Selecione..." />
                  </SelectTrigger>
                  <SelectContent>
                    {products.map((product) => (
                      <SelectItem key={product.id} value={String(product.id)}>
                        {product.name}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>

              <div className="space-y-1.5">
                <Label>Tipo</Label>
                <Select value={movementType} onValueChange={(value) => setMovementType(value as MovementType)}>
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="ENTRY">Entrada</SelectItem>
                    <SelectItem value="EXIT">Saída</SelectItem>
                  </SelectContent>
                </Select>
              </div>

              <div className="space-y-1.5">
                <Label htmlFor="quantity">Quantidade</Label>
                <Input id="quantity" min={1} name="quantity" required type="number" />
              </div>

              <div className="space-y-1.5">
                <Label htmlFor="observation">Observação</Label>
                <Textarea id="observation" name="observation" required />
              </div>

              <Button className="w-full bg-orange-500 hover:bg-orange-600" disabled={saving || !productId} type="submit">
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
            <CardTitle className="text-sm font-medium">Unidades em estoque</CardTitle>
            <Boxes className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <p className="text-2xl font-semibold">{loading ? "..." : totalStockUnits}</p>
          </CardContent>
        </Card>
        <Card className="border-border bg-card">
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Estoque baixo</CardTitle>
            <ArrowDownCircle className="h-4 w-4 text-red-400" />
          </CardHeader>
          <CardContent>
            <p className="text-2xl font-semibold">{loading ? "..." : lowStockCount}</p>
          </CardContent>
        </Card>
        <Card className="border-border bg-card">
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Sem estoque</CardTitle>
            <ArrowUpCircle className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <p className="text-2xl font-semibold">{loading ? "..." : outOfStockCount}</p>
          </CardContent>
        </Card>
      </div>

      <DataList
        columns={[
          { key: "productName", header: "Produto", render: (movement) => movement.productName },
          {
            key: "type",
            header: "Tipo",
            render: (movement) => (movement.movementType === "ENTRY" ? "Entrada" : "Saída"),
          },
          { key: "quantity", header: "Quantidade", render: (movement) => movement.quantity },
          { key: "observation", header: "Observação", render: (movement) => movement.observation },
          {
            key: "date",
            header: "Data",
            render: (movement) => new Date(movement.createdAt).toLocaleDateString("pt-BR"),
          },
        ]}
        data={movements}
        emptyMessage="Nenhuma movimentação encontrada"
        getKey={(movement) => movement.id}
        loading={loading}
        loadingMessage="Carregando movimentações..."
      />
    </div>
  );
}
