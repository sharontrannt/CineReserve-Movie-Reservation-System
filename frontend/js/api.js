const API_BASE = '/api';

function getToken() {
    return localStorage.getItem('token');
}

function getUser() {
    const u = localStorage.getItem('user');
    return u ? JSON.parse(u) : null;
}

function setAuth(data) {
    localStorage.setItem('token', data.token);
    localStorage.setItem('user', JSON.stringify({
        id: data.userId, username: data.username,
        email: data.email, role: data.role
    }));
}

function clearAuth() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
}

function isLoggedIn() {
    return !!getToken();
}

function isAdmin() {
    const u = getUser();
    return u && u.role === 'ROLE_ADMIN';
}

async function request(method, path, body = null) {
    const headers = { 'Content-Type': 'application/json' };
    const token = getToken();
    if (token) headers['Authorization'] = 'Bearer ' + token;

    const opts = { method, headers };
    if (body) opts.body = JSON.stringify(body);

    const res = await fetch(API_BASE + path, opts);
    if (res.status === 204) return null;
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || JSON.stringify(data));
    return data;
}

const api = {
    // Auth
    login: (data) => request('POST', '/auth/login', data),
    register: (data) => request('POST', '/auth/register', data),

    // Movies
    getMovies: () => request('GET', '/movies'),
    getMovie: (id) => request('GET', '/movies/' + id),
    createMovie: (data) => request('POST', '/movies', data),
    updateMovie: (id, data) => request('PUT', '/movies/' + id, data),
    deleteMovie: (id) => request('DELETE', '/movies/' + id),

    // Theaters
    getTheaters: () => request('GET', '/theaters'),
    createTheater: (data) => request('POST', '/theaters', data),
    deleteTheater: (id) => request('DELETE', '/theaters/' + id),

    // Showtimes
    getShowtimes: (date, movieId) => {
        let url = '/showtimes?date=' + date;
        if (movieId) url += '&movieId=' + movieId;
        return request('GET', url);
    },
    getShowtime: (id) => request('GET', '/showtimes/' + id),
    getShowtimeSeats: (id) => request('GET', '/showtimes/' + id + '/seats'),
    getMovieShowtimes: (movieId) => request('GET', '/showtimes/movie/' + movieId),
    createShowtime: (data) => request('POST', '/showtimes', data),
    updateShowtime: (id, data) => request('PUT', '/showtimes/' + id, data),
    deleteShowtime: (id) => request('DELETE', '/showtimes/' + id),

    // Reservations
    createReservation: (data) => request('POST', '/reservations', data),
    getMyReservations: () => request('GET', '/reservations/my'),
    cancelReservation: (id) => request('DELETE', '/reservations/' + id),

    // Showtimes (extra)
    getShowtimesByMovie: (movieId) => request('GET', '/showtimes/movie/' + movieId),

    // Admin
    adminGetReservations: () => request('GET', '/admin/reservations'),
    adminGetReport: () => request('GET', '/admin/reports'),
    adminGetUsers: () => request('GET', '/admin/users'),
    adminPromoteUser: (id) => request('PUT', '/admin/users/' + id + '/promote'),

    // Admin aliases used by admin panel pages
    getAllReservations: () => request('GET', '/admin/reservations'),
    getAdminReport: () => request('GET', '/admin/reports'),
    getAllUsers: () => request('GET', '/admin/users'),
    promoteUser: (id) => request('PUT', '/admin/users/' + id + '/promote'),
};
