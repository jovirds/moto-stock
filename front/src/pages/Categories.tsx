import { useEffect, useMemo, useState } from "react";
import type { FormEvent } from "react";
import { Pencil, Plus, Search, Trash2 } from "lucide-react";
import { Button } from "@/components/ui/button";
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Textarea } from "@/components/ui/textarea";
import { Separator } from "@/components/ui/separator";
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
import {
  createCategory,
  deleteCategory,
  listCategoriesPage,
  updateCategory,
} from "@/services/category";
import type { CategoryRequest, CategoryResponse } from "@/types/category";

const emptyCategoryForm: CategoryRequest = {
  name: "",
  description: "",
};

export function Categories() {
  const [categories, setCategories] = useState<CategoryResponse[]>([]);
  const [formData, setFormData] = useState<CategoryRequest>(emptyCategoryForm);
  const [editingCategory, setEditingCategory] =
    useState<CategoryResponse | null>(null);
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [open, setOpen] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  async function loadCategories(nextPage = page, searchTerm = search) {
    const data = await listCategoriesPage(nextPage, 20, searchTerm);
    setCategories(data.content);
    setPage(data.page?.number ?? data.number ?? nextPage);
    setTotalPages(data.page?.totalPages ?? data.totalPages ?? 0);
    setTotalElements(
      data.page?.totalElements ?? data.totalElements ?? data.content.length,
    );
  }

  useEffect(() => {
    async function loadData() {
      try {
        setLoading(true);
        setErrorMessage(null);
        await loadCategories(0);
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
        await loadCategories(0, search);
      } catch (error) {
        setErrorMessage(getApiErrorMessage(error));
      } finally {
        setLoading(false);
      }
    }, 300);

    return () => window.clearTimeout(timeout);
  }, [search]);

  const filteredCategories = useMemo(() => {
    const term = search.trim().toLowerCase();

    if (!term) {
      return categories;
    }

    return categories.filter((category) =>
      [category.name, category.description]
        .filter(Boolean)
        .some((value) => value.toLowerCase().includes(term)),
    );
  }, [categories, search]);

  function updateField(field: keyof CategoryRequest, value: string) {
    setFormData((current) => ({
      ...current,
      [field]: value,
    }));
  }

  function resetForm() {
    setEditingCategory(null);
    setFormData(emptyCategoryForm);
  }

  function openCreateDialog() {
    resetForm();
    setErrorMessage(null);
    setOpen(true);
  }

  function openEditDialog(category: CategoryResponse) {
    setEditingCategory(category);
    setFormData({
      name: category.name,
      description: category.description,
    });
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

    try {
      setSaving(true);
      setErrorMessage(null);

      if (editingCategory) {
        await updateCategory(editingCategory.id, formData);
      } else {
        await createCategory(formData);
      }

      await loadCategories();
      resetForm();
      setOpen(false);
    } catch (error) {
      setErrorMessage(getApiErrorMessage(error));
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete(category: CategoryResponse) {
    const shouldDelete = window.confirm(
      `Excluir categoria "${category.name}"?`,
    );

    if (!shouldDelete) {
      return;
    }

    try {
      setErrorMessage(null);
      await deleteCategory(category.id);
      await loadCategories();
    } catch (error) {
      setErrorMessage(getApiErrorMessage(error));
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Categorias</h1>
          <p className="text-sm text-muted-foreground">
            Organize produtos por grupos do catálogo.
          </p>
        </div>

        <Dialog open={open} onOpenChange={handleOpenChange}>
          <DialogTrigger asChild>
            <Button
              className="bg-orange-500 hover:bg-orange-600 gap-2 cursor-pointer"
              onClick={openCreateDialog}
            >
              <Plus className="h-4 w-4" />
              Nova Categoria
            </Button>
          </DialogTrigger>

          <DialogContent className="sm:max-w-[500px] bg-card border-border p-0 overflow-hidden">
            <DialogHeader className="p-6 pb-2">
              <DialogTitle className="text-xl font-semibold text-foreground">
                {editingCategory ? "Editar Categoria" : "Nova Categoria"}
              </DialogTitle>
            </DialogHeader>

            <Separator className="bg-border/50" />

            <form className="p-6 space-y-5" onSubmit={handleSubmit}>
              <div className="space-y-1.5">
                <Label
                  htmlFor="name"
                  className="text-xs font-medium text-muted-foreground"
                >
                  Nome *
                </Label>
                <Input
                  id="name"
                  placeholder="Ex: Pneus"
                  className="h-9 border-border"
                  value={formData.name}
                  onChange={(event) => updateField("name", event.target.value)}
                  required
                />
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
                  placeholder="Descrição da categoria..."
                  className="border-border resize-none"
                  rows={3}
                  value={formData.description}
                  onChange={(event) =>
                    updateField("description", event.target.value)
                  }
                  required
                />
              </div>

              <Button
                className="w-full bg-orange-500 hover:bg-orange-600 mt-6 cursor-pointer"
                disabled={saving}
                type="submit"
              >
                {saving
                  ? "Salvando..."
                  : editingCategory
                    ? "Salvar alterações"
                    : "Cadastrar categoria"}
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
          placeholder="Buscar por nome ou descrição..."
          className="pl-9 h-9 border-border"
          value={search}
          onChange={(event) => setSearch(event.target.value)}
        />
      </div>

      <div className="rounded-md border border-border bg-card">
        <Table>
          <TableHeader>
            <TableRow className="border-border/50 hover:bg-transparent">
              <TableHead className="font-bold">Nome</TableHead>
              <TableHead className="font-bold">Descrição</TableHead>
              <TableHead className="font-bold">Criada em</TableHead>
              <TableHead className="w-28 text-right font-bold">Ações</TableHead>
            </TableRow>
          </TableHeader>

          <TableBody>
            {loading ? (
              <TableRow className="border-0 hover:bg-transparent">
                <TableCell
                  colSpan={4}
                  className="h-64 text-center text-muted-foreground"
                >
                  Carregando categorias...
                </TableCell>
              </TableRow>
            ) : filteredCategories.length === 0 ? (
              <TableRow className="border-0 hover:bg-transparent">
                <TableCell
                  colSpan={4}
                  className="h-64 text-center text-muted-foreground"
                >
                  Nenhuma categoria encontrada
                </TableCell>
              </TableRow>
            ) : (
              filteredCategories.map((category) => (
                <TableRow key={category.id} className="border-border/50">
                  <TableCell>{category.name}</TableCell>
                  <TableCell>{category.description}</TableCell>
                  <TableCell>
                    {new Date(category.createdAt).toLocaleDateString("pt-BR")}
                  </TableCell>
                  <TableCell>
                    <div className="flex justify-end gap-2">
                      <Button
                        size="icon"
                        type="button"
                        variant="ghost"
                        className="cursor-pointer"
                        onClick={() => openEditDialog(category)}
                      >
                        <Pencil className="h-4 w-4" />
                      </Button>

                      <Button
                        size="icon"
                        type="button"
                        variant="ghost"
                        className="cursor-pointer"
                        onClick={() => handleDelete(category)}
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
          onPageChange={loadCategories}
        />
      </div>
    </div>
  );
}
