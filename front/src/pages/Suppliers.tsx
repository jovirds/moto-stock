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
import { Separator } from "@/components/ui/separator";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import { getApiErrorMessage } from "@/lib/api-error";
import { PaginationControls } from "@/components/common/PaginationControls";
import {
  createSupplier,
  deleteSupplier,
  listSuppliersPage,
  updateSupplier,
} from "@/services/supplier";
import type { SupplierRequest, SupplierResponse } from "@/types/supplier";

const emptySupplierForm: SupplierRequest = {
  name: "",
  cnpj: "",
  email: "",
  phone: "",
  address: "",
};

export function Suppliers() {
  const [suppliers, setSuppliers] = useState<SupplierResponse[]>([]);
  const [formData, setFormData] = useState<SupplierRequest>(emptySupplierForm);
  const [editingSupplier, setEditingSupplier] =
    useState<SupplierResponse | null>(null);
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [open, setOpen] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  async function loadSuppliers(nextPage = page, searchTerm = search) {
    const data = await listSuppliersPage(nextPage, 20, searchTerm);
    setSuppliers(data.content);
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
        await loadSuppliers(0);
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
        await loadSuppliers(0, search);
      } catch (error) {
        setErrorMessage(getApiErrorMessage(error));
      } finally {
        setLoading(false);
      }
    }, 300);

    return () => window.clearTimeout(timeout);
  }, [search]);

  const filteredSuppliers = useMemo(() => {
    const term = search.trim().toLowerCase();

    if (!term) {
      return suppliers;
    }

    return suppliers.filter((supplier) =>
      [
        supplier.name,
        supplier.cnpj,
        supplier.email,
        supplier.phone,
        supplier.address,
      ]
        .filter(Boolean)
        .some((value) => value.toLowerCase().includes(term)),
    );
  }, [suppliers, search]);

  function openCreateDialog() {
    setEditingSupplier(null);
    setFormData(emptySupplierForm);
    setErrorMessage(null);
    setOpen(true);
  }

  function openEditDialog(supplier: SupplierResponse) {
    setEditingSupplier(supplier);
    setFormData({
      name: supplier.name,
      cnpj: supplier.cnpj,
      email: supplier.email,
      phone: supplier.phone,
      address: supplier.address,
    });
    setErrorMessage(null);
    setOpen(true);
  }

  function resetForm() {
    setEditingSupplier(null);
    setFormData(emptySupplierForm);
  }

  function updateField(field: keyof SupplierRequest, value: string) {
    setFormData((current) => ({
      ...current,
      [field]: value,
    }));
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();

    try {
      setSaving(true);
      setErrorMessage(null);

      if (editingSupplier) {
        await updateSupplier(editingSupplier.id, formData);
      } else {
        await createSupplier(formData);
      }

      await loadSuppliers();
      resetForm();
      setOpen(false);
    } catch (error) {
      setErrorMessage(getApiErrorMessage(error));
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete(supplier: SupplierResponse) {
    const shouldDelete = window.confirm(
      `Excluir fornecedor "${supplier.name}"?`,
    );

    if (!shouldDelete) {
      return;
    }

    try {
      setErrorMessage(null);
      await deleteSupplier(supplier.id);
      await loadSuppliers();
    } catch (error) {
      setErrorMessage(getApiErrorMessage(error));
    }
  }

  function handleOpenChange(value: boolean) {
    setOpen(value);

    if (!value) {
      resetForm();
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Fornecedores</h1>
          <p className="text-sm text-muted-foreground">
            Gerencie os fornecedores responsáveis pelo abastecimento de
            produtos.
          </p>
        </div>

        <Dialog open={open} onOpenChange={handleOpenChange}>
          <DialogTrigger asChild>
            <Button
              className="bg-orange-500 hover:bg-orange-600 gap-2 cursor-pointer"
              onClick={openCreateDialog}
            >
              <Plus className="h-4 w-4" />
              Novo Fornecedor
            </Button>
          </DialogTrigger>

          <DialogContent className="sm:max-w-[560px] bg-card border-border p-0 overflow-hidden">
            <DialogHeader className="p-6 pb-2">
              <DialogTitle className="text-xl font-semibold text-foreground">
                {editingSupplier ? "Editar Fornecedor" : "Novo Fornecedor"}
              </DialogTitle>
            </DialogHeader>

            <Separator className="bg-border/50" />

            <form className="p-6 space-y-5" onSubmit={handleSubmit}>
              <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
                <div className="space-y-1.5">
                  <Label
                    htmlFor="supplier-name"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    Nome *
                  </Label>
                  <Input
                    id="supplier-name"
                    placeholder="Ex: Auto Peças Brasil"
                    className="h-9 border-border"
                    value={formData.name}
                    onChange={(event) =>
                      updateField("name", event.target.value)
                    }
                    required
                  />
                </div>

                <div className="space-y-1.5">
                  <Label
                    htmlFor="supplier-cnpj"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    CNPJ *
                  </Label>
                  <Input
                    id="supplier-cnpj"
                    placeholder="Ex: 00.000.000/0001-00"
                    className="h-9 border-border"
                    value={formData.cnpj}
                    onChange={(event) =>
                      updateField("cnpj", event.target.value)
                    }
                    required
                  />
                </div>
              </div>

              <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
                <div className="space-y-1.5">
                  <Label
                    htmlFor="supplier-email"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    E-mail *
                  </Label>
                  <Input
                    id="supplier-email"
                    type="email"
                    placeholder="fornecedor@email.com"
                    className="h-9 border-border"
                    value={formData.email}
                    onChange={(event) =>
                      updateField("email", event.target.value)
                    }
                    required
                  />
                </div>

                <div className="space-y-1.5">
                  <Label
                    htmlFor="supplier-phone"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    Telefone *
                  </Label>
                  <Input
                    id="supplier-phone"
                    placeholder="Ex: (85) 99999-9999"
                    className="h-9 border-border"
                    value={formData.phone}
                    onChange={(event) =>
                      updateField("phone", event.target.value)
                    }
                    required
                  />
                </div>
              </div>

              <div className="space-y-1.5">
                <Label
                  htmlFor="supplier-address"
                  className="text-xs font-medium text-muted-foreground"
                >
                  Endereço *
                </Label>
                <Input
                  id="supplier-address"
                  placeholder="Ex: Rua das Oficinas, 123"
                  className="h-9 border-border"
                  value={formData.address}
                  onChange={(event) =>
                    updateField("address", event.target.value)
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
                  : editingSupplier
                    ? "Salvar alterações"
                    : "Cadastrar fornecedor"}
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
          placeholder="Buscar por nome, CNPJ ou e-mail..."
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
              <TableHead className="font-bold">CNPJ</TableHead>
              <TableHead className="font-bold">E-mail</TableHead>
              <TableHead className="font-bold">Telefone</TableHead>
              <TableHead className="font-bold">Endereço</TableHead>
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
                  Carregando fornecedores...
                </TableCell>
              </TableRow>
            ) : filteredSuppliers.length === 0 ? (
              <TableRow className="border-0 hover:bg-transparent">
                <TableCell
                  colSpan={6}
                  className="h-64 text-center text-muted-foreground"
                >
                  Nenhum fornecedor encontrado
                </TableCell>
              </TableRow>
            ) : (
              filteredSuppliers.map((supplier) => (
                <TableRow key={supplier.id} className="border-border/50">
                  <TableCell>{supplier.name}</TableCell>
                  <TableCell>{supplier.cnpj}</TableCell>
                  <TableCell>{supplier.email}</TableCell>
                  <TableCell>{supplier.phone}</TableCell>
                  <TableCell>{supplier.address}</TableCell>
                  <TableCell>
                    <div className="flex justify-end gap-2">
                      <Button
                        size="icon"
                        type="button"
                        variant="ghost"
                        className="cursor-pointer"
                        onClick={() => openEditDialog(supplier)}
                      >
                        <Pencil className="h-4 w-4" />
                      </Button>

                      <Button
                        size="icon"
                        type="button"
                        variant="ghost"
                        className="cursor-pointer"
                        onClick={() => handleDelete(supplier)}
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
          onPageChange={loadSuppliers}
        />
      </div>
    </div>
  );
}
