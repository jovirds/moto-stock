import { 
  LayoutDashboard, 
  Package, 
  Layers, 
  Box, 
  ShoppingCart, 
  Users, 
  Truck, 
  BarChart3, 
  LogOut 
} from "lucide-react";

export function Sidebar() {
  const menuPrincipal = [
    { name: "Dashboard", icon: LayoutDashboard, active: true },
    { name: "Produtos", icon: Package, active: false },
    { name: "Categorias", icon: Layers, active: false }, 
    { name: "Estoque", icon: Box, active: false },
    { name: "Vendas (PDV)", icon: ShoppingCart, active: false },
  ];

  const menuGestao = [
    { name: "Fornecedores", icon: Truck, active: false },
    { name: "Clientes", icon: Users, active: false },
    { name: "Relatórios", icon: BarChart3, active: false },
  ];

  return (
    <aside className="w-64 bg-card border-r border-border h-full flex flex-col">
      
   
      <div className="p-6">
        <h1 className="text-lg font-bold tracking-tight">
          <span className="text-orange-500">Moto</span>
          <span className="text-foreground">Stock</span>
        </h1>
        <p className="text-xs text-muted-foreground uppercase tracking-wider mt-1">Sistema de Gestão</p>
      </div>


      <div className="flex-1 px-4 py-2 space-y-6 overflow-y-auto">
        
        <div className="space-y-1">
          <p className="px-2 text-xs font-semibold text-muted-foreground mb-2">Principal</p>
          {menuPrincipal.map((item) => (
            <button
              key={item.name}
              className={`w-full flex items-center gap-3 px-3 py-2 rounded-md transition-colors ${
                item.active 
                  ? "bg-primary/10 text-primary font-medium"
                  : "text-muted-foreground hover:bg-secondary hover:text-foreground cursor-pointer"
              }`}
            >
              <item.icon className="w-5 h-5" />
              {item.name}
            </button>
          ))}
        </div>

        <div className="space-y-1">
          <p className="px-2 text-xs font-semibold text-muted-foreground mb-2">Gestão</p>
          {menuGestao.map((item) => (
            <button
              key={item.name}
              className={`w-full flex items-center gap-3 px-3 py-2 rounded-md transition-colors ${
                item.active 
                  ? "bg-primary/10 text-primary font-medium"
                  : "text-muted-foreground hover:bg-secondary hover:text-foreground cursor-pointer"
              }`}
            >
              <item.icon className="w-5 h-5" />
              {item.name}
            </button>
          ))}
        </div>

      </div>

      <div className="p-4 border-t border-border">
        <button className="w-full flex items-center gap-3 px-3 py-2 rounded-md text-muted-foreground hover:bg-destructive/10 hover:text-destructive transition-colors">
          <LogOut className="w-5 h-5" />
          Sair
        </button>
      </div>
      
    </aside>
  );
}