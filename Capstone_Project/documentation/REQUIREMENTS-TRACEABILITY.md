# ShopVerse — Requirements Traceability Matrix

**Project:** Online Shopping and E-Commerce Platform  
**Developer:** Amara Sri Harsha  
**Roll number:** 2300080353  
**Scope:** WTN Phase 2 capstone, local development and test-mode demonstration

## 1. Problem statement

Develop an e-commerce application that enables customers to browse products, add products to a shopping cart, place orders, make payments and track deliveries.

ShopVerse implements the nine required functional modules, all seven required business microservices and additional supporting functionality. The developer reports the core shopping workflow and reviews are working. This document distinguishes implemented or developer-reported features from final acceptance evidence that has not yet been supplied.

## 2. Mandatory functional requirements

The endpoint paths below are examples from the supplied controller inventory, not exhaustive lists. All paths are relative to the API gateway unless explicitly internal.

| ID | Required module | ShopVerse implementation | Principal service(s) | Representative API / screen | Acceptance check | Recorded status |
|---|---|---|---|---|---|---|
| FR-01 | Customer Registration and Login | Register, sign in, JWT-based authentication, sign out | Auth, User | POST /api/auth/register; POST /api/auth/login; GET /api/auth/me; login/register pages | Register a test account, log in, use protected route, reject invalid credentials | Implemented; developer reports working |
| FR-02 | Product and Category Management | Catalogue, product/category creation and editing, activation/deactivation, administration | Product | GET /api/products; POST /api/products; PUT /api/products/{id}; GET /api/categories; admin products/categories | Admin creates or updates test product; customer sees eligible active product | Implemented; admin listing and USB product creation demonstrated |
| FR-03 | Product Search and Filtering | Search by keyword, category, brand, price, sorting and pagination | Product | GET /api/products?keyword=USB; query parameters categoryId, brand, minPrice, maxPrice, sortBy, direction, page, size | Search, filter and sort; verify matching products and empty-result behavior | Implemented; search API observed; final test evidence pending |
| FR-04 | Shopping Cart Management | Add, update and remove items; clear cart, validate checkout | Cart, Product, Inventory | GET /api/cart; POST /api/cart/items; PUT /api/cart/items/{itemId}; DELETE /api/cart/items/{itemId}; POST /api/cart/checkout/validate | Add three different available products, change quantity, verify totals and stock validation | Implemented; developer reports working |
| FR-05 | Wishlist Management | Save, list, remove and move wishlist items to cart | Cart | GET /api/wishlist; POST /api/wishlist/items; POST /api/wishlist/items/{itemId}/move-to-cart | Save item, remove item, move item to cart and verify resulting quantity | Implemented; final evidence pending |
| FR-06 | Order Placement | Address selection, checkout, reservation, order history and cancellation where permitted | Order, User, Cart, Inventory | POST /api/orders; GET /api/orders; GET /api/orders/{orderId}; PATCH /api/orders/{orderId}/cancel | Place order with valid address and stock; verify order items, amount and status | Implemented; order listings and completed orders demonstrated |
| FR-07 | Payment Processing | Razorpay test checkout, signature verification, payment status, transaction history and retry synchronization | Payment, Order | POST /api/payments/create; POST /api/payments/verify; POST /api/payments/failure; GET /api/payments/orders/{orderId} | Complete test-mode payment; verify order/payment state; handle failed test payment | Implemented; successful payments reported; high-value test payment limitation previously deferred |
| FR-08 | Inventory Management | Total, reserved and available stock, adjustments, thresholds, availability, reservation and stock transaction history | Inventory, Order | GET /api/inventory; POST /api/inventory; PATCH /api/inventory/product/{productId}/add; GET /api/inventory/product/{productId}/availability | Verify stock reservation and confirmation during checkout; adjust stock; reject excess quantity | Implemented; inventory page and stock operations demonstrated |
| FR-09 | Order Tracking and Reviews | Shipment tracking, expected delivery date, status history, ratings and reviews | Delivery, Order, Product | GET /api/delivery/orders/{orderId}; GET /api/delivery/orders/{orderId}/history; GET/POST /api/reviews/product/{productId} | Follow delivery stages, verify matching status, submit/retrieve eligible product review | Implemented; delivered tracking and developer-reported review functionality |

All nine mandatory functional modules are represented in the implemented project. The final exact case-study run and comprehensive acceptance checklist remain to be recorded.

## 3. Required and additional microservices

| ID | Application | Classification | Local port | Responsibility |
|---|---|---|---:|---|
| MS-01 | Auth Service | Required | 8081 | Authentication, account security |
| MS-02 | Product Service | Required | 8083 | Products, categories, search, reviews |
| MS-03 | Cart Service | Required | 8084 | Cart, wishlist and checkout validation |
| MS-04 | Order Service | Required | 8085 | Order lifecycle |
| MS-05 | Payment Service | Required | 8086 | Razorpay test payments |
| MS-06 | Inventory Service | Required | 8087 | Stock and reservations |
| MS-07 | Delivery Service | Required | 8088 | Shipment and tracking |
| MS-08 | User Service | Additional | 8082 | Customer profiles and addresses |
| MS-09 | Notification Service | Additional | 8089 | Customer and admin notifications |
| MS-10 | API Gateway | Additional | 8080 | API routing |
| MS-11 | Service Registry | Additional | 8761 | Eureka discovery |

The React/Vite application uses port 5173 during local development. MySQL, Kafka and Mailpit are supporting infrastructure, not counted as business microservices.

## 4. Additional functional capabilities

| ID | Feature | Implementation / evidence | Final acceptance |
|---|---|---|---|
| AF-01 | Admin portal | Separate dashboard and management pages for catalogue, inventory, orders, payments, shipments, customers and notifications | Verify admin access, each management page and key operations |
| AF-02 | Customer profile and address book | Profile and multiple delivery addresses; default address selection | Create/edit/delete test address, select default |
| AF-03 | Forgot/reset password | Password reset endpoints and local Mailpit email testing | Verify reset flow and token expiration |
| AF-04 | Automatic simulated shipment | Delivery scheduler discovers eligible paid/confirmed orders; creates shipment | Verify eligible orders for multiple customer accounts |
| AF-05 | Expected delivery date | Backend-derived estimate displayed in customer order and tracking screens | Confirm estimate is returned for new eligible shipment |
| AF-06 | Automated delivery stages | Configurable 48-hour simulated delivery or 120-second demonstration; progression through fulfillment stages | Record complete demo progression and verify configured duration |
| AF-07 | Manual shipment administration | Shipment creation/status management, courier/tracking/history, synchronization retry | Verify valid admin updates do not conflict with automatic delivery |
| AF-08 | Inventory history and alerts | Stock transaction history, low-stock and out-of-stock views | Check stock changes and thresholds |
| AF-09 | Customer directory | Admin list, search, customer summaries, profile/address and order history | Verify filter and selected-customer order history |
| AF-10 | Notification system | Kafka-driven notification integration; unread count, read/unread filtering, mark read, delete, admin listing | Verify notification after test order events and role/ownership controls |
| AF-11 | Payment/order synchronization | Payment transaction details, synchronization retry, intermediate status management | Verify failed/retried payment without duplicate order or stock effects |
| AF-12 | Developer branding | Shared customer and admin layout copyright notice | Verify the name and copyright on both layouts |
| AF-13 | Product presentation | Product images, fallback, prices, ratings and review counts | Verify catalogue and product details across devices |

The developer has reported working features; independent testing of every acceptance condition is not claimed.

## 5. Non-functional and engineering requirements

| ID | Area | Implementation / recorded evidence | Outstanding checks or limitations |
|---|---|---|---|
| NFR-01 | Modular architecture | Eleven backend applications, gateway, Eureka and distinct business responsibilities | Verify cross-service failure recovery |
| NFR-02 | Authentication and authorization | Spring Security, JWT, role-based routes, internal service credentials | Complete role and cross-customer ownership tests; no production audit claimed |
| NFR-03 | Internal endpoint boundary | Gateway removes internal key header; earlier direct absent/invalid-key tests returned 401; one gateway internal route returned 404 | Review all internal endpoints and security configuration |
| NFR-04 | Validation and error handling | Jakarta validation and service-level exceptions | Test invalid inputs, malformed requests, missing resources and conflicts |
| NFR-05 | Persistence | MySQL and Spring Data JPA | Database ER documentation and actual schema verification pending |
| NFR-06 | Event processing | Kafka notification topics and dead-letter topic | Dedicated persistent Kafka provisioning and startup checks pending |
| NFR-07 | Frontend performance | Lazy loading and route chunks; main minified JS reduced from 708.43 kB to 537.78 kB in recorded builds | Main chunk exceeds 500 kB warning threshold; no load test or production benchmark |
| NFR-08 | Build quality | Developer reported successful backend packaging; frontend lint and production build passed in observed output | Re-run latest lint/build and record automated backend test results |
| NFR-09 | Local operational support | Start, stop, status, restart scripts and encrypted local credential loader | Clean-start validation; managed process and broker availability checks |
| NFR-10 | Secret management | Sensitive settings supplied via environment variables; local encrypted credential files intended to stay outside repository | Review staged files and existing Git history before publication |
| NFR-11 | Usability | Customer storefront and distinct administration portal, shared layouts, search and status indicators | Verify mobile layouts and basic keyboard accessibility |
| NFR-12 | Documentation | README, architecture, API reference and this traceability matrix | ER diagram, final acceptance evidence and setup updates pending |

## 6. Required case-study traceability

**Scenario:** A customer purchases three products, completes payment and tracks the order through different delivery stages.

| Stage | Requirements covered | Expected outcome |
|---|---|---|
| Register or log in | FR-01 | Authenticated customer session |
| Browse and search | FR-02, FR-03 | Three active, available products identified |
| Save or add products | FR-04, FR-05 | Basket contains three distinct products; wishlist behavior verified separately |
| Select address and place order | FR-06, FR-08 | Order created; quantities reserved, server totals verified |
| Complete payment | FR-07 | Valid Razorpay test payment, confirmed order after synchronization |
| Automatic shipment | FR-09, AF-04, AF-05 | Shipment created, expected date and tracking number available |
| Track fulfillment | FR-09, AF-06 | Confirmed, processing, shipped, out for delivery and delivered stages |
| Verify stock and notifications | FR-08, AF-10 | Inventory quantities and related notifications consistent |
| Submit review | FR-09 | Eligible review accepted and visible |
| Admin verification | AF-01 | Corresponding order, payment, inventory and shipment data visible to admin |

Suggested demonstration basket using previously recorded catalogue prices: one USB Type-C Cable (₹499), one boAt Rockerz 450 (₹1,499), and one Nike Revolution 7 (₹3,499). Recorded indicative subtotal: ₹5,497. Verify current prices, availability and delivery charges before purchasing. All payments and delivery are test-mode/simulation only.

## 7. Evidence and completion status

Evidence already supplied in the project conversation includes:
- Customer and administration pages showing inventory, products, orders, delivered shipment tracking and customer management.
- Developer confirmation that mandatory functions and reviews work.
- Successful Maven packaging report and successful Vite build output.
- Earlier internal endpoint rejection checks.
- Local process status output and resolved startup troubleshooting.

The final three-distinct-product case-study execution, documented full regression and authorization checks, database schema verification and final repository audit are still pending. This matrix does not declare all tests passed or represent a measured test-coverage percentage. The project is not certified for production or live commercial payment and courier operation.

## 8. Documentation links

- [Project overview](../README.md)
- [Software architecture](./ARCHITECTURE.md)
- [API reference](./API-REFERENCE.md)

Planned additional deliverables: DATABASE-DESIGN.md and TEST-REPORT.md.

---

© 2026 ShopVerse | Developed by Amara Sri Harsha.
