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
  createCustomer,
  deleteCustomer,
  listCustomersPage,
  updateCustomer,
} from "@/services/customer";
import type { CustomerRequest, CustomerResponse } from "@/types/customer";

const emptyCustomerForm: CustomerRequest = {
  name: "",
  cpf: "",
  email: "",
  phone: "",
};

export function Customers() {
  const [customers, setCustomers] = useState<CustomerResponse[]>([]);
  const [formData, setFormData] = useState<CustomerRequest>(emptyCustomerForm);
  const [editingCustomer, setEditingCustomer] =
    useState<CustomerResponse | null>(null);
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [open, setOpen] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  async function loadCustomers(nextPage = page, searchTerm = search) {
    const data = await listCustomersPage(nextPage, 20, searchTerm);
    setCustomers(data.content);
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

        await loadCustomers(0);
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
        await loadCustomers(0, search);
      } catch (error) {
        setErrorMessage(getApiErrorMessage(error));
      } finally {
        setLoading(false);
      }
    }, 300);

    return () => window.clearTimeout(timeout);
  }, [search]);

  const filteredCustomers = useMemo(() => {
    const term = search.trim().toLowerCase();

    if (!term) {
      return customers;
    }

    return customers.filter((customer) =>
      [customer.name, customer.email, customer.phone, customer.cpf]
        .filter(Boolean)
        .some((value) => value.toLowerCase().includes(term)),
    );
  }, [customers, search]);

  function updateField(field: keyof CustomerRequest, value: string) {
    setFormData((current) => ({
      ...current,
      [field]: value,
    }));
  }

  function resetForm() {
    setEditingCustomer(null);
    setFormData(emptyCustomerForm);
  }

  function openCreateDialog() {
    resetForm();
    setErrorMessage(null);
    setOpen(true);
  }

  function openEditDialog(customer: CustomerResponse) {
    setEditingCustomer(customer);
    setFormData({
      name: customer.name,
      cpf: customer.cpf,
      email: customer.email,
      phone: customer.phone,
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

      if (editingCustomer) {
        await updateCustomer(editingCustomer.id, formData);
      } else {
        await createCustomer(formData);
      }

      await loadCustomers();
      resetForm();
      setOpen(false);
    } catch (error) {
      setErrorMessage(getApiErrorMessage(error));
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete(customer: CustomerResponse) {
    const shouldDelete = window.confirm(`Excluir cliente "${customer.name}"?`);

    if (!shouldDelete) {
      return;
    }

    try {
      setErrorMessage(null);
      await deleteCustomer(customer.id);
      await loadCustomers();
    } catch (error) {
      setErrorMessage(getApiErrorMessage(error));
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Clientes</h1>
          <p className="text-sm text-muted-foreground">
            Gerencie os clientes cadastrados e seus dados de contato.
          </p>
        </div>

        <Dialog open={open} onOpenChange={handleOpenChange}>
          <DialogTrigger asChild>
            <Button
              className="bg-orange-500 hover:bg-orange-600 gap-2 cursor-pointer"
              onClick={openCreateDialog}
            >
              <Plus className="h-4 w-4" />
              Novo Cliente
            </Button>
          </DialogTrigger>

          <DialogContent className="sm:max-w-[560px] bg-card border-border p-0 overflow-hidden">
            <DialogHeader className="p-6 pb-2">
              <DialogTitle className="text-xl font-semibold text-foreground">
                {editingCustomer ? "Editar Cliente" : "Novo Cliente"}
              </DialogTitle>
            </DialogHeader>

            <Separator className="bg-border/50" />

            <form className="p-6 space-y-5" onSubmit={handleSubmit}>
              <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
                <div className="space-y-1.5">
                  <Label
                    htmlFor="customer-name"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    Nome *
                  </Label>
                  <Input
                    id="customer-name"
                    placeholder="Ex: Maria Oliveira"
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
                    htmlFor="customer-cpf"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    CPF *
                  </Label>
                  <Input
                    id="customer-cpf"
                    placeholder="Ex: 000.000.000-00"
                    className="h-9 border-border"
                    value={formData.cpf}
                    onChange={(event) => updateField("cpf", event.target.value)}
                    required
                  />
                </div>
              </div>

              <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
                <div className="space-y-1.5">
                  <Label
                    htmlFor="customer-email"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    E-mail *
                  </Label>
                  <Input
                    id="customer-email"
                    type="email"
                    placeholder="cliente@email.com"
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
                    htmlFor="customer-phone"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    Telefone *
                  </Label>
                  <Input
                    id="customer-phone"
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

              <Button
                className="w-full bg-orange-500 hover:bg-orange-600 mt-6 cursor-pointer"
                disabled={saving}
                type="submit"
              >
                {saving
                  ? "Salvando..."
                  : editingCustomer
                    ? "Salvar alterações"
                    : "Cadastrar cliente"}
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
          placeholder="Buscar por nome, e-mail, CPF ou telefone..."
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
              <TableHead className="font-bold">CPF</TableHead>
              <TableHead className="font-bold">E-mail</TableHead>
              <TableHead className="font-bold">Telefone</TableHead>
              <TableHead className="font-bold">Criado em</TableHead>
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
                  Carregando clientes...
                </TableCell>
              </TableRow>
            ) : filteredCustomers.length === 0 ? (
              <TableRow className="border-0 hover:bg-transparent">
                <TableCell
                  colSpan={6}
                  className="h-64 text-center text-muted-foreground"
                >
                  Nenhum cliente encontrado
                </TableCell>
              </TableRow>
            ) : (
              filteredCustomers.map((customer) => (
                <TableRow key={customer.id} className="border-border/50">
                  <TableCell>{customer.name}</TableCell>
                  <TableCell>{customer.cpf}</TableCell>
                  <TableCell>{customer.email}</TableCell>
                  <TableCell>{customer.phone}</TableCell>
                  <TableCell>
                    {new Date(customer.createdAt).toLocaleDateString("pt-BR")}
                  </TableCell>
                  <TableCell>
                    <div className="flex justify-end gap-2">
                      <Button
                        size="icon"
                        type="button"
                        variant="ghost"
                        className="cursor-pointer"
                        onClick={() => openEditDialog(customer)}
                      >
                        <Pencil className="h-4 w-4" />
                      </Button>

                      <Button
                        size="icon"
                        type="button"
                        variant="ghost"
                        className="cursor-pointer"
                        onClick={() => handleDelete(customer)}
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
          onPageChange={loadCustomers}
        />
      </div>
    </div>
  );
}
