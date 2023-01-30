alter table public.stop
    add petrol_station bigint default null
        constraint petrol_station_id_stop_fk references public.petrol_station on update NO ACTION on delete SET NULL;
