create or replace function set_modified()
    returns trigger as
$$
BEGIN
    NEW.modified_at := (now() at time zone 'utc'); return NEW;
END;
$$ language plpgsql;

alter table public.vehicle
    add column created_by  varchar(255),
    add column modified_by varchar(255),
    add column created_at  timestamp with time zone default (now() at time zone 'utc'),
    add column modified_at timestamp with time zone default (now() at time zone 'utc');

alter table public.stop
    add column created_by  varchar(255),
    add column modified_by varchar(255),
    add column created_at  timestamp with time zone default (now() at time zone 'utc'),
    add column modified_at timestamp with time zone default (now() at time zone 'utc');

alter table public.consumption
    add column created_by  varchar(255),
    add column modified_by varchar(255),
    add column created_at  timestamp with time zone default (now() at time zone 'utc'),
    add column modified_at timestamp with time zone default (now() at time zone 'utc');

alter table public.petrol_station
    add column created_by  varchar(255)             default 'system',
    add column modified_by varchar(255)             default 'system',
    add column created_at  timestamp with time zone default (now() at time zone 'utc'),
    add column modified_at timestamp with time zone default (now() at time zone 'utc');

create trigger vehicle_modified
    before update
    on vehicle
    for each row
execute procedure set_modified();
create trigger stop_modified
    before update
    on stop
    for each row
execute procedure set_modified();
create trigger consumption_modified
    before update
    on consumption
    for each row
execute procedure set_modified();
create trigger petrol_station_modified
    before update
    on petrol_station
    for each row
execute procedure set_modified();