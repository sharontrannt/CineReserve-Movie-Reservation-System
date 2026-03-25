// Call in every page to set up navbar
function setupNavbar() {
    const nav = document.getElementById('navbar-user');
    if (!nav) return;

    if (isLoggedIn()) {
        const user = getUser();
        const isAdm = user.role === 'ROLE_ADMIN';
        nav.innerHTML = `
            <div class="user-badge">
                <span>${user.username}</span>
                <span class="role ${isAdm ? 'admin' : ''}">${isAdm ? 'Admin' : 'User'}</span>
            </div>
            ${isAdm ? '<a href="/admin/" class="btn btn-gold btn-sm">Admin Panel</a>' : ''}
            <a href="/my-reservations.html" class="btn btn-secondary btn-sm">My Tickets</a>
            <button class="btn btn-logout btn-sm" onclick="logout()">Logout</button>
        `;
    } else {
        nav.innerHTML = `
            <a href="/login.html" class="btn btn-secondary btn-sm">Login</a>
            <a href="/register.html" class="btn btn-primary btn-sm">Sign Up</a>
        `;
    }
}

function logout() {
    clearAuth();
    window.location.href = '/movies.html';
}

function requireAuth() {
    if (!isLoggedIn()) {
        window.location.href = '/login.html?redirect=' + encodeURIComponent(window.location.href);
        return false;
    }
    return true;
}

function requireAdmin() {
    if (!isLoggedIn() || !isAdmin()) {
        window.location.href = '/movies.html';
        return false;
    }
    return true;
}

function formatDate(isoStr) {
    if (!isoStr) return '-';
    const d = new Date(isoStr);
    return d.toLocaleDateString('en-US', { weekday: 'short', year: 'numeric', month: 'short', day: 'numeric' });
}

function formatTime(isoStr) {
    if (!isoStr) return '-';
    const d = new Date(isoStr);
    return d.toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' });
}

function formatDateTime(isoStr) {
    if (!isoStr) return '-';
    const d = new Date(isoStr);
    return d.toLocaleDateString('en-US', { month: 'short', day: 'numeric' }) + ' at ' +
           d.toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' });
}

function formatCurrency(amount) {
    if (amount == null) return '$0.00';
    return '$' + parseFloat(amount).toFixed(2);
}

function showAlert(container, message, type = 'error') {
    const el = document.getElementById(container);
    if (!el) return;
    el.innerHTML = `<div class="alert alert-${type}">${message}</div>`;
    el.style.display = 'block';
    setTimeout(() => { if (el) el.innerHTML = ''; }, 5000);
}

function getDateString(daysOffset = 0) {
    const d = new Date();
    d.setDate(d.getDate() + daysOffset);
    return d.toISOString().split('T')[0];
}
