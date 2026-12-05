import { Link } from 'react-router-dom';

export default function NotFoundPage() {
  return (
    <div className="card">
      <h1>Page not found</h1>
      <Link to="/offers">Go to offers</Link>
    </div>
  );
}
