alter table public.consumption
    drop column city_driving,
    drop column motorway_driving,
    drop column rural_driving;

alter table public.consumption
    add column city_driving integer default null;
alter table public.consumption
    add column motorway_driving integer default null;
alter table public.consumption
    add column rural_driving integer default null;

