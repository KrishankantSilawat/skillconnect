const SESSION_KEY = 'skillconnect.session';

export function loadSession() {
  try {
    return JSON.parse(localStorage.getItem(SESSION_KEY));
  } catch {
    return null;
  }
}

export function saveSession(session) {
  localStorage.setItem(SESSION_KEY, JSON.stringify(session));
}

export function clearSession() {
  localStorage.removeItem(SESSION_KEY);
}

export class ApiError extends Error {
  constructor(message, status, fieldErrors = {}) {
    super(message);
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

async function request(path, { method = 'GET', body } = {}) {
  const session = loadSession();
  const headers = {};
  if (body) headers['Content-Type'] = 'application/json';
  if (session?.token) headers.Authorization = `Bearer ${session.token}`;

  let res;
  try {
    res = await fetch(path, { method, headers, body: body ? JSON.stringify(body) : undefined });
  } catch {
    throw new ApiError('Cannot reach the server. Check that the backend services are running.', 0);
  }
  if (res.status === 204) return null;

  const data = await res.json().catch(() => null);
  if (!res.ok) {
    // A 401 while logged in means the token expired.
    if (res.status === 401 && session) {
      clearSession();
      window.dispatchEvent(new Event('skillconnect:logout'));
    }
    throw new ApiError(data?.message || 'Something went wrong. Please try again.', res.status, data?.errors);
  }
  return data;
}

export const api = {
  login: (email, password) => request('/api/auth/login', { method: 'POST', body: { email, password } }),
  register: (name, email, password) => request('/api/auth/register', { method: 'POST', body: { name, email, password } }),

  listCourses: (search = '') => request(`/api/courses${search ? `?search=${encodeURIComponent(search)}` : ''}`),
  getCourse: (id) => request(`/api/courses/${id}`),
  createCourse: (course) => request('/api/courses', { method: 'POST', body: course }),
  updateCourse: (id, course) => request(`/api/courses/${id}`, { method: 'PUT', body: course }),
  deleteCourse: (id) => request(`/api/courses/${id}`, { method: 'DELETE' }),

  enroll: (courseId) => request('/api/enrollments', { method: 'POST', body: { courseId } }),
  myEnrollments: (studentId) => request(`/api/enrollments/student/${studentId}`),
  isEnrolled: (studentId, courseId) => request(`/api/enrollments/student/${studentId}/course/${courseId}`),
};
