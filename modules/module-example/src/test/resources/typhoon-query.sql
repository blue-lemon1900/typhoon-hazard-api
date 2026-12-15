-- 仅包含接口查询涉及的列，测试库不依赖 PostGIS。
CREATE SCHEMA typhoon;

CREATE TABLE typhoon.typhoon_list (
    id varchar PRIMARY KEY, list_year smallint, nmc_id bigint, name_en varchar, name_zh varchar,
    source_code varchar, secondary_code varchar, auxiliary_no bigint, name_meaning varchar, status smallint
);
INSERT INTO typhoon.typhoon_list (id, list_year, nmc_id, status, name_zh) VALUES
    ('a', 2025, 12, 1, '测试台风'), ('b', 2025, 11, 1, '热带低压'), ('c', 2024, 5, 1, '历史台风');

CREATE TABLE typhoon.typhoon_landfall (typhoon_id varchar, landfall_at timestamp with time zone);
INSERT INTO typhoon.typhoon_landfall VALUES
    ('a', '2025-07-13 10:00:00+08'), ('a', '2025-07-12 08:00:00+08'), ('c', '2024-08-01 00:00:00+08');

CREATE TABLE typhoon.typhoon_observation (
    id varchar PRIMARY KEY, typhoon_id varchar, nmc_point_id bigint, observed_at timestamp with time zone,
    longitude numeric(9,6), latitude numeric(8,6), intensity varchar, pressure_hpa numeric, wind_speed_ms numeric,
    move_direction varchar, move_speed_kmh numeric
);
INSERT INTO typhoon.typhoon_observation (id, typhoon_id, nmc_point_id, observed_at, longitude, latitude, wind_speed_ms) VALUES
    ('p1', 'a', 123, '2025-07-12 08:00:00+08', 120, 24, 28),
    ('p2', 'a', 1920000000000000101, '2025-07-12 02:00:00+08', 181.25, 25.75, 30.5),
    ('p3', 'b', NULL, '2025-07-11 08:00:00+08', 122, 25, 30);

CREATE TABLE typhoon.typhoon_wind_radius (
    id varchar, typhoon_id varchar, observation_id varchar, wind_code varchar, wind_level smallint,
    radius_ne_km smallint, radius_se_km smallint, radius_sw_km smallint, radius_nw_km smallint
);
INSERT INTO typhoon.typhoon_wind_radius VALUES
    ('r1', 'a', 'p2', '50KTS', 10, 60, 50, 55, 65), ('r2', 'a', 'p2', '30KTS', 7, 200, 190, 180, 210);

CREATE TABLE typhoon.typhoon_forecast (
    id varchar, typhoon_id varchar, observation_id varchar, agency varchar, base_time timestamp with time zone,
    lead_hours smallint, valid_time timestamp with time zone, longitude numeric(9,6), latitude numeric(8,6),
    intensity varchar, pressure_hpa numeric, wind_speed_ms numeric
);
INSERT INTO typhoon.typhoon_forecast (id, typhoon_id, observation_id, agency, base_time, lead_hours, longitude, latitude) VALUES
    ('f1', 'a', 'p2', 'JMA', '2025-07-12 02:00:00+08', 6, 122.125, 25.5),
    ('f2', 'a', 'p2', 'CMA', '2025-07-12 02:00:00+08', 12, 122.125, 25.5),
    ('f3', 'a', 'p2', 'CMA', '2025-07-12 02:00:00+08', 6, 122.125, 25.5),
    ('f4', 'a', 'p1', 'CMA', '2025-07-12 08:00:00+08', 6, 122.125, 25.5),
    ('f5', 'b', 'p2', 'CMA', '2025-07-12 02:00:00+08', 6, 122.125, 25.5);

CREATE TABLE typhoon.station (
    id varchar PRIMARY KEY, station_code varchar, station_name varchar, longitude numeric(9,6), latitude numeric(8,6)
);
INSERT INTO typhoon.station (id, station_code, station_name, longitude, latitude) VALUES
    ('s1', '001', '一号站', 120.125, 25.5),
    ('s3', '003', '东侧站', 175, 5),
    ('s4', '004', '西侧站', 185, -5);

CREATE TABLE typhoon.typhoon_station_impact (
    id varchar, typhoon_id varchar, station_id varchar, min_distance_km numeric, hazard_index numeric, hazard_index_normalized numeric(7,6),
    hazard_level smallint, max_wind_level smallint
);
INSERT INTO typhoon.typhoon_station_impact VALUES
    ('i1', 'a', 's1', 25, 5.25, 0.856231, 3, 10),
    ('i2', 'a', 's2', 12, NULL, NULL, NULL, NULL),
    ('i3', 'b', 's1', 10, 9, 1.000000, 4, 7),
    ('i4', 'b', 's3', 11, 8, 0.000000, 3, 7),
    ('i5', 'b', 's4', NULL, NULL, NULL, NULL, NULL);
