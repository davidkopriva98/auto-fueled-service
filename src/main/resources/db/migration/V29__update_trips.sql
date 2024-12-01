alter table public.trip
    add column start varchar(128) default '' not null;
alter table public.trip
    add column finish varchar(128) default '' not null;
alter table public.trip
    add column coming_back boolean default false not null;