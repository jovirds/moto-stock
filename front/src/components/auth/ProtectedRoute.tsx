import { Navigate, Outlet, useLocation } from "react-router-dom";
import { getStoredToken } from "@/services/authService";

export function ProtectedRoute() {
  const location = useLocation();

  if (!getStoredToken()) {
    return <Navigate to="/login" replace state={{ from: location }} />;
  }

  return <Outlet />;
}
