// ============================================================
// books.js – Book listing, search, and category filtering
// Used by both index.html (featured) and books.html (full list)
// ============================================================

const CATEGORIES = ['Fiction', 'Science', 'Self-Help', 'Philosophy', 'Biography'];

/**
 * Render a single book card element.
 */
function createBookCard(book) {
  const card = document.createElement('div');
  card.className = 'book-card glow fade-in';
  card.innerHTML = `
    <div class="image-container">
      <a href="book-details.html?id=${book.id}">
        ${book.imageUrl
          ? `<img src="${book.imageUrl}" alt="${book.title}" class="book-cover" onerror="this.outerHTML='<div class=\\'book-cover-placeholder\\'>📖</div>'">`
          : `<div class="book-cover-placeholder">📖</div>`
        }
      </a>
    </div>
    <div class="book-info">
      <div class="book-category">${book.category}</div>
      <a href="book-details.html?id=${book.id}">
        <div class="book-title">${book.title}</div>
      </a>
      <div class="book-author">by ${book.author}</div>
      <div class="book-footer">
        <div class="book-price">₹${book.price.toFixed(2)}</div>
        <button class="btn btn-primary btn-sm glow" onclick="handleAddToCart(event, ${book.id}, '${book.title.replace(/'/g, "\\'")}')">
          Add
        </button>
      </div>
    </div>
  `;
  return card;
}

/**
 * Render a grid of book cards into the given container element.
 */
function renderBooks(books, containerId) {
  const container = document.getElementById(containerId);
  if (!container) return;

  if (!books || books.length === 0) {
    container.innerHTML = `
      <div class="empty-state" style="grid-column:1/-1">
        <div class="icon">📚</div>
        <h3>No Books Found</h3>
        <p>Try a different search or category</p>
      </div>`;
    return;
  }

  container.innerHTML = '';
  books.forEach(book => container.appendChild(createBookCard(book)));
}

/**
 * Handle "Add to Cart" from book cards.
 * Requires user to be logged in.
 */
async function handleAddToCart(event, bookId, bookTitle) {
  event.preventDefault();
  event.stopPropagation();

  const user = getCurrentUser();
  if (!user) {
    showToast('Please login to add items to cart', 'error');
    setTimeout(() => window.location.href = 'login.html', 1200);
    return;
  }

  const btn = event.target;
  btn.disabled = true;
  btn.innerHTML = '⏳';

  try {
    await CartAPI.add(bookId, 1);
    showToast(`"${bookTitle}" added to cart!`, 'success');
    updateCartBadge();
    btn.innerHTML = '✓';
    btn.style.background = '#22c55e';

  setTimeout(() => {
    btn.innerHTML = 'Add';
    btn.style.background = '';
  }, 800);
  } catch (err) {
    showToast(err.message || 'Failed to add to cart', 'error');
  } finally {
    btn.disabled = false;
    btn.textContent = 'Add';
  }
}

// ── Books Listing Page ────────────────────────────────────

let allBooks = [];
let activeCategory = '';

async function initBooksPage() {
  // Render category pills
  const pillsContainer = document.getElementById('categoryPills');
  if (pillsContainer) {
    pillsContainer.innerHTML = `
      <button class="category-pill active" onclick="filterCategory('')" id="pill-all">All</button>
      ${CATEGORIES.map(cat =>
        `<button class="category-pill" onclick="filterCategory('${cat}')" id="pill-${cat}">${cat}</button>`
      ).join('')}
    `;
  }

  // Load all books
  const container = document.getElementById('booksGrid');
  if (container) {
    container.innerHTML = '<div class="spinner"></div>';
    try {
      allBooks = await BooksAPI.getAll();
      renderBooks(allBooks, 'booksGrid');
    } catch (err) {
      container.innerHTML = `<p style="color:red;padding:2rem">Failed to load books: ${err.message}</p>`;
    }
  }
}

/**
 * Filter books by category.
 */
async function filterCategory(category) {
  activeCategory = category;

  // Update active pill
  document.querySelectorAll('.category-pill').forEach(p => p.classList.remove('active'));
  const activePill = document.getElementById(category ? `pill-${category}` : 'pill-all');
  if (activePill) activePill.classList.add('active');

  const container = document.getElementById('booksGrid');
  if (!container) return;

  container.innerHTML = '<div class="spinner"></div>';
  try {
    const books = category ? await BooksAPI.getByCategory(category) : allBooks;
    renderBooks(books, 'booksGrid');
  } catch (err) {
    showToast('Failed to filter books', 'error');
  }
}

/**
 * Handle search form submission.
 */
async function handleSearch() {
  const query = document.getElementById('searchInput')?.value?.trim();
  if (!query) {
    renderBooks(allBooks, 'booksGrid');
    return;
  }
  const container = document.getElementById('booksGrid');
  if (container) container.innerHTML = '<div class="spinner"></div>';
  try {
    const results = await BooksAPI.search(query);
    renderBooks(results, 'booksGrid');
    // Reset category pills
    document.querySelectorAll('.category-pill').forEach(p => p.classList.remove('active'));
    document.getElementById('pill-all')?.classList.add('active');
  } catch (err) {
    showToast('Search failed', 'error');
  }
}

// ── Home Page Featured Books ──────────────────────────────

async function initHomeFeatured() {
  const container = document.getElementById('featuredBooks');
  if (!container) return;
  container.innerHTML = '<div class="spinner"></div>';
  try {
    const books = await BooksAPI.getAll();
    // Show first 8 books as featured
    renderBooks(books.slice(0, 8), 'featuredBooks');
  } catch (err) {
    container.innerHTML = '<p style="padding:2rem;color:var(--sage)">Could not load books.</p>';
  }
}
