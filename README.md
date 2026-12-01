
# 🛒 ShopEasy – Full-Stack E-Commerce Application

A full-stack e-commerce web application built using **React.js, Spring Boot, Java, MySQL, and JWT Authentication**. ShopEasy provides a complete shopping experience with user authentication, product management, shopping cart functionality, order processing, and Razorpay payment integration code.

## 🚀 Project Overview

ShopEasy is designed to provide a simple and convenient online shopping experience. Users can browse products, search and filter items, manage their shopping carts, and place orders through an intuitive interface.

The application follows a full-stack architecture, with React handling the frontend and Spring Boot providing REST APIs, business logic, authentication, and database operations.

## ✨ Key Features

### 👤 User Authentication
- User registration and login.
- JWT-based authentication.
- Password encryption using BCrypt.
- Role-based access control.
- Protected routes for authenticated users.

### 🛍️ Product Management
- Browse available products.
- Search products by name.
- Filter products by category and price.
- Sort products.
- View individual product details.
- Admin functionality to add, update, and delete products.

### 🛒 Shopping Cart
- Add products to the cart.
- Update product quantities.
- Remove individual cart items.
- Calculate cart totals automatically.

### 📦 Order Management
- Checkout and order creation.
- Order history for registered users.
- Individual order details.
- Order and payment status tracking.

### 💳 Payment Integration
- Razorpay payment integration code.
- Server-side payment order creation.
- Payment signature verification using HMAC-SHA256.
- Payment status management.

**Note:** The Razorpay integration is included in the code, but a complete real payment transaction has not yet been verified because valid Razorpay test credentials have not been configured.

---

## 🛠️ Tech Stack

| Category | Technologies |
|---|---|
| Frontend | React.js, JavaScript, HTML5, CSS3 |
| Frontend Tooling | Vite, Axios |
| Backend | Java 17, Spring Boot |
| Security | Spring Security, JWT, BCrypt |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Payment Gateway | Razorpay |
| Build Tool | Maven |
| Version Control | Git, GitHub |
| Development Environment | VS Code |

## 🏗️ Project Architecture

```text
ShopEasy/
│
├── backend/
│   ├── src/main/java/com/shop/ecommerce/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── repository/
│   │   ├── security/
│   │   └── service/
│   │
│   ├── src/main/resources/
│   │   └── application.properties
│   │
│   ├── .env.example
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   ├── api/
│   │   ├── components/
│   │   ├── context/
│   │   ├── pages/
│   │   └── utils/
│   │
│   ├── .env.example
│   ├── package.json
│   └── vite.config.js
│
├── .gitignore
└── README.md
```

### How the Application Works

1. Users interact with the React frontend.
2. Axios sends HTTP requests to the Spring Boot REST APIs.
3. Spring Security and JWT handle authentication and authorization.
4. Service classes process business logic.
5. Spring Data JPA communicates with the MySQL database.
6. The backend returns responses to the frontend.
7. The frontend updates the interface based on the received data.

---

## ⚙️ Installation and Setup

Follow these steps to run ShopEasy locally.

### 1. Prerequisites

Install the following tools:

| Tool | Required Version |
|---|---|
| Java JDK | 17 or newer |
| Maven | 3.9 or newer |
| Node.js | 18 or newer |
| MySQL Server | 8.0 or compatible version |
| Git | Latest version |

Recommended editor: Visual Studio Code.

### 2. Clone the Repository

```bash
git clone https://github.com/shreyashhdev/ShopEasy-FullStack-Ecommerce.git
```

Navigate into the project:

```bash
cd ShopEasy-FullStack-Ecommerce
```

### 3. Configure MySQL Database

Open MySQL Workbench or MySQL Command Line and execute:

```sql
CREATE DATABASE ecommerce_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

The application uses Hibernate to create and update database tables automatically during development.

### 4. Configure Backend

Navigate to the backend folder:

```bash
cd backend
```

Create your environment configuration file:

**Windows PowerShell:**

```powershell
Copy-Item .env.example .env
```

Open `.env` and configure your credentials:

```env
DB_USERNAME=root
DB_PASSWORD=your_mysql_password

JWT_SECRET=your_32_character_or_longer_secret_key

RAZORPAY_KEY_ID=
RAZORPAY_KEY_SECRET=

ADMIN_EMAIL=admin@shop.com
ADMIN_PASSWORD=your_secure_admin_password
```

Use your own database password and a strong JWT secret.

Razorpay credentials are required only when testing the payment integration.

Start the backend:

```bash
mvn spring-boot:run
```

The backend will run at:

```text
http://localhost:8080
```

API base URL:

```text
http://localhost:8080/api
```

Wait until the console displays:

```text
Started EcommerceApplication
```

### 5. Configure Frontend

Open a second terminal and navigate to the frontend folder:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Optionally create the frontend environment file:

**Windows PowerShell:**

```powershell
Copy-Item .env.example .env
```

Start the React development server:

```bash
npm run dev
```

Open the application:

```text
http://localhost:5173
```

🎉 ShopEasy is now running locally!

---

## 🗄️ Database Structure

The application uses MySQL to store user, product, cart, order, and payment information.

| Table | Description |
|---|---|
| users | Stores user accounts and roles |
| products | Stores product information |
| carts | Stores user shopping carts |
| cart_items | Stores products added to carts |
| orders | Stores customer orders |
| order_items | Stores individual items in orders |
| payments | Stores payment information and status |

### Database Relationships

- One user has one cart.
- One cart can contain multiple cart items.
- One product can appear in multiple cart items.
- One user can place multiple orders.
- One order can contain multiple order items.
- One order has one associated payment record.

---

## 🔗 REST API Endpoints

The backend exposes REST APIs for authentication, products, cart operations, and order management.

### Authentication

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |

### Products

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/products` | Public |
| GET | `/api/products/{id}` | Public |
| GET | `/api/products/categories` | Public |
| POST | `/api/products` | Admin |
| PUT | `/api/products/{id}` | Admin |
| DELETE | `/api/products/{id}` | Admin |

### Shopping Cart

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/cart` | Authenticated |
| POST | `/api/cart/items` | Authenticated |
| PUT | `/api/cart/items/{itemId}` | Authenticated |
| DELETE | `/api/cart/items/{itemId}` | Authenticated |

### Orders and Payments

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/orders/checkout` | Authenticated |
| POST | `/api/orders/verify` | Authenticated |
| POST | `/api/orders/failure` | Authenticated |
| GET | `/api/orders` | Authenticated |
| GET | `/api/orders/{id}` | Authenticated |

---

## 🔐 Security Implementation

Security is an important part of ShopEasy.

- BCrypt password hashing.
- JWT-based authentication.
- Token validation through a custom JWT authentication filter.
- Spring Security for endpoint protection.
- Role-based authorization for administrative operations.
- Server-side validation of payment signatures.
- Sensitive configuration stored in environment variables.

**Important:** JWT tokens are currently stored in browser localStorage. An httpOnly cookie-based approach would provide stronger protection against JavaScript-based token theft.

---

## 🧪 Testing Status

The project has been run locally during development.

| Component | Status |
|---|---|
| React frontend | Run locally |
| Spring Boot backend | Compiled and run locally |
| MySQL connection | Verified |
| User registration | Tested |
| User login | Tested |
| Product listing | Tested |
| Razorpay end-to-end transaction | Not yet verified |

### Known Limitations

- Razorpay test transactions require valid test credentials.
- JWT refresh token functionality is not implemented.
- Email verification and password reset are not implemented.
- Product images currently use image URLs rather than file uploads.
- Automated backend and frontend tests are not yet included.
- Database schema management currently uses Hibernate `ddl-auto=update`; production deployments should use database migration tools.
- Concurrent purchases may require additional stock-locking mechanisms to prevent overselling.

---

## 🔮 Future Improvements

- Add product image upload functionality.
- Implement email verification and password recovery.
- Add automated unit and integration testing.
- Implement pagination for product listings.
- Improve payment handling with Razorpay webhooks.
- Add refresh token support.
- Improve production-level security.
- Deploy the application using cloud hosting services.

---

## 👨‍💻 Developer

**Shreyash Patne**

BCA Student | Aspiring Java Full Stack Developer

- GitHub: [@shreyashhdev](https://github.com/shreyashhdev)
- Project Repository: [ShopEasy-FullStack-Ecommerce](https://github.com/shreyashhdev/ShopEasy-FullStack-Ecommerce)

---


If you find this project interesting, consider giving the repository a ⭐ on GitHub!

**Built with React.js, Java, Spring Boot, and MySQL.**
