import { useId } from 'react';

// A label, an input and its error message, wired together for screen readers.
export default function Field({ label, error, multiline = false, ...inputProps }) {
  const id = useId();
  const Tag = multiline ? 'textarea' : 'input';
  return (
    <div className="field">
      <label htmlFor={id}>{label}</label>
      <Tag id={id} aria-invalid={Boolean(error)} aria-describedby={error ? `${id}-error` : undefined} {...inputProps} />
      {error && (
        <p className="field-error" id={`${id}-error`}>
          {error}
        </p>
      )}
    </div>
  );
}
