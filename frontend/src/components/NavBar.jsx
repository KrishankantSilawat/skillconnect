import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../AuthContext.jsx';

export default function NavBar() {
  const { user, signOut } = useAuth();
  const navigate = useNavigate();

  const logout = () => {
    signOut();
    navigate('/login');
  };

  return (
    <header className="nav">
      <div className="nav-inner">
        <Link to="/" className="brand">
          SkillConnect
        </Link>
        <nav aria-label="Main">
          {user && <NavLink to="/courses">Courses</NavLink>}
          {user?.role === 'STUDENT' && <NavLink to="/my-enrollments">My enrollments</NavLink>}
          {user?.role === 'ADMIN' && <NavLink to="/admin">Manage courses</NavLink>}
        </nav>
        <div className="nav-user">
          {user ? (
            <>
              <span className="nav-name">{user.name}</span>
              <button className="btn btn-quiet" onClick={logout}>
                Log out
              </button>
            </>
          ) : (
            <>
              <NavLink to="/login">Log in</NavLink>
              <Link className="btn btn-primary" to="/register">
                Create account
              </Link>
            </>
          )}
        </div>
      </div>
    </header>
  );
}
