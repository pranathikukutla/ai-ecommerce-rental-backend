# 🛍️ AI E-Commerce Rental Platform — Java Spring Boot

> Complete backend in Java Spring Boot — 100% FREE tools, APIs, and hosting.

---

## 📁 Project Structure

```
src/main/java/com/ecommerce/
├── AiEcommerceApplication.java       ← Main entry point
│
├── config/
│   ├── SecurityConfig.java           ← Spring Security + CORS + JWT
│   └── MongoConfig.java              ← MongoDB auditing
│
├── model/
│   ├── User.java                     ← User (roles, loyalty, premium)
│   ├── Product.java                  ← Product (inventory, rental)
│   ├── Rental.java                   ← Rental lifecycle
│   ├── Order.java                    ← Purchase orders
│   ├── Payment.java                  ← Mock payment records
│   ├── Wishlist.java                 ← User wishlists
│   ├── AiChatHistory.java            ← AI conversation logs
│   └── LoyaltyTransaction.java       ← Points ledger
│
├── repository/                       ← MongoDB repositories (Spring Data)
│   ├── UserRepository.java
│   ├── ProductRepository.java
│   ├── RentalRepository.java
│   ├── OrderRepository.java
│   ├── PaymentRepository.java
│   ├── WishlistRepository.java
│   ├── AiChatHistoryRepository.java
│   └── LoyaltyTransactionRepository.java
│
├── service/
│   ├── AuthService.java              ← Register, login, profile
│   ├── ProductService.java           ← CRUD, inventory
│   ├── RentalService.java            ← Create, return, fee calculation
│   ├── OrderService.java             ← Purchase flow
│   ├── PaymentService.java           ← Mock payment gateway
│   ├── AiService.java                ← Hugging Face AI integration
│   ├── LoyaltyService.java           ← Points, tiers, referrals
│   └── SubscriptionService.java      ← Premium subscription
│
├── controller/
│   ├── HomeController.java           ← Health check
│   ├── AuthController.java           ← Auth APIs
│   ├── ProductController.java        ← Product APIs
│   ├── RentalController.java         ← Rental APIs
│   ├── AiController.java             ← AI APIs
│   ├── PaymentController.java        ← Payment APIs
│   ├── AdminController.java          ← Admin APIs
│   ├── LoyaltyController.java        ← Loyalty APIs
│   ├── SubscriptionController.java   ← Subscription APIs
│   ├── SustainabilityController.java ← Eco analytics
│   └── WishlistController.java       ← Wishlist APIs
│
├── security/
│   ├── JwtUtil.java                  ← JWT generate/validate
│   └── JwtAuthFilter.java            ← JWT request filter
│
├── dto/
│   ├── ApiResponse.java              ← Generic response wrapper
│   ├── AuthDto.java                  ← Auth request/response DTOs
│   ├── ProductDto.java               ← Product DTOs
│   ├── RentalDto.java                ← Rental DTOs
│   ├── PaymentDto.java               ← Payment DTOs
│   └── AiDto.java                    ← AI request DTOs
│
└── exception/
    └── GlobalExceptionHandler.java   ← Centralized error handling

src/main/resources/
├── application.properties            ← Main config (fill in your values)
└── application-example.properties   ← Template to copy from
```

---

## ⚡ Quick Start

### Prerequisites
- **Java 17+** (download from [adoptium.net](https://adoptium.net))
- **Maven 3.8+** (comes bundled with IntelliJ IDEA)

### Step 1 — Open in IntelliJ IDEA
1. Open IntelliJ IDEA
2. Click **"Open"** → select the `springboot/` folder
3. IntelliJ will auto-detect it as a Maven project
4. Wait for dependencies to download (first time takes 2-3 mins)

### Step 2 — Configure application.properties
Edit `src/main/resources/application.properties`:
```properties
spring.data.mongodb.uri=mongodb+srv://youruser:yourpass@cluster0.xxx.mongodb.net/ai_ecommerce
app.jwt.secret=YourRandomSecretKey32CharactersLong
app.huggingface.api-key=hf_yourKeyHere
```

### Step 3 — Run the application

**Option A — IntelliJ IDEA:**
- Open `AiEcommerceApplication.java`
- Click the green ▶ Run button

**Option B — Terminal/PowerShell:**
```powershell
cd springboot
mvn spring-boot:run
```

**Option C — Build and run JAR:**
```powershell
mvn clean package -DskipTests
java -jar target/ai-ecommerce-rental-1.0.0.jar
```

Server runs at: `http://localhost:8080`

---

## 🔑 User Roles

| Role | Description |
|------|-------------|
| `user` | Registered — buy, rent, wishlist |
| `premium` | All user features + 20% rental discount + exclusive products |
| `admin` | Full platform management |

---

## 🌐 API Reference

**Base URL:** `http://localhost:8080/api/v1`

All protected routes require: `Authorization: Bearer <token>`

---

### 🔐 Auth APIs

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/auth/register` | No | Register new user |
| POST | `/auth/login` | No | Login + get JWT |
| GET | `/auth/me` | Yes | Get current user |
| PUT | `/auth/update-profile` | Yes | Update profile |
| PUT | `/auth/change-password` | Yes | Change password |
| GET | `/auth/verify-referral/{code}` | No | Validate referral code |

**Register:**
```json
POST /api/v1/auth/register
{
  "name": "Akhila",
  "email": "akhila@example.com",
  "password": "secret123"
}

Response 201:
{
  "success": true,
  "message": "Registration successful!",
  "data": {
    "token": "eyJhbGci...",
    "user": { "_id": "...", "name": "Akhila", "role": "user", "loyaltyTier": "silver" }
  }
}
```

---

### 🛍️ Product APIs

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET | `/products` | Optional | List all products |
| GET | `/products/{id}` | Optional | Get single product |
| POST | `/products` | Admin | Create product |
| PUT | `/products/{id}` | Admin | Update product |
| DELETE | `/products/{id}` | Admin | Soft-delete product |
| PUT | `/products/{id}/inventory` | Admin | Adjust stock |
| GET | `/products/inventory/alerts` | Admin | Low-stock alerts |

---

### 🔄 Rental APIs

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/rentals` | User | Create rental |
| GET | `/rentals/my` | User | My rentals |
| GET | `/rentals/{id}` | User | Single rental |
| PUT | `/rentals/{id}/return` | User | Return item |
| GET | `/rentals/recommend` | No | Duration recommendation |
| GET | `/rentals/overdue` | Admin | All overdue rentals |

---

### 🤖 AI APIs

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/ai/chat` | User | Shopping chatbot |
| GET | `/ai/chat/history` | User | Conversation history |
| DELETE | `/ai/chat/history/{sessionId}` | User | Delete session |
| POST | `/ai/style-recommend` | User | Outfit recommendation |
| POST | `/ai/size-predict` | User | Size prediction |
| GET | `/ai/analytics` | Admin | AI usage stats |

---

### 💳 Payment APIs

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/payments/purchase` | User | Buy products |
| GET | `/payments/my` | User | My payment history |
| GET | `/payments/orders/my` | User | My orders |
| GET | `/payments/{id}` | User | Single payment |
| POST | `/payments/{id}/refund` | Admin | Process refund |

**Mock Test Cards:**
| Card | Result |
|------|--------|
| `4242424242424242` | ✅ Always success |
| `4000000000000002` | ❌ Always declined |

---

### 🌟 Subscription, 🏆 Loyalty, 🌱 Sustainability, 💼 Admin

All same endpoints as the Node.js version — just base URL changes from `:5000` to `:8080`.

---

## 🚀 Deployment Guide

### Backend → Render (FREE)

1. Push to GitHub
2. Go to [render.com](https://render.com) → New → Web Service
3. Configure:
   - **Build Command:** `mvn clean package -DskipTests`
   - **Start Command:** `java -jar target/ai-ecommerce-rental-1.0.0.jar`
   - **Environment:** Java
4. Add environment variables:
   - `MONGODB_URI` → your Atlas connection string
   - `JWT_SECRET` → your secret key
   - `HUGGINGFACE_API_KEY` → your HF key
5. Deploy ✅

### Database → MongoDB Atlas (FREE)
Same setup as before — see Node.js README for detailed steps.

---

## 🛠️ Tech Stack

| Tool | Purpose | Cost |
|------|---------|------|
| Java 17 | Language | FREE |
| Spring Boot 3.2 | Framework | FREE |
| Spring Security | Auth + JWT | FREE |
| Spring Data MongoDB | Database ORM | FREE |
| WebFlux (WebClient) | HTTP client for HF API | FREE |
| Lombok | Reduce boilerplate | FREE |
| Bean Validation | Input validation | FREE |
| MongoDB Atlas M0 | Database | FREE |
| Hugging Face API | AI features | FREE |
| Render | Hosting | FREE |

---

*Built with ❤️ in Java Spring Boot — 100% free stack.*
