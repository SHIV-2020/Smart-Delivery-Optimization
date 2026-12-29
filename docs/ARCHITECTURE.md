# Architecture and design

```text
Browser (React + Vite)
   | HTTP / JSON
   v
Spring Boot REST API (port 8080)
   |-- ApiController: /health, /dashboard, /orders, /optimize
   |-- OptimizationService: validation filters, priority ordering, vehicle balancing, KPI aggregation
   |-- JdbcTemplate
   v
MySQL 8 database (logismart)
   |-- delivery_orders
   |-- vehicle_master
   `-- zone_distance_matrix
```

## Optimization method
1. Order priority rank: High, Medium, Low; within priority sort descending package weight.
2. Candidate vehicle conditions: Available, same origin hub, same required type, capacity >= package weight.
3. Tie-break selection: lowest current assigned-order count, then lexical vehicle ID.
4. Optimized distance: direct `distance_km` lookup for `(Origin_Hub, Destination_Zone)`.
5. Cost: distance × selected vehicle's `cost_per_km_inr`.
6. Baseline: `Existing_Planned_Distance_Km`; estimated baseline cost uses same vehicle type rate.

## Scope boundary
Capacity is a per-order eligibility test. Vehicles can perform repeated dispatch cycles; this prototype does not model route schedules, cumulative payload, shift duration or multiple-stop sequencing. `Max_Working_Minutes` is retained in the database but not used by the heuristic. The matrix-based distance is a planning estimate, not GPS distance. Historical `Delay_Min` and `Delivery_Status` are baseline indicators only.
