# DATA — datele GTFS ale aplicației

## Sursă
- Oraș: Sibiu. Operator: Tursib S.A.
- Feed GTFS oficial: https://tursib.ro/trasee/gtfs
- Copie de rezervă: https://mobilitydatabase.org/feeds/gtfs/mdb-2099
- Arhiva verificată la 25.11.2026: `tursib.gtfs_2026-10-v4.9.zip` (1,66 MB; `feed_version` v4.9),
  la care redirecționează adresa oficială. Conține `shapes.txt` (84.954 de puncte; Q-010 închisă).
  `stop_times.txt` are 93.218 rânduri; în total, 183.887 de rânduri în 9 fișiere.
  `stops.txt` (512 rânduri) nu are `stop_code`, iar `parent_station` e gol (Q-019).

## Licență
- Feed-ul nu are o licență declarată: câmpul de licență din `feed_info.txt` e gol (verificat la 18.11.2026).
- Termenii site-ului tursib.ro (https://tursib.ro/page/terms) permit folosirea informațiilor în scop personal, necomercial. Dreptul de autor e al TURSIB SA.
- La 29.01.2026 (nr. 525), Tursib a acordat o permisiune scrisă pentru OpenStreetMap, cu condiția atribuirii „Tursib S.A.” (https://wiki.openstreetmap.org/wiki/File:Permisiune_de_utilizare_a_datelor_format_GTFS.pdf).
- Proiectul folosește datele necomercial, în scop educațional, cu atribuire (D-008).

## Import
Primul import al feed-ului real, 25.11.2026: arhiva `tursib.gtfs_2026-10-v4.9.zip`, SHA-256
`cb0ddad96bbbac813ea78f94d728fef592f6214953005b19d7f8f6aaaafa9f91`, versiunea de feed 1, activă.

| Fișier | Rânduri |
|---|---:|
| `agency.txt` | 1 |
| `stops.txt` | 512 |
| `routes.txt` | 57 |
| `calendar.txt` | 4 |
| `calendar_dates.txt` | 2 |
| `shapes.txt` | 84.954 |
| `trips.txt` | 5.138 |
| `stop_times.txt` | 93.218 |
| **Total importat** | **183.886** |

Feed-ul Tursib are **183.887 de rânduri în total (93.218 în `stop_times.txt`)**, sub pragul de
200.000 de rânduri din catalog. `feed_info.txt` (1 rând) nu se importă, deci în DB intră 183.886
(totalul tabelului de mai sus; corectat 25.11.2026, scria 183.887).

| Unde | Durata importului | Memoria | Sursa |
|---|---|---|---|
| Live (Render gratuit → Neon) | 22,8 s (`durationMs` 22.820); job-ul GitHub Actions 1 min 4 s | nemăsurată: planul gratuit Render nu arată memoria; aplicația nu a repornit în timpul importului (starea a ajuns `DONE`, nu `IDLE`) | workflow-ul „Import GTFS”, pornit manual (`workflow_dispatch`); capturile autorului |
| Local (Docker Compose, PostGIS 17) | 5,9 s (`durationMs` 5.885) | containerul aplicației: 293 MiB înainte, maxim 332 MiB văzut în timpul importului (`docker stats`, 3 citiri, deci aproximativ); JVM cu `-Xmx300m`, ca pe Render | `POST`/`GET /admin/import`, verificat cu SQL în baza locală |

Verificat local cu SQL: 93.218 rânduri în `stop_times`, 84.954 în `shapes`, toate stațiile cu punct
(`geog`), 48 de plecări la ≥ 24:00 (cea mai târzie 24:21:10). Rândurile de pe Neon nu sunt verificate
separat cu SQL; numărul vine din starea importului de pe live, egal cu cel local.

## Stațiile pe hartă (D-031, C-003)
Pe feed-ul real (versiunea 1, v4.9), gruparea D-031 (același nume la cel mult 150 m) nu unește niciun
rând: toate cele 512 rânduri din `stops.txt` au nume diferite (cele două sensuri au de obicei nume
separate, de ex. „Aeroport 1” și „Aeroport 2”), deci `GET /api/statii` dă 512 stații, fiecare cu un
singur `stop_id`. Verificat pe baza locală, 26.11.2026.

Nu există nicio pereche de rânduri cu același nume la 150–400 m (verificat de autor pe feed-ul real,
25.11.2026, la punctul 8). Deci, dacă două rânduri sunt la cel mult 150 m de un al treilea, sunt la
cel mult 150 m și între ele: gruparea e tranzitivă, iar harta (`StationDirectory`) și pagina de
stație (`Stations`) dau aceleași grupuri.

## Calendarul și sărbătorile legale (D-060, D-061)
Feed-ul v4.9 are 4 servicii: `3` (luni–vineri, 2023–2027), `4` (sâmbătă), `5` (duminică) și `E2026` (luni–vineri,
26.08.2026–18.06.2027). `calendar_dates.txt` scoate doar `E2026` pe 30.11 și 01.12.2026 (sărbători legale), deci
în acele zile circulă orarul lucrător `3`, **nu** cel de duminică. De aceea pagina liniei are coloana „Duminică”
(din următoarea duminică), cu o notă despre sărbători, iar „duminică și sărbătoare” rămâne doar pentru eticheta
zilei și media abaterilor (D-061). Verificat pe baza locală, 26.11.2026.

Pe sensuri (linie + capăt, D-051): 160 de sensuri pe 57 de linii; 18 sensuri au 2–4 trasee de stații diferite
(cu shape-uri diferite); pagina liniei arată traseul cel mai des și marchează cursele pe alt traseu (D-060).
`shapes.txt`: 178 de shape-uri, maxim 1.300 de puncte; pagina liniei 19 (6 sensuri) are ~99 KB.

## Performanță: următoarele plecări
Cerința (fișa P07, „Cerințe tehnice specifice”): „următoarele plecări” sub 300 ms pe feed-ul real, **pe interogare**.
Măsurat pe Gară (`stop_id` 1051), stația cu cele mai multe plecări (1.730 de rânduri în `stop_times`),
pentru o cerere de joi, 26.11.2026, 16:00: fereastra până sâmbătă 00:00, deci 4 zile de serviciu.
O cerere face 13 interogări; textul lor exact, cu `EXPLAIN (ANALYZE, BUFFERS)`, e în
[`docs/perf/next-departures.sql`](docs/perf/next-departures.sql).

**(a) Pragul: EXPLAIN ANALYZE, suma „Execution Time” a celor 13 interogări**

| Unde | Suma | Cea mai lentă | Sursa |
|---|---:|---|---|
| Local (Docker Compose, PostGIS 17.5) | 9,5–9,7 ms (3 rulări) | stația, D-031 (~4,5 ms); lista de curse pentru D-048 (~2,6 ms, 757 de curse) | `psql` pe fișierul de mai sus, 25.11.2026 |
| Neon (PostgreSQL 17, Frankfurt) | 147,4 ms (1 rulare) | lista de curse pentru D-048 (66,6 ms); stația, D-031 (29,2 ms); plecările din 26.11 (28,8 ms) | autorul, în Neon SQL Editor, cu același fișier, 26.11.2026 |

Toate cele 4 interogări de plecări folosesc indexul `stop_times_stop_departure`
(`feed_version_id, stop_id, departure_sec`); lista de curse folosește cheia primară a lui `stop_times`.

**(b) Cererea întreagă pe live (notată separat, nu e pragul)**

| Unde | Mediana | Maxim | Cum |
|---|---:|---:|---|
| Local, `GET /api/statii/1051/plecari` | 16 ms | 18 ms | 12 cereri calde, `curl -w %{time_starttransfer}` |
| Live (Render gratuit → Neon) | 438 ms | 692 ms | 10 cereri calde (după 3 de încălzire), `curl -w %{time_starttransfer}` din WSL, 26.11.2026, 00:10; minim 211 ms |

Pe live, timpul unei cereri adună cele 13 drumuri dus-întors până la Neon (aplicația pe Render,
baza pe Neon, amândouă în Frankfurt, dar pe rețele diferite) și procesorul de 0,1 CPU al planului
gratuit Render. Cererile „la rece” (Render adormit ~1 min, Neon adormit) nu intră în măsurare.

Pe live, cererea **trece de 300 ms** (mediana 438 ms). Diferența față de local (16 ms) nu vine din
interogări (pragul, (a)), ci din cele 13 drumuri până la Neon și din cei 0,1 CPU ai planului gratuit:
doar drumul până la Render, fără aplicație, a durat 108 ms (`GET /`, aceeași sesiune). Nu s-a
optimizat atunci (decizia autorului, 2026-11-25).

**După comasare (D-066, 29.11.2026).** O cerere face **4 interogări** în loc de 13: versiunea activă,
serviciile pe toate zilele, plecările pe toate zilele (o singură interogare, cu zilele ca `values`) și
ultimele opriri (D-048). Stația, culorile liniilor și sărbătorile legale stau în memorie, per versiune de
feed, golite la fiecare import. Numărat cu `log_statement = all` pe Postgres-ul din Compose, după o cerere de
încălzire. Planificatorul: 5 în loc de 17. Interogările noi sunt în
[`docs/perf/next-departures.sql`](docs/perf/next-departures.sql) (cele de mai sus, 13, sunt în istoricul git).

| Unde | Suma „Execution Time” (4 interogări) | Cererea întreagă (mediana / maxim) | Cum |
|---|---:|---:|---|
| Local, `GET /api/statii/1051/plecari` | 4,8–5,7 ms (3 rulări) | 15 ms / 17 ms | `psql` pe fișierul de mai sus; 10 cereri calde, 29.11.2026 |
| Live (Render gratuit → Neon, deploy `1d63398`) | — | 387 ms / 394 ms (minim 298 ms) | 10 cereri calde după 4, `curl -w %{time_starttransfer}` din WSL, 29.11.2026, 20:40 |

Plecările folosesc în continuare indexul `stop_times_stop_departure` (Bitmap Index Scan, 1.730 de rânduri).

**Plecarea trecută (D-070, 30.11.2026).** Interogarea plecărilor pornește cu 15 minute mai devreme (aceeași
interogare). Când stația are o plecare de acum 1–15 minute, se adaugă o interogare: media rapoartelor pe linie, oră
din orar și tip de zi, din `deviation_reports`, calculată la fiecare cerere (deci 5 interogări în loc de 4).

## Probleme găsite
- **Datele de teren față de feed (punctul 13, 2026-11-29).** Din cele 20 de observații din `field/observations.csv`,
  18 au în feed o plecare a liniei din stația notată exact la minutul notat „ora din feed”, în ziua observației.
  Nr. 11 și 12 (linia 21, „Marquardt”, Turnișor 16:47 și Ambient 1 16:49) nu: în feed, linia 21 are doar capetele
  „GARA” (sensul 0) și „AEROPORT” (sensul 1), iar pe sensul 1 pleacă de acolo la 16:29 și 16:31. Autorul a ales
  sensul 1 (autobuzul mergea spre aeroport) și a păstrat observațiile neschimbate (FIELD.md). Alte nume diferă
  față de feed: „Andrei Șaguna” e stația „A. Șaguna” (1115); „Calea Cisnădiei” (linia 11) e capătul „CARTIERUL
  PRIMAVERII”; la Piața Cibin 3, „Piața Cibin” (linia 2) pleacă pe sensul 1, spre „ZONA INDUSTRIALA EST - IRMES”.
  Corespondența e în `field/corespondenta.csv` (D-067).

## Curățare
<!-- se completează la import -->
- **Curse identice (feed v4.9, găsite 2026-12-01; D-079).** 24 de perechi de curse au aceeași rută, serviciu (`3`,
  zile lucrătoare), sens, capăt, formă și toate orele, diferite doar prin sufixul `_1` / `_2` din `trip_id` (de ex.
  `111_48900_3_1_1` și `111_48900_3_1_2`). Liniile: 1, 2, 5, 14, 21, 111, 112, 113, 114, 115, 510, 520, 581; cursele
  pleacă în jurul orelor 05:35 și 13:35. Ales: datele rămân neatinse (importul le păstrează pe toate), iar la afișare
  plecarea apare o singură dată, în stație, pe „Acasă”, în API, în formularul de raport și în orarul liniei.
  De ce: pot fi două autobuze reale la schimbul de tură (Q-028, de întrebat Tursib); o curățare la import ar fi cerut
  un re-import pe live în ziua predării și ar fi schimbat cifrele din acest fișier.

## Planificatorul: ce e precalculat și performanța
Cerința (fișa P07): planificatorul găsește o rută cu transfer între 2 stații reale în sub 1 secundă, fără să
scaneze toate cursele la fiecare cerere.

**Ce e precalculat (D-063).** Tabelul `stop_transfers`: perechile de rânduri din `stops` la cel mult 150 m în
linie dreaptă (PostGIS, D-012), inclusiv fiecare rând cu el însuși, cu distanța. Se calculează la import, cu un
singur `INSERT … SELECT` cu `ST_DWithin`, în tranzacția versiunii noi, înainte de activare. Pe feed-ul real:
984 de perechi (512 rânduri cu ele însele + 472 de perechi între rânduri diferite), versiunea 1 locală, 29.11.2026.

**Când se invalidează.** Perechile aparțin versiunii de feed (`feed_version_id`, cascadă): o versiune nouă
(checksum nou, D-019) își calculează perechile ei; cele vechi dispar odată cu versiunea ștearsă. Un import cu
același checksum nu schimbă nimic. Migrarea V4 a calculat perechile și pentru versiunile deja importate.

**Ce face o cerere.** Pentru fiecare zi de serviciu din fereastră (de la ora aleasă până la sfârșitul zilei
următoare, D-064): cursele care pleacă din stația de plecare, cu opririle de după, și cele care ajung în stația
de sosire, cu opririle de dinainte (indexul `stop_times_stop_departure` + cheia primară; ~4 ms fiecare, local,
`EXPLAIN ANALYZE`, ~4.000–4.500 de rânduri pe zi pentru stații centrale); apoi perechile de transfer dintre
opririle lor. Combinarea e în memorie: pentru fiecare primă cursă, transferul cu sosirea cea mai devreme, căutat
în urcările sortate după plecare.

**Măsurat local** (Docker Compose, feed-ul real, `GET /api/planificator?…&data=2026-12-02&ora=08:00`, 10 cereri
calde după 3 de încălzire, `curl -w %{time_starttransfer}`, 29.11.2026):

| Pereche (fără linie directă) | Primul itinerariu | Mediana | Maxim |
|---|---|---:|---:|
| Casa Armatei → Turnișor | 7 până la A. Șaguna, aștepți 6 min, 19 până la Turnișor (08:00 → 08:14) | 56 ms | 61 ms |
| Zidul Cetății → Teatru | 2 până la Aida, 76 m pe jos până la Poliție, 2 până la Teatru (08:03 → 08:11) | 69 ms | 74 ms |
| Metro → Turnișor | 11 până la Lidl, 13 m pe jos, 11 în sens invers până la Turnișor (08:02 → 08:09) | 29 ms | 31 ms |

**Perechea pentru demo: Casa Armatei → Turnișor** (aleasă de autor, 29.11.2026): transfer între două linii
diferite, în aceeași stație (7 până la A. Șaguna, apoi 19).

**Măsurat pe live** (Render gratuit → Neon, deploy `f77317c`), aceeași cerere: `GET
https://autobuze.onrender.com/api/planificator?de=1054&la=4181&data=2026-12-02&ora=08:00`, 10 cereri calde
după 4 de încălzire (prima: 2,2 s), `curl -w %{time_starttransfer}` din WSL, 29.11.2026, 19:05:

| Unde | Mediana | Maxim | Minim | Peste 1 s |
|---|---:|---:|---:|---:|
| Live, Casa Armatei → Turnișor | 993 ms | 1.496 ms | 792 ms | 4 din 10 |

Itinerariile sunt aceleași ca local. Doar drumul până la Render (`GET /`, aceeași sesiune) a durat 95 ms.
Mediana e **la limita** cerinței de 1 s, iar 4 cereri din 10 trec de ea. Ca la „următoarele plecări”, diferența
față de local (56 ms) vine din drumurile până la Neon (17 interogări pe cerere: 3 zile de serviciu × 3, plus
stațiile, calendarul, perechile) și din cei 0,1 CPU ai planului gratuit Render, nu din interogări (~4 ms fiecare).
După comasare (D-066): 5 interogări pe cerere; local, mediana 58 ms (maxim 65 ms), aceeași cerere, 29.11.2026.

| Live, Casa Armatei → Turnișor | Mediana | Maxim | Minim | Peste 1 s |
|---|---:|---:|---:|---:|
| Înainte de D-066 (`f77317c`, 17 interogări) | 993 ms | 1.496 ms | 792 ms | 4 din 10 |
| După D-066 (`1d63398`, 5 interogări), 29.11.2026, 20:40 | 1.093 ms | 2.093 ms | 889 ms | 7 din 10 |

**Comasarea nu a ajutat planificatorul pe live** (ținta: mediana sub 500 ms, niciuna peste 1 s; neatinsă).
Timpii vin în trepte de ~100 ms, ca la un proces limitat la 0,1 CPU (Render gratuit). Verificat local: același
container limitat cu `docker update --cpus 0.1` dă ~170–700 ms pentru aceeași cerere, față de 50 ms fără limită.
Deci timpul vine din rândurile procesate (~5.100 pentru plecare și ~2.500 pentru sosire pe zi de serviciu, pe 3
zile), nu din numărul de drumuri până la Neon. Punctul 12 rămâne deschis (TODO).

**Fereastra scurtă (29.11.2026).** Planificatorul caută întâi de la ora aleasă până la +3 h. Păstrează doar
itinerariile care ajung înainte de capătul ferestrei. Dacă sunt 3, ele sunt exact primele 3 din fereastra
completă: tot ce le-ar ascunde ajunge la fel sau mai devreme, deci e citit și el. Altfel caută pe fereastra
completă (D-064). Spre stația de sosire, capătul se mută cu D = cea mai mare diferență plecare − sosire dintr-o
oprire (pe Tursib, 10 s; toate cele 93.218 opriri au sosirea diferită de plecare), în memorie per versiune (D-066).

| Local, Casa Armatei → Turnișor, 02.12.2026 | Fără limită | Cu `--cpus 0.1` (ca Render) |
|---|---:|---:|
| 08:00 (3 itinerarii în fereastra scurtă) | 12 ms (era 50) | 81 ms, maxim 195 ms (era ~170–700) |
| 22:30 (3 în fereastra scurtă) | 9 ms | 86 ms, maxim 291 ms |
| 23:30 (sub 3: revenire la fereastra completă; al treilea e a doua zi, 05:30) | 42 ms | 195 ms, maxim 403 ms |

**Măsurat pe live** (Render gratuit → Neon, deploy `ee5434d`), `GET /api/planificator?de=1054&la=4181&data=2026-12-02&ora=…`,
10 cereri calde după 4, `curl -w %{time_starttransfer}` din WSL, 29.11.2026, 21:23. Itinerariile sunt cele de mai sus:

| Live, Casa Armatei → Turnișor | Mediana | Maxim | Minim | Peste 1 s |
|---|---:|---:|---:|---:|
| 08:00 (fereastra scurtă) | **394 ms** | 492 ms | 292 ms | 0 din 10 |
| 23:30 (revenire la fereastra completă) | 589 ms | 893 ms | 486 ms | 0 din 10 |

Cerința din fișă (sub 1 s, rută cu transfer între 2 stații reale) e îndeplinită în ambele cazuri. Ținta stabilită
de autor (mediana sub 500 ms, niciuna peste 1 s) e atinsă pe cazul măsurat de la început (08:00). Seara, cu
revenire, mediana e 589 ms: sub 1 s, dar peste 500 ms. Prima cerere după o pauză: 0,73–0,79 s.
A doua rulare, la 21:29, același deploy: 08:00 mediana 387 ms (maxim 399 ms); 23:30 mediana 645 ms (maxim 785 ms);
niciuna peste 1 s.

**Transferul pe aceeași linie, în sens invers.** Pe Metro → Turnișor, planificatorul trimite călătorul o stație
mai departe pe linia 11 (până la Lidl), unde trece strada și ia tot linia 11, în sens invers, înapoi prin Metro
spre Turnișor. E corect după feed: stația „Metro” are în `stops.txt` un singur rând (`4119`), pe sensul spre
AUMOVIO; rândul de pe celălalt sens are alt nume, deci nu e în aceeași stație (D-031) și nu e o plecare din
„Metro”. Linia 11 nu se termină la Lidl (capetele ei sunt Cartierul Primăverii, AUMOVIO, Aeroport și
IFM-Bilstein). Sosirea e cea mai devreme posibilă (D-064), deci itinerariul rămâne așa (decizia autorului, 29.11.2026).
La fel, pe Zidul Cetății → Teatru: linia 2 până la Aida, apoi linia 2 înapoi de la Poliție.
