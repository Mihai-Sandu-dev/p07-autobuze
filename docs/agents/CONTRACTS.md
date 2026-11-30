# Contracts — p07-autobuze

<!-- graffino-agentic:begin v1 -->
> Promises across a boundary. **Provided:** this repo owns the contract; the text
> lives here only. **Consumed:** a link to the provider's entry plus the fields this
> repo relies on. **External:** what we rely on from a third-party service.
> Changing a provided contract is a PROPOSAL (AGENTS.md → The gate) and the plan
> lists the consumers' files too. Status: `approved` · `proposed` · `superseded-by`.
<!-- graffino-agentic:end -->

## Index
- C-001 · Endpoint-ul de import al feed-ului GTFS · provided
- C-002 · Următoarele plecări dintr-o stație, în JSON · provided
- C-003 · Stațiile și „aproape de mine”, în JSON · provided
- C-004 · Planificatorul, în JSON · provided

---

## Provided

### C-001 · Endpoint-ul de import al feed-ului GTFS
- **Status:** approved
- **Date:** 2026-11-25
- **Interface:** `POST /admin/import` pornește importul (D-019, D-038) și răspunde imediat; `GET /admin/import` dă starea ultimului import. Ambele cer antetul `Authorization: Bearer <IMPORT_TOKEN>` (variabilă de mediu pe Render, secret în GitHub).
- **Responses:**
  - `POST`: `202` + starea, dacă importul a pornit; `409` + starea, dacă rulează deja.
  - `GET`: `200` + starea.
  - Ambele: `401` fără token sau cu token greșit; `404` dacă `IMPORT_TOKEN` nu e setat pe server.
- **Body (JSON):** `state` (`IDLE` · `RUNNING` · `DONE` · `UNCHANGED` · `FAILED`), `checksum` (SHA-256, hex), `sourceUrl`, `feedVersionId` (doar la `DONE`), `rows` (tabel → număr de rânduri), `startedAt`, `finishedAt` (ISO-8601), `durationMs`, `message` (motivul la `FAILED`). Câmpurile necunoscute încă sunt `null`.
- **Consumers:** `.github/workflows/import.yml` (cron zilnic; întreabă starea la fiecare minut până la `DONE`, `UNCHANGED` sau `FAILED`). Mai târziu, butonul adminului (D-038).
- **Evidence:** planul importului GTFS, aprobat de utilizator 2026-11-25
- **Docs:** https://autobuze.onrender.com/swagger-ui.html, grupul „Import” (POST și GET /admin/import) (D-074)
- **Confirmed:** 2026-11-30

### C-002 · Următoarele plecări dintr-o stație, în JSON
- **Status:** approved
- **Date:** 2026-11-25
- **Interface:** `GET /api/statii/{stopId}/plecari`, public. `stopId` e orice `stop_id` al stației (Q-019); răspunsul e pentru toată stația (D-031). Ora curentă e cea de pe ceas, Europe/Bucharest (D-047). Aceleași date ca pagina `/statie/{stopId}` (D-050).
- **Responses:** `200` + JSON; `404` pentru un `stopId` necunoscut în versiunea de feed activă. Fără versiune de feed activă: `200` cu `feedImported: false`, `station: null` și `groups` gol.
- **Body (JSON):** `station` {`name`, `stopIds[]`, `lat`, `lon` (media rândurilor stației, WGS84)}, `now` (ISO-8601, ora locală), `dayLabel` (de ex. „Miercuri, 25 noiembrie · zi lucrătoare”), `feedImported` (bool), `groups[]` {`line`, `headsign`, `color`, `textColor` (hex fără `#`, după regula de contrast din DESIGN.md), `departures[]` {`time` („HH:mm”), `at` (ISO-8601, ora locală), `tomorrow` (bool), `minutes` (int, de acum)}, `recent` (null sau {`time` („HH:mm”), `at` (ISO-8601), `minutesAgo` (int), `usualText` (string, ca pe pagină), `usualMinutes` (int sau null), `reports` (int)}: plecarea din ultimele 15 minute, D-070)}. Un grup poate avea `departures` gol, doar cu `recent` (D-070). Regulile listei: D-018, D-048, D-051, D-070.
- **Consumers:** pagina de stație (harta mică, `static/js/harta-mini.js`, din aceleași date randate pe server); mai târziu „Acasă” (punctul 10).
- **Evidence:** planul punctului 8, aprobat de utilizator 2026-11-25; `lat`/`lon` adăugate prin planul punctului 9, aprobat 2026-11-26; `recent` adăugat prin planul D-070, aprobat de autor 2026-11-30
- **Docs:** https://autobuze.onrender.com/swagger-ui.html, grupul „Stații”, GET /api/statii/{stopId}/plecari (D-074)
- **Confirmed:** 2026-11-30

### C-003 · Stațiile și „aproape de mine”, în JSON
- **Status:** approved
- **Date:** 2026-11-26
- **Interface:** `GET /api/statii` (toate stațiile versiunii de feed active) și `GET /api/statii/aproape?lat=<grade>&lon=<grade>` (WGS84), ambele publice. O stație = rândurile din `stops.txt` cu același nume la maxim 150 m (D-031); `stopId` e cel mai mic `stop_id` din grup, iar `lat`/`lon` e media rândurilor.
- **Responses:** `200` + JSON. `/aproape`: `400` dacă `lat` sau `lon` lipsește, nu e număr sau iese din −90..90 / −180..180. Fără versiune de feed activă: `200` cu `feedImported: false` și `stations` gol.
- **Body (JSON):** `/api/statii`: `feedImported` (bool), `stations[]` {`stopId`, `name`, `lat`, `lon`, `stopIds[]`}, ordonate după nume. `/aproape`: `feedImported`, `stations[]` {`stopId`, `name`, `lat`, `lon`, `distanceM` (int, metri până la cel mai apropiat rând al stației)}: cele mai apropiate 3 stații la maxim 1 km, ordonate după distanță (D-034).
- **Consumers:** `src/main/resources/static/js/harta.js` (pagina hărții, `/` și `/harta`); mai târziu „Acasă” (punctul 10).
- **Evidence:** planul punctului 9, aprobat de utilizator 2026-11-26
- **Docs:** https://autobuze.onrender.com/swagger-ui.html, grupul „Stații”, GET /api/statii și /api/statii/aproape (D-074)
- **Confirmed:** 2026-11-30

### C-004 · Planificatorul, în JSON
- **Status:** approved
- **Date:** 2026-11-29
- **Interface:** `GET /api/planificator?de=<stopId>&la=<stopId>[&data=YYYY-MM-DD&ora=HH:mm]`, public. `de` și `la` sunt orice `stop_id` al stației (D-031); fără `data` și `ora`, acum (Europe/Bucharest, D-047). Aceleași date ca pagina `/planificator` (D-065). Regulile: D-002, D-012, D-013, D-033, D-063, D-064.
- **Responses:** `200` + JSON; `400` + `{"message": "..."}` pentru o stație lipsă sau necunoscută, aceeași stație la plecare și la sosire, o dată greșită ori în afara perioadei de valabilitate a feed-ului, o oră greșită (textele din D-065). Fără versiune de feed activă: `200` cu `feedImported: false` și `itineraries` gol.
- **Body (JSON):** `from`, `to` {`stopId`, `name`}, `at` (ISO-8601, ora locală de la care se caută), `dayLabel`, `feedImported` (bool), `itineraries[]` (cel mult 3, după sosire) {`departure`, `arrival` (ISO-8601, ora locală), `tomorrow` (bool: pleacă în ziua de după `at`), `transfers` (0 sau 1), `legs[]` {`line`, `headsign`, `color`, `textColor` (hex fără `#`), `from`, `to` {`stopId`, `name`}, `departure`, `arrival` (ISO-8601)}, `transfer` {`fromStop`, `toStop` {`stopId`, `name`}, `walkM` (int), `walkMin` (int, rotunjit în sus), `waitMin` (int)} sau `null`}.
- **Consumers:** niciunul încă (pagina `/planificator` e randată pe server din același serviciu).
- **Evidence:** planul punctului 12, aprobat de autor 2026-11-29
- **Docs:** https://autobuze.onrender.com/swagger-ui.html, grupul „Planificator”, GET /api/planificator (D-074)
- **Confirmed:** 2026-11-30

## Consumed
Niciunul.

## External

### Tursib S.A. · feed-ul GTFS Schedule al Sibiului
- **Interface:** specificația GTFS Schedule, https://gtfs.org/documentation/schedule/reference/ ; feed oficial https://tursib.ro/trasee/gtfs ; copie de rezervă https://mobilitydatabase.org/feeds/gtfs/mdb-2099
- **We rely on:** `agency`, `stops`, `routes`, `trips`, `stop_times`, `calendar` / `calendar_dates`; `shapes` pentru trasee (dacă există: Q-010). Doar static (D-004).
- **Known quirks:** licență nedeclarată în `feed_info.txt`; atribuire „Tursib S.A.” obligatorie (DATA.md, D-008). Problemele de date se notează în DATA.md la import.
- **Evidence:** nu există cod încă

### OpenStreetMap · tile-uri pentru fundalul hărții Leaflet
- **Interface:** tile-urile OpenStreetMap (D-005)
- **We rely on:** tile-uri raster pentru zona orașului
- **Known quirks:** politica de utilizare a tile-urilor OSM: atribuirea „© OpenStreetMap contributors” obligatorie, fără trafic intens
- **Evidence:** `static/js/harta.js` și `static/js/harta-mini.js` (punctul 9, 2026-11-26); atribuirea verificată de `HartaUiTest`
