import { useEffect, useState } from "react";
import type { FormEvent } from "react";
import { Pencil, Plus, Trash2 } from "lucide-react";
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
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import { getApiErrorMessage } from "@/lib/api-error";
import {
  createSupplier,
  deleteSupplier,
  listSuppliers,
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
  const [editingSupplier, setEditingSupplier] = useState<SupplierResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [open, setOpen] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  async function loadSuppliers() {
    const data = await listSuppliers();
    setSuppliers(data);
  }

  useEffect(() => {
    loadSuppliers()
      .catch((error) => setErrorMessage(getApiErrorMessage(error)))
      .finally(() => setLoading(false));
  }, []);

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

  function updateField(field: keyof SupplierRequest, value: string) {
    setFormData((current) => ({ ...current, [field]: value }));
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
      setOpen(false);
      setEditingSupplier(null);
      setFormData(emptySupplierForm);
    } catch (error) {
      setErrorMessage(getApiErrorMessage(error));
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete(supplier: SupplierResponse) {
    const shouldDelete = window.confirm(`Excluir fornecedor "${supplier.name}"?`);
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

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Fornecedores</h1>
          <p className="text-sm text-muted-foreground">Cadastre e gerencie fornecedores conectados ao backend.</p>
        </div>

        <Dialog open={open} onOpenChange={setOpen}>
          <DialogTrigger asChild>
            <Button className="bg-orange-500 hover:bg-orange-600 gap-2" onClick={openCreateDialog}>
              <Plus className="h-4 w-4" />
              Novo Fornecedor
            </Button>
          </DialogTrigger>
          <DialogContent className="bg-card border-border sm:max-w-[560px]">
            <DialogHeader>
              <DialogTitle>{editingSupplier ? "Editar Fornecedor" : "Novo Fornecedor"}</DialogTitle>
            </DialogHeader>

            <form className="space-y-4" onSubmit={handleSubmit}>
              <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
                <div className="space-y-1.5">
                  <Label htmlFor="supplier-name">Nome</Label>
                  <Input
                    id="supplier-name"
                    value={formData.name}
                    onChange={(event) => updateField("name", event.target.value)}
                    required
                  />
                </div>
                <div className="space-y-1.5">
                  <Label htmlFor="supplier-cnpj">CNPJ</Label>
                  <Input
                    id="supplier-cnpj"
                    value={formData.cnpj}
                    onChange={(event) => updateField("cnpj", event.target.value)}
                    required
                  />
                </div>
              </div>

              <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
                <div className="space-y-1.5">
                  <Label htmlFor="supplier-email">E-mail</Label>
                  <Input
                    id="supplier-email"
                    type="email"
                    value={formData.email}
                    onChange={(event) => updateField("email", event.target.value)}
                    required
                  />
                </div>
                <div className="space-y-1.5">
                  <Label htmlFor="supplier-phone">Telefone</Label>
                  <Input
                    id="supplier-phone"
                    value={formData.phone}
                    onChange={(event) => updateField("phone", event.target.value)}
                    required
                  />
                </div>
              </div>

              <div className="space-y-1.5">
                <Label htmlFor="supplier-address">Endereço</Label>
                <Input
                  id="supplier-address"
                  value={formData.address}
                  onChange={(event) => updateField("address", event.target.value)}
                  required
                />
              </div>

              <Button className="w-full bg-orange-500 hover:bg-orange-600" disabled={saving} type="submit">
                {saving ? "Salvando..." : editingSupplier ? "Salvar alterações" : "Cadastrar fornecedor"}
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

      <div className="rounded-md border border-border bg-card">
        <Table>
          <TableHeader>
            <TableRow className="border-border/50 hover:bg-transparent">
              <TableHead>Nome</TableHead>
              <TableHead>CNPJ</TableHead>
              <TableHead>E-mail</TableHead>
              <TableHead>Telefone</TableHead>
              <TableHead className="w-28 text-right">Ações</TableHead>
            </TableRow>
          </TableHeader>
          <TableBody>
            {loading ? (
              <TableRow className="border-0 hover:bg-transparent">
                <TableCell colSpan={5} className="h-48 text-center text-muted-foreground">
                  Carregando fornecedores...
                </TableCell>
              </TableRow>
            ) : suppliers.length === 0 ? (
              <TableRow className="border-0 hover:bg-transparent">
                <TableCell colSpan={5} className="h-48 text-center text-muted-foreground">
                  Nenhum fornecedor encontrado
                </TableCell>
              </TableRow>
            ) : (
              suppliers.map((supplier) => (
                <TableRow key={supplier.id} className="border-border/50">
                  <TableCell>{supplier.name}</TableCell>
                  <TableCell>{supplier.cnpj}</TableCell>
                  <TableCell>{supplier.email}</TableCell>
                  <TableCell>{supplier.phone}</TableCell>
                  <TableCell>
                    <div className="flex justify-end gap-2">
                      <Button size="icon" type="button" variant="ghost" onClick={() => openEditDialog(supplier)}>
                        <Pencil className="h-4 w-4" />
                      </Button>
                      <Button size="icon" type="button" variant="ghost" onClick={() => handleDelete(supplier)}>
                        <Trash2 className="h-4 w-4 text-red-400" />
                      </Button>
                    </div>
                  </TableCell>
                </TableRow>
              ))
            )}
          </TableBody>
        </Table>
      </div>
    </div>
  );
}
