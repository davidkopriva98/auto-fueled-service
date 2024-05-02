insert into cost_type (name)
VALUES ('ostalo');

alter table public.cost
    add column refund_amount double precision default null;
alter table public.cost
    add column refund_date timestamp with time zone default null;