alter table public.stop
    drop constraint if exists part_of_consumption_stop_fk;

alter table public.stop
    add constraint part_of_consumption_stop_fk foreign key (part_of_consumption) references public.consumption on update NO ACTION on delete CASCADE;