import { BrowserRouter, Routes, Route } from "react-router-dom";
import { AppLayout } from "./components/layout/AppLayout";
import { AlertTriangle, DollarSign, Package, ShoppingCart } from "lucide-react";
import { MetricCard } from "./components/dashboard/MetricCard";
import { SalesChart } from "./components/dashboard/SalesChart";
import { Products } from "./pages/Products";


function DashboardPage() {
  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-3xl font-bold text-foreground mb-1">Dashboard</h2>
        <p className="text-muted-foreground mb-8">
          Controle total e intuitivo para sua gestão
        </p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        <MetricCard
          title="Total de produtos"
          value="0"
          icon={Package}
          borderColor="border-l-primary"
        />

        <MetricCard
          title="Estoque crítico"
          value="0"
          icon={AlertTriangle}
          borderColor="border-l-red-500"
          description="itens abaixo do mínimo"
        />

        <MetricCard
          title="Vendas hoje"
          value="0"
          icon={ShoppingCart}
          borderColor="border-l-green-500"
        />

        <MetricCard 
          title="Faturamento do Mês" 
          value="R$ 0,00" 
          icon={DollarSign} 
          borderColor="border-l-yellow-500" 
        />
      </div>

      <div className="h-96 border border-border bg-card rounded-xl flex items-center justify-center text-muted-foreground">
        <SalesChart>
        </SalesChart>
      </div>

    </div>
  );
}

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<AppLayout />}>
          <Route path="/" element={<DashboardPage />} />
          <Route path="/products" element={<Products />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;
