import { useEffect, useState } from "react";
import type { FormEvent } from "react";
import { Plus } from "lucide-react";
import { DataList } from "@/components/common/DataList";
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
import { getApiErrorMessage } from "@/lib/api-error";
import { createCategory, listCategories } from "@/services/category";
import type { CategoryResponse } from "@/types/category";

export function Categories() {
  const [categories, setCategories] = useState<CategoryResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [open, setOpen] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  async function loadCategories() {
    const data = await listCategories();
    setCategories(data);
  }

  useEffect(() => {
    loadCategories()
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
      await createCategory({
        name: String(formData.get("name") || ""),
        description: String(formData.get("description") || ""),
      });
      await loadCategories();
      form.reset();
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
          <h1 className="text-2xl font-bold tracking-tight">Categorias</h1>
          <p className="text-sm text-muted-foreground">Organize produtos por grupos do catálogo.</p>
        </div>

        <Dialog open={open} onOpenChange={setOpen}>
          <DialogTrigger asChild>
            <Button className="bg-orange-500 hover:bg-orange-600 gap-2">
              <Plus className="h-4 w-4" />
              Nova Categoria
            </Button>
          </DialogTrigger>
          <DialogContent className="bg-card border-border">
            <DialogHeader>
              <DialogTitle>Nova Categoria</DialogTitle>
            </DialogHeader>
            <form className="space-y-4" onSubmit={handleSubmit}>
              <div className="space-y-1.5">
                <Label htmlFor="name">Nome</Label>
                <Input id="name" name="name" required />
              </div>
              <div className="space-y-1.5">
                <Label htmlFor="description">Descrição</Label>
                <Textarea id="description" name="description" required />
              </div>
              <Button className="w-full bg-orange-500 hover:bg-orange-600" disabled={saving} type="submit">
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

      <DataList
        columns={[
          { key: "name", header: "Nome", render: (category) => category.name },
          { key: "description", header: "Descrição", render: (category) => category.description },
          {
            key: "createdAt",
            header: "Criada em",
            render: (category) => new Date(category.createdAt).toLocaleDateString("pt-BR"),
          },
        ]}
        data={categories}
        emptyMessage="Nenhuma categoria encontrada"
        getKey={(category) => category.id}
        loading={loading}
        loadingMessage="Carregando categorias..."
      />
    </div>
  );
}
