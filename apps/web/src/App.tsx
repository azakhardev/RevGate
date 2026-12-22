import { BrowserRouter, Routes, Route } from "react-router-dom";
import "@/styles/App.css";
import { HomePage } from "@/pages/home/HomePage";

export function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<HomePage />} />
      </Routes>
    </BrowserRouter>
  );
}
export default App;
