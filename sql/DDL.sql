create table typhoon.typhoon_list
(
    id             varchar(36) default (uuidv7())::character varying not null
        primary key,
    list_year      smallint                                          not null
        constraint typhoon_list_list_year_check
            check ((list_year >= 1000) AND (list_year <= 9999)),
    nmc_id         bigint                                            not null,
    name_en        varchar(64)                                       not null,
    name_zh        varchar(32),
    source_code    varchar(16)                                       not null,
    secondary_code varchar(16),
    auxiliary_no   bigint,
    name_meaning   varchar(255),
    status         smallint                                          not null
        constraint typhoon_list_status_check
            check (status = ANY (ARRAY [0, 1]))
);

comment on table typhoon.typhoon_list is '年度台风列表，含未命名的热带气旋';

comment on column typhoon.typhoon_list.id is '台风记录主键，可传入雪花 ID 或 UUID，省略时自动生成 UUIDv7';

comment on column typhoon.typhoon_list.list_year is '台风列表所属年份';

comment on column typhoon.typhoon_list.nmc_id is '中央气象台的台风记录 ID';

comment on column typhoon.typhoon_list.name_en is '台风英文名称，nameless 表示未命名';

comment on column typhoon.typhoon_list.name_zh is '台风中文名称或热带气旋类别';

comment on column typhoon.typhoon_list.source_code is '中央气象台提供的台风编号';

comment on column typhoon.typhoon_list.secondary_code is '中央气象台提供的第二组台风编号';

comment on column typhoon.typhoon_list.auxiliary_no is '中央气象台提供的辅助编号';

comment on column typhoon.typhoon_list.name_meaning is '台风名称的含义';

comment on column typhoon.typhoon_list.status is '台风状态，0 表示进行中，1 表示已结束';

alter table typhoon.typhoon_list
    owner to postgres;

grant delete, insert, select, update on typhoon.typhoon_list to typhoon_user;

create table typhoon.typhoon_observation
(
    id             varchar(36) default (uuidv7())::character varying not null
        primary key,
    typhoon_id     varchar(36)                                       not null,
    nmc_point_id   bigint,
    observed_at    timestamp with time zone                          not null,
    longitude      numeric(9, 6)                                     not null
        constraint typhoon_observation_longitude_check
            check ((longitude >= ('-180'::integer)::numeric) AND (longitude <= (360)::numeric)),
    latitude       numeric(8, 6)                                     not null
        constraint typhoon_observation_latitude_check
            check ((latitude >= ('-90'::integer)::numeric) AND (latitude <= (90)::numeric)),
    intensity      varchar(16),
    pressure_hpa   numeric(7, 2),
    wind_speed_ms  numeric(6, 2),
    move_direction varchar(16),
    move_speed_kmh numeric(6, 2),
    wind_radii     jsonb,
    geom           geometry(Point, 4326) generated always as (st_setsrid(
            st_makepoint((longitude)::double precision, (latitude)::double precision), 4326)) stored
);

comment on table typhoon.typhoon_observation is '台风实测轨迹点';

comment on column typhoon.typhoon_observation.id is '实测轨迹点主键';

comment on column typhoon.typhoon_observation.typhoon_id is '所属台风记录主键';

comment on column typhoon.typhoon_observation.nmc_point_id is '中央气象台实测点标识';

comment on column typhoon.typhoon_observation.observed_at is '实测时间';

comment on column typhoon.typhoon_observation.longitude is '实测中心经度，单位为度，保留来源中超过 180 度的经度值';

comment on column typhoon.typhoon_observation.latitude is '实测中心纬度，单位为度，北纬为正';

comment on column typhoon.typhoon_observation.intensity is '实测热带气旋强度等级代码';

comment on column typhoon.typhoon_observation.pressure_hpa is '实测中心气压，单位为百帕';

comment on column typhoon.typhoon_observation.wind_speed_ms is '实测中心附近最大风速，单位为米每秒';

comment on column typhoon.typhoon_observation.move_direction is '台风中心移动方向';

comment on column typhoon.typhoon_observation.move_speed_kmh is '台风中心移动速度，单位为千米每小时';

comment on column typhoon.typhoon_observation.wind_radii is '实测风圈原始资料，分级半径见 typhoon_wind_radius';

comment on column typhoon.typhoon_observation.geom is '实况中心位置，采用来源经纬度原值，SRID 4326';

alter table typhoon.typhoon_observation
    owner to postgres;

create index typhoon_observation_time_idx
    on typhoon.typhoon_observation (typhoon_id, observed_at);

create index typhoon_observation_geom_idx
    on typhoon.typhoon_observation using gist (geom);

grant delete, insert, select, update on typhoon.typhoon_observation to typhoon_user;

create table typhoon.typhoon_forecast
(
    id             varchar(36) default (uuidv7())::character varying not null
        primary key,
    typhoon_id     varchar(36)                                       not null,
    observation_id varchar(36)                                       not null,
    agency         varchar(32)                                       not null,
    base_time      timestamp with time zone                          not null,
    lead_hours     smallint                                          not null
        constraint typhoon_forecast_lead_hours_check
            check (lead_hours >= 0),
    valid_time     timestamp with time zone                          not null,
    longitude      numeric(9, 6)                                     not null
        constraint typhoon_forecast_longitude_check
            check ((longitude >= ('-180'::integer)::numeric) AND (longitude <= (360)::numeric)),
    latitude       numeric(8, 6)                                     not null
        constraint typhoon_forecast_latitude_check
            check ((latitude >= ('-90'::integer)::numeric) AND (latitude <= (90)::numeric)),
    intensity      varchar(16),
    pressure_hpa   numeric(7, 2),
    wind_speed_ms  numeric(6, 2),
    geom           geometry(Point, 4326) generated always as (st_setsrid(
            st_makepoint((longitude)::double precision, (latitude)::double precision), 4326)) stored,
    constraint typhoon_forecast_check
        check (valid_time = (base_time + ((lead_hours)::double precision * '01:00:00'::interval)))
);

comment on table typhoon.typhoon_forecast is '各机构在不同起报时次发布的台风预报轨迹点';

comment on column typhoon.typhoon_forecast.id is '预报轨迹点主键';

comment on column typhoon.typhoon_forecast.typhoon_id is '所属台风记录主键';

comment on column typhoon.typhoon_forecast.observation_id is '本次预报所关联的实测轨迹点主键';

comment on column typhoon.typhoon_forecast.agency is '预报机构代码';

comment on column typhoon.typhoon_forecast.base_time is '预报起算时间';

comment on column typhoon.typhoon_forecast.lead_hours is '从起报到预报生效的时长，单位为小时';

comment on column typhoon.typhoon_forecast.valid_time is '预报对应的目标时间';

comment on column typhoon.typhoon_forecast.longitude is '预报中心经度，单位为度，保留来源中超过 180 度的经度值';

comment on column typhoon.typhoon_forecast.latitude is '预报中心纬度，单位为度，北纬为正';

comment on column typhoon.typhoon_forecast.intensity is '预报热带气旋强度等级代码';

comment on column typhoon.typhoon_forecast.pressure_hpa is '预报中心气压，单位为百帕';

comment on column typhoon.typhoon_forecast.wind_speed_ms is '预报中心附近最大风速，单位为米每秒';

comment on column typhoon.typhoon_forecast.geom is '预报中心位置，采用来源经纬度原值，SRID 4326';

alter table typhoon.typhoon_forecast
    owner to postgres;

create index typhoon_forecast_run_idx
    on typhoon.typhoon_forecast (typhoon_id, agency, base_time, lead_hours);

create index typhoon_forecast_time_idx
    on typhoon.typhoon_forecast (typhoon_id, valid_time);

create index typhoon_forecast_geom_idx
    on typhoon.typhoon_forecast using gist (geom);

grant delete, insert, select, update on typhoon.typhoon_forecast to typhoon_user;

create table typhoon.typhoon_wind_radius
(
    id             varchar(36) default (uuidv7())::character varying not null
        primary key,
    typhoon_id     varchar(36)                                       not null,
    observation_id varchar(36)                                       not null,
    wind_code      varchar(16)                                       not null,
    wind_level     smallint
        constraint typhoon_wind_radius_wind_level_check
            check (wind_level > 0),
    radius_ne_km   smallint                                          not null
        constraint typhoon_wind_radius_radius_ne_km_check
            check (radius_ne_km >= 0),
    radius_se_km   smallint                                          not null
        constraint typhoon_wind_radius_radius_se_km_check
            check (radius_se_km >= 0),
    radius_sw_km   smallint                                          not null
        constraint typhoon_wind_radius_radius_sw_km_check
            check (radius_sw_km >= 0),
    radius_nw_km   smallint                                          not null
        constraint typhoon_wind_radius_radius_nw_km_check
            check (radius_nw_km >= 0)
);

comment on table typhoon.typhoon_wind_radius is '台风实测轨迹点风圈，每条记录对应一个风速阈值的四象限半径';

comment on column typhoon.typhoon_wind_radius.id is '风圈记录主键';

comment on column typhoon.typhoon_wind_radius.typhoon_id is '所属台风记录主键';

comment on column typhoon.typhoon_wind_radius.observation_id is '所属实测轨迹点主键';

comment on column typhoon.typhoon_wind_radius.wind_code is '风圈风速阈值代码，如 30KTS、50KTS、64KTS，单位为节';

comment on column typhoon.typhoon_wind_radius.wind_level is '风圈对应的风力等级，单位为级，未知等级留空';

comment on column typhoon.typhoon_wind_radius.radius_ne_km is '东北象限风圈半径，单位为千米';

comment on column typhoon.typhoon_wind_radius.radius_se_km is '东南象限风圈半径，单位为千米';

comment on column typhoon.typhoon_wind_radius.radius_sw_km is '西南象限风圈半径，单位为千米';

comment on column typhoon.typhoon_wind_radius.radius_nw_km is '西北象限风圈半径，单位为千米';

alter table typhoon.typhoon_wind_radius
    owner to postgres;

create index typhoon_wind_radius_point_idx
    on typhoon.typhoon_wind_radius (typhoon_id, observation_id, wind_code);

grant delete, insert, select, update on typhoon.typhoon_wind_radius to typhoon_user;

create table typhoon.station
(
    id           varchar(36) default (uuidv7())::character varying not null
        primary key,
    station_code varchar(32)                                       not null,
    station_name varchar(128),
    longitude    numeric(9, 6)                                     not null
        constraint station_longitude_check
            check ((longitude >= ('-180'::integer)::numeric) AND (longitude <= (360)::numeric)),
    latitude     numeric(8, 6)                                     not null
        constraint station_latitude_check
            check ((latitude >= ('-90'::integer)::numeric) AND (latitude <= (90)::numeric)),
    province     varchar(64),
    city         varchar(64),
    county       varchar(64),
    elevation_m  numeric(8, 2),
    station_type varchar(32),
    status       smallint    default 1                             not null
        constraint station_status_check
            check (status = ANY (ARRAY [0, 1])),
    geom         geometry(Point, 4326) generated always as (st_setsrid(
            st_makepoint((longitude)::double precision, (latitude)::double precision), 4326)) stored
);

comment on table typhoon.station is '气象站点基础信息';

comment on column typhoon.station.id is '站点记录主键，可传入雪花 ID 或 UUID，省略时自动生成 UUIDv7';

comment on column typhoon.station.station_code is '站点编号，保留来源中的前导零';

comment on column typhoon.station.station_name is '站点名称';

comment on column typhoon.station.longitude is '站点经度，单位为度';

comment on column typhoon.station.latitude is '站点纬度，单位为度，北纬为正';

comment on column typhoon.station.province is '站点所属省级行政区';

comment on column typhoon.station.city is '站点所属地市';

comment on column typhoon.station.county is '站点所属区县';

comment on column typhoon.station.elevation_m is '站点海拔高度，单位为米';

comment on column typhoon.station.station_type is '站点类型';

comment on column typhoon.station.status is '站点状态，0 表示停用，1 表示启用';

comment on column typhoon.station.geom is '站点空间位置，SRID 4326';

alter table typhoon.station
    owner to postgres;

create index station_code_idx
    on typhoon.station (station_code);

create index station_region_idx
    on typhoon.station (province, city, county);

create index station_geom_idx
    on typhoon.station using gist (geom);

grant delete, insert, select, update on typhoon.station to typhoon_user;

create table typhoon.typhoon_landfall
(
    id                 varchar(36) default (uuidv7())::character varying not null
        primary key,
    typhoon_id         varchar(36)                                       not null,
    landfall_order     smallint                                          not null
        constraint typhoon_landfall_landfall_order_check
            check (landfall_order > 0),
    landfall_at        timestamp with time zone                          not null,
    longitude          numeric(9, 6)                                     not null
        constraint typhoon_landfall_longitude_check
            check ((longitude >= ('-180'::integer)::numeric) AND (longitude <= (360)::numeric)),
    latitude           numeric(8, 6)                                     not null
        constraint typhoon_landfall_latitude_check
            check ((latitude >= ('-90'::integer)::numeric) AND (latitude <= (90)::numeric)),
    province           varchar(64),
    city               varchar(64),
    county             varchar(64),
    location_name      varchar(255),
    intensity          varchar(16),
    pressure_hpa       numeric(7, 2),
    wind_speed_ms      numeric(6, 2),
    source_name        varchar(64),
    source_description varchar(255),
    geom               geometry(Point, 4326) generated always as (st_setsrid(
            st_makepoint((longitude)::double precision, (latitude)::double precision), 4326)) stored
);

comment on table typhoon.typhoon_landfall is '台风登陆事件明细，一个台风可有多次登陆';

comment on column typhoon.typhoon_landfall.id is '登陆事件主键';

comment on column typhoon.typhoon_landfall.typhoon_id is '所属台风记录主键';

comment on column typhoon.typhoon_landfall.landfall_order is '该台风的登陆序号，从 1 开始';

comment on column typhoon.typhoon_landfall.landfall_at is '登陆时间';

comment on column typhoon.typhoon_landfall.longitude is '登陆位置经度，单位为度';

comment on column typhoon.typhoon_landfall.latitude is '登陆位置纬度，单位为度，北纬为正';

comment on column typhoon.typhoon_landfall.province is '登陆省级行政区';

comment on column typhoon.typhoon_landfall.city is '登陆地市';

comment on column typhoon.typhoon_landfall.county is '登陆区县';

comment on column typhoon.typhoon_landfall.location_name is '来源中的登陆地点名称或描述';

comment on column typhoon.typhoon_landfall.intensity is '登陆时热带气旋强度等级代码';

comment on column typhoon.typhoon_landfall.pressure_hpa is '登陆时中心气压，单位为百帕';

comment on column typhoon.typhoon_landfall.wind_speed_ms is '登陆时中心附近最大风速，单位为米每秒';

comment on column typhoon.typhoon_landfall.source_name is '登陆信息来源名称';

comment on column typhoon.typhoon_landfall.source_description is '登陆信息来源原文或补充说明';

comment on column typhoon.typhoon_landfall.geom is '登陆位置，SRID 4326';

alter table typhoon.typhoon_landfall
    owner to postgres;

create index typhoon_landfall_typhoon_idx
    on typhoon.typhoon_landfall (typhoon_id, landfall_at);

create index typhoon_landfall_region_idx
    on typhoon.typhoon_landfall (province, city, county);

create index typhoon_landfall_geom_idx
    on typhoon.typhoon_landfall using gist (geom);

grant delete, insert, select, update on typhoon.typhoon_landfall to typhoon_user;

create table typhoon.typhoon_station_impact
(
    id                          varchar(36)              default (uuidv7())::character varying not null
        primary key,
    typhoon_id                  varchar(36)                                                    not null,
    station_id                  varchar(36)                                                    not null,
    min_distance_km             numeric(10, 3)
        constraint typhoon_station_impact_min_distance_km_check
            check (min_distance_km >= (0)::numeric),
    closest_at                  timestamp with time zone,
    closest_longitude           numeric(9, 6)
        constraint typhoon_station_impact_closest_longitude_check
            check ((closest_longitude >= ('-180'::integer)::numeric) AND (closest_longitude <= (360)::numeric)),
    closest_latitude            numeric(8, 6)
        constraint typhoon_station_impact_closest_latitude_check
            check ((closest_latitude >= ('-90'::integer)::numeric) AND (closest_latitude <= (90)::numeric)),
    closest_intensity           varchar(16),
    closest_pressure_hpa        numeric(7, 2),
    closest_wind_speed_ms       numeric(6, 2)
        constraint typhoon_station_impact_closest_wind_speed_ms_check
            check (closest_wind_speed_ms >= (0)::numeric),
    closest_move_speed_kmh      numeric(6, 2)
        constraint typhoon_station_impact_closest_move_speed_kmh_check
            check (closest_move_speed_kmh >= (0)::numeric),
    max_wind_level              smallint
        constraint typhoon_station_impact_max_wind_level_check
            check (max_wind_level = ANY (ARRAY [0, 7, 10, 12])),
    wind_7_duration_h           numeric(10, 3)
        constraint typhoon_station_impact_wind_7_duration_h_check
            check (wind_7_duration_h >= (0)::numeric),
    wind_10_duration_h          numeric(10, 3)
        constraint typhoon_station_impact_wind_10_duration_h_check
            check (wind_10_duration_h >= (0)::numeric),
    wind_12_duration_h          numeric(10, 3)
        constraint typhoon_station_impact_wind_12_duration_h_check
            check (wind_12_duration_h >= (0)::numeric),
    wind_7_first_at             timestamp with time zone,
    wind_7_last_at              timestamp with time zone,
    wind_10_first_at            timestamp with time zone,
    wind_10_last_at             timestamp with time zone,
    wind_12_first_at            timestamp with time zone,
    wind_12_last_at             timestamp with time zone,
    estimated_max_wind_speed_ms numeric(6, 2)
        constraint typhoon_station_impact_estimated_max_wind_speed_ms_check
            check (estimated_max_wind_speed_ms >= (0)::numeric),
    estimated_max_wind_at       timestamp with time zone,
    estimated_min_pressure_hpa  numeric(7, 2),
    estimated_min_pressure_at   timestamp with time zone,
    hazard_index                numeric(10, 4),
    hazard_index_normalized     numeric(7, 6)
        constraint typhoon_station_impact_hazard_index_normalized_check
            check (hazard_index_normalized between 0 and 1),
    hazard_level                smallint,
    observation_count           integer                                                        not null
        constraint typhoon_station_impact_observation_count_check
            check (observation_count >= 0),
    wind_radius_point_count     integer                                                        not null,
    calculation_version         varchar(32)                                                    not null,
    calculated_at               timestamp with time zone default CURRENT_TIMESTAMP             not null,
    unique (typhoon_id, station_id),
    constraint typhoon_station_impact_check
        check ((wind_radius_point_count >= 0) AND (wind_radius_point_count <= observation_count)),
    constraint typhoon_station_impact_check1
        check (wind_7_first_at <= wind_7_last_at),
    constraint typhoon_station_impact_check2
        check (wind_10_first_at <= wind_10_last_at),
    constraint typhoon_station_impact_check3
        check (wind_12_first_at <= wind_12_last_at)
);

comment on table typhoon.typhoon_station_impact is '台风站点影响统计，每场台风对每个站点保留一条最新计算结果';

comment on column typhoon.typhoon_station_impact.id is '统计记录主键，重算时保持不变';

comment on column typhoon.typhoon_station_impact.typhoon_id is '所属台风记录主键，关联 typhoon_list.id';

comment on column typhoon.typhoon_station_impact.station_id is '站点记录主键，关联 station.id';

comment on column typhoon.typhoon_station_impact.min_distance_km is '台风中心沿实测轨迹到站点的最短距离，单位为千米';

comment on column typhoon.typhoon_station_impact.closest_at is '台风中心最接近站点的估算时刻';

comment on column typhoon.typhoon_station_impact.closest_longitude is '最接近站点时的台风中心经度，单位为度';

comment on column typhoon.typhoon_station_impact.closest_latitude is '最接近站点时的台风中心纬度，单位为度';

comment on column typhoon.typhoon_station_impact.closest_intensity is '最接近站点时的热带气旋强度等级代码';

comment on column typhoon.typhoon_station_impact.closest_pressure_hpa is '最接近站点时的台风中心气压，单位为百帕';

comment on column typhoon.typhoon_station_impact.closest_wind_speed_ms is '最接近站点时的台风中心附近最大风速，单位为米每秒';

comment on column typhoon.typhoon_station_impact.closest_move_speed_kmh is '最接近站点时的台风中心移动速度，单位为千米每小时';

comment on column typhoon.typhoon_station_impact.max_wind_level is '覆盖站点的最高风圈等级，7、10、12 表示风圈等级，0 表示均未覆盖，空值表示无法判定';

comment on column typhoon.typhoon_station_impact.wind_7_duration_h is '站点受 7 级及以上风圈覆盖的累计小时数，未覆盖为 0，资料不足留空';

comment on column typhoon.typhoon_station_impact.wind_10_duration_h is '站点受 10 级及以上风圈覆盖的累计小时数，未覆盖为 0，资料不足留空';

comment on column typhoon.typhoon_station_impact.wind_12_duration_h is '站点受 12 级及以上风圈覆盖的累计小时数，未覆盖为 0，资料不足留空';

comment on column typhoon.typhoon_station_impact.wind_7_first_at is '站点首次进入 7 级风圈的估算时刻';

comment on column typhoon.typhoon_station_impact.wind_7_last_at is '站点最后离开 7 级风圈的估算时刻';

comment on column typhoon.typhoon_station_impact.wind_10_first_at is '站点首次进入 10 级风圈的估算时刻';

comment on column typhoon.typhoon_station_impact.wind_10_last_at is '站点最后离开 10 级风圈的估算时刻';

comment on column typhoon.typhoon_station_impact.wind_12_first_at is '站点首次进入 12 级风圈的估算时刻';

comment on column typhoon.typhoon_station_impact.wind_12_last_at is '站点最后离开 12 级风圈的估算时刻';

comment on column typhoon.typhoon_station_impact.estimated_max_wind_speed_ms is '整场台风期间站点所在地的估算最大风速，单位为米每秒';

comment on column typhoon.typhoon_station_impact.estimated_max_wind_at is '站点所在地估算最大风速出现时刻';

comment on column typhoon.typhoon_station_impact.estimated_min_pressure_hpa is '整场台风期间站点所在地的估算最低气压，单位为百帕';

comment on column typhoon.typhoon_station_impact.estimated_min_pressure_at is '站点所在地估算最低气压出现时刻';

comment on column typhoon.typhoon_station_impact.hazard_index is '单场台风对站点的综合危险性指数';

comment on column typhoon.typhoon_station_impact.hazard_index_normalized is '单场台风各站点综合危险性指数的 Min-Max 归一化值，范围 0 至 1，有效指数相同时记 0，缺失时留空';

comment on column typhoon.typhoon_station_impact.hazard_level is '单场台风对站点的综合危险性等级';

comment on column typhoon.typhoon_station_impact.observation_count is '本场台风参与计算的实测轨迹点数';

comment on column typhoon.typhoon_station_impact.wind_radius_point_count is '参与计算的实测轨迹点中有风圈资料的点数，同一点多个等级只计一次';

comment on column typhoon.typhoon_station_impact.calculation_version is '当前结果使用的计算算法版本';

comment on column typhoon.typhoon_station_impact.calculated_at is '最近一次计算时间';

alter table typhoon.typhoon_station_impact
    owner to postgres;

grant delete, insert, select, update on typhoon.typhoon_station_impact to typhoon_user;
