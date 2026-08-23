import { useEffect, useMemo, useState } from "react";
import type { FormEvent } from "react";
import { Pencil, Plus, Search, Trash2 } from "lucide-react";
import { AsyncAutocomplete } from "@/components/common/AsyncAutocomplete";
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
  Table,
  TableHeader,
  TableRow,
  TableHead,
  TableBody,
  TableCell,
} from "@/components/ui/table";
import { getApiErrorMessage } from "@/lib/api-error";
import { PaginationControls } from "@/components/common/PaginationControls";
import { listCategories, listCategoriesPage } from "@/services/category";
import {
  createProduct,
  deleteProduct,
  listProducts,
  updateProduct,
} from "@/services/productService";
import { listSuppliers, listSuppliersPage } from "@/services/supplier";
import type { CategoryResponse } from "@/types/category";
import type { ProductRequest, ProductResponse } from "@/types/product";
import type { SupplierResponse } from "@/types/supplier";

export function Products() {
  const [open, setOpen] = useState(false);
  const [products, setProducts] = useState<ProductResponse[]>([]);
  const [editingProduct, setEditingProduct] = useState<ProductResponse | null>(
    null,
  );
  const [categories, setCategories] = useState<CategoryResponse[]>([]);
  const [suppliers, setSuppliers] = useState<SupplierResponse[]>([]);
  const [categoryId, setCategoryId] = useState("");
  const [supplierId, setSupplierId] = useState("");
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  async function loadProducts(nextPage = page, searchTerm = search) {
    const productPage = await listProducts(nextPage, 20, searchTerm);
    setProducts(productPage.content);
    setPage(productPage.page?.number ?? productPage.number ?? nextPage);
    setTotalPages(productPage.page?.totalPages ?? productPage.totalPages ?? 0);
    setTotalElements(
      productPage.page?.totalElements ??
        productPage.totalElements ??
        productPage.content.length,
    );
  }

  useEffect(() => {
    async function loadData() {
      try {
        setLoading(true);
        setErrorMessage(null);
        const [productsPage, categoryList, supplierList] = await Promise.all([
          listProducts(0, 20),
          listCategories(),
          listSuppliers(),
        ]);
        setProducts(productsPage.content);
        setPage(productsPage.page?.number ?? productsPage.number ?? 0);
        setTotalPages(
          productsPage.page?.totalPages ?? productsPage.totalPages ?? 0,
        );
        setTotalElements(
          productsPage.page?.totalElements ??
            productsPage.totalElements ??
            productsPage.content.length,
        );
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

  useEffect(() => {
    const timeout = window.setTimeout(async () => {
      try {
        setLoading(true);
        await loadProducts(0, search);
      } catch (error) {
        setErrorMessage(getApiErrorMessage(error));
      } finally {
        setLoading(false);
      }
    }, 300);

    return () => window.clearTimeout(timeout);
  }, [search]);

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

  function resetForm() {
    setEditingProduct(null);
    setCategoryId("");
    setSupplierId("");
  }

  function openCreateDialog() {
    resetForm();
    setErrorMessage(null);
    setOpen(true);
  }

  function openEditDialog(product: ProductResponse) {
    setEditingProduct(product);
    setCategoryId(String(product.categoryId));
    setSupplierId(String(product.supplierId));
    setErrorMessage(null);
    setOpen(true);
  }

  function handleOpenChange(value: boolean) {
    setOpen(value);

    if (!value) {
      resetForm();
    }
  }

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
      stockQuantity:
        editingProduct?.stockQuantity ??
        Number(formData.get("stockQuantity") || 0),
      minStock: Number(formData.get("minStock") || 0),
      isActive: editingProduct?.isActive ?? true,
      categoryId: Number(categoryId),
      supplierId: Number(supplierId),
    };

    try {
      setSaving(true);
      setErrorMessage(null);

      if (editingProduct) {
        await updateProduct(editingProduct.id, payload);
      } else {
        await createProduct(payload);
      }

      await loadProducts();
      form.reset();
      resetForm();
      setOpen(false);
    } catch (error) {
      setErrorMessage(getApiErrorMessage(error));
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete(product: ProductResponse) {
    const shouldDelete = window.confirm(`Excluir produto "${product.name}"?`);

    if (!shouldDelete) {
      return;
    }

    try {
      setErrorMessage(null);
      await deleteProduct(product.id);
      await loadProducts();
    } catch (error) {
      setErrorMessage(getApiErrorMessage(error));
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

        <Dialog open={open} onOpenChange={handleOpenChange}>
          <DialogTrigger asChild>
            <Button
              className="bg-orange-500 hover:bg-orange-600 gap-2 cursor-pointer"
              onClick={openCreateDialog}
            >
              <Plus className="h-4 w-4" />
              Novo Produto
            </Button>
          </DialogTrigger>

          <DialogContent className="sm:max-w-[600px] bg-card border-border p-0 overflow-hidden">
            <DialogHeader className="p-6 pb-2">
              <DialogTitle className="text-xl font-semibold text-foreground">
                {editingProduct ? "Editar Produto" : "Novo Produto"}
              </DialogTitle>
            </DialogHeader>

            <Separator className="bg-border/50" />

            <form
              key={editingProduct?.id ?? "new-product"}
              className="p-6 space-y-5"
              onSubmit={handleSubmit}
            >
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <Label
                    htmlFor="name"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    Nome *
                  </Label>
                  <Input
                    id="name"
                    name="name"
                    placeholder="Ex: Pneu Michelin 120/70"
                    className="h-9 border-border"
                    defaultValue={editingProduct?.name ?? ""}
                    required
                  />
                </div>
                <div className="space-y-1.5">
                  <Label
                    htmlFor="SKU"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    SKU *
                  </Label>
                  <Input
                    id="SKU"
                    name="SKU"
                    placeholder="Ex: PN-MICH-001"
                    className="h-9 border-border"
                    defaultValue={editingProduct?.SKU ?? ""}
                    required
                  />
                </div>
              </div>

              <div className="space-y-1.5">
                <Label
                  htmlFor="description"
                  className="text-xs font-medium text-muted-foreground"
                >
                  Descrição *
                </Label>
                <Textarea
                  id="description"
                  name="description"
                  placeholder="Detalhes técnicos da peça..."
                  className="border-border resize-none"
                  rows={3}
                  defaultValue={editingProduct?.description ?? ""}
                  required
                />
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <Label
                    htmlFor="brand"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    Marca *
                  </Label>
                  <Input
                    id="brand"
                    name="brand"
                    placeholder="Ex: Michelin"
                    className="h-9 border-border"
                    defaultValue={editingProduct?.brand ?? ""}
                    required
                  />
                </div>
                <div className="space-y-1.5">
                  <Label
                    htmlFor="compatibleModel"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    Modelo Compatível *
                  </Label>
                  <Input
                    id="compatibleModel"
                    name="compatibleModel"
                    placeholder="Ex: CB 500F, Fazer 250"
                    className="h-9 border-border"
                    defaultValue={editingProduct?.compatibleModel ?? ""}
                    required
                  />
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <Label
                    htmlFor="barcode"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    Código de Barras *
                  </Label>
                  <Input
                    id="barcode"
                    name="barcode"
                    placeholder="EAN-13"
                    className="h-9 border-border"
                    defaultValue={editingProduct?.barcode ?? ""}
                    required
                  />
                </div>
                <div className="space-y-1.5">
                  <Label className="text-xs font-medium text-muted-foreground">
                    Categoria *
                  </Label>
                  <AsyncAutocomplete
                    value={categoryId}
                    selectedLabel={categoryById.get(Number(categoryId))}
                    placeholder="Buscar categoria..."
                    loadOptions={async (search) => {
                      const page = await listCategoriesPage(0, 20, search);
                      return page.content.map((category) => ({
                        value: String(category.id),
                        label: category.name,
                      }));
                    }}
                    onChange={setCategoryId}
                  />
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <Label
                    htmlFor="costPrice"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    Preço Custo *
                  </Label>
                  <Input
                    id="costPrice"
                    name="costPrice"
                    type="number"
                    defaultValue={editingProduct?.costPrice ?? 0.01}
                    min={0.01}
                    step="0.01"
                    className="h-9 border-border"
                    required
                  />
                </div>
                <div className="space-y-1.5">
                  <Label
                    htmlFor="salePrice"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    Preço Venda *
                  </Label>
                  <Input
                    id="salePrice"
                    name="salePrice"
                    type="number"
                    defaultValue={editingProduct?.salePrice ?? 0.01}
                    min={0.01}
                    step="0.01"
                    className="h-9 border-border"
                    required
                  />
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <Label
                    htmlFor="stockQuantity"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    Qtd Estoque *
                  </Label>
                  <Input
                    id="stockQuantity"
                    name="stockQuantity"
                    type="number"
                    defaultValue={editingProduct?.stockQuantity ?? 0}
                    min={0}
                    className="h-9 border-border"
                    disabled={Boolean(editingProduct)}
                    required
                  />
                </div>
                <div className="space-y-1.5">
                  <Label
                    htmlFor="minStock"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    Estoque Mínimo *
                  </Label>
                  <Input
                    id="minStock"
                    name="minStock"
                    type="number"
                    defaultValue={editingProduct?.minStock ?? 5}
                    min={0}
                    className="h-9 border-border"
                    required
                  />
                </div>
              </div>

              <div className="space-y-1.5">
                <Label className="text-xs font-medium text-muted-foreground">
                  Fornecedor *
                </Label>
                <AsyncAutocomplete
                  value={supplierId}
                  selectedLabel={
                    suppliers.find((supplier) => String(supplier.id) === supplierId)?.name
                  }
                  placeholder="Buscar fornecedor..."
                  loadOptions={async (search) => {
                    const page = await listSuppliersPage(0, 20, search);
                    return page.content.map((supplier) => ({
                      value: String(supplier.id),
                      label: supplier.name,
                    }));
                  }}
                  onChange={setSupplierId}
                />
              </div>

              <Button
                type="submit"
                className="w-full bg-orange-500 hover:bg-orange-600 mt-6 cursor-pointer"
                disabled={saving || !categoryId || !supplierId}
              >
                {saving
                  ? "Salvando..."
                  : editingProduct
                    ? "Salvar alterações"
                    : "Cadastrar produto"}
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
              <TableHead className="font-bold">SKU</TableHead>
              <TableHead className="font-bold">Nome</TableHead>
              <TableHead className="font-bold">Categoria</TableHead>
              <TableHead className="font-bold">Preço Venda</TableHead>
              <TableHead className="font-bold">Estoque</TableHead>
              <TableHead className="w-28 text-right font-bold">Ações</TableHead>
            </TableRow>
          </TableHeader>
          <TableBody>
            {loading ? (
              <TableRow className="border-0 hover:bg-transparent">
                <TableCell
                  colSpan={6}
                  className="h-64 text-center text-muted-foreground"
                >
                  Carregando produtos...
                </TableCell>
              </TableRow>
            ) : filteredProducts.length === 0 ? (
              <TableRow className="border-0 hover:bg-transparent">
                <TableCell
                  colSpan={6}
                  className="h-64 text-center text-muted-foreground"
                >
                  Nenhum produto encontrado
                </TableCell>
              </TableRow>
            ) : (
              filteredProducts.map((product) => (
                <TableRow key={product.id} className="border-border/50">
                  <TableCell>{product.SKU}</TableCell>
                  <TableCell>{product.name}</TableCell>
                  <TableCell>
                    {categoryById.get(product.categoryId) || product.categoryId}
                  </TableCell>
                  <TableCell>
                    {product.salePrice.toLocaleString("pt-BR", {
                      style: "currency",
                      currency: "BRL",
                    })}
                  </TableCell>
                  <TableCell>{product.stockQuantity}</TableCell>
                  <TableCell>
                    <div className="flex justify-end gap-2">
                      <Button
                        size="icon"
                        type="button"
                        variant="ghost"
                        className="cursor-pointer"
                        onClick={() => openEditDialog(product)}
                      >
                        <Pencil className="h-4 w-4" />
                      </Button>

                      <Button
                        size="icon"
                        type="button"
                        variant="ghost"
                        className="cursor-pointer"
                        onClick={() => handleDelete(product)}
                      >
                        <Trash2 className="h-4 w-4 text-red-400" />
                      </Button>
                    </div>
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
          onPageChange={loadProducts}
        />
      </div>
    </div>
  );
}
