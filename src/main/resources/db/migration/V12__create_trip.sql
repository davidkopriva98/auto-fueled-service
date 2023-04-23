create table public.trip
(
    id               serial primary key,
    description      varchar(255) not null,
    city_driving     integer default null,
    motorway_driving integer default null,
    rural_driving    integer default null,
    vehicle_id       bigint
        constraint vehicle_id_consumption_fk
            references public.vehicle on update NO ACTION on delete CASCADE
);

alter table public.trip
    add column created_by  varchar(255),
    add column modified_by varchar(255),
    add column created_at  timestamp with time zone default (now() at time zone 'utc'),
    add column modified_at timestamp with time zone default (now() at time zone 'utc');