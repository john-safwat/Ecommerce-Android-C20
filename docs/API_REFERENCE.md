# Route E-Commerce API Reference
## Postman Collection Specification (`ecommerce.routemisr.com`)

| Metadata | Details |
| :--- | :--- |
| **Source Collection** | [Route_Ecommerce_App.postman_collection.json](./api/Route_Ecommerce_App.postman_collection.json) |
| **Base URL** | `https://ecommerce.routemisr.com` |
| **API Versions** | `/api/v1` (Core) & `/api/v2` (Cart v2 with Coupons, Cash Orders v2) |
| **Auth Mechanism** | JWT passed in custom HTTP header: `token: <jwt>` |
| **Total Endpoints** | 41 endpoints across 11 resource groups |

---

## 1. Authentication & Users (9 Endpoints)

| # | Method | Path | Auth | Request Body / Query Params | Purpose |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | `POST` | `/api/v1/auth/signup` | No | `{ "name", "email", "password", "rePassword", "phone" }` | Register new customer account |
| 2 | `POST` | `/api/v1/auth/signin` | No | `{ "email", "password" }` | Authenticate user and receive JWT `token` |
| 3 | `GET` | `/api/v1/auth/verifyToken` | `token` | — | Validate stored JWT session (used on Splash) |
| 4 | `POST` | `/api/v1/auth/forgotPasswords` | No | `{ "email" }` | Send 6-digit password reset code to email |
| 5 | `POST` | `/api/v1/auth/verifyResetCode` | No | `{ "resetCode" }` | Verify 6-digit reset code |
| 6 | `PUT` | `/api/v1/auth/resetPassword` | No | `{ "email", "newPassword" }` | Set new password after code verification |
| 7 | `PUT` | `/api/v1/users/changeMyPassword` | `token` | `{ "currentPassword", "password", "rePassword" }` | Change password for logged-in user |
| 8 | `PUT` | `/api/v1/users/updateMe/` | `token` | `{ "name", "email", "phone" }` | Update logged-in user profile data |
| 9 | `GET` | `/api/v1/users` | No | `?limit=10&keyword=...` | List users (admin/reference endpoint) |

---

## 2. Categories (2 Endpoints)

| # | Method | Path | Auth | Query Params | Purpose |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 10 | `GET` | `/api/v1/categories` | No | `?limit=&page=&keyword=` | Fetch paginated categories list |
| 11 | `GET` | `/api/v1/categories/{categoryId}` | No | — | Fetch single category by ID |

---

## 3. SubCategories (3 Endpoints)

| # | Method | Path | Auth | Query Params | Purpose |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 12 | `GET` | `/api/v1/subcategories` | No | `?limit=` | Fetch all subcategories |
| 13 | `GET` | `/api/v1/subcategories/{subcategoryId}` | No | — | Fetch specific subcategory by ID |
| 14 | `GET` | `/api/v1/categories/{categoryId}/subcategories` | No | — | Fetch all subcategories belonging to a category (Categories screen right pane) |

---

## 4. Brands (2 Endpoints)

| # | Method | Path | Auth | Query Params | Purpose |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 15 | `GET` | `/api/v1/brands` | No | `?limit=&keyword=` | Fetch paginated brands list |
| 16 | `GET` | `/api/v1/brands/{brandId}` | No | — | Fetch specific brand by ID |

---

## 5. Products (2 Endpoints)

| # | Method | Path | Auth | Query Params | Purpose |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 17 | `GET` | `/api/v1/products` | No | `?limit=&page=&sort=&fields=&price[gte]=&price[lte]=&keyword=&brand=&category[in]=` | Fetch/filter/sort/search products (supports multiple `category[in]` params, e.g. `sort=-price`) |
| 18 | `GET` | `/api/v1/products/{productId}` | No | — | Fetch full product details by ID |

---

## 6. Wishlist (3 Endpoints)

| # | Method | Path | Auth | Request Body | Purpose |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 19 | `GET` | `/api/v1/wishlist` | `token` | — | Get logged-in user's saved wishlist products |
| 20 | `POST` | `/api/v1/wishlist` | `token` | `{ "productId": "<id>" }` | Add a product to wishlist |
| 21 | `DELETE` | `/api/v1/wishlist/{productId}` | `token` | — | Remove a product from wishlist |

---

## 7. User Addresses (4 Endpoints)

| # | Method | Path | Auth | Request Body | Purpose |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 22 | `GET` | `/api/v1/addresses` | `token` | — | Get all saved shipping addresses for logged-in user |
| 23 | `GET` | `/api/v1/addresses/{addressId}` | `token` | — | Get specific address by ID |
| 24 | `POST` | `/api/v1/addresses` | `token` | `{ "name", "details", "phone", "city" }` | Add a new shipping address |
| 25 | `DELETE` | `/api/v1/addresses/{addressId}` | `token` | — | Remove a saved address |

---

## 8. Cart — v2 (Recommended, 6 Endpoints) & v1 (Legacy, 5 Endpoints)

> **Implementation Guidance:** Prefer **`/api/v2/cart`** for new features as it uses typed integer `count` values and adds **Coupon** support (`applyCoupon`). `/api/v1/cart` is retained in the collection for backward compatibility.

### Cart v2 (`/api/v2/cart`)
| # | Method | Path | Auth | Request Body | Purpose |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 26 | `POST` | `/api/v2/cart` | `token` | `{ "productId": "<id>" }` | Add product to cart |
| 27 | `GET` | `/api/v2/cart` | `token` | — | Get logged-in user's cart |
| 28 | `PUT` | `/api/v2/cart/{productId}` | `token` | `{ "count": 2 }` *(Int)* | Update cart item quantity |
| 29 | `DELETE` | `/api/v2/cart/{productId}` | `token` | — | Remove specific product from cart |
| 30 | `DELETE` | `/api/v2/cart` | `token` | — | Clear entire user cart |
| 31 | `PUT` | `/api/v2/cart/applyCoupon` | `token` | `{ "couponName": "<code >" }` | Apply promotional coupon to cart |

### Cart v1 (`/api/v1/cart` — Legacy)
| # | Method | Path | Auth | Request Body | Purpose |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 32 | `POST` | `/api/v1/cart` | `token` | `{ "productId": "<id>" }` | Add product to cart (v1) |
| 33 | `GET` | `/api/v1/cart` | `token` | — | Get logged-in user's cart (v1) |
| 34 | `PUT` | `/api/v1/cart/{productId}` | `token` | `{ "count": "1" }` *(String)* | Update cart item quantity (v1) |
| 35 | `DELETE` | `/api/v1/cart/{productId}` | `token` | — | Remove specific cart item (v1) |
| 36 | `DELETE` | `/api/v1/cart` | `token` | — | Clear entire user cart (v1) |

---

## 9. Product Reviews (6 Endpoints)

| # | Method | Path | Auth | Request Body | Purpose |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 37 | `POST` | `/api/v1/products/{productId}/reviews` | `token` | `{ "review": "Great product", "rating": 5 }` | Submit a review & rating for a product |
| 38 | `GET` | `/api/v1/products/{productId}/reviews` | No | — | List all reviews for a specific product |
| 39 | `GET` | `/api/v1/reviews` | No | — | List all reviews |
| 40 | `GET` | `/api/v1/reviews/{reviewId}` | No | — | Get single review by ID |
| 41 | `PUT` | `/api/v1/reviews/{reviewId}` | `token` | `{ "review": "Updated review", "rating": 4 }` | Update own review (owner only) |
| 42 | `DELETE` | `/api/v1/reviews/{reviewId}` | `token` | — | Delete own review (owner/admin) |

---

## 10. Orders & Checkout (5 Endpoints)

| # | Method | Path | Auth | Request Body / Query Params | Purpose |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 43 | `POST` | `/api/v2/orders/{cartId}` | `token` | `{ "shippingAddress": { "details", "phone", "city", "postalCode" } }` | Create Cash on Delivery (COD) order from Cart (v2) |
| 44 | `POST` | `/api/v1/orders/{cartId}` | `token` | `{ "shippingAddress": { "details", "phone", "city" } }` | Create Cash on Delivery (COD) order (v1) |
| 45 | `POST` | `/api/v1/orders/checkout-session/{cartId}` | `token` | Query: `?url=<redirectUrl>`<br>Body: `{ "shippingAddress": { "details", "phone", "city" } }` | Create online card payment checkout session |
| 46 | `GET` | `/api/v1/orders/user/{userId}` | No | — | Fetch order history for a specific user |
| 47 | `GET` | `/api/v1/orders/` | No | — | Fetch all orders (admin/reference endpoint) |

---

## 11. Standard Headers & Error Format
- **JSON Request Header:** `Content-Type: application/json`
- **Auth Header:** `token: <JWT>` (used on all authenticated routes; do **not** prefix with `Bearer `)
- **Error Payload:** Non-2xx responses typically return `{ "statusMsg": "fail", "message": "<human readable error>" }`, which is parsed automatically by `core/network/SafeCall.kt` (`extractApiErrorMessage`).
