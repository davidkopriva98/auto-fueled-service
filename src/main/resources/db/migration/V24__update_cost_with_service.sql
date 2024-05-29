create table cost_service_item
(
    id          serial primary key,
    type        varchar(255) not null,
    name        varchar(255) not null,
    quantity    double precision         default null,
    description varchar(255),
    cost_id     bigint
        constraint vehicle_id_cost_fk references public.cost on update no action on delete cascade,
    created_by  varchar(255),
    modified_by varchar(255),
    created_at  timestamp with time zone default (now() at time zone 'utc'),
    modified_at timestamp with time zone default (now() at time zone 'utc')
);