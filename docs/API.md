# API Documentation

Base URL: `http://localhost:8080/api`

## Auth
- `POST /auth/register`
  - Body: `{ "fullName": "Asha", "email": "asha@example.com", "password": "Secret123" }`
- `POST /auth/login`
  - Body: `{ "email": "asha@example.com", "password": "Secret123" }`

## Products
- `GET /products?page=0&size=12&query=iphone&category=Mobile phones&brand=Apple&minPrice=10000&maxPrice=90000&sortBy=priceAsc`
- `GET /products/search?query=laptop&page=0&size=12`
- `GET /products/filter?category=Fashion&brand=Nike&minPrice=1000&maxPrice=8000&page=0&size=12`
- `GET /products/sort?sortBy=rating&page=0&size=12`
- `GET /products/{productId}?lat=13.0827&lng=80.2707`

## Listings
- `GET /listings/{productId}`

## Nearby Stores
- `GET /stores/nearby?lat=13.0827&lng=80.2707&productId=1`

## Cart
Requires `Authorization: Bearer <token>`
- `GET /cart`
- `POST /cart`
  - Body: `{ "productId": 1, "quantity": 2 }`
- `DELETE /cart/{productId}`

## Alerts
Requires `Authorization: Bearer <token>`
- `GET /alerts`
- `POST /alerts`
  - Body: `{ "productId": 1 }`
- `DELETE /alerts/{productId}`

## Notifications
Requires `Authorization: Bearer <token>`
- `GET /notifications`
- `PUT /notifications/{notificationId}/read`

## Admin
Requires admin JWT (`admin@pricecompare.local` / `Admin@123` after bootstrap)
- `POST /admin/load-products?targetCount=1000&includeLocalFiles=false`
- `POST /admin/load-products/local-files`

## Notes
- On startup, the backend tries public product APIs first and then fills any remaining gap with generated data until the configured minimum count is reached.
- Local file imports are configured for Flipkart CSV, Myntra CSV, and Zepto XLSX in `application.yml` and can be triggered manually through the admin API.
- Marketplace listing prices refresh automatically every 30 minutes.
- Automatic cheapest-day notifications are generated for subscribed viewed products whenever the best tracked price reaches a new historical low.
- Store proximity uses Haversine distance ranking for Chennai offline inventory and includes Google Maps directions from the user’s current location.

