import { useEffect, useMemo, useState } from "react";
import type { FormEvent } from "react";
import { Plus, Search } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Textarea } from "@/components/ui/textarea";
import { Separator } from "@/components/ui/separator";
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "@/components/ui/dialog";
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
import { getApiErrorMessage } from "@/lib/api-error";
import { listCategories } from "@/services/category";
import { createProduct, listProducts } from "@/services/productService";
import { listSuppliers } from "@/services/supplier";
import type { CategoryResponse } from "@/types/category";
import type { ProductRequest, ProductResponse } from "@/types/product";
import type { SupplierResponse } from "@/types/supplier";

export function Products() {
  const [open, setOpen] = useState(false);
  const [products, setProducts] = useState<ProductResponse[]>([]);
  const [categories, setCategories] = useState<CategoryResponse[]>([]);
  const [suppliers, setSuppliers] = useState<SupplierResponse[]>([]);
  const [categoryId, setCategoryId] = useState("");
  const [supplierId, setSupplierId] = useState("");
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  async function loadProducts() {
    const page = await listProducts(0, 50);
    setProducts(page.content);
  }

  useEffect(() => {
    async function loadData() {
      try {
        setLoading(true);
        setErrorMessage(null);
        const [productsPage, categoryList, supplierList] = await Promise.all([
          listProducts(0, 50),
          listCategories(),
          listSuppliers(),
        ]);
        setProducts(productsPage.content);
        setCategories(categoryList);
        setSuppliers(supplierList);
      } catch (error) {
        setErrorMessage(getApiErrorMessage(error));
      } finally {
        setLoading(false);
      }
    }

    loadData();
  }, []);

  const categoryById = useMemo(
    () => new Map(categories.map((category) => [category.id, category.name])),
    [categories],
  );

  const filteredProducts = useMemo(() => {
    const term = search.trim().toLowerCase();
    if (!term) {
      return products;
    }

    return products.filter((product) =>
      [product.name, product.SKU, product.brand, product.barcode]
        .filter(Boolean)
        .some((value) => value.toLowerCase().includes(term)),
    );
  }, [products, search]);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = event.currentTarget;
    const formData = new FormData(form);

    const payload: ProductRequest = {
      name: String(formData.get("name") || ""),
      description: String(formData.get("description") || ""),
      brand: String(formData.get("brand") || ""),
      compatibleModel: String(formData.get("compatibleModel") || ""),
      barcode: String(formData.get("barcode") || ""),
      SKU: String(formData.get("SKU") || ""),
      costPrice: Number(formData.get("costPrice") || 0),
      salePrice: Number(formData.get("salePrice") || 0),
      stockQuantity: Number(formData.get("stockQuantity") || 0),
      minStock: Number(formData.get("minStock") || 0),
      isActive: true,
      categoryId: Number(categoryId),
      supplierId: Number(supplierId),
    };

    try {
      setSaving(true);
      setErrorMessage(null);
      await createProduct(payload);
      await loadProducts();
      form.reset();
      setCategoryId("");
      setSupplierId("");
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
          <h1 className="text-2xl font-bold tracking-tight">Produtos</h1>
          <p className="text-sm text-muted-foreground">
            Gerencie o seu catálogo de peças e estoque.
          </p>
        </div>

        <Dialog open={open} onOpenChange={setOpen}>
          <DialogTrigger asChild>
            <Button className="bg-orange-500 hover:bg-orange-600 gap-2">
              <Plus className="h-4 w-4" />
              Novo Produto
            </Button>
          </DialogTrigger>

          <DialogContent className="sm:max-w-[600px] bg-card border-border p-0 overflow-hidden">
            <DialogHeader className="p-6 pb-2">
              <DialogTitle className="text-xl font-semibold text-foreground">
                Novo Produto
              </DialogTitle>
            </DialogHeader>

            <Separator className="bg-border/50" />

            <form className="p-6 space-y-5" onSubmit={handleSubmit}>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <Label htmlFor="name" className="text-xs font-medium text-muted-foreground">
                    Nome *
                  </Label>
                  <Input id="name" name="name" placeholder="Ex: Pneu Michelin 120/70" className="h-9 border-border" required />
                </div>
                <div className="space-y-1.5">
                  <Label htmlFor="SKU" className="text-xs font-medium text-muted-foreground">
                    SKU *
                  </Label>
                  <Input id="SKU" name="SKU" placeholder="Ex: PN-MICH-001" className="h-9 border-border" required />
                </div>
              </div>

              <div className="space-y-1.5">
                <Label htmlFor="description" className="text-xs font-medium text-muted-foreground">
                  Descrição *
                </Label>
                <Textarea id="description" name="description" placeholder="Detalhes técnicos da peça..." className="border-border resize-none" rows={3} required />
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <Label htmlFor="brand" className="text-xs font-medium text-muted-foreground">
                    Marca *
                  </Label>
                  <Input id="brand" name="brand" placeholder="Ex: Michelin" className="h-9 border-border" required />
                </div>
                <div className="space-y-1.5">
                  <Label htmlFor="compatibleModel" className="text-xs font-medium text-muted-foreground">
                    Modelo Compatível *
                  </Label>
                  <Input id="compatibleModel" name="compatibleModel" placeholder="Ex: CB 500F, Fazer 250" className="h-9 border-border" required />
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <Label htmlFor="barcode" className="text-xs font-medium text-muted-foreground">
                    Código de Barras *
                  </Label>
                  <Input id="barcode" name="barcode" placeholder="EAN-13" className="h-9 border-border" required />
                </div>
                <div className="space-y-1.5">
                  <Label className="text-xs font-medium text-muted-foreground">
                    Categoria *
                  </Label>
                  <Select value={categoryId} onValueChange={setCategoryId} required>
                    <SelectTrigger className="h-9 border-border text-sm">
                      <SelectValue placeholder="Selecione..." />
                    </SelectTrigger>
                    <SelectContent className="bg-popover border-border">
                      {categories.map((category) => (
                        <SelectItem key={category.id} value={String(category.id)}>
                          {category.name}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <Label htmlFor="costPrice" className="text-xs font-medium text-muted-foreground">
                    Preço Custo *
                  </Label>
                  <Input id="costPrice" name="costPrice" type="number" defaultValue={0} min={0} step="0.01" className="h-9 border-border" required />
                </div>
                <div className="space-y-1.5">
                  <Label htmlFor="salePrice" className="text-xs font-medium text-muted-foreground">
                    Preço Venda *
                  </Label>
                  <Input id="salePrice" name="salePrice" type="number" defaultValue={0} min={0} step="0.01" className="h-9 border-border" required />
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <Label htmlFor="stockQuantity" className="text-xs font-medium text-muted-foreground">
                    Qtd Estoque *
                  </Label>
                  <Input id="stockQuantity" name="stockQuantity" type="number" defaultValue={0} min={0} className="h-9 border-border" required />
                </div>
                <div className="space-y-1.5">
                  <Label htmlFor="minStock" className="text-xs font-medium text-muted-foreground">
                    Estoque Mínimo *
                  </Label>
                  <Input id="minStock" name="minStock" type="number" defaultValue={5} min={0} className="h-9 border-border" required />
                </div>
              </div>

              <div className="space-y-1.5">
                <Label className="text-xs font-medium text-muted-foreground">
                  Fornecedor *
                </Label>
                <Select value={supplierId} onValueChange={setSupplierId} required>
                  <SelectTrigger className="h-9 border-border text-sm">
                    <SelectValue placeholder="Selecione..." />
                  </SelectTrigger>
                  <SelectContent className="bg-popover border-border">
                    {suppliers.map((supplier) => (
                      <SelectItem key={supplier.id} value={String(supplier.id)}>
                        {supplier.name}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>

              <Button type="submit" className="w-full bg-orange-500 hover:bg-orange-600 mt-6" disabled={saving || !categoryId || !supplierId}>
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

      <div className="relative w-full max-w-sm">
        <Search className="absolute left-3 top-2.5 h-4 w-4 text-muted-foreground" />
        <Input
          placeholder="Buscar por nome ou SKU..."
          className="pl-9 h-9 border-border"
          value={search}
          onChange={(event) => setSearch(event.target.value)}
        />
      </div>

      <div className="rounded-md border border-border bg-card">
        <Table>
          <TableHeader>
            <TableRow className="border-border/50 hover:bg-transparent">
              <TableHead>SKU</TableHead>
              <TableHead>Nome</TableHead>
              <TableHead>Categoria</TableHead>
              <TableHead>Preço Venda</TableHead>
              <TableHead>Estoque</TableHead>
            </TableRow>
          </TableHeader>
          <TableBody>
            {loading ? (
              <TableRow className="border-0 hover:bg-transparent">
                <TableCell colSpan={5} className="h-64 text-center text-muted-foreground">
                  Carregando produtos...
                </TableCell>
              </TableRow>
            ) : filteredProducts.length === 0 ? (
              <TableRow className="border-0 hover:bg-transparent">
                <TableCell colSpan={5} className="h-64 text-center text-muted-foreground">
                  Nenhum produto encontrado
                </TableCell>
              </TableRow>
            ) : (
              filteredProducts.map((product) => (
                <TableRow key={product.id} className="border-border/50">
                  <TableCell>{product.SKU}</TableCell>
                  <TableCell>{product.name}</TableCell>
                  <TableCell>{categoryById.get(product.categoryId) || product.categoryId}</TableCell>
                  <TableCell>
                    {product.salePrice.toLocaleString("pt-BR", {
                      style: "currency",
                      currency: "BRL",
                    })}
                  </TableCell>
                  <TableCell>{product.stockQuantity}</TableCell>
                </TableRow>
              ))
            )}
          </TableBody>
        </Table>
      </div>
    </div>
  );
}
