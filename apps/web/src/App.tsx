import { BrowserRouter, Navigate, Routes, Route } from "react-router-dom";
import "@/styles/App.css";
import { AppLayout } from "@/layouts/AppLayout";
import { HomePage } from "@/pages/home/HomePage";
import { LoginPage } from "@/pages/login/LoginPage";

export function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<AppLayout />}>
          <Route path="/" element={<Navigate to="/login" replace />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/dashboard" element={<HomePage />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}
export default App;
