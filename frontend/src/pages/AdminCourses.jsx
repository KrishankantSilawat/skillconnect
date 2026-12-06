import { useEffect, useRef, useState } from 'react';
import { api } from '../api.js';
import Field from '../components/Field.jsx';
import Notice from '../components/Notice.jsx';
import { formatFee } from '../format.js';

const EMPTY = { title: '', category: '', description: '', duration: '', trainer: '', fee: '' };

function validate(v) {
  const e = {};
  if (!v.title.trim()) e.title = 'Enter a course title';
  if (!v.category.trim()) e.category = 'Enter a category';
  if (!v.description.trim()) e.description = 'Enter a description';
  if (!v.duration.trim()) e.duration = 'Enter the duration, for example 6 weeks';
  if (!v.trainer.trim()) e.trainer = 'Enter the trainer’s name';
  if (v.fee === '' || Number.isNaN(Number(v.fee)) || Number(v.fee) < 0) e.fee = 'Enter a fee of 0 or more';
  return e;
}

export default function AdminCourses() {
  const [courses, setCourses] = useState([]);
  const [values, setValues] = useState(EMPTY);
  const [editingId, setEditingId] = useState(null);
  const [errors, setErrors] = useState({});
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [busy, setBusy] = useState(false);
  const formRef = useRef(null);

  const load = () =>
    api
      .listCourses()
      .then(setCourses)
      .catch((err) => setError(err.message));

  useEffect(() => {
    load();
  }, []);

  const change = (e) => setValues({ ...values, [e.target.name]: e.target.value });

  const reset = () => {
    setValues(EMPTY);
    setEditingId(null);
    setErrors({});
  };

  const startEdit = (course) => {
    setEditingId(course.id);
    setValues({
      title: course.title,
      category: course.category,
      description: course.description,
      duration: course.duration,
      trainer: course.trainer,
      fee: String(course.fee),
    });
    setErrors({});
    setError('');
    setSuccess('');
    formRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  const submit = async (e) => {
    e.preventDefault();
    const found = validate(values);
    setErrors(found);
    if (Object.keys(found).length) return;

    const payload = { ...values, fee: Number(values.fee) };
    setBusy(true);
    setError('');
    setSuccess('');
    try {
      if (editingId) {
        await api.updateCourse(editingId, payload);
        setSuccess('Course updated.');
      } else {
        await api.createCourse(payload);
        setSuccess('Course added.');
      }
      reset();
      await load();
    } catch (err) {
      setError(err.message);
      setErrors(err.fieldErrors || {});
    } finally {
      setBusy(false);
    }
  };

  const remove = async (course) => {
    if (!window.confirm(`Delete “${course.title}”? This cannot be undone.`)) return;
    setError('');
    setSuccess('');
    try {
      await api.deleteCourse(course.id);
      if (editingId === course.id) reset();
      setSuccess('Course deleted.');
      await load();
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <>
      <div className="page-head">
        <h1>Manage courses</h1>
      </div>

      <Notice type="success">{success}</Notice>
      <Notice>{error}</Notice>

      <section className="panel" ref={formRef}>
        <h2>{editingId ? 'Update course' : 'Add a course'}</h2>
        <form onSubmit={submit} noValidate className="form-grid">
          <Field label="Title" name="title" value={values.title} onChange={change} error={errors.title} />
          <Field label="Category" name="category" value={values.category} onChange={change} error={errors.category} />
          <Field label="Trainer" name="trainer" value={values.trainer} onChange={change} error={errors.trainer} />
          <Field label="Duration" name="duration" placeholder="6 weeks" value={values.duration} onChange={change} error={errors.duration} />
          <Field label="Fee (₹)" name="fee" type="number" min="0" step="1" value={values.fee} onChange={change} error={errors.fee} />
          <div className="span-2">
            <Field label="Description" name="description" multiline rows="3" value={values.description} onChange={change} error={errors.description} />
          </div>
          <div className="form-actions span-2">
            <button className="btn btn-primary" disabled={busy}>
              {busy ? 'Saving…' : editingId ? 'Save changes' : 'Add course'}
            </button>
            {editingId && (
              <button type="button" className="btn btn-quiet" onClick={reset}>
                Cancel
              </button>
            )}
          </div>
        </form>
      </section>

      <h2 className="section-title">All courses ({courses.length})</h2>
      {courses.length === 0 ? (
        <section className="empty">
          <p>No courses yet. Add the first one above.</p>
        </section>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Title</th>
                <th>Category</th>
                <th>Trainer</th>
                <th>Duration</th>
                <th>Fee</th>
                <th>
                  <span className="sr-only">Actions</span>
                </th>
              </tr>
            </thead>
            <tbody>
              {courses.map((c) => (
                <tr key={c.id}>
                  <td>{c.title}</td>
                  <td>{c.category}</td>
                  <td>{c.trainer}</td>
                  <td>{c.duration}</td>
                  <td>{formatFee(c.fee)}</td>
                  <td className="row-actions">
                    <button className="btn btn-small" onClick={() => startEdit(c)}>
                      Edit
                    </button>
                    <button className="btn btn-small btn-danger" onClick={() => remove(c)}>
                      Delete
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  );
}
