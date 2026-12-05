import { Navigate, Route, Routes } from 'react-router-dom';
import Navbar from './components/Navbar.jsx';
import ProtectedRoute from './components/ProtectedRoute.jsx';
import { useAuth } from './context/AuthContext.jsx';
import LoginPage from './pages/LoginPage.jsx';
import OfferFormPage from './pages/OfferFormPage.jsx';
import OffersPage from './pages/OffersPage.jsx';
import NotFoundPage from './pages/NotFoundPage.jsx';

export default function App() {
  const { user } = useAuth();

  return (
    <>
      {user && <Navbar />}
      <main className="container">
        <Routes>
          <Route path="/" element={<Navigate to="/offers" replace />} />
          <Route path="/login" element={<LoginPage />} />
          <Route
            path="/offers"
            element={
              <ProtectedRoute>
                <OffersPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/offers/new"
            element={
              <ProtectedRoute role="ADMIN">
                <OfferFormPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/offers/:id/edit"
            element={
              <ProtectedRoute role="ADMIN">
                <OfferFormPage />
              </ProtectedRoute>
            }
          />
          <Route path="*" element={<NotFoundPage />} />
        </Routes>
      </main>
    </>
  );
}
