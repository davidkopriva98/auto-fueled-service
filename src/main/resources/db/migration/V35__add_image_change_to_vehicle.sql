ALTER TABLE vehicle
    ADD COLUMN image_modified_at timestamp with time zone default (now() at time zone 'utc');
ALTER TABLE petrol_station
    ADD COLUMN image_modified_at timestamp with time zone default (now() at time zone 'utc');
