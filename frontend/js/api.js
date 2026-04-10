// ============================================================
// api.js – Central API configuration and HTTP helpers
// All fetch calls go through these functions to ensure
// consistent headers (Authorization JWT) and error handling.
// ============================================================

const API_BASE = 'http://localhost:8080/api';

/**
 * Build headers for every request.
 * Adds Authorization: Bearer <token> if user is logged in.
 */
function getHeaders() {
  const headers = { 'Content-Type': 'application/json' };
  const token = localStorage.getItem('token');
  if (token) headers['Authorization'] = `Bearer ${token}`;
  return headers;
}

/**
 * Generic GET request.
 */
async function apiGet(path) {
  const res = await fetch(`${API_BASE}${path}`, {
    method: 'GET',
    headers: getHeaders()
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({ error: 'Request failed' }));
    throw new Error(err.error || `HTTP ${res.status}`);
  }
  return res.json();
}

/**
 * Generic POST request.
 */
async function apiPost(path, body) {
  const res = await fetch(`${API_BASE}${path}`, {
    method: 'POST',
    headers: getHeaders(),
    body: JSON.stringify(body)
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({ error: 'Request failed' }));
    throw new Error(err.error || `HTTP ${res.status}`);
  }
  return res.json();
}

/**
 * Generic PUT request.
 */
async function apiPut(path, body) {
  const res = await fetch(`${API_BASE}${path}`, {
    method: 'PUT',
    headers: getHeaders(),
    body: JSON.stringify(body)
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({ error: 'Request failed' }));
    throw new Error(err.error || `HTTP ${res.status}`);
  }
  return res.json();
}

/**
 * Generic DELETE request.
 */
async function apiDelete(path) {
  const res = await fetch(`${API_BASE}${path}`, {
    method: 'DELETE',
    headers: getHeaders()
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({ error: 'Request failed' }));
    throw new Error(err.error || `HTTP ${res.status}`);
  }
  return res.json();
}

// ── Convenience wrappers ─────────────────────────────────

// Auth
const AuthAPI = {
  register: (data) => apiPost('/auth/register', data),
  login:    (data) => apiPost('/auth/login', data)
};

// Books
const BooksAPI = {
  getAll:      ()         => apiGet('/books'),
  getById:     (id)       => apiGet(`/books/${id}`),
  search:      (query)    => apiGet(`/books/search?query=${encodeURIComponent(query)}`),
  getByCategory: (cat)   => apiGet(`/books?category=${encodeURIComponent(cat)}`)
};

// Cart
const CartAPI = {
  get:    ()                         => apiGet('/cart'),
  add:    (bookId, quantity)         => apiPost('/cart/add', { bookId, quantity }),
  update: (bookId, quantity)         => apiPut('/cart/update', { bookId, quantity }),
  remove: (bookId)                   => apiDelete(`/cart/remove?bookId=${bookId}`)
};

// Orders
const OrdersAPI = {
  create:    (data) => apiPost('/orders/create', data),
  getByUser: ()     => apiGet('/orders')
};

// Payment
const PaymentAPI = {
  createRazorpayOrder: (orderId) => apiPost('/payment/create-order', { orderId }),
  verify:              (data)    => apiPost('/payment/verify', data)
};
