-- V4: perechile de transfer ale planificatorului (D-063), precalculate la import, pe versiunea de feed.
-- O pereche = două rânduri din stops la cel mult 150 m în linie dreaptă (D-012), inclusiv rândul cu el
-- însuși la 0 m. Se refac la fiecare versiune nouă (GtfsImportService) și se șterg în cascadă cu ea.

create table stop_transfers (
    feed_version_id bigint           not null,
    from_stop_id    text             not null,
    to_stop_id      text             not null,
    distance_m      double precision not null,
    primary key (feed_version_id, from_stop_id, to_stop_id),
    foreign key (feed_version_id) references feed_versions on delete cascade,
    foreign key (feed_version_id, from_stop_id) references stops on delete cascade,
    foreign key (feed_version_id, to_stop_id) references stops on delete cascade
);
create index stop_transfers_to on stop_transfers (feed_version_id, to_stop_id);

-- Versiunile deja importate (de ex. pe Neon) primesc perechile acum, ca planificatorul să nu fie gol
-- până la următorul import.
insert into stop_transfers (feed_version_id, from_stop_id, to_stop_id, distance_m)
select a.feed_version_id, a.stop_id, b.stop_id, ST_Distance(a.geog, b.geog)
from stops a
join stops b on b.feed_version_id = a.feed_version_id and ST_DWithin(a.geog, b.geog, 150);
