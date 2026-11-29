-- V5: seed-ul de teren (D-025, D-067): observațiile din field/observations.csv ca rapoarte de abatere cu
-- sursa „teren”, legate de feed prin field/corespondenta.csv (D-021). Ora din orar și ora reală în secunde de la
-- începutul zilei de serviciu (D-024, D-043); abaterea ca în CSV (ora reală − ora din orar, D-017).
-- Scris din cele două fișiere; FieldSeedIT verifică potrivirea. Rulează o singură dată: un raport de teren șters
-- de admin rămâne șters (D-045). O corectură ulterioară intră într-o migrare nouă, nu aici.
-- Rânduri fără corespondență (nu intră): niciunul

insert into deviation_reports
    (source, user_id, route_short_name, stop_key, direction_id, service_date, feed_time_sec, actual_time_sec, deviation_min)
select 'teren', null, v.*
from (values
    ('118', '4119', 1, date '2026-11-17', 26640, 26580, -1),
    ('118', '1216', 1, date '2026-11-17', 27300, 27540, 4),
    ('2', '1216', 0, date '2026-11-17', 53100, 53760, 11),
    ('2', '3177', 1, date '2026-11-17', 54600, 54660, 1),
    ('2', '3177', 1, date '2026-11-17', 58200, 58440, 4),
    ('2', '1212', 1, date '2026-11-17', 59400, 59760, 6),
    ('19', '1212', 0, date '2026-11-17', 59760, 60000, 4),
    ('19', '4181', 0, date '2026-11-17', 60240, 60720, 8),
    ('11', '4181', 0, date '2026-11-17', 60660, 60960, 5),
    ('11', '4102', 0, date '2026-11-17', 60780, 61140, 6),
    ('21', '4181', 1, date '2026-11-17', 60420, 60960, 9),
    ('21', '4102', 1, date '2026-11-17', 60540, 61080, 9),
    ('118', '4119', 1, date '2026-11-18', 26640, 26640, 0),
    ('118', '1054', 1, date '2026-11-18', 27180, 27660, 8),
    ('24', '1054', 0, date '2026-11-18', 27240, 27780, 9),
    ('24', '1115', 0, date '2026-11-18', 27360, 27960, 10),
    ('11', '1114', 0, date '2026-11-18', 36120, 36180, 1),
    ('11', '4102', 0, date '2026-11-18', 36780, 36840, 1),
    ('11', '4119', 1, date '2026-11-18', 50340, 50340, 0),
    ('11', '1054', 1, date '2026-11-18', 50880, 51120, 4)
) as v (route_short_name, stop_key, direction_id, service_date, feed_time_sec, actual_time_sec, deviation_min);
