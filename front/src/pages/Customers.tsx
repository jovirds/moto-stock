import { useEffect, useState } from "react";
import { DataList } from "@/components/common/DataList";
import { listCustomers } from "@/services/customer";
import type { CustomerResponse } from "@/types/customer";

export function Customers() {
  const [customers, setCustomers] = useState<CustomerResponse[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    listCustomers()
      .then(setCustomers)
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold tracking-tight">Clientes</h1>
        <p className="text-sm text-muted-foreground">Clientes cadastrados no backend.</p>
      </div>

      <DataList
        columns={[
          { key: "name", header: "Nome", render: (customer) => customer.name },
          { key: "email", header: "E-mail", render: (customer) => customer.email },
          { key: "phone", header: "Telefone", render: (customer) => customer.phone },
        ]}
        data={customers}
        emptyMessage="Nenhum cliente encontrado"
        getKey={(customer) => customer.id}
        loading={loading}
        loadingMessage="Carregando clientes..."
      />
    </div>
  );
}
