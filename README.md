# CuriousFool BookStore 📚
**Books for Curious Minds**

A complete full-stack e-commerce web application for selling books, built with Java Spring Boot + MySQL + Vanilla JS + Razorpay.

---

## Tech Stack

| Layer      | Technology                          |
|------------|-------------------------------------|
| Backend    | Java 17, Spring Boot 3.2            |
| Database   | MySQL 8                             |
| ORM        | Spring Data JPA (Hibernate)         |
| Security   | Spring Security + JWT               |
| Frontend   | HTML5, CSS3, Vanilla JavaScript     |
| Payments   | Razorpay Java SDK (test mode)       |
| Build Tool | Maven                               |

---

## Project Structure

```
curiousfool-bookstore/
├── backend/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/curiousfool/bookstore/
│       │   ├── CuriousFoolApplication.java
│       │   ├── config/
│       │   │   ├── JwtUtil.java
│       │   │   ├── JwtAuthFilter.java
│       │   │   ├── SecurityConfig.java
│       │   │   └── RazorpayConfig.java
│       │   ├── controller/
│       │   │   ├── AuthController.java
│       │   │   ├── BookController.java
│       │   │   ├── CartController.java
│       │   │   ├── OrderController.java
│       │   │   └── PaymentController.java
│       │   ├── service/
│       │   │   ├── AuthService.java
│       │   │   ├── BookService.java
│       │   │   ├── CartService.java
│       │   │   ├── OrderService.java
│       │   │   └── PaymentService.java
│       │   ├── repository/
│       │   │   ├── UserRepository.java
│       │   │   ├── BookRepository.java
│       │   │   ├── CartItemRepository.java
│       │   │   ├── OrderRepository.java
│       │   │   └── OrderItemRepository.java
│       │   ├── model/
│       │   │   ├── User.java
│       │   │   ├── Book.java
│       │   │   ├── CartItem.java
│       │   │   ├── Order.java
│       │   │   └── OrderItem.java
│       │   └── dto/
│       │       ├── LoginRequest.java
│       │       ├── RegisterRequest.java
│       │       ├── OrderRequest.java
│       │       ├── CartRequest.java
│       │       └── PaymentVerifyRequest.java
│       └── resources/
│           ├── application.properties
│           └── data.sql
└── frontend/
    ├── index.html
    ├── books.html
    ├── book-details.html
    ├── cart.html
    ├── checkout.html
    ├── login.html
    ├── register.html
    ├── orders.html
    ├── css/styles.css
    └── js/
        ├── api.js
        ├── auth.js
        ├── books.js
        ├── cart.js
        ├── checkout.js
        └── orders.js
```

---

## Setup & Running

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8+
- A Razorpay account (free test account at razorpay.com)

---

### Step 1 — Configure MySQL

Create the database (Spring Boot will auto-create tables on first run):
```sql
CREATE DATABASE curiousfool_bookstore;
```

---

### Step 2 — Configure application.properties

Open `backend/src/main/resources/application.properties` and update:

```properties
# Your MySQL password
spring.datasource.password=YOUR_MYSQL_PASSWORD

# Your Razorpay TEST keys (get from razorpay.com/dashboard)
razorpay.key.id=rzp_test_XXXXXXXXXXXXXXXX
razorpay.key.secret=XXXXXXXXXXXXXXXXXXXXXXXX
```

---

### Step 3 — Run the Backend

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Backend starts on **http://localhost:8080**

---

### Step 4 — Seed Sample Books

After the app starts and creates tables, run the seed script:

```bash
mysql -u root -p curiousfool_bookstore < backend/src/main/resources/data.sql
```

Or open `data.sql` in MySQL Workbench and execute it.

---

### Step 5 — Run the Frontend

Open the `frontend/` folder with **VS Code Live Server** (port 5500), or any static file server:

```bash
# Using Python
cd frontend
python -m http.server 5500

# Using Node
npx serve . -p 5500
```

Then open **http://localhost:5500** in your browser.

---

## API Endpoints

### Auth
| Method | Endpoint              | Description         |
|--------|-----------------------|---------------------|
| POST   | /api/auth/register    | Register new user   |
| POST   | /api/auth/login       | Login, returns JWT  |

### Books
| Method | Endpoint                    | Description              |
|--------|-----------------------------|--------------------------|
| GET    | /api/books                  | Get all books            |
| GET    | /api/books?category=Fiction | Filter by category       |
| GET    | /api/books/{id}             | Get book by ID           |
| GET    | /api/books/search?query=    | Search title/author      |

### Cart (requires JWT)
| Method | Endpoint           | Description           |
|--------|--------------------|-----------------------|
| GET    | /api/cart/{userId} | Get user's cart       |
| POST   | /api/cart/add      | Add item to cart      |
| PUT    | /api/cart/update   | Update item quantity  |
| DELETE | /api/cart/remove   | Remove item from cart |

### Orders (requires JWT)
| Method | Endpoint                   | Description          |
|--------|----------------------------|----------------------|
| POST   | /api/orders/create         | Create new order     |
| GET    | /api/orders/user/{userId}  | Get user's orders    |

### Payment (requires JWT)
| Method | Endpoint                    | Description                      |
|--------|-----------------------------|----------------------------------|
| POST   | /api/payment/create-order   | Create Razorpay order            |
| POST   | /api/payment/verify         | Verify signature, mark as PAID   |

---

## Payment Flow

```
User clicks "Pay Now"
    ↓
POST /api/orders/create          → Creates DB order (PENDING)
    ↓
POST /api/payment/create-order   → Creates Razorpay order, returns razorpayOrderId + keyId
    ↓
Frontend opens Razorpay modal
    ↓
User completes payment
    ↓
Razorpay calls handler with { razorpay_order_id, razorpay_payment_id, razorpay_signature }
    ↓
POST /api/payment/verify         → Backend verifies HMAC-SHA256 signature
    ↓
Order status updated to PAID in DB
    ↓
User redirected to Orders page
```

---

## Razorpay Test Cards

| Card Number         | CVV | Expiry  |
|---------------------|-----|---------|
| 4111 1111 1111 1111 | Any | Any future date |

For UPI: use `success@razorpay`

---

## Security Notes

- Passwords are hashed with BCrypt
- JWT tokens expire after 24 hours
- Razorpay signature verified server-side using HMAC-SHA256
- Keys are never exposed in frontend code — keyId is fetched from backend
- CORS configured for localhost dev servers

---

## Sample Users (after running app)

Register via the UI or use:
```json
POST /api/auth/register
{
  "name": "Test User",
  "email": "test@example.com",
  "password": "password123"
}
```

---

*Built with Java Spring Boot, MySQL, Vanilla JS, and Razorpay.*
