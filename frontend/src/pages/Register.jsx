import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api } from '../api.js';
import { useAuth } from '../AuthContext.jsx';
import Field from '../components/Field.jsx';
import Notice from '../components/Notice.jsx';

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export default function Register() {
  const { signIn } = useAuth();
  const navigate = useNavigate();
  const [values, setValues] = useState({ name: '', email: '', password: '', confirm: '' });
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [busy, setBusy] = useState(false);

  const change = (e) => setValues({ ...values, [e.target.name]: e.target.value });

  const validate = () => {
    const found = {};
    if (values.name.trim().length < 2) found.name = 'Enter your name (at least 2 characters)';
    if (!EMAIL_PATTERN.test(values.email.trim())) found.email = 'Enter a valid email address';
    if (values.password.length < 6) found.password = 'Password must be at least 6 characters';
    if (values.confirm !== values.password) found.confirm = 'Passwords do not match';
    return found;
  };

  const submit = async (e) => {
    e.preventDefault();
    const found = validate();
    setErrors(found);
    if (Object.keys(found).length) return;

    setBusy(true);
    setServerError('');
    try {
      const session = await api.register(values.name.trim(), values.email.trim(), values.password);
      signIn(session);
      navigate('/courses', { replace: true });
    } catch (err) {
      setServerError(err.message);
      setErrors(err.fieldErrors || {});
    } finally {
      setBusy(false);
    }
  };

  return (
    <section className="auth">
      <h1>Create your account</h1>
      <p className="lede">Browse courses and enroll in a few clicks.</p>
      <form onSubmit={submit} noValidate>
        <Notice>{serverError}</Notice>
        <Field label="Full name" name="name" autoComplete="name" value={values.name} onChange={change} error={errors.name} />
        <Field label="Email" name="email" type="email" autoComplete="email" value={values.email} onChange={change} error={errors.email} />
        <Field label="Password" name="password" type="password" autoComplete="new-password" value={values.password} onChange={change} error={errors.password} />
        <Field label="Confirm password" name="confirm" type="password" autoComplete="new-password" value={values.confirm} onChange={change} error={errors.confirm} />
        <button className="btn btn-primary btn-block" disabled={busy}>
          {busy ? 'Creating account…' : 'Create account'}
        </button>
      </form>
      <p className="auth-alt">
        Already registered? <Link to="/login">Log in</Link>
      </p>
    </section>
  );
}
