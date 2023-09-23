alter table public.petrol_station
    add column last_used date not null default '2000-01-01';

CREATE OR REPLACE FUNCTION update_last_used_petrol_station()
    RETURNS TRIGGER AS
$$
BEGIN
    -- Update the date in petrol_station whenever a row in stop is changed
    UPDATE public.petrol_station
    SET last_used = current_date
    WHERE public.petrol_station.id = NEW.petrol_station;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER update_petrol_station_last_used_on_update
    AFTER UPDATE
    ON stop
    FOR EACH ROW
EXECUTE FUNCTION update_last_used_petrol_station();

CREATE TRIGGER update_petrol_station_last_used_on_create
    AFTER INSERT
    ON stop
    FOR EACH ROW
EXECUTE FUNCTION update_last_used_petrol_station();