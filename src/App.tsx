import { BrowserRouter, Routes, Route } from "react-router-dom";
import { AppLayout } from "./components/layout/AppLayout";

function PaginaDashboard() {
  return (
    <div>
      <h2 className="text-3xl font-bold text-foreground mb-1">Dashboard</h2>
      <p className="text-muted-foreground mb-8">Controle total e intuitivo para sua gestão</p>
      
      <div className="h-64 border-2 border-dashed border-border rounded-xl flex items-center justify-center text-muted-foreground">
        Área dos Cards e Gráficos
      </div>
    </div>
  )
}

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<AppLayout />}>
          <Route path="/" element={<PaginaDashboard />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;