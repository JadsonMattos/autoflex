import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import MainLayout from './layouts/MainLayout';
import ProductPage from './features/products/components/ProductPage';
import RawMaterialPage from './features/raw-materials/components/RawMaterialPage';
import ProductionPage from './features/production/components/ProductionPage';

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<MainLayout />}>
          <Route index element={<Navigate to="/products" replace />} />
          <Route path="products" element={<ProductPage />} />
          <Route path="raw-materials" element={<RawMaterialPage />} />
          <Route path="production" element={<ProductionPage />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}
