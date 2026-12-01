# ShopEasy – Full-Stack E-Commerce (React + Spring Boot + MySQL + JWT + Razorpay)

```
ecommerce-app/
├── README.md
├── .gitignore
├── backend/                         <- Spring Boot (Java 17, Maven)
│   ├── pom.xml
│   ├── .env.example                 <- copy to .env (secrets, never committed)
│   └── src/main/
│       ├── resources/application.properties
│       └── java/com/shop/ecommerce/
│           ├── EcommerceApplication.java
│           ├── config/      SecurityConfig, DataSeeder
│           ├── security/    JwtService, JwtAuthFilter, AppUserDetailsService
│           ├── entity/      User, Product, Cart, CartItem, CustomerOrder, OrderItem, Payment (+ enums)
│           ├── repository/  Spring Data JPA interfaces
│           ├── dto/         Dtos.java (request/response records + validation)
│           ├── service/     AuthService, ProductService, CartService, OrderService, RazorpayService
│           ├── controller/  AuthController, ProductController, CartController, OrderController
│           └── exception/   ApiException, GlobalExceptionHandler
└── frontend/                        <- React 18 + Vite
    ├── package.json, vite.config.js, index.html, .env.example
    └── src/
        ├── main.jsx, App.jsx, index.css
        ├── api/axios.js             <- axios instance + JWT interceptor
        ├── context/                 AuthContext, CartContext
        ├── components/              Navbar, ProductCard, ProductImage, ProtectedRoute
        ├── pages/                   Home, Login, Register, Products, ProductDetails, Cart, Checkout, Orders, AdminProducts
        └── utils/format.js
```

## 1. Install these first
| Tool | Version | Check |
|---|---|---|
| JDK | 17 or newer | `java -version` |
| Maven | 3.9+ | `mvn -v` |
| Node.js | 18+ (20 recommended) | `node -v` |
| MySQL Server | 8.x | `mysql --version` |

VS Code extensions: **Extension Pack for Java**, **Spring Boot Extension Pack**, **ES7+ React snippets** (optional).

## 2. Database
Open MySQL (Workbench or terminal: `mysql -u root -p`) and run:
```sql
CREATE DATABASE IF NOT EXISTS ecommerce_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```
(The JDBC URL also has `createDatabaseIfNotExist=true`, so this is a safety step.)
Tables are created automatically by Hibernate on first start (`spring.jpa.hibernate.ddl-auto=update`).

Tables: `users`, `products`, `carts`, `cart_items`, `orders`, `order_items`, `payments`
Relationships: user 1—1 cart · cart 1—N cart_items · product 1—N cart_items · user 1—N orders · order 1—N order_items · order 1—1 payment

## 3. Razorpay test keys
1. Create a free account at https://razorpay.com and log in.
2. Switch the dashboard to **Test Mode** (toggle at the top).
3. **Account & Settings → API Keys → Generate Test Key**.
4. Copy the **Key Id** (`rzp_test_...`) and **Key Secret** (shown once – save it).
5. Put both in `backend/.env` (next step). The secret stays on the server only; the frontend receives just the public Key Id from the backend.

Test payments (check Razorpay's "Test cards / UPI" docs if these change): card `4111 1111 1111 1111`, any future expiry, any CVV, any name; UPI id `success@razorpay` (success) or `failure@razorpay` (failure).

## 4. Run the backend
```bash
cd backend
cp .env.example .env        # Windows PowerShell: copy .env.example .env
```
Edit `.env`: set `DB_PASSWORD`, `JWT_SECRET` (32+ chars), `RAZORPAY_KEY_ID`, `RAZORPAY_KEY_SECRET`.
```bash
mvn spring-boot:run
```
Run it **from inside `backend/`** so `.env` is found. Ready when you see `Started EcommerceApplication`. API: http://localhost:8080/api

On first start it creates the admin user and 12 sample products (`DataSeeder`):
- Admin login: `admin@shop.com` / `Admin@123` (change via `ADMIN_EMAIL` / `ADMIN_PASSWORD` in `.env`)

## 5. Run the frontend (second terminal)
```bash
cd frontend
npm install
cp .env.example .env        # optional; default API URL is http://localhost:8080/api
npm run dev
```
Open http://localhost:5173

## 6. Try it
1. Register a user → browse → search/filter → add to cart → change quantities.
2. Checkout → fill the form → Razorpay popup → pay with a test card → order appears in **My Orders** as *Paid*.
3. Log in as admin → **Manage Products** → add/edit/delete.

## REST API
| Method | Path | Access |
|---|---|---|
| POST | `/api/auth/register`, `/api/auth/login` | public |
| GET | `/api/products?search=&category=&minPrice=&maxPrice=&sort=` , `/api/products/{id}`, `/api/products/categories` | public |
| POST / PUT / DELETE | `/api/products`, `/api/products/{id}` | ADMIN |
| GET / DELETE | `/api/cart` / (clear) | logged in |
| POST / PUT / DELETE | `/api/cart/items`, `/api/cart/items/{itemId}` | logged in |
| POST | `/api/orders/checkout` → creates order + Razorpay order | logged in |
| POST | `/api/orders/verify` → verifies signature, marks PAID | logged in |
| POST | `/api/orders/failure` → records failed attempt | logged in |
| GET | `/api/orders`, `/api/orders/{id}` | logged in (own orders only) |

## Payment flow (explain this in interviews)
1. Browser → `POST /orders/checkout`. Backend computes the total **from DB prices**, saves the order as `CREATED`, calls Razorpay to create an order, returns `razorpayOrderId`, amount (paise) and the public key id.
2. Browser opens Razorpay Checkout with that order id; the user pays on Razorpay's page (card data never touches our server).
3. Razorpay returns `razorpay_order_id`, `razorpay_payment_id`, `razorpay_signature` to the browser.
4. Browser → `POST /orders/verify`. Backend recomputes `HMAC_SHA256(order_id + "|" + payment_id, key_secret)` and compares it (constant-time) with the signature. It also checks the order id belongs to *this* order.
5. Valid → order `PAID`, payment `SUCCESS`, stock reduced, cart cleared. Invalid → `FAILED`.

## Security notes
- Passwords: BCrypt hashes. JWT (HS256) signed with `JWT_SECRET`, 24h expiry, sent as `Authorization: Bearer <token>`.
- Admin-only routes are enforced on the **server** (`SecurityConfig`); the React admin guard is only UX.
- Secrets live in `backend/.env` (git-ignored). Frontend only knows the API URL.
- Public registration always creates role `USER`.

## Known limitations (be honest about these in an interview)
- **The Java backend was not compiled or run by me** (no Maven/JDK toolchain or Maven Central access in my environment). Only the React frontend was built (`npm run build` succeeds). Expect to fix small compile/version issues; paste any error and it can be fixed quickly.
- **The Razorpay flow has not been run end-to-end** (needs your test keys).
- JWT is stored in `localStorage` (simple, but readable by injected JavaScript/XSS; httpOnly cookies are safer).
- No refresh tokens, email verification, password reset, pagination, image upload (images are URLs) or automated tests.
- Abandoned checkouts leave `CREATED` orders; no webhook (`payment.captured`) fallback if the browser closes after paying.
- Stock is checked at add-to-cart/checkout and reduced after payment; two simultaneous buyers could oversell the last unit (needs locking).
- Seed product images are `placehold.co` placeholders with the product name, not real photos.
- `ddl-auto=update` is for learning; use Flyway/Liquibase in production.
