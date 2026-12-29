# Import supplied CSV data with MySQL Workbench

1. Run `schema.sql` in a Workbench SQL tab. It creates `logismart` and the three tables.
2. Use **Server → Data Import** only for SQL dumps; for CSV use the table import wizard described below.
3. In the SCHEMAS panel refresh `logismart`.
4. Right-click `delivery_orders` → **Table Data Import Wizard** → choose `data/delivery_orders.csv`.
5. Choose existing table `delivery_orders`; map all 13 columns by matching header names. Confirm comma delimiter, first row contains column names, UTF-8, then Next/Import.
6. Repeat for `vehicle_master.csv` (7 columns) and `zone_distance_matrix.csv` (3 columns).
7. Run:
   `SELECT COUNT(*) FROM delivery_orders;` (expected 1800)
   `SELECT COUNT(*) FROM vehicle_master;` (expected 52)
   `SELECT COUNT(*) FROM zone_distance_matrix;` (expected 144)
8. Verify sample rows with `SELECT * FROM delivery_orders LIMIT 5;`.

CSV files are included in `data/`. Do not import the Excel `.xlsx` files directly; use the prepared CSV exports.
