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

type MenuItem = {
  name: string;
  icon: typeof LayoutDashboard;
  path: string;
};

const menuGroups: { label: string; items: MenuItem[] }[] = [
  {
    label: "Principal",
    items: [
      {
        name: "Dashboard",
        icon: LayoutDashboard,
        path: "/dashboard",
      },
      {
        name: "Produtos",
        icon: Package,
        path: "/products",
      },
      {
        name: "Categorias",
        icon: Layers,
        path: "/categories",
      },
      {
        name: "Estoque",
        icon: Boxes,
        path: "/stock",
      },
      {
        name: "Vendas",
        icon: ShoppingCart,
        path: "/sales",
      },
    ],
  },
  {
    label: "Gestão",
    items: [
      {
        name: "Fornecedores",
        icon: Truck,
        path: "/suppliers",
      },
      {
        name: "Clientes",
        icon: Users,
        path: "/customers",
      },
      {
        name: "Relatórios",
        icon: BarChart3,
        path: "/reports",
      },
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
    <aside className="flex h-full w-64 shrink-0 flex-col border-r border-border bg-card">
      <div className="px-6 py-5">
        <h1 className="text-xl font-bold tracking-tight">
          <span className="text-orange-500">Moto</span>
          <span className="text-foreground">Stock</span>
        </h1>
        <p className="mt-1 text-[10px] uppercase tracking-[0.2em] text-muted-foreground">
          Sistema de Gestão
        </p>
      </div>

      <div className="mt-4 flex-1 space-y-6 overflow-y-auto px-4 py-2">
        {menuGroups.map((group) => (
          <div key={group.label} className="space-y-1">
            <p className="mb-2 px-2 text-xs font-semibold text-muted-foreground">
              {group.label}
            </p>

            {group.items.map((item) => {
              const isActive = location.pathname === item.path;

              return (
                <Link
                  key={item.name}
                  to={item.path}
                  className={`flex w-full cursor-pointer items-center gap-3 rounded-md px-3 py-2 text-sm transition-colors ${
                    isActive
                      ? "bg-orange-500/10 text-orange-400 font-medium"
                      : "text-muted-foreground hover:bg-secondary hover:text-foreground"
                  }`}
                >
                  <item.icon className="h-4 w-4" />
                  {item.name}
                </Link>
              );
            })}
          </div>
        ))}
      </div>

      <div className="border-t border-border p-4">
        <button
          className="flex w-full cursor-pointer items-center gap-3 rounded-md px-3 py-2 text-sm text-muted-foreground transition-colors hover:bg-destructive/10 hover:text-destructive"
          onClick={handleLogout}
          type="button"
        >
          <LogOut className="h-4 w-4" />
          Sair
        </button>
      </div>
    </aside>
  );
}
