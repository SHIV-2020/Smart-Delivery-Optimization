CREATE DATABASE IF NOT EXISTS logismart CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE logismart;
DROP TABLE IF EXISTS zone_distance_matrix;
DROP TABLE IF EXISTS vehicle_master;
DROP TABLE IF EXISTS delivery_orders;
CREATE TABLE delivery_orders (
 order_id VARCHAR(30) PRIMARY KEY, origin_hub VARCHAR(40) NOT NULL, destination_zone VARCHAR(30) NOT NULL,
 distance_km DECIMAL(10,2), package_weight_kg DECIMAL(10,2) NOT NULL, priority VARCHAR(15) NOT NULL,
 delivery_window VARCHAR(30), required_vehicle_type VARCHAR(30) NOT NULL, service_time_min DECIMAL(10,2),
 existing_planned_distance_km DECIMAL(10,2) NOT NULL, existing_estimated_time_min DECIMAL(10,2),
 delay_min DECIMAL(10,2) NOT NULL, delivery_status VARCHAR(20) NOT NULL,
 INDEX idx_hub_type(origin_hub,required_vehicle_type), INDEX idx_zone(destination_zone)
);
CREATE TABLE vehicle_master (
 vehicle_id VARCHAR(30) PRIMARY KEY, hub VARCHAR(40) NOT NULL, vehicle_type VARCHAR(30) NOT NULL,
 capacity_kg DECIMAL(10,2) NOT NULL, cost_per_km_inr DECIMAL(10,2) NOT NULL,
 availability VARCHAR(20) NOT NULL, max_working_minutes INT NOT NULL,
 INDEX idx_vehicle_eligibility(hub,vehicle_type,availability)
);
CREATE TABLE zone_distance_matrix (
 from_location VARCHAR(40) NOT NULL, to_location VARCHAR(40) NOT NULL, distance_km DECIMAL(10,2) NOT NULL,
 PRIMARY KEY(from_location,to_location)
);
