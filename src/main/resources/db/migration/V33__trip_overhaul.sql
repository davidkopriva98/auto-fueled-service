DROP TABLE IF EXISTS public.saved_trip;

CREATE TABLE public.routes
(
    id                     BIGSERIAL PRIMARY KEY,
    start_location_name    TEXT                        NOT NULL,
    end_location_name      TEXT                        NOT NULL,
    description            TEXT,
    created_at             TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW(),
    modified_at            TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW(),
    created_by             VARCHAR(255),
    modified_by            VARCHAR(255),
    city_driving           NUMERIC                     NOT NULL DEFAULT 0,
    rural_driving          NUMERIC                     NOT NULL DEFAULT 0,
    motorway_driving       NUMERIC                     NOT NULL DEFAULT 0,
    total_distance         NUMERIC                     NOT NULL DEFAULT 0,
    temporary              BOOLEAN                     NOT NULL DEFAULT FALSE,
    graphhopper_route_data JSONB
);

-- Index for faster lookups by start/end location names
CREATE INDEX idx_routes_start_end ON public.routes (start_location_name, end_location_name);

CREATE TRIGGER route_modified
    BEFORE UPDATE
    ON public.routes
    FOR EACH ROW
EXECUTE PROCEDURE public.set_modified();

INSERT INTO public.routes (
    start_location_name,
    end_location_name,
    description,
    created_at,
    modified_at,
    created_by,
    modified_by,
    city_driving,
    rural_driving,
    motorway_driving,
    total_distance,
    temporary,
    graphhopper_route_data
)
SELECT
    COALESCE("start", 'Unknown'),
    COALESCE("finish", 'Unknown'),
    name,
    created_at,
    modified_at,
    created_by,
    modified_by,
    COALESCE(city_driving, 0)::NUMERIC,
    COALESCE(rural_driving, 0)::NUMERIC,
    COALESCE(motorway_driving, 0)::NUMERIC,
    (COALESCE(city_driving, 0) + COALESCE(rural_driving, 0) + COALESCE(motorway_driving, 0))::NUMERIC,
    FALSE,
    NULL
FROM public.trip;

DROP TABLE IF EXISTS public.trip;

CREATE TABLE public.linked_routes
(
    route_id    BIGINT
        CONSTRAINT route_id_linked_routes_fk REFERENCES public.routes ON UPDATE NO ACTION ON DELETE CASCADE,
    vehicle_id BIGINT
        CONSTRAINT vehicle_id_linked_routes_fk REFERENCES public.vehicle ON UPDATE NO ACTION ON DELETE CASCADE
);