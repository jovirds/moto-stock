import {
  LayoutDashboard,
  Package,
  Layers,
  Boxes,
  ShoppingCart,
  Users,
  Truck,
  BarChart3,
  LogOut,
} from "lucide-react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { logout } from "@/services/authService";

const menuGroups = [
  {
    label: "Principal",
    items: [
      { name: "Dashboard", icon: LayoutDashboard, path: "/dashboard", active: true },
      { name: "Produtos", icon: Package, path: "/products", active: false },
      { name: "Categorias", icon: Layers, path: "/categories", active: false },
      { name: "Estoque", icon: Boxes, path: "/stock", active: false },
      { name: "Vendas (PDV)", icon: ShoppingCart, path: "/sales", active: false },
    ],
  },
  {
    label: "Gestão",
    items: [
      { name: "Fornecedores", icon: Truck, path: "/suppliers", active: false },
      { name: "Clientes", icon: Users, path: "/customers", active: false },
      { name: "Relatórios", icon: BarChart3, path: "/reports", active: false },
    ],
  },
];

export function Sidebar() {
  const location = useLocation();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate("/login");
  }

  return (
    <aside className="w-64 bg-card border-r border-border h-full flex flex-col">
      <div className="p-6">
        <h1 className="text-xl font-bold tracking-tight">
          <span className="text-orange-500">Moto</span>
          <span className="text-foreground">Stock</span>
        </h1>
        <p className="text-xs text-muted-foreground uppercase tracking-wider mt-1">
          Sistema de Gestão
        </p>
      </div>

      <div className="flex-1 px-4 py-2 space-y-6 overflow-y-auto mt-6">
        {menuGroups.map((group) => (
          <div key={group.label} className="space-y-1">
            <p className="px-2 text-xs font-semibold text-muted-foreground mb-2">
              {group.label}
            </p>
            
            {group.items.map((item) => {
              const isActive = location.pathname === item.path;

              return (
                <Link 
                  key={item.name}
                  to={item.path} 
                  className={`w-full flex items-center gap-3 px-3 py-2 rounded-md transition-colors ${
                    isActive
                      ? "bg-primary/10 text-primary font-medium"
                      : "text-muted-foreground hover:bg-secondary hover:text-foreground cursor-pointer"
                  }`}
                >
                  <item.icon className="w-5 h-5" />
                  {item.name}
                </Link>
              );
            })}
          </div>
        ))}
      </div>

      <div className="p-4 border-t border-border">
        <button
          className="w-full flex items-center gap-3 px-3 py-2 rounded-md text-muted-foreground hover:bg-destructive/10 hover:text-destructive transition-colors cursor-pointer"
          onClick={handleLogout}
          type="button"
        >
          <LogOut className="w-5 h-5" />
          Sair
        </button>
      </div>
    </aside>
  );
}
