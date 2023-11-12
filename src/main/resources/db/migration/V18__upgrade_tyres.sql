drop table if exists public.tyre_swap;
drop table if exists public.tyre_change;
drop table if exists public.tyre;

create table public.tyre
(
    id              serial primary key,
    make            varchar(255)                           not null,
    model           varchar(255)                           not null,
    size            varchar(255)                           not null,
    distance_driven int                      default 0     not null,
    description     text                     default null,
    position        text                     default ''    not null,
    on_vehicle      bool                     default false not null,
    type            varchar(25)                            not null,
    retired         bool                     default false not null,
    created_by      varchar(255),
    modified_by     varchar(255),
    created_at      timestamp with time zone default (now() at time zone 'utc'),
    modified_at     timestamp with time zone default (now() at time zone 'utc'),
    vehicle_id      bigint
        constraint vehicle_id_tyre_fk references public.vehicle on update NO ACTION on delete CASCADE
);

create table public.tyre_change
(
    id          serial primary key,
    date        timestamp with time zone not null unique,
    description text                     default null,
    odo         int                      not null,
    vehicle_id  bigint
        constraint vehicle_id_consumption_fk
            references public.vehicle on update NO ACTION on delete CASCADE,
    created_by  varchar(255),
    modified_by varchar(255),
    created_at  timestamp with time zone default (now() at time zone 'utc'),
    modified_at timestamp with time zone default (now() at time zone 'utc')
);

create table public.tyre_change_details
(
    id             serial primary key,
    tyre_change_id int not null
        constraint change_id_fk references public.tyre_change on update NO ACTION on delete CASCADE,
    from_tyre_id   int not null
        constraint from_tyre_id_fk references public.tyre on update NO ACTION on delete CASCADE,
    to_tyre_id     int not null
        constraint to_tyre_id_fk references public.tyre on update NO ACTION on delete CASCADE,
    created_by     varchar(255),
    modified_by    varchar(255),
    created_at     timestamp with time zone default (now() at time zone 'utc'),
    modified_at    timestamp with time zone default (now() at time zone 'utc')
);

create trigger tyre_modified
    before update
    on public.tyre
    for each row
execute procedure set_modified();

create trigger tyre_change_modified
    before update
    on public.tyre_change
    for each row
execute procedure set_modified();

create trigger tyre_change_details_modified
    before update
    on public.tyre_change_details
    for each row
execute procedure set_modified();