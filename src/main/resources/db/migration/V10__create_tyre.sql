create table public.tyre
(
    id              serial primary key,
    make            varchar(255)  not null,
    model           varchar(255)  not null,
    size            varchar(255)  not null,
    type            varchar(25)   not null,
    distance_driven int default 0 not null,
    vehicle_id      bigint
        constraint vehicle_id_consumption_fk
            references public.vehicle on update NO ACTION on delete CASCADE
);

create table tyre_replace
(
    id           serial primary key,
    date         timestamp with time zone not null,
    vehicle_id   bigint
        constraint vehicle_id_consumption_fk
            references public.vehicle on update NO ACTION on delete CASCADE,
    from_tyre_id bigint
        constraint from_tyre_id_consumption_fk
            references public.tyre on update NO ACTION on delete CASCADE,
    to_tyre_id   bigint
        constraint to_tyre_id_consumption_fk
            references public.tyre on update NO ACTION on delete CASCADE
)