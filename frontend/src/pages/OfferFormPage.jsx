import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import * as offerApi from '../api/offerApi.js';
import CheckboxGroup from '../components/CheckboxGroup.jsx';
import { useAuth } from '../context/AuthContext.jsx';

const EMPTY_FORM = {
  organisationId: '',
  profile: '',
  description: '',
  intake: '',
  hasMinimumGrade: false,
  minimumGrade: '',
  domainIds: [],
  specialisationIds: [],
};

/** Client-side checks mirroring the backend rules (the backend validates again). */
function validate(form) {
  const errors = {};
  if (!form.organisationId) errors.organisationId = 'Organisation is required';
  if (!form.profile.trim()) errors.profile = 'Profile is required';
  else if (form.profile.trim().length > 100) errors.profile = 'Profile must be at most 100 characters';
  if (form.description.length > 1000) errors.description = 'Description must be at most 1000 characters';

  const intake = Number(form.intake);
  if (form.intake === '') errors.intake = 'Maximum intake is required';
  else if (!Number.isInteger(intake) || intake < 1 || intake > 1000)
    errors.intake = 'Maximum intake must be a whole number between 1 and 1000';

  if (form.hasMinimumGrade) {
    const grade = Number(form.minimumGrade);
    if (form.minimumGrade === '') errors.minimumGrade = 'Enter a minimum grade or untick the option';
    else if (Number.isNaN(grade) || grade < 0 || grade > 10)
      errors.minimumGrade = 'Minimum grade must be between 0 and 10';
    else if (!/^\d{1,2}(\.\d{1,2})?$/.test(form.minimumGrade))
      errors.minimumGrade = 'Minimum grade can have at most 2 decimal places';
  }
  return errors;
}

function toRequest(form) {
  return {
    organisationId: Number(form.organisationId),
    profile: form.profile.trim(),
    description: form.description.trim() || null,
    intake: Number(form.intake),
    minimumGrade: form.hasMinimumGrade ? Number(form.minimumGrade) : null,
    domainIds: form.domainIds,
    specialisationIds: form.specialisationIds,
  };
}

function fromOffer(offer) {
  return {
    organisationId: String(offer.organisation.id),
    profile: offer.profile,
    description: offer.description ?? '',
    intake: String(offer.intake),
    hasMinimumGrade: offer.minimumGrade != null,
    minimumGrade: offer.minimumGrade != null ? String(offer.minimumGrade) : '',
    domainIds: offer.domains.map((d) => d.id),
    specialisationIds: offer.specialisations.map((s) => s.id),
  };
}

export default function OfferFormPage() {
  const { id } = useParams();
  const isEdit = Boolean(id);
  const navigate = useNavigate();
  const { refresh } = useAuth();

  const [form, setForm] = useState(EMPTY_FORM);
  const [lookups, setLookups] = useState({ organisations: [], domains: [], specialisations: [] });
  const [fieldErrors, setFieldErrors] = useState({});
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(true);
  const [loadFailed, setLoadFailed] = useState(false);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    (async () => {
      try {
        const [organisations, domains, specialisations, offer] = await Promise.all([
          offerApi.getOrganisations(),
          offerApi.getDomains(),
          offerApi.getSpecialisations(),
          isEdit ? offerApi.getOffer(id) : Promise.resolve(null),
        ]);
        setLookups({ organisations, domains, specialisations });
        if (offer) setForm(fromOffer(offer));
      } catch (e) {
        if (e.status === 401) refresh();
        setError(e.message);
        setLoadFailed(true);
      } finally {
        setLoading(false);
      }
    })();
  }, [id, isEdit, refresh]);

  const set = (field) => (value) => {
    setForm((f) => ({ ...f, [field]: value }));
    setFieldErrors((fe) => ({ ...fe, [field]: undefined }));
  };
  const onInput = (field) => (e) => set(field)(e.target.value);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);

    const errors = validate(form);
    setFieldErrors(errors);
    if (Object.keys(errors).length > 0) return;

    setSaving(true);
    try {
      const saved = isEdit
        ? await offerApi.updateOffer(id, toRequest(form))
        : await offerApi.createOffer(toRequest(form));
      navigate('/offers', {
        state: { success: `Offer "${saved.profile}" at ${saved.organisation.name} ${isEdit ? 'updated' : 'created'}.` },
      });
    } catch (e) {
      if (e.status === 401) refresh();
      setFieldErrors(e.fieldErrors || {});
      setError(e.message);
    } finally {
      setSaving(false);
    }
  };

  if (loading) return <p className="muted">Loading…</p>;

  if (loadFailed) {
    return (
      <div className="card">
        <div className="alert alert-error">{error}</div>
        <Link to="/offers">Back to offers</Link>
      </div>
    );
  }

  const fieldError = (name) => fieldErrors[name] && <div className="field-error">{fieldErrors[name]}</div>;

  return (
    <div className="card form-card">
      <h1>{isEdit ? 'Edit offer' : 'New placement offer'}</h1>
      <p className="muted small">
        Leave domains / specialisations empty to accept everyone; untick minimum grade for no grade criteria.
      </p>

      {error && <div className="alert alert-error">{error}</div>}

      <form onSubmit={handleSubmit} noValidate>
        <div className="form-row">
          <label htmlFor="organisationId">Organisation *</label>
          <select id="organisationId" value={form.organisationId} onChange={onInput('organisationId')}>
            <option value="">-- Select organisation --</option>
            {lookups.organisations.map((o) => (
              <option key={o.id} value={o.id}>
                {o.name}
              </option>
            ))}
          </select>
          {fieldError('organisationId')}
        </div>

        <div className="form-row">
          <label htmlFor="profile">Profile *</label>
          <input id="profile" value={form.profile} onChange={onInput('profile')} placeholder="e.g. Software Engineer" />
          {fieldError('profile')}
        </div>

        <div className="form-row">
          <label htmlFor="description">Description</label>
          <textarea id="description" rows={3} value={form.description} onChange={onInput('description')} />
          {fieldError('description')}
        </div>

        <div className="form-grid">
          <div className="form-row">
            <label htmlFor="intake">Maximum intake *</label>
            <input id="intake" type="number" min="1" max="1000" value={form.intake} onChange={onInput('intake')} />
            {fieldError('intake')}
          </div>

          <div className="form-row">
            <label className="checkbox-item">
              <input
                type="checkbox"
                checked={form.hasMinimumGrade}
                onChange={(e) => set('hasMinimumGrade')(e.target.checked)}
              />
              Minimum grade (CGPA)
            </label>
            <input
              id="minimumGrade"
              type="number"
              step="0.01"
              min="0"
              max="10"
              value={form.minimumGrade}
              onChange={onInput('minimumGrade')}
              disabled={!form.hasMinimumGrade}
              placeholder={form.hasMinimumGrade ? 'e.g. 7.5' : 'No minimum grade'}
            />
            {fieldError('minimumGrade')}
          </div>
        </div>

        <div className="form-row">
          <label>Domains</label>
          <CheckboxGroup
            name="domains"
            options={lookups.domains.map((d) => ({ id: d.id, label: `${d.program} (${d.batch})` }))}
            selected={form.domainIds}
            onChange={set('domainIds')}
            emptyLabel="None selected – open to all domains"
          />
          {fieldError('domainIds')}
        </div>

        <div className="form-row">
          <label>Specialisations</label>
          <CheckboxGroup
            name="specialisations"
            options={lookups.specialisations.map((s) => ({ id: s.id, label: s.name }))}
            selected={form.specialisationIds}
            onChange={set('specialisationIds')}
            emptyLabel="None selected – open to all specialisations"
          />
          {fieldError('specialisationIds')}
        </div>

        <div className="form-actions">
          <Link to="/offers" className="btn btn-secondary">
            Cancel
          </Link>
          <button type="submit" className="btn btn-primary" disabled={saving}>
            {saving ? 'Saving…' : isEdit ? 'Save changes' : 'Create offer'}
          </button>
        </div>
      </form>
    </div>
  );
}
