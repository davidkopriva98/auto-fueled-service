alter table public.tyre_change
    add column trip integer;

create or replace function update_tyre_changes()
    returns void as
$$
DECLARE
    car_id         bigint;
    tyre_change_id bigint;
    current_odo    int;
    prev_odo       int;
    new_trip       int;
BEGIN
    for car_id in select distinct vehicle_id from public.tyre_change
        loop
            prev_odo := 0;

            for tyre_change_id in select id
                                  from public.tyre_change
                                  where vehicle_id = car_id
                                  order by odo
                loop

                    select odo into current_odo from public.tyre_change where id = tyre_change_id;

                    new_trip = current_odo - prev_odo;
                    prev_odo = current_odo;

                    update public.tyre_change set trip = new_trip where id = tyre_change_id;

                end loop;

        end loop;
END;
$$ language plpgsql;

select update_tyre_changes();
drop function update_tyre_changes();

alter table public.tyre_change
    alter column trip set not null;