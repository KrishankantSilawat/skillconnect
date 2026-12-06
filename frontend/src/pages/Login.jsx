import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { api } from '../api.js';
import { useAuth } from '../AuthContext.jsx';
import Field from '../components/Field.jsx';
import Notice from '../components/Notice.jsx';

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export default function Login() {
  const { signIn } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [values, setValues] = useState({ email: '', password: '' });
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [busy, setBusy] = useState(false);

  const change = (e) => setValues({ ...values, [e.target.name]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    const found = {};
    if (!EMAIL_PATTERN.test(values.email.trim())) found.email = 'Enter a valid email address';
    if (!values.password) found.password = 'Enter your password';
    setErrors(found);
    if (Object.keys(found).length) return;

    setBusy(true);
    setServerError('');
    try {
      const session = await api.login(values.email.trim(), values.password);
      signIn(session);
      const fallback = session.role === 'ADMIN' ? '/admin' : '/courses';
      navigate(location.state?.from || fallback, { replace: true });
    } catch (err) {
      setServerError(err.message);
    } finally {
      setBusy(false);
    }
  };

  return (
    <section className="auth">
      <h1>Log in</h1>
      <p className="lede">Pick up where you left off.</p>
      <form onSubmit={submit} noValidate>
        <Notice>{serverError}</Notice>
        <Field label="Email" name="email" type="email" autoComplete="email" value={values.email} onChange={change} error={errors.email} />
        <Field label="Password" name="password" type="password" autoComplete="current-password" value={values.password} onChange={change} error={errors.password} />
        <button className="btn btn-primary btn-block" disabled={busy}>
          {busy ? 'Logging in…' : 'Log in'}
        </button>
      </form>
      <p className="auth-alt">
        New here? <Link to="/register">Create an account</Link>
      </p>
    </section>
  );
}
