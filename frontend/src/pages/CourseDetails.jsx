import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../api.js';
import { useAuth } from '../AuthContext.jsx';
import Notice from '../components/Notice.jsx';
import { categoryColor, formatFee } from '../format.js';

export default function CourseDetails() {
  const { id } = useParams();
  const { user } = useAuth();
  const isStudent = user.role === 'STUDENT';

  const [course, setCourse] = useState(null);
  const [enrolled, setEnrolled] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    let cancelled = false;
    setCourse(null);
    setError('');
    setSuccess('');
    (async () => {
      try {
        const data = await api.getCourse(id);
        if (cancelled) return;
        setCourse(data);
        if (isStudent) {
          const status = await api.isEnrolled(user.id, id);
          if (!cancelled) setEnrolled(status.enrolled);
        }
      } catch (err) {
        if (!cancelled) setError(err.message);
      }
    })();
    return () => {
      cancelled = true;
    };
  }, [id, isStudent, user.id]);

  const enroll = async () => {
    setBusy(true);
    setError('');
    setSuccess('');
    try {
      await api.enroll(course.id);
      setEnrolled(true);
      setSuccess(`You are enrolled in ${course.title}.`);
    } catch (err) {
      if (err.status === 409) setEnrolled(true);
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  if (!course) {
    return (
      <>
        <Notice>{error}</Notice>
        {!error && <p className="muted">Loading course…</p>}
        <p>
          <Link to="/courses">Back to courses</Link>
        </p>
      </>
    );
  }

  return (
    <article className="details" style={{ '--cat': categoryColor(course.category) }}>
      <p>
        <Link to="/courses">Back to courses</Link>
      </p>
      <span className="card-category">{course.category}</span>
      <h1>{course.title}</h1>
      <p className="lede">{course.description}</p>

      <dl className="facts">
        <div>
          <dt>Trainer</dt>
          <dd>{course.trainer}</dd>
        </div>
        <div>
          <dt>Duration</dt>
          <dd>{course.duration}</dd>
        </div>
        <div>
          <dt>Fee</dt>
          <dd>{formatFee(course.fee)}</dd>
        </div>
      </dl>

      <Notice type="success">{success}</Notice>
      <Notice>{error}</Notice>

      {isStudent ? (
        enrolled ? (
          <p>
            You are enrolled. <Link to="/my-enrollments">View my enrollments</Link>
          </p>
        ) : (
          <button className="btn btn-primary" onClick={enroll} disabled={busy}>
            {busy ? 'Enrolling…' : 'Enroll in this course'}
          </button>
        )
      ) : (
        <p className="muted">
          Admins manage courses on the <Link to="/admin">Manage courses</Link> page.
        </p>
      )}
    </article>
  );
}
