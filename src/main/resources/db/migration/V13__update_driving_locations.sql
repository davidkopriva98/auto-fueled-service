UPDATE public.consumption
SET motorway_driving = CASE
                           WHEN motorway_driving IS NOT NULL THEN trip_kilometres * motorway_driving / 100
    END,
    city_driving     = CASE
                           WHEN city_driving IS NOT NULL THEN trip_kilometres * city_driving / 100
        END,
    rural_driving    = CASE
                           WHEN rural_driving IS NOT NULL THEN trip_kilometres * rural_driving / 100
        END;