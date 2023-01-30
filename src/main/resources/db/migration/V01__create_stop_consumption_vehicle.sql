create table public.vehicle
(
    id    bigint       not null
        primary key,
    image text,
    make  varchar(255) not null,
    model varchar(255) not null
);

create table public.consumption
(
    id               bigint                   not null
        primary key,
    city_driving     boolean,
    consumption      double precision,
    date             timestamp with time zone not null,
    description      varchar(255),
    eco_driving      boolean,
    end_km           integer,
    first_fuel       boolean default false,
    motorway_driving boolean,
    normal_driving   boolean,
    rural_driving    boolean,
    spirited_driving boolean,
    start_km         integer,
    stuck_in_queues  boolean,
    sum_litres       double precision         not null,
    sum_total_price  double precision,
    trip_kilometres  integer,
    vehicle_id       bigint
        constraint vehicle_id_consumption_fk
            references public.vehicle on update NO ACTION on delete CASCADE
);


create table public.stop
(
    id                  bigint                   not null
        primary key,
    date                timestamp with time zone not null,
    lat_lon             bytea,
    litres              double precision         not null,
    location            varchar(255),
    price_per_litre     double precision,
    total_price         double precision,
    part_of_consumption bigint
        constraint part_of_consumption_stop_fk
            references public.consumption on update NO ACTION on delete SET NULL,
    vehicle_id          bigint
        constraint vehicle_id_stop_fk
            references public.vehicle on update NO ACTION on delete CASCADE
);


