import { useAuth } from '../context/AuthContext.jsx';

// Placeholder – offer list and create form are added in the next section.
export default function OffersPage() {
  const { user, isAdmin } = useAuth();

  return (
    <div className="card">
      <h1>Placement Offers</h1>
      <p>
        Logged in as <strong>{user.email}</strong> with role <strong>{user.role}</strong>.
      </p>
      <p className="muted">
        {isAdmin
          ? 'As an Outreach employee you will be able to create, edit and delete offers here.'
          : 'You will be able to view offers here.'}
      </p>
    </div>
  );
}
