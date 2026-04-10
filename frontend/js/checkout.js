// ============================================================
// checkout.js – Complete Razorpay payment flow
// Flow: Load cart → Create Order → Create Razorpay Order →
//       Open Checkout Modal → Verify Signature → Redirect
// ============================================================

let checkoutCart = null;
let internalOrderId = null;

async function initCheckoutPage() {
  if (!requireAuth()) return;
  const user = getCurrentUser();
  const stored = sessionStorage.getItem('checkoutCart');
  if (!stored) {
    try { checkoutCart = await CartAPI.get(user.id); }
    catch (e) { showToast('Could not load cart. Please go back.', 'error'); return; }
  } else {
    checkoutCart = JSON.parse(stored);
  }
  if (!checkoutCart.items || checkoutCart.items.length === 0) {
    window.location.href = 'cart.html'; return;
  }
  renderCheckoutSummary();
}

function renderCheckoutSummary() {
  const summaryEl = document.getElementById('checkoutSummary');
  if (!summaryEl) return;
  const { items, total } = checkoutCart;
  summaryEl.innerHTML = `
    ${items.map(item => `
      <div class="checkout-row">
        <span>${item.book.title} <span style="color:var(--sage);font-size:0.82rem">x${item.quantity}</span></span>
        <span>&#8377;${(item.book.price * item.quantity).toFixed(2)}</span>
      </div>`).join('')}
    <div class="checkout-row checkout-total">
      <span>Total</span>
      <span>&#8377;${Number(total).toFixed(2)}</span>
    </div>`;
  const user = getCurrentUser();
  const userInfoEl = document.getElementById('checkoutUserInfo');
  if (userInfoEl) {
    userInfoEl.innerHTML = `
      <div class="checkout-row"><span style="color:var(--sage)">Name</span><span>${user.name}</span></div>
      <div class="checkout-row"><span style="color:var(--sage)">Email</span><span>${user.email}</span></div>`;
  }
}

async function initiatePayment() {
  const user = getCurrentUser();
  if (!user) return;
  const payBtn = document.getElementById('payBtn');
  payBtn.disabled = true;
  payBtn.textContent = 'Creating Order...';
  try {
    const orderItems = checkoutCart.items.map(item => ({ bookId: item.book.id, quantity: item.quantity }));
    const orderResponse = await OrdersAPI.create({ userId: user.id, items: orderItems });
    internalOrderId = orderResponse.orderId;
    payBtn.textContent = 'Opening Payment...';
    const razorpayData = await PaymentAPI.createRazorpayOrder(internalOrderId);
    const options = {
      key: razorpayData.keyId,
      amount: razorpayData.amount,
      currency: razorpayData.currency || 'INR',
      name: 'CuriousFool BookStore',
      description: 'Books for Curious Minds',
      order_id: razorpayData.razorpayOrderId,
      handler: async function(response) { await handlePaymentSuccess(response); },
      prefill: { name: user.name, email: user.email },
      theme: { color: '#b5651d' },
      modal: {
        ondismiss: function() {
          payBtn.disabled = false;
          payBtn.textContent = 'Pay Now';
          showToast('Payment cancelled. Your order is saved — you can retry.', 'info');
        }
      }
    };
    const rzp = new Razorpay(options);
    rzp.on('payment.failed', function(response) {
      showToast('Payment failed: ' + response.error.description, 'error');
      payBtn.disabled = false;
      payBtn.textContent = 'Retry Payment';
    });
    rzp.open();
  } catch (err) {
    showToast(err.message || 'Failed to initiate payment. Please try again.', 'error');
    payBtn.disabled = false;
    payBtn.textContent = 'Pay Now';
  }
}

async function handlePaymentSuccess(response) {
  const payBtn = document.getElementById('payBtn');
  if (payBtn) { payBtn.disabled = true; payBtn.textContent = 'Verifying Payment...'; }
  try {
    const verifyResponse = await PaymentAPI.verify({
      razorpay_order_id:   response.razorpay_order_id,
      razorpay_payment_id: response.razorpay_payment_id,
      razorpay_signature:  response.razorpay_signature,
      orderId: internalOrderId
    });
    if (verifyResponse.success) {
      sessionStorage.removeItem('checkoutCart');
      showToast('Payment successful! Redirecting...', 'success');
      setTimeout(() => { window.location.href = 'orders.html?success=true&orderId=' + internalOrderId; }, 1500);
    } else {
      throw new Error(verifyResponse.error || 'Verification failed');
    }
  } catch (err) {
    showToast('Payment verification failed. Contact support with payment ID: ' + response.razorpay_payment_id, 'error');
    if (payBtn) { payBtn.disabled = false; payBtn.textContent = 'Pay Now'; }
  }
}
