# Smart Delivery Route and Resource Optimization System

**LogiSmart** is a Smart Delivery Route and Resource Optimization System developed using Java, Spring Boot, React, and MySQL. The project analyzes delivery orders, vehicle availability, and distance data to optimize vehicle allocation and estimate delivery distance and transportation costs.

## Technology
- Java 17, Spring Boot 3.3, Maven, JDBC
- React 18, Vite, Axios
- MySQL 8 (manage with MySQL Workbench)
- Git / GitHub

## Project structure
```text
Smart_Delivery_Optimization_Project/
├── backend/                 # Java REST API and allocation/optimization logic
├── frontend/                # React dashboard
├── database/                # MySQL schema and import guide
├── data/                    # CSV exports and supplied source workbooks
├── docs/                    # Windows setup and project documentation
├── scripts/                 # Windows helper scripts
├── README.md
└── docker-compose.yml       # Optional local MySQL container
```

## How the Optimization Works
1. Reads the delivery orders, vehicle master and zone distance matrix stored in MySQL.
2. Sorts orders by priority (High, Medium, Low), then heavier packages first.
3. Filters vehicles by availability, matching origin hub, required vehicle type and per-order capacity.
4. Selects the eligible vehicle with the lowest current assignment count (tie-break: vehicle ID) to balance assignments.
5. Uses the supplied hub-to-zone distance matrix as the optimized distance estimate.
6. Compares the result with `Existing_Planned_Distance_Km` and estimates cost using `Cost_per_Km_INR`.

## Dataset-derived reference results
- Orders: 1,800; vehicles: 52; available vehicles: 47.
- Baseline planned distance: 77,598.98 km.
- Matrix-based optimized distance: 51,835.23 km.
- Distance reduction: 33.20%.
- Baseline estimated cost: ₹789,636.39; matrix-based estimate: ₹527,223.60.
- Historical average delay: 8.76 minutes; historical on-time rate: 67.89%.
- All 1,800 orders have at least one available vehicle meeting hub/type/per-order capacity in this dataset.

**Important assumptions and limitations:** This is a deterministic allocation heuristic, not an industrial vehicle-routing solver. One order is treated as one dispatch assignment and a vehicle may perform multiple dispatch cycles. Capacity is checked per order; vehicle working minutes are not modelled as a shift schedule. The route distance is the supplied direct hub-to-zone matrix value; intermediate stop sequencing, return-to-hub legs, traffic, time windows and dynamic events are not optimized. Historical delay/on-time values are not predicted to improve automatically. Cost is estimated as distance × vehicle cost/km and assumes the same vehicle type/rate for baseline and optimized scenarios.

## Run locally
Follow [`docs/WINDOWS_SETUP.md`](docs/WINDOWS_SETUP.md). In short:
1. Create/import the MySQL database using `database/schema.sql` and `database/README_IMPORT.md`.
2. Start the API from `backend` with `mvn spring-boot:run`.
3. Start the UI from `frontend` with `npm install` then `npm run dev`.
4. Open http://localhost:5173 and click **Run optimization**.

## API
- `GET /api/health`
- `GET /api/dashboard`
- `GET /api/orders?limit=100`
- `POST /api/optimize`

## GitHub
See [`docs/GITHUB_PUBLISHING.md`](docs/GITHUB_PUBLISHING.md). Never commit database passwords, `.env` files, personal data or generated build folders.

## Academic submission note
The workbook is completed as a draft based on the supplied source data and implemented scope. Review the answers, run the application yourself, capture your own screenshots and complete the student declaration only after you have personally tested the project.
