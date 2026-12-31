# WTN Phase 2 Capstone – ShopVerse
# ShopVerse

**Online Shopping and E-Commerce Platform**  
Local full-stack microservices implementation | Spring Boot, React, MySQL and Apache Kafka

## 1\. Project overview

ShopVerse is an e-commerce application that enables customers to browse products, search and filter the catalogue, maintain a cart and wishlist, place orders, complete simulated payments, track deliveries and review products. A separate administration portal supports product, category, inventory, order, payment, shipment, customer and notification management.

### Problem statement

Develop an e-commerce application that enables customers to browse products, add products to a shopping cart, place orders, make payments and track deliveries.

### Project objectives

* Provide a complete customer shopping workflow and a dedicated administration experience.
* Separate business responsibilities into discoverable microservices with a centralized API gateway.
* Protect customer and administrator operations with authentication, role-based authorization and internal service authentication.
* Integrate test-mode payments, inventory reservation and simulated delivery tracking.
* Provide repeatable local setup, build and service management procedures.

## 2\. Functional requirements and implementation

All nine required modules have been implemented. The developer has confirmed that the website review functionality works. The project uses test-mode payment processing and simulated delivery; it is not a live commercial payment/courier deployment.

|Required module|Implemented capability|
|-|-|
|Customer Registration and Login|Registration, login, JWT session handling, logout, password reset|
|Product and Category Management|Catalogue browsing and admin product/category maintenance, product activation/deactivation|
|Product Search and Filtering|Search by keyword, category and brand filters, price ranges, sorting and pagination|
|Shopping Cart Management|Add/remove items, change quantity, validate checkout and calculate totals|
|Wishlist Management|Save, list and remove favourite products|
|Order Placement|Address selection, checkout, inventory reservation, order confirmation and order history|
|Payment Processing|Razorpay test checkout, server-side payment verification, payment transactions and synchronization/retry|
|Inventory Management|Total/reserved/available stock, stock additions/removals/adjustments, low-stock thresholds and transaction history|
|Order Tracking and Reviews|Shipment tracking, estimated delivery date, actual delivered date, product ratings and customer reviews|

## 3\. Additional features

* Separate role-protected administration portal with dashboard metrics and recent orders.
* Customer profile and delivery address management, including a default address.
* Forgot-password and reset-password workflow; local email testing using Mailpit.
* Product images with a fallback for unavailable images, price formatting and review counts.
* Customer and admin order details, order status history and supported cancellation operations.
* Payment transaction details, retry of order synchronization and protection against duplicate order submission.
* Admin shipment creation, delivery status management, shipment history and tracking number/courier details.
* Automated simulated shipment creation for eligible paid and confirmed orders, with a configurable 48-hour or 2-minute demo duration and scheduled status progression.
* Backend-derived expected delivery dates after order confirmation in checkout, order details, order list and tracking. Delivered orders can display the actual delivery date.
* Customer and admin notifications, unread badge, unread filtering, mark as read, mark all as read and deletion for customer notifications.
* Dedicated customer management, customer profile/address inspection and order history.
* JWT authorization, customer/admin role restrictions, internal service keys and gateway removal of the internal service-key header.
* Apache Kafka integration, Eureka discovery, API gateway, MySQL persistence, validation and exception handling.
* React route-based lazy loading, shared loading indicator and code splitting.
* Windows PowerShell startup, status, shutdown and restart scripts with process tracking, port-conflict checks and configuration preflight.

## 4\. Architecture

```mermaid
flowchart TD
    Store\[React customer storefront] --> GW\[API Gateway :8080]
    Admin\[React admin portal] --> GW
    GW --> Auth\[Auth :8081]
    GW --> User\[User :8082]
    GW --> Product\[Product :8083]
    GW --> Cart\[Cart :8084]
    GW --> Order\[Order :8085]
    GW --> Payment\[Payment :8086]
    GW --> Inventory\[Inventory :8087]
    GW --> Delivery\[Delivery :8088]
    GW --> Notification\[Notification :8089]
    Registry\[Eureka Registry :8761] -. service discovery .-> GW
    Product --> DB\[(MySQL persistence)]
    Order --> DB
    Payment --> DB
    Cart --> DB
    Auth --> DB
    User --> DB
    Inventory --> DB
    Delivery --> DB
    Notification --> DB
    Payment --> Razorpay\[Razorpay test mode]
    Delivery -->|protected internal API| Order
    Order -->|protected internal operations| Inventory
    Kafka\[Apache Kafka :9092] -. event-driven integration .-> Notification
    Auth --> Mail\[Mailpit SMTP :1025]
```

The diagram describes the logical local architecture, not a cloud network or an exhaustive map of every inter-service call, database schema or Kafka topic. Eureka is used for service discovery, while the gateway provides a centralized public API entry point. MySQL is the persistence infrastructure; the diagram does not imply a single shared schema.

## 5\. Service and port inventory

|Service|Port|Responsibility|
|-|-:|-|
|service-registry|8761|Eureka service discovery|
|api-gateway|8080|API routing|
|auth-service|8081|Authentication and account security|
|user-service|8082|Profiles and addresses|
|product-service|8083|Products, categories and reviews|
|cart-service|8084|Cart and wishlist|
|order-service|8085|Order lifecycle and status history|
|payment-service|8086|Test payments and transaction synchronization|
|inventory-service|8087|Stock and reservations|
|delivery-service|8088|Shipment, tracking and simulated delivery|
|notification-service|8089|Customer and admin notifications|
|React/Vite frontend|5173|Storefront and admin interface|
|Kafka|9092|Messaging infrastructure|
|Mailpit SMTP / dashboard|1025 / 8025|Local email testing|
|MySQL|3306|Local database (launcher assumes standard port)|

Seven business microservices were required in the assignment: Auth, Product, Cart, Order, Payment, Inventory and Delivery. ShopVerse implements all seven plus User, Notification, API Gateway and Service Registry (eleven backend services in total).

## 6\. Technology stack

* **Frontend:** React, JavaScript, Vite, React Router, Axios, Lucide React, Framer Motion, Sonner and Recharts dependency.
* **Backend:** Java, Spring Boot, Spring MVC/REST, Spring Data JPA, Spring Security, JWT, Spring Cloud Gateway and Eureka.
* **Data and messaging:** MySQL, Apache Kafka, local Docker Desktop containers for Kafka and Mailpit.
* **Payments:** Razorpay test-mode checkout and signature verification.
* **Development tools:** Maven, npm, PowerShell, VS Code, Postman, Git, ESLint.
* **Recorded versions:** Spring Boot 4.1.0 in Maven output; Vite 8.4.6 in the verified frontend build; Apache Kafka container 4.0.2. Use the project's actual POM/lock files for all dependency versions. Java version requirements are defined in each service POM.

## 7\. Project structure

```text
ShopVerse/
├── backend/
│   ├── service-registry/
│   ├── api-gateway/
│   ├── auth-service/
│   ├── user-service/
│   ├── product-service/
│   ├── inventory-service/
│   ├── cart-service/
│   ├── order-service/
│   ├── payment-service/
│   ├── delivery-service/
│   └── notification-service/
├── frontend/
│   └── shopverse-web-new/
├── documentation/
├── Start-ShopVerse.ps1
├── Stop-ShopVerse.ps1
├── Status-ShopVerse.ps1
└── Restart-ShopVerse.ps1
```

## 8\. Local configuration and credentials

Use the existing local MySQL databases configured for each service, and the matching credentials. Do not commit credentials, tokens, reset secrets or raw payment details. The startup script inherits environment variables in the PowerShell process that launches it. The following six sensitive variables are required for the complete local workflow:

|Environment variable|Purpose|
|-|-|
|`DB\_PASSWORD`|Database authentication|
|`JWT\_SECRET`|Authentication token secret|
|`INTERNAL\_SERVICE\_KEY`|Payment/inventory internal authentication|
|`RAZORPAY\_KEY\_ID`|Razorpay test key ID|
|`RAZORPAY\_KEY\_SECRET`|Razorpay test key secret|
|`SHOPVERSE\_DELIVERY\_INTERNAL\_KEY`|Separate delivery-to-order internal key, at least 32 characters and matching in both services|

Set existing values locally. For example, enter them without displaying them in the terminal:


Keep this PowerShell session open. The variables are local to the session and inherited by new processes. Changing a key requires restarting the affected services with matching values. Never reuse a shared payment/inventory key as a substitute for the separate delivery key.

Other configurable, non-secret settings include `API\_DOCS\_ENABLED`, `MAIL\_HOST`, `MAIL\_PORT`, `MAIL\_SMTP\_AUTH`, `MAIL\_SMTP\_STARTTLS`, `SHOPVERSE\_AUTO\_DELIVERY\_ENABLED`, `SHOPVERSE\_AUTO\_DELIVERY\_FROM`, `SHOPVERSE\_AUTO\_DELIVERY\_DURATION` and `SHOPVERSE\_AUTO\_DELIVERY\_POLL\_MS`.

### Automatic delivery simulation

The application properties disable the scheduler by default outside the local launcher. The local startup script enables it and uses a confirmation cutoff of `2026-12-28T00:00:00` (or an explicitly supplied earlier cutoff), duration `172800` seconds and poll interval `10000` milliseconds by default. The cutoff intentionally limits eligibility; older unshipped orders may need separate review. Select a cutoff deliberately rather than applying automation to historic orders indiscriminately. The 120-second mode is for quick testing only. Delivery dates and status transitions are simulated, not courier estimates or actual deliveries.

## 9\. Local startup

Prerequisites: compatible Java and Maven, Node.js/npm, MySQL, Docker Desktop, the existing Kafka/Mailpit containers and the configured databases. Install frontend dependencies using `npm ci` when a matching lockfile is present (otherwise `npm install`). Start MySQL and Docker Desktop. Verify the known containers:

```powershell
docker ps -a
```

Existing container names are `shopverse-kafka` and `shopverse-mailpit`. The launcher can start these containers if their ports are not listening; it does not provision missing containers or initialize missing databases. If moving to a fresh machine, provision matching databases, Docker containers and secrets first.

From the project root, with the required environment variables in the same PowerShell session:

```powershell
cd C:\\Users\\ShopVerse
powershell -NoProfile -ExecutionPolicy RemoteSigned -File .\\Start-ShopVerse.ps1
```

Other commands:

```powershell
powershell -NoProfile -ExecutionPolicy RemoteSigned -File .\\Status-ShopVerse.ps1
powershell -NoProfile -ExecutionPolicy RemoteSigned -File .\\Stop-ShopVerse.ps1
powershell -NoProfile -ExecutionPolicy RemoteSigned -File .\\Restart-ShopVerse.ps1
```

The launcher waits for each local port before progressing; a listening port alone is not evidence of full service health. It refuses unmanaged port conflicts and records the processes it starts. The stop command forcibly terminates their process trees and is intended for controlled local development, not graceful production shutdown. Avoid shutdown during active transactions; use service-terminal Ctrl+C when appropriate. MySQL, Kafka and Mailpit are left running. Do not terminate unrelated Java or Node processes.

### Local URLs

* Customer storefront: http://localhost:5173/
* Admin dashboard: http://localhost:5173/admin
* Login: http://localhost:5173/login
* Registration: http://localhost:5173/register
* API gateway base: http://localhost:8080/api
* Eureka dashboard: http://localhost:8761/
* Mailpit dashboard: http://localhost:8025/

Admin and protected customer routes require a valid account with the correct role. No preset credentials are published in this README.

## 10\. Build and deployment artifacts

Stop running application processes before cleaning build directories; keep infrastructure and the credentials session available. From each backend service directory:

```powershell
mvn clean package -DskipTests
```

The packaged JAR is generated under the service's `target/` directory. The developer reported the backend packaging sequence completed; the complete JAR inventory and automated test results are not supplied yet. `-DskipTests` is packaging only, not proof of passing backend tests.

For the frontend:

```powershell
cd C:\\Users\\ShopVerse\\frontend\\shopverse-web-new
npm run lint
npm run build
```

The production frontend is generated in `dist/`. A production deployment must serve those static files with SPA route fallback and route `/api` to the gateway via an appropriate reverse proxy. The Vite development proxy is not a production reverse proxy. This project has local build artifacts and a development launcher; public cloud deployment has not been verified.

### Measured frontend optimization 

|Metric|Earlier build|Latest build|
|-|-:|-:|
|Main JS file (minified)|708.43 kB|537.78 kB|
|Main JS file (gzip)|209.68 kB|175.78 kB|
|Build time|3.77 s|2.75 s|
|Transformed modules|2839|2842|

The main JavaScript file decreased by 170.65 kB, or approximately 24.1%. The latest build shows multiple separate customer/admin route chunks and completed in 2.75 seconds. Build times are individual observations, not a benchmark. The main chunk still exceeds the 500 kB warning threshold; this nonfatal warning remains. Total bundle download and real-world page speed have not been independently benchmarked. A prior lint run passed; latest lint output should be retained in the final testing evidence.

## 11\. Required case study demonstration

A customer purchases three products, completes the payment and tracks the order through different delivery stages.

Suggested demo basket using the recorded catalogue prices (one unit each): USB Type-C Cable (₹499), boAt Rockerz 450 (₹1,499), Nike Revolution 7 (₹3,499). Subtotal ₹5,497; verify current stock, prices and server-calculated delivery charges before checkout.

1. Register or log in as a customer; search/filter the catalogue.
2. Add the three distinct products and verify their quantities, subtotal and stock availability.
3. Select a delivery address and place the order.
4. Complete a Razorpay test-mode payment and verify the order is paid and confirmed.
5. Wait for automatic shipment creation, then verify the estimated date and tracking number.
6. Track the confirmed, processing, shipped, out-for-delivery and delivered stages. Use the 2-minute demo setting for a fast demonstration of newly created automatic shipments, or observe the 48-hour mode over time.
7. Verify inventory effects, customer notifications, order history and review submission. Verify matching order/payment/shipment details in the admin portal.

The workflow is implemented and the developer confirmed the review UI and automation correction work. The exact three-distinct-product scenario and full 48-hour elapsed-time verification remain final acceptance evidence to collect.

## 12\. API overview

All public/customer/admin API requests go through the gateway at port 8080. Authenticated requests use `Authorization: Bearer <token>`. The `/api/auth`, `/api/users`, `/api/products`, `/api/categories`, `/api/reviews`, `/api/cart`, `/api/wishlist`, `/api/orders`, `/api/payments`, `/api/inventory`, `/api/delivery` and `/api/notifications` route families are configured in the supplied gateway source. Admin operation families include `/api/auth/admin/customers`, `/api/orders/admin`, `/api/payments/admin`, `/api/inventory/admin`, `/api/delivery/admin` and `/api/notifications/admin`. Customer shipment lookup is `GET /api/delivery/orders/{orderId}`; history is `GET /api/delivery/orders/{orderId}/history`. Internal routes are service-to-service and must not be exposed as normal customer operations. A comprehensive endpoint reference requires the latest controller mappings and DTOs.

## 13\. Verification status and known limitations

|Area|Recorded status|
|-|-|
|Core customer and admin features|Implemented; developer confirms working workflow and review submission|
|Required services|All seven required services implemented, plus four additional services|
|Unauthorized gateway and direct internal Order Service access|Observed 404/401 rejection for the tested routes, including invalid key requests|
|Role-based protections|Implemented; full customer/admin security test results to be retained|
|Local launcher|Startup, status and process-tracking fixes were exercised; developer reports delivery key issue resolved|
|Backend packaging|Developer reported completion; JAR list and test-run evidence still to be retained|
|Frontend build|Successful, Vite 8.4.6, 2.75 s; remaining >500 kB warning|
|Payment integration|Razorpay test mode; high-value payment limitation was previously deferred|
|Delivery integration|Simulated delivery only; no external logistics fulfillment|
|Production deployment|Build preparation only; no verified live hosting, production security audit or load test|

A successful local demo does not certify commercial production readiness. Retain test evidence, review complete secrets exposure/Git history before sharing, and verify concurrency, cross-customer authorization, payment retry, stock consistency and restart behavior during final acceptance.

## 📖 Website Demo & User Guide

[View Complete ShopVerse User Guide](./SHOPVERSE_USER_GUIDE.md)





