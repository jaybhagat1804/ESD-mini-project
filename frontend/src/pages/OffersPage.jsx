import { useCallback, useEffect, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import * as offerApi from '../api/offerApi.js';
import { useAuth } from '../context/AuthContext.jsx';

const domainLabel = (d) => `${d.program} (${d.batch})`;

export default function OffersPage() {
  const { isAdmin, refresh } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();

  const [offers, setOffers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(location.state?.success ?? null);
  const [confirmId, setConfirmId] = useState(null);
  const [deleting, setDeleting] = useState(false);

  const handleError = useCallback(
    (e) => {
      if (e.status === 401) refresh(); // session expired -> back to login
      setError(e.message);
    },
    [refresh],
  );

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      setOffers(await offerApi.getOffers());
    } catch (e) {
      handleError(e);
    } finally {
      setLoading(false);
    }
  }, [handleError]);

  useEffect(() => {
    load();
    // clear the one-time success message passed from the form page
    if (location.state?.success) navigate(location.pathname, { replace: true, state: null });
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const handleDelete = async (offer) => {
    setDeleting(true);
    setError(null);
    setSuccess(null);
    try {
      await offerApi.deleteOffer(offer.id);
      setOffers((prev) => prev.filter((o) => o.id !== offer.id));
      setSuccess(`Offer "${offer.profile}" at ${offer.organisation.name} deleted.`);
    } catch (e) {
      handleError(e);
    } finally {
      setDeleting(false);
      setConfirmId(null);
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Placement Offers</h1>
          <p className="muted">{offers.length} offer(s)</p>
        </div>
        {isAdmin && (
          <Link to="/offers/new" className="btn btn-primary">
            + New offer
          </Link>
        )}
      </div>

      {success && <div className="alert alert-success">{success}</div>}
      {error && <div className="alert alert-error">{error}</div>}

      {loading ? (
        <p className="muted">Loading offers…</p>
      ) : offers.length === 0 ? (
        <div className="card muted">No offers yet.</div>
      ) : (
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>Organisation</th>
                <th>Profile</th>
                <th>Domains</th>
                <th>Specialisations</th>
                <th>Min. grade</th>
                <th>Max. intake</th>
                {isAdmin && <th>Actions</th>}
              </tr>
            </thead>
            <tbody>
              {offers.map((o) => (
                <tr key={o.id}>
                  <td>
                    <strong>{o.organisation.name}</strong>
                  </td>
                  <td>
                    {o.profile}
                    {o.description && <div className="muted small">{o.description}</div>}
                  </td>
                  <td>
                    {o.domains.length === 0 ? (
                      <span className="tag tag-open">All domains</span>
                    ) : (
                      o.domains.map((d) => (
                        <span key={d.id} className="tag">
                          {domainLabel(d)}
                        </span>
                      ))
                    )}
                  </td>
                  <td>
                    {o.specialisations.length === 0 ? (
                      <span className="tag tag-open">All specialisations</span>
                    ) : (
                      o.specialisations.map((s) => (
                        <span key={s.id} className="tag">
                          {s.name}
                        </span>
                      ))
                    )}
                  </td>
                  <td>{o.minimumGrade ?? <span className="muted">No minimum</span>}</td>
                  <td>{o.intake}</td>
                  {isAdmin && (
                    <td className="actions">
                      {confirmId === o.id ? (
                        <>
                          <span className="small">Delete?</span>
                          <button className="btn btn-danger btn-sm" disabled={deleting} onClick={() => handleDelete(o)}>
                            Yes
                          </button>
                          <button className="btn btn-secondary btn-sm" disabled={deleting} onClick={() => setConfirmId(null)}>
                            No
                          </button>
                        </>
                      ) : (
                        <>
                          <Link to={`/offers/${o.id}/edit`} className="btn btn-secondary btn-sm">
                            Edit
                          </Link>
                          <button className="btn btn-danger btn-sm" onClick={() => setConfirmId(o.id)}>
                            Delete
                          </button>
                        </>
                      )}
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
