create table public.saved_route
(
    id               serial primary key,
    name             varchar(255) not null,
    city_driving     integer                  default null,
    motorway_driving integer                  default null,
    rural_driving    integer                  default null,
    created_by       varchar(255),
    modified_by      varchar(255),
    created_at       timestamp with time zone default (now() at time zone 'utc'),
    modified_at      timestamp with time zone default (now() at time zone 'utc')
);
