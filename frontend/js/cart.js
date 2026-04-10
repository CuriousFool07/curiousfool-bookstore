// ============================================================
// cart.js – Cart page: render items, update quantity, remove
// ============================================================

let cartData = { items: [], total: 0 };

/**
 * Load cart from backend and render.
 */
async function initCartPage() {
  if (!requireAuth()) return;

  const user = getCurrentUser();
  const container = document.getElementById('cartContainer');
  if (!container) return;

  container.innerHTML = '<div class="spinner"></div>';

  try {
    cartData = await CartAPI.get();
    renderCart();
  } catch (err) {
    container.innerHTML = `<p style="color:red;padding:2rem">Failed to load cart: ${err.message}</p>`;
  }
}

/**
 * Render the full cart UI.
 */
function renderCart() {
  const container = document.getElementById('cartContainer');
  if (!container) return;

  const { items, total } = cartData;

  if (!items || items.length === 0) {
    container.innerHTML = `
      <div class="empty-state">
        <div class="icon">🛒</div>
        <h3>Your Cart is Empty</h3>
        <p>Discover great books and add them to your cart</p>
        <a href="books.html"><button class="btn btn-primary">Browse Books</button></a>
      </div>
    `;
    return;
  }

  container.innerHTML = `
    <div class="cart-container">
      <h2 style="font-family:'Playfair Display',serif;margin-bottom:1.5rem">Your Cart
        <small style="font-size:0.9rem;color:var(--sage);font-family:'DM Sans',sans-serif;font-weight:300">
          (${items.length} item${items.length !== 1 ? 's' : ''})
        </small>
      </h2>

      <div id="cartItemsList">
        ${items.map(item => renderCartItem(item)).join('')}
      </div>

      <div class="cart-summary">
        <div>
          <div class="cart-total-label">Order Total</div>
          <div class="cart-total-amount">${Number(total).toFixed(2)}</div>
        </div>
        <div style="display:flex;gap:0.75rem;flex-wrap:wrap">
          <a href="books.html"><button class="btn btn-outline-dark">Continue Shopping</button></a>
          <button class="btn btn-primary" onclick="proceedToCheckout()">
            Proceed to Checkout →
          </button>
        </div>
      </div>
    </div>
  `;
}

/**
 * Render a single cart item row.
 */
function renderCartItem(item) {
  const book = item.book;
  const lineTotal = (book.price * item.quantity).toFixed(2);

  return `
    <div class="cart-item" id="cartItem-${book.id}">
      <a href="book-details.html?id=${book.id}">
        <img src="${book.imageUrl || ''}" alt="${book.title}" class="cart-item-cover"
          onerror="this.src='';this.style.background='var(--cream-dark)'">
      </a>
      <div>
        <a href="book-details.html?id=${book.id}" class="cart-item-title">
          ${book.title}
        </a>
        <div class="cart-item-author">by ${book.author}</div>
        <div class="cart-item-price">₹${lineTotal}</div>
      </div>

      <div class="qty-control">
        <button class="qty-btn" onclick="changeQty(${book.id}, ${item.quantity - 1})">−</button>
        <span class="qty-value">${item.quantity}</span>
        <button class="qty-btn" onclick="changeQty(${book.id}, ${item.quantity + 1})">+</button>
      </div>

      <button class="btn btn-danger btn-sm" onclick="removeItem(${book.id})">Remove</button>
    </div>
  `;
}

/**
 * Update quantity of an item.
 * If quantity drops to 0, removes the item.
 */
async function changeQty(bookId, newQty) {
  const user = getCurrentUser();
  if (!user) return;

  try {
    if (newQty <= 0) {
      await removeItem(bookId);
      return;
    }
    await CartAPI.update(bookId, newQty);
    // Refresh cart
    cartData = await CartAPI.get();
    renderCart();
    updateCartBadge();
  } catch (err) {
    showToast('Failed to update quantity', 'error');
  }
}

/**
 * Remove an item from the cart.
 */
async function removeItem(bookId) {
  const user = getCurrentUser();
  if (!user) return;

  try {
    await CartAPI.remove(bookId);
    cartData = await CartAPI.get();
    renderCart();
    updateCartBadge();
    showToast('Item removed from cart', 'info');
  } catch (err) {
    showToast('Failed to remove item', 'error');
  }
}

/**
 * Navigate to checkout page, passing cart total via sessionStorage.
 */
function proceedToCheckout() {
  if (!cartData.items || cartData.items.length === 0) {
    showToast('Your cart is empty', 'error');
    return;
  }
  // Store cart summary for checkout page
  sessionStorage.setItem('checkoutCart', JSON.stringify(cartData));
  window.location.href = 'checkout.html';
}
