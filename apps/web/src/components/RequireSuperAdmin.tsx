import { Navigate, Outlet } from "react-router-dom";
import { useSession } from "@/hooks/useSession";

/**
 * Route wrapper inside RequireAuth that sends everyone but super admins to the dashboard.
 * It only hides the pages; core checks the role on every request.
 */
export function RequireSuperAdmin() {
  const { data: user } = useSession();

  return user?.role === "SUPER_ADMIN" ? (
    <Outlet />
  ) : (
    <Navigate to="/dashboard" replace />
  );
}
