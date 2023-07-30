alter table public.tyre_replace
    drop constraint from_tyre_id_consumption_fk,
    drop constraint to_tyre_id_consumption_fk,
    drop from_tyre_id,
    drop to_tyre_id;

alter table public.tyre_replace
    rename to tyre_change;

alter table public.tyre
    add column location text default '' not null;

create table public.tyre_swap
(
    id             serial primary key,
    tyre_change_id int not null
        constraint change_id_fk references public.tyre_change on update NO ACTION on delete CASCADE,
    from_tyre_id   int not null
        constraint from_tyre_id_fk references public.tyre on update NO ACTION on delete CASCADE,
    to_tyre_id     int not null
        constraint to_tyre_id_fk references public.tyre on update NO ACTION on delete CASCADE
);