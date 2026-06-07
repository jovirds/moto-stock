import { Navigate, Route, BrowserRouter, Routes } from "react-router-dom";
import { ProtectedRoute } from "@/components/auth/ProtectedRoute";
import { AppLayout } from "@/components/layout/AppLayout";
import { Categories } from "@/pages/Categories";
import { Customers } from "@/pages/Customers";
import { Dashboard } from "@/pages/Dashboard";
import { Login } from "@/pages/Login";
import { Products } from "@/pages/Products";
import { Reports } from "@/pages/Reports";
import { Register } from "@/pages/Register";
import { Sales } from "@/pages/Sales";
import { Stock } from "@/pages/Stock";
import { Suppliers } from "@/pages/Suppliers";

const publicRoutes = [
  { path: "/login", element: <Login /> },
  { path: "/register", element: <Register /> },
];

const protectedRoutes = [
  { path: "/dashboard", element: <Dashboard /> },
  { path: "/products", element: <Products /> },
  { path: "/categories", element: <Categories /> },
  { path: "/stock", element: <Stock /> },
  { path: "/suppliers", element: <Suppliers /> },
  { path: "/customers", element: <Customers /> },
  { path: "/sales", element: <Sales /> },
  { path: "/reports", element: <Reports /> },
];

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Navigate to="/login" replace />} />

        {publicRoutes.map((route) => (
          <Route key={route.path} path={route.path} element={route.element} />
        ))}

        <Route element={<ProtectedRoute />}>
          <Route element={<AppLayout />}>
            {protectedRoutes.map((route) => (
              <Route key={route.path} path={route.path} element={route.element} />
            ))}
          </Route>
        </Route>

        <Route path="*" element={<Navigate to="/dashboard" replace />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
