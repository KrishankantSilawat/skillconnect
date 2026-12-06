import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api.js';
import { useAuth } from '../AuthContext.jsx';
import Notice from '../components/Notice.jsx';
import { formatDate } from '../format.js';

export default function MyEnrollments() {
  const { user } = useAuth();
  const [items, setItems] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api
      .myEnrollments(user.id)
      .then(setItems)
      .catch((err) => setError(err.message));
  }, [user.id]);

  return (
    <>
      <div className="page-head">
        <h1>My enrollments</h1>
      </div>
      <Notice>{error}</Notice>
      {!items && !error && <p className="muted">Loading your enrollments…</p>}

      {items && items.length === 0 && (
        <section className="empty">
          <h2>You have not enrolled in any course yet</h2>
          <p>
            <Link to="/courses">Browse courses</Link> and pick one to get started.
          </p>
        </section>
      )}

      {items && items.length > 0 && (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Course</th>
                <th>Enrolled on</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {items.map((item) => (
                <tr key={item.id}>
                  <td>
                    <Link to={`/courses/${item.courseId}`}>{item.courseTitle}</Link>
                  </td>
                  <td>{formatDate(item.enrollmentDate)}</td>
                  <td>
                    <span className="badge">{item.status}</span>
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
