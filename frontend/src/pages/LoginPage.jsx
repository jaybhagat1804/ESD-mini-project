import { Navigate, useSearchParams } from 'react-router-dom';
import { GOOGLE_LOGIN_URL } from '../api/authApi.js';
import { useAuth } from '../context/AuthContext.jsx';

export default function LoginPage() {
  const { user, loading, error } = useAuth();
  const [params] = useSearchParams();
  const loginError = params.get('error'); // set by the backend when Google login is rejected

  if (loading) return <p className="muted">Loading…</p>;
  if (user) return <Navigate to="/offers" replace />;

  return (
    <div className="login-card card">
      <h1>Placement Offers</h1>
      <p className="muted">Academic ERP · Outreach Department</p>

      {loginError && <div className="alert alert-error">Login failed: {loginError}</div>}
      {error && <div className="alert alert-error">{error}</div>}

      <a className="btn btn-primary btn-block" href={GOOGLE_LOGIN_URL}>
        Sign in with Google
      </a>
      <p className="muted small">Only registered employees can sign in.</p>
    </div>
  );
}
