import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api.js';
import Notice from '../components/Notice.jsx';
import { categoryColor, formatFee } from '../format.js';

export default function Courses() {
  const [query, setQuery] = useState('');
  const [courses, setCourses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Wait 300 ms after typing stops, then search by title or category.
  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    const timer = setTimeout(async () => {
      try {
        const data = await api.listCourses(query.trim());
        if (!cancelled) {
          setCourses(data);
          setError('');
        }
      } catch (err) {
        if (!cancelled) setError(err.message);
      } finally {
        if (!cancelled) setLoading(false);
      }
    }, 300);
    return () => {
      cancelled = true;
      clearTimeout(timer);
    };
  }, [query]);

  return (
    <>
      <div className="page-head">
        <h1>Courses</h1>
        <div className="search">
          <label htmlFor="search">Search by name or category</label>
          <input id="search" type="search" placeholder="Try “Java” or “Frontend”" value={query} onChange={(e) => setQuery(e.target.value)} />
        </div>
      </div>

      <Notice>{error}</Notice>
      {loading && !courses.length && <p className="muted">Loading courses…</p>}

      {!loading && !error && courses.length === 0 && (
        <section className="empty">
          <h2>No courses found</h2>
          <p>{query ? `Nothing matches “${query}”. Try a different name or category.` : 'No courses have been added yet.'}</p>
        </section>
      )}

      <ul className="grid">
        {courses.map((course) => (
          <li key={course.id}>
            <Link to={`/courses/${course.id}`} className="card" style={{ '--cat': categoryColor(course.category) }}>
              <span className="card-category">{course.category}</span>
              <h2>{course.title}</h2>
              <p className="card-trainer">with {course.trainer}</p>
              <div className="card-foot">
                <span>{course.duration}</span>
                <strong className="fee">{formatFee(course.fee)}</strong>
              </div>
            </Link>
          </li>
        ))}
      </ul>
    </>
  );
}
