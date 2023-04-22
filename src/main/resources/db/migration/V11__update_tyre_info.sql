alter table public.tyre
    add column description text default null;
alter table public.tyre_replace
    add column description text default null;
alter table public.tyre_replace
    add column kilometres int;
alter table public.tyre_replace
    alter column kilometres set not null;

alter table public.tyre
    add column created_by  varchar(255),
    add column modified_by varchar(255),
    add column created_at  timestamp with time zone default (now() at time zone 'utc'),
    add column modified_at timestamp with time zone default (now() at time zone 'utc');

alter table public.tyre_replace
    add column created_by  varchar(255),
    add column modified_by varchar(255),
    add column created_at  timestamp with time zone default (now() at time zone 'utc'),
    add column modified_at timestamp with time zone default (now() at time zone 'utc');