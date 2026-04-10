// orders.js – Order history page
async function initOrdersPage() {
  if (!requireAuth()) return;
  const user = getCurrentUser();
  const params = new URLSearchParams(window.location.search);
  if (params.get('success') === 'true') {
    const banner = document.getElementById('successBanner');
    if (banner) { banner.style.display = 'block'; banner.textContent = 'Payment successful! Order #' + params.get('orderId') + ' is confirmed.'; }
  }
  const container = document.getElementById('ordersContainer');
  if (!container) return;
  container.innerHTML = '<div class="spinner"></div>';
  try {
    const orders = await OrdersAPI.getByUser();
    renderOrders(orders);
  } catch (err) {
    container.innerHTML = '<p style="color:red;padding:2rem">Failed to load orders: ' + err.message + '</p>';
  }
}

function renderOrders(orders) {
  const container = document.getElementById('ordersContainer');
  if (!container) return;
  if (!orders || orders.length === 0) {
    container.innerHTML = '<div class="empty-state"><div class="icon">📦</div><h3>No Orders Yet</h3><p>Start exploring our collection!</p><a href="books.html"><button class="btn btn-primary">Browse Books</button></a></div>';
    return;
  }
  container.innerHTML = '<div class="orders-container"><h2 style="font-family:\'Playfair Display\',serif;margin-bottom:1.5rem">Your Orders</h2>' + orders.map(renderOrderCard).join('') + '</div>';
}

function renderOrderCard(order) {
  const statusClass = order.status === 'PAID' ? 'status-paid' : 'status-pending';
  const dateStr = order.createdAt ? formatDate(order.createdAt) : 'N/A';
  const items = order.orderItems || [];
  return '<div class="order-card"><div class="order-card-header"><div><div class="order-id">Order #' + order.id + '</div><div class="order-date">' + dateStr + '</div></div><div style="display:flex;align-items:center;gap:1rem"><span class="order-total">&#8377;' + Number(order.totalAmount).toFixed(2) + '</span><span class="status-badge ' + statusClass + '">' + order.status + '</span></div></div><div class="order-items-list">' + (items.length > 0 ? items.map(function(item){ return '<div class="order-item-row"><span>' + (item.book ? item.book.title : 'Book') + ' x' + item.quantity + '</span><span>&#8377;' + (item.price * item.quantity).toFixed(2) + '</span></div>'; }).join('') : '<p style="color:var(--sage);font-size:0.88rem">No item details.</p>') + (order.razorpayPaymentId ? '<div style="margin-top:0.75rem;font-size:0.75rem;color:var(--sage)">Payment ID: ' + order.razorpayPaymentId + '</div>' : '') + '</div></div>';
}
