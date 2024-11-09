drop table public.trip;

alter table public.saved_route
    rename to trip;

alter table public.trip
    add column short_name varchar(255) default null;
alter table public.trip
    add column temporary bool default false;

create table saved_trip
(
    trip_id    bigint
        constraint trip_id_saved_trip_fk references public.trip on update no action on delete cascade,
    vehicle_id bigint
        constraint vehicle_id_saved_trip_fk references public.vehicle on update no action on delete cascade
);
