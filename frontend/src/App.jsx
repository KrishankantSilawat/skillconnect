import { Link, Navigate, Route, Routes } from 'react-router-dom';
import NavBar from './components/NavBar.jsx';
import ProtectedRoute from './components/ProtectedRoute.jsx';
import Login from './pages/Login.jsx';
import Register from './pages/Register.jsx';
import Courses from './pages/Courses.jsx';
import CourseDetails from './pages/CourseDetails.jsx';
import MyEnrollments from './pages/MyEnrollments.jsx';
import AdminCourses from './pages/AdminCourses.jsx';

export default function App() {
  return (
    <>
      <NavBar />
      <main className="page">
        <Routes>
          <Route path="/" element={<Navigate to="/courses" replace />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/courses" element={<ProtectedRoute><Courses /></ProtectedRoute>} />
          <Route path="/courses/:id" element={<ProtectedRoute><CourseDetails /></ProtectedRoute>} />
          <Route path="/my-enrollments" element={<ProtectedRoute role="STUDENT"><MyEnrollments /></ProtectedRoute>} />
          <Route path="/admin" element={<ProtectedRoute role="ADMIN"><AdminCourses /></ProtectedRoute>} />
          <Route
            path="*"
            element={
              <section className="empty">
                <h1>Page not found</h1>
                <p>
                  <Link to="/courses">Go to the course list</Link>
                </p>
              </section>
            }
          />
        </Routes>
      </main>
    </>
  );
}
