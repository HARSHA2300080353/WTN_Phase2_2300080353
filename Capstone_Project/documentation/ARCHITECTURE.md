# ShopVerse — Software Architecture

**Online Shopping and E-Commerce Platform**  
**Developed by:** Amara Sri Harsha  
**Architecture:** Spring Boot microservices with a React frontend  
**Scope:** Local development and simulated e-commerce demonstration

## 1. Architecture overview

ShopVerse separates customer-facing and administrative functionality from business services. The React application uses common layouts for the customer storefront and administration portal, with role-protected routes. An API gateway routes API requests to independently running Spring Boot services, registered through Eureka. MySQL provides persistent storage, Kafka supports asynchronous notifications, and Razorpay test mode provides the payment integration. Delivery progression is simulated by the Delivery Service.

The assignment's seven required business microservices are Auth, Product, Cart, Order, Payment, Inventory and Delivery. ShopVerse additionally includes User Service, Notification Service, API Gateway and Service Registry, for eleven backend applications in total.

## 2. Logical system diagram

```mermaid
flowchart TB
    C[Customer] --> UI[React storefront]
    A[Administrator] --> ADMIN[React admin portal]
    UI --> GW[API Gateway :8080]
    ADMIN --> GW

    subgraph Services["Spring Boot business microservices"]
        AUTH[Auth :8081]
        USER[User :8082]
        PRODUCT[Product :8083]
        CART[Cart :8084]
        ORDER[Order :8085]
        PAYMENT[Payment :8086]
        INVENTORY[Inventory :8087]
        DELIVERY[Delivery :8088]
        NOTIF[Notification :8089]
    end

    GW --> AUTH & USER & PRODUCT & CART & ORDER
    GW --> PAYMENT & INVENTORY & DELIVERY & NOTIF
    REG[Eureka :8761] -. Discovery .-> GW
    Services -. Registration .-> REG

    ORDER <-->|Stock reservation and confirmation| INVENTORY
    PAYMENT -->|Internal payment updates| ORDER
    DELIVERY -->|Internal delivery updates| ORDER
    PAYMENT --> RP[Razorpay test mode]
    AUTH --> MAIL[Mailpit SMTP :1025]

    Services --> DB[(MySQL :3306)]
    Services -. Event integration .-> KAFKA[Kafka :9092]
    KAFKA --> NOTIF
```

This diagram shows logical responsibilities and major integrations rather than every method call. MySQL is the persistence infrastructure; this diagram does not assert that services share a single database schema. Actual schema, table and foreign-key names will be documented after inspecting the entity models. The Kafka connection represents event integration, not a claim that every service publishes events.

## 3. Service responsibilities

| Application | Port | Responsibility |
|---|---:|---|
| Service Registry | 8761 | Eureka service registration and discovery |
| API Gateway | 8080 | Public API routing and boundary for external traffic |
| Auth Service | 8081 | Registration, login, JWT and password reset; admin customer directory |
| User Service | 8082 | Customer profiles and delivery addresses |
| Product Service | 8083 | Catalogue, categories, search/filtering and product reviews |
| Cart Service | 8084 | Shopping cart, quantities and wishlist |
| Order Service | 8085 | Checkout/order lifecycle, payment and fulfillment status, order history |
| Payment Service | 8086 | Razorpay test payments, verification and synchronization |
| Inventory Service | 8087 | Total, reserved and available stock; stock transactions and thresholds |
| Delivery Service | 8088 | Shipments, tracking history, estimated dates and automatic simulated delivery |
| Notification Service | 8089 | Notification consumption, persistence, customer/admin notification APIs |
| React frontend | 5173 | Customer and administrator interfaces (Vite development server) |

### Supporting infrastructure

| Component | Local port | Role |
|---|---:|---|
| MySQL | 3306 | Application persistence |
| Apache Kafka | 9092 | Asynchronous notification messaging |
| Mailpit | 1025 | Local SMTP testing |
| Mailpit UI | 8025 | Inspect local test email |

The frontend and mail UI ports are for local use. No external production deployment is claimed.

## 4. Frontend architecture

- React Router divides customer and administrator routes.
- The shared StoreLayout supplies the navbar, main page outlet and footer.
- The role-protected AdminLayout supplies management navigation, header, main page outlet and footer.
- AuthProvider, CartProvider, WishlistProvider and NotificationProvider maintain shared application state.
- Axios clients handle public and authenticated API calls.
- Lazy-loaded page modules and Suspense keep page loading separate from the common layouts.
- Both layouts contain a developer copyright notice with an automatically calculated year.

## 5. Main business workflow

The required case study is a customer purchasing three distinct products, paying and tracking delivery.

```mermaid
sequenceDiagram
    actor Customer
    participant UI as React storefront
    participant Order as Order Service
    participant Stock as Inventory Service
    participant Pay as Payment Service
    participant RP as Razorpay test mode
    participant Ship as Delivery Service

    Customer->>UI: Browse, add three products, choose address
    UI->>Order: Place order (via gateway)
    Order->>Stock: Reserve requested stock
    Stock-->>Order: Reservation result
    Order-->>UI: Order awaiting payment
    UI->>Pay: Begin test payment (via gateway)
    Pay->>RP: Create/verify test payment
    Customer->>RP: Complete test checkout
    RP-->>UI: Test payment result
    UI->>Pay: Submit payment result for verification
    Pay->>Order: Protected payment update
    Order->>Stock: Confirm reserved stock
    Order-->>UI: Confirmed order
    Ship->>Order: Discover eligible confirmed orders
    Ship->>Ship: Create shipment and estimated date
    Ship->>Order: Synchronize fulfillment status
    UI->>Ship: Read shipment and tracking (via gateway)
    Ship-->>UI: Tracking number, dates, status and history
```

This is a successful-path logical sequence. It omits retries, validation and intermediate statuses. Payment failure, reservation failure, cancellation and eventual consistency require separate acceptance checks. No real money or courier fulfillment is implied.

### Order and delivery lifecycle

```mermaid
flowchart LR
    PP[Pending payment] --> PI[Payment in progress]
    PI --> PC[Payment confirming]
    PC --> C[Confirmed]
    C --> P[Processing]
    P --> S[Shipped]
    S --> OFD[Out for delivery]
    OFD --> D[Delivered]
```

The diagram shows the main success path, not all permitted transitions. The order model also includes RESERVING, RESERVATION_FAILED, RELEASE_PENDING, CANCELLED and PAYMENT_FAILED. Payment status is maintained separately (PENDING, PAID, FAILED, REFUND_PENDING, REFUNDED). Valid transitions are governed by the backend.

Automatic delivery uses eligible confirmed orders, a configured confirmation cutoff, a polling interval and a simulated duration. The normal local simulation is 48 hours (172800 seconds); a 120-second mode can be used for a quick demo. The expected delivery date comes from the backend shipment data, not a date guessed by the frontend. The scheduler must be enabled and the separate internal delivery credential must match Order Service.

## 6. API and security boundaries

- Customer and administrator traffic enters through the gateway. Protected endpoints require a valid JWT and appropriate role.
- The customer/account UI and admin UI are separated by route protection; backend authorization remains essential.
- The authenticated frontend attaches the bearer token to requests.
- Protected internal payment, inventory and delivery operations are distinct from normal public or customer endpoints.
- Gateway configuration removes the internal service-key header from routed client traffic.
- Direct internal Order Service tests without a key and with an invalid key returned HTTP 401. The gateway delivery-internal path test returned HTTP 404. These are recorded checks, not a complete security audit.
- Credentials are loaded locally through the Windows PowerShell credential helper. The local encrypted credential files are not part of the source repository.
- Publish neither real nor test secret values. Never commit database dumps with customer data, tokens, payment credentials, password reset tokens or private keys.

Detailed endpoint contracts and authorization testing are separate documentation deliverables. Local HTTP and test-mode integration are not a substitute for production TLS, secret management, authorization audit and operational monitoring.

## 7. Messaging and persistence

The Notification Service consumes the Kafka topic `shopverse.notifications.v1`. Its configured dead-letter topic is `shopverse.notifications.v1.DLT`. The service uses `missing-topics-fatal=true` and disables consumer automatic topic creation; required topics must be present before service startup.

A previous local startup failure was traced to the missing topic when the WTN lab Kafka broker occupied port 9092. Reusing that broker with the necessary topics is a temporary local workaround. Dedicated ShopVerse Kafka infrastructure, persistent storage, topic provisioning and startup health checks are remaining operational improvements. Do not delete existing broker data or change ports without coordinating both projects.

Service data is maintained using MySQL/JPA. The detailed database entity-relationship documentation will be derived from actual entity classes and current schema metadata; this document does not invent tables or relationships.

## 8. Local operating model

Prerequisites: supported Java/Maven versions as specified in the service POM files, Node.js/npm, MySQL, Docker Desktop, compatible Kafka, Mailpit and configured databases.

Launch from the project root on Windows:

```powershell
powershell -NoProfile -ExecutionPolicy RemoteSigned -File .\Start-ShopVerse.ps1
```

The launcher loads protected credentials, checks infrastructure, starts services in dependency order and tracks managed processes. Its port check does not guarantee application health or Kafka topic readiness. A repeat invocation is intended to start missing managed services without restarting healthy ones. Stop the application outside active checkout/payment operations.

| Script | Purpose |
|---|---|
| Start-ShopVerse.ps1 | Startup or recovery of stopped services |
| Stop-ShopVerse.ps1 | Stop managed application processes |
| Status-ShopVerse.ps1 | Report managed application status |
| Restart-ShopVerse.ps1 | Restart the managed application |
| Load-ShopVerseCredentials.ps1 | Load or securely prompt for locally required credentials |

## 9. Proposed GitHub repository organization

```text
ShopVerse/
├── README.md
├── .gitignore
├── backend/
│   ├── service-registry/
│   ├── api-gateway/
│   ├── auth-service/
│   ├── user-service/
│   ├── product-service/
│   ├── cart-service/
│   ├── order-service/
│   ├── payment-service/
│   ├── inventory-service/
│   ├── delivery-service/
│   └── notification-service/
├── frontend/
│   └── shopverse-web-new/
├── documentation/
│   ├── ARCHITECTURE.md
│   ├── API-REFERENCE.md
│   ├── DATABASE-DESIGN.md
│   ├── REQUIREMENTS-TRACEABILITY.md
│   └── TEST-REPORT.md
├── Start-ShopVerse.ps1
├── Stop-ShopVerse.ps1
├── Status-ShopVerse.ps1
├── Restart-ShopVerse.ps1
└── Load-ShopVerseCredentials.ps1
```

This is a proposed repository layout; the remaining documentation filenames are planned, not completed. Preserve the actual existing backend and frontend directory structure. Exclude generated `target/`, `node_modules/`, `dist/`, logs, credential files and sensitive local configuration. Review both the staged file list and any existing Git history before publishing. Include only screenshots that do not expose personal data or secrets.

## 10. Verification and remaining work

The developer reported successful core functionality, completed backend builds, successful frontend lint/build, and automatic delivery behavior. The frontend route splitting reduced the measured main application JavaScript chunk from 708.43 kB to 537.78 kB; the nonfatal 500 kB warning remains. Reported manual success is not a substitute for automated test results.

Remaining deliverables:
- API reference from current controllers and DTOs.
- Database design and ER diagram from current entities.
- Requirements traceability for all nine required functions and additional features.
- Permanent Kafka startup/topic provisioning.
- Final three-product end-to-end scenario and negative authorization/stock/payment checks.
- Final Git repository review and documentation packaging.

**Development boundary:** This is a local academic/development implementation using Razorpay test mode and simulated shipping. Live production hosting, real logistics integration, comprehensive security audit and load testing have not been verified.

---

© 2026 ShopVerse | Developed by Amara Sri Harsha.
