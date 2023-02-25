create table public.severity
(
    id         serial primary key,
    min        double precision,
    max        double precision,
    hex        varchar(7),
    vehicle_id bigint
        constraint vehicle_id_consumption_fk
            references public.vehicle on update NO ACTION on delete CASCADE
);

