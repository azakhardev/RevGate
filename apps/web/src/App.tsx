import { BrowserRouter, Navigate, Routes, Route } from "react-router-dom";
import "@/styles/App.css";
import { RequireAuth } from "@/components/RequireAuth";
import { RequireSuperAdmin } from "@/components/RequireSuperAdmin";
import { AppLayout } from "@/layouts/AppLayout";
import { DashboardLayout } from "@/layouts/DashboardLayout";
import { UsersPage } from "@/pages/admin/UsersPage";
import { LoginPage } from "@/pages/login/LoginPage";
import { RepositoriesPage } from "@/pages/repositories/RepositoriesPage";

export function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<AppLayout />}>
          <Route path="/" element={<Navigate to="/login" replace />} />
          <Route path="/login" element={<LoginPage />} />
          <Route element={<RequireAuth />}>
            <Route element={<DashboardLayout />}>
              <Route path="/dashboard" element={<RepositoriesPage />} />
              <Route element={<RequireSuperAdmin />}>
                <Route path="/admin/users" element={<UsersPage />} />
              </Route>
            </Route>
          </Route>
        </Route>
      </Routes>
    </BrowserRouter>
  );
}
export default App;
