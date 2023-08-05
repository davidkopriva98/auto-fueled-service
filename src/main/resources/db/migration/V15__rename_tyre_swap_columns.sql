alter table public.tyre_swap
    add column created_by  varchar(255),
    add column modified_by varchar(255),
    add column created_at  timestamp with time zone default (now() at time zone 'utc'),
    add column modified_at timestamp with time zone default (now() at time zone 'utc');

alter table public.tyre
    add column retired bool default false not null;