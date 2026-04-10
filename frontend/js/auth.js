// ============================================================
// auth.js – Session management helpers
// Handles storing/retrieving user from localStorage,
// rendering the navbar state, and redirecting when needed.
// ============================================================

/**
 * Get the current logged-in user from localStorage.
 * Returns null if not logged in.
 */
function getCurrentUser() {
  const user = localStorage.getItem('user');
  return user ? JSON.parse(user) : null;
}

/**
 * Save user session to localStorage after login/register.
 */
function saveSession(data) {
  localStorage.setItem('token', data.token);
  localStorage.setItem('user', JSON.stringify({
    id: data.userId,
    name: data.name,
    email: data.email
  }));
}

/**
 * Clear session (logout).
 */
function logout() {
  localStorage.removeItem('token');
  localStorage.removeItem('user');
  window.location.href = 'login.html';
}

/**
 * Redirect to login if user is not authenticated.
 * Call this at the top of protected pages.
 */
function requireAuth() {
  if (!getCurrentUser()) {
    window.location.href = 'login.html';
    return false;
  }
  return true;
}

/**
 * Render the navigation bar based on auth state.
 * Injects into element with id="navbar".
 */
function renderNavbar() {
  const navEl = document.getElementById('navbar');
  if (!navEl) return;

  const user = getCurrentUser();

  navEl.innerHTML = `
    <nav class="navbar">
      <a href="index.html" class="brand">Curious<span>Fool</span></a>
      <div class="nav-links">
        <a href="books.html" class="hide-mobile">Books</a>
        ${user ? `
          <span id="userGreeting">Hi, ${user.name.split(' ')[0]}</span>
          <a href="orders.html" class="hide-mobile">Orders</a>
          <a href="cart.html" class="nav-cart" title="Cart">
            🛒 <span class="cart-badge" id="cartBadge">0</span>
          </a>
          <button class="btn-nav-logout" onclick="logout()">Logout</button>
        ` : `
          <a href="login.html">Login</a>
          <a href="register.html"><button class="btn btn-primary btn-sm">Register</button></a>
        `}
      </div>
    </nav>
  `;

  // Update cart badge count if user is logged in
  if (user) updateCartBadge();
}

/**
 * Fetch cart item count and update the badge in navbar.
 */
async function updateCartBadge() {
  try {
    const data = await CartAPI.get();
    const badge = document.getElementById('cartBadge');

    if (badge && data.items) {
      const count = data.items.reduce((sum, item) => sum + item.quantity, 0);
      badge.textContent = count;
      badge.style.display = count > 0 ? 'flex' : 'none';
    }
  } catch (e) {
    // silent fail
  }
}
// ── Toast Notification System ─────────────────────────────

/**
 * Show a toast notification at the bottom-right of the screen.
 * @param {string} message - Message to display
 * @param {'success'|'error'|'info'} type - Visual style
 */
function showToast(message, type = 'info') {
  let container = document.getElementById('toastContainer');
  if (!container) {
    container = document.createElement('div');
    container.id = 'toastContainer';
    container.className = 'toast-container';
    document.body.appendChild(container);
  }

  const toast = document.createElement('div');
  toast.className = `toast ${type}`;
  toast.textContent = message;
  container.appendChild(toast);

  // Auto-remove after 3.5 seconds
  setTimeout(() => {
    toast.style.opacity = '0';
    toast.style.transition = 'opacity 0.3s';
    setTimeout(() => toast.remove(), 300);
  }, 3500);
}

/**
 * Format price as Indian Rupees string.
 */
function formatPrice(amount) {
  return '₹' + Number(amount).toLocaleString('en-IN', { minimumFractionDigits: 2 });
}

/**
 * Format a date string for display.
 */
function formatDate(dateStr) {
  return new Date(dateStr).toLocaleDateString('en-IN', {
    day: 'numeric', month: 'short', year: 'numeric',
    hour: '2-digit', minute: '2-digit'
  });
}

// Render navbar on every page load
document.addEventListener('DOMContentLoaded', renderNavbar);
