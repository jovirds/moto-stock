import { useState } from "react";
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

export function Products() {
  const [open, setOpen] = useState(false);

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

            <form className="p-6 space-y-5">
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <Label
                    htmlFor="nome"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    Nome *
                  </Label>
                  <Input
                    id="nome"
                    placeholder="Ex: Pneu Michelin 120/70"
                    className="h-9 border-border"
                    required
                  />
                </div>
                <div className="space-y-1.5">
                  <Label
                    htmlFor="sku"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    SKU *
                  </Label>
                  <Input
                    id="sku"
                    placeholder="Ex: PN-MICH-001"
                    className="h-9 border-border"
                    required
                  />
                </div>
              </div>

              <div className="space-y-1.5">
                <Label
                  htmlFor="descricao"
                  className="text-xs font-medium text-muted-foreground"
                >
                  Descrição
                </Label>
                <Textarea
                  id="descricao"
                  placeholder="Detalhes técnicos da peça..."
                  className="border-border resize-none"
                  rows={3}
                />
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <Label
                    htmlFor="marca"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    Marca
                  </Label>
                  <Input
                    id="marca"
                    placeholder="Ex: Michelin"
                    className="h-9 border-border"
                  />
                </div>
                <div className="space-y-1.5">
                  <Label
                    htmlFor="modelo"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    Modelo Compatível
                  </Label>
                  <Input
                    id="modelo"
                    placeholder="Ex: CB 500F, Fazer 250"
                    className="h-9 border-border"
                  />
                </div>
              </div>

              <div className="grid grid-cols- grid-cols-[1fr,1fr] gap-4">
                <div className="space-y-1.5">
                  <Label
                    htmlFor="barras"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    Código de Barras
                  </Label>
                  <Input
                    id="barras"
                    placeholder="EAN-13"
                    className="h-9 border-border"
                  />
                </div>
                <div className="space-y-1.5">
                  <Label className="text-xs font-medium text-muted-foreground">
                    Categoria
                  </Label>
                  <Select defaultValue="sem">
                    <SelectTrigger className="h-9 border-border text-sm">
                      <SelectValue placeholder="Selecione..." />
                    </SelectTrigger>
                    <SelectContent className="bg-popover border-border">
                      <SelectItem value="sem">Sem categoria</SelectItem>
                      <SelectItem value="pneus">Pneus</SelectItem>
                      <SelectItem value="freios">Freios</SelectItem>
                      <SelectItem value="motor">Motor</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <Label
                    htmlFor="custo"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    Preço Custo *
                  </Label>
                  <Input
                    id="custo"
                    type="number"
                    defaultValue={0}
                    step="0.01"
                    className="h-9 border-border"
                    required
                  />
                </div>
                <div className="space-y-1.5">
                  <Label
                    htmlFor="venda"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    Preço Venda *
                  </Label>
                  <Input
                    id="venda"
                    type="number"
                    defaultValue={0}
                    step="0.01"
                    className="h-9 border-border"
                    required
                  />
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <Label
                    htmlFor="qtd"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    Qtd Estoque
                  </Label>
                  <Input
                    id="qtd"
                    type="number"
                    defaultValue={0}
                    className="h-9 border-border"
                  />
                </div>
                <div className="space-y-1.5">
                  <Label
                    htmlFor="minimo"
                    className="text-xs font-medium text-muted-foreground"
                  >
                    Estoque Mínimo
                  </Label>
                  <Input
                    id="minimo"
                    type="number"
                    defaultValue={5}
                    className="h-9 border-border"
                  />
                </div>
              </div>

              <div className="space-y-1.5">
                <Label className="text-xs font-medium text-muted-foreground">
                  Fornecedor
                </Label>
                <Select defaultValue="sem_fornecedor">
                  <SelectTrigger className="h-9 border-border text-sm">
                    <SelectValue placeholder="Selecione..." />
                  </SelectTrigger>
                  <SelectContent className="bg-popover border-border">
                    <SelectItem value="sem_fornecedor">
                      Sem fornecedor
                    </SelectItem>
                    <SelectItem value="distribuidora_x">
                      Distribuidora X
                    </SelectItem>
                    <SelectItem value="moto_pecas_y">Moto Peças Y</SelectItem>
                  </SelectContent>
                </Select>
              </div>

              <Button
                type="submit"
                className="w-full bg-orange-500 hover:bg-orange-600 mt-6"
              >
                Salvar
              </Button>
            </form>
          </DialogContent>
        </Dialog>
      </div>

      <div className="relative w-full max-w-sm">
        <Search className="absolute left-3 top-2.5 h-4 w-4 text-muted-foreground" />
        <Input
          placeholder="Buscar por nome ou SKU..."
          className="pl-9 h-9 border-border"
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
            <TableRow className="border-0 hover:bg-transparent">
              <TableCell
                colSpan={5}
                className="h-64 text-center text-muted-foreground"
              >
                Nenhum produto encontrado
              </TableCell>
            </TableRow>
          </TableBody>
        </Table>
      </div>
    </div>
  );
}
