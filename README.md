# SmartPrice Sync

A full-stack marketplace comparison app with a React + Vite frontend and a Spring Boot + MySQL backend. SmartPrice Sync compares online marketplace listings with Chennai offline store inventory, supports JWT authentication, voice search, cart operations, generated large-scale catalog data, local file ingestion from Flipkart/Myntra/Zepto, automatic cheapest-day notifications, and periodic price refresh jobs.

## Features
- React frontend with Tailwind, React Router, Axios, voice search, cart, product detail pages, and map view.
- Spring Boot backend with JWT auth, role-based admin ingestion endpoint, product search/filter/sort APIs, alert/notification APIs, cart APIs, and nearby store ranking.
- MySQL-backed domain model for users, products, listings, offline stores, store inventory, price history, cart, product alerts, and notifications.
- Dynamic ingestion flow that attempts public API fetches and then guarantees 1000+ products via `ProductGeneratorService`.
- Chennai-focused offline store dataset with geolocation, travel estimates, directions links, and expanded store coverage.
- Import pipeline for the provided `flipkart_com-ecommerce_sample.csv`, `myntra202305041052.csv`, and `zepto dataset.xlsx`.
- Scheduled marketplace price refresh every 30 minutes.

## Project Structure
- `backend/` Spring Boot application
- `frontend/` React Vite application
- `database/schema.sql` MySQL schema
- `docs/API.md` API reference

## Backend Setup
1. Create MySQL and run [`database/schema.sql`](C:/projects/New%20folder/database/schema.sql) if you want explicit schema setup.
2. Update [`application.yml`](C:/projects/New%20folder/backend/src/main/resources/application.yml) with your MySQL username/password if needed.
3. Start the backend:
   ```bash
   cd backend
   mvn spring-boot:run
   ```
4. Backend runs at `http://localhost:8080`.

## Frontend Setup
1. Install dependencies:
   ```bash
   cd frontend
   npm install
   ```
2. Optional: copy `.env.example` to `.env` and add a Google Maps API key for interactive markers.
3. Start the frontend:
   ```bash
   cd frontend
   npm run dev
   ```
4. Frontend runs at `http://localhost:5173`.

## Default Admin
- Email: `admin@pricecompare.local`
- Password: `Admin@123`

## Ingestion Flow
- App startup bootstraps the admin user.
- The backend tries public product APIs configured in [`application.yml`](C:/projects/New%20folder/backend/src/main/resources/application.yml).
- If the database still has fewer than 1000 products, the generator creates realistic products, marketplace listings, Chennai store inventory, and price history rows.
- The provided Flipkart, Myntra, and Zepto files are configured in [`application.yml`](C:/projects/New%20folder/backend/src/main/resources/application.yml). Because the Myntra file is very large, local dataset import is manual by default.
- Admin can force reloading with `POST /api/admin/load-products?targetCount=1000`.
- Admin can import all configured local datasets with `POST /api/admin/load-products/local-files`.

## Lowest Price Notifications
- Logged-in users can subscribe from the product details page.
- The backend scheduler checks subscribed products on a timed interval and creates a notification when the current best deal matches or beats the lowest tracked price in `price_history`.
- Notifications are available in the frontend alerts page and through the `/api/notifications` API.

## Current Notes
- Google Maps falls back to an embeddable map until a key is supplied.
- Public API fetching is best-effort; the generator ensures the app still has marketplace-scale data when the APIs are unavailable.
- Large local dataset imports can take time and should be triggered after the backend is up and the admin account is available.

