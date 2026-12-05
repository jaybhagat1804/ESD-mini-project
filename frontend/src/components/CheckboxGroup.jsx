/**
 * Multi-select as a list of checkboxes. Selecting nothing is valid and means "open to all".
 * options: [{ id, label }], selected: array of ids
 */
export default function CheckboxGroup({ name, options, selected, onChange, emptyLabel }) {
  const toggle = (id) =>
    onChange(selected.includes(id) ? selected.filter((s) => s !== id) : [...selected, id]);

  return (
    <div className="checkbox-group">
      <div className="checkbox-group-header">
        <span className="muted small">
          {selected.length === 0 ? emptyLabel : `${selected.length} selected`}
        </span>
        <span className="checkbox-group-actions">
          <button type="button" className="link-btn" onClick={() => onChange(options.map((o) => o.id))}>
            Select all
          </button>
          <button type="button" className="link-btn" onClick={() => onChange([])}>
            Clear
          </button>
        </span>
      </div>
      <div className="checkbox-list">
        {options.map((o) => (
          <label key={o.id} className="checkbox-item">
            <input
              type="checkbox"
              name={name}
              checked={selected.includes(o.id)}
              onChange={() => toggle(o.id)}
            />
            {o.label}
          </label>
        ))}
      </div>
    </div>
  );
}
