create table cost_type
(
    id   serial primary key,
    name varchar(255) not null
);

create table cost
(
    id           serial primary key,
    name         varchar(255)             not null,
    location     varchar(255),
    lat_lon      bytea,
    date         timestamp with time zone not null,
    description  varchar(255),
    odo          integer                  default null,
    vehicle_id   bigint
        constraint vehicle_id_cost_fk references public.vehicle on update no action on delete cascade,
    cost_type_id bigint
        constraint cost_type_id_cost_fk references public.cost_type on DELETE set null on update no action,
    sum_price    double precision,
    created_by   varchar(255),
    modified_by  varchar(255),
    created_at   timestamp with time zone default (now() at time zone 'utc'),
    modified_at  timestamp with time zone default (now() at time zone 'utc')
);

create table cost_item
(
    id          serial primary key,
    name        varchar(255)                       not null,
    quantity    int                      default 1 not null,
    price       double precision         default null,
    sum_price   double precision         default null,
    description varchar(255),
    cost_id     bigint
        constraint vehicle_id_cost_fk references public.cost on update no action on delete cascade,
    created_by  varchar(255),
    modified_by varchar(255),
    created_at  timestamp with time zone default (now() at time zone 'utc'),
    modified_at timestamp with time zone default (now() at time zone 'utc')
);

create trigger cost_modified
    before update
    on cost
    for each row
execute procedure set_modified();

create trigger cost_item_modified
    before update
    on cost_item
    for each row
execute procedure set_modified();

insert into cost_type (name)
VALUES ('zavarovanje');
insert into cost_type (name)
VALUES ('globe');
insert into cost_type (name)
VALUES ('cestnine');
insert into cost_type (name)
VALUES ('parkirišča');
insert into cost_type (name)
VALUES ('registracija');
insert into cost_type (name)
VALUES ('vzdrževanje');
insert into cost_type (name)
VALUES ('servis');
insert into cost_type (name)
VALUES ('dodatna oprema');
insert into cost_type (name)
VALUES ('pnevmatike');
insert into cost_type (name)
VALUES ('vulkanizer');