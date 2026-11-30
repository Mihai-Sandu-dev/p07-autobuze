# Architecture — p07-autobuze

<!-- graffino-agentic:begin v1 -->
> How this repo is built, generated from the code at backfill and kept current by
> whoever changes the structure. The code wins: when this page is wrong, fix it.
<!-- graffino-agentic:end -->

> Rescris din cod după primul build (scheletul proiectului, 2026-11-19); importul GTFS și pagina de
> stație adăugate 2026-11-25; harta, autentificarea, favoritele și „Acasă” 2026-11-26. Secțiunile marcate „plan”
> descriu deciziile aprobate.

## Overview
Pentru Sibiu, pe feed-ul GTFS Tursib S.A. (DATA.md). O singură aplicație Spring Boot
(`ro.autobuze`), cu o bază PostgreSQL + PostGIS. Local: Docker Compose (D-001). Public: aplicația
pe Render, din `Dockerfile`, și baza pe Neon (D-037).

```text
 Local (docker-compose.yml)              Public (D-037)
 ┌─────────────────────────────┐         ┌──────────────── Render (gratuit) ───────────────┐
 │ app: Spring Boot :8080 ─JDBC─▶ db     │ app din Dockerfile, -Xmx300m ──JDBC/TLS──▶ Neon  │
 │      (Dockerfile)          PostGIS 17 │ HTTPS ◀── browser                  PostgreSQL 17 │
 └─────────────────────────────┘         └──────────────────────────────────────────────────┘
 D-038: GitHub Actions (import.yml, zilnic) ──token──▶ /admin/import ──▶ import ──COPY──▶ Neon
```

## Parts
| Part | Path | Responsibility | Talks to |
|---|---|---|---|
| app | `src/main/java/ro/autobuze/` | pornirea (`AutobuzeApplication`); `ClockConfig`: ceasul pe Europe/Bucharest (D-047) | db |
| import | `src/main/java/ro/autobuze/gtfs/` | `GtfsImportService`: descărcare + SHA-256, versiune nouă într-o tranzacție, câte un COPY pe fișier, activare, păstrarea a 2 versiuni (D-003, D-019, D-038); `GtfsTable`: fișierele GTFS → coloanele din DB, citite cu Commons CSV (D-046); `GtfsValues`: orele în secunde (D-043) | db, feed-ul Tursib |
| orar | `src/main/java/ro/autobuze/schedule/` | `ServiceCalendar`: versiunea activă, serviciile active la o dată (calendar ∪ adăugate − scoase), tipul de zi (D-014, D-015); `Departures`: plecările dintr-o listă de stații într-un interval, din toate zilele de serviciu care îl ating (ore ≥ 24:00, D-043, D-047); `Stations`: stația unui `stop_id` (D-031); `NextDepartures`: următoarele plecări (D-018, D-048, D-051) în `StationBoard`; `LineColors`: culorile etichetei în light și fundalul din dark (D-071); `StationDirectory`: toate stațiile (D-031) și cele mai apropiate 3 la ≤ 1 km (D-034), cu PostGIS | db |
| pagina de stație | `src/main/java/ro/autobuze/web/StationController.java`, `templates/statie.html` | `GET /statie/{stopId}` randat pe server și `GET /api/statii/{stopId}/plecari` în JSON (C-002, D-050); 404 la o stație necunoscută | orar |
| documentația API | `pom.xml` (springdoc), adnotările din `ImportController`, `MapController`, `StationController`, `PlannerController` | Swagger UI la `/swagger-ui.html` și OpenAPI la `/v3/api-docs`, doar pentru `/api/**` și `/admin/import` (D-074) | web |
| harta | `src/main/java/ro/autobuze/web/MapController.java`, `templates/harta.html`, `static/js/harta.js` | `GET /` și `/harta` (D-022, D-030); `GET /api/statii` și `/api/statii/aproape` (C-003); pagina desenează stațiile în browser, cu Leaflet din `static/vendor/leaflet` (D-053), și caută după nume acolo (D-054); harta mică de pe pagina de stație: `static/js/harta-mini.js` | orar, tile-uri OSM |
| autentificare | `src/main/java/ro/autobuze/security/`, `web/AuthController.java`, `web/CurrentUser.java` | `SecurityConfig`: formularul de pe `/autentificare`, sesiune, BCrypt, CSRF, rutele din D-058 (`/admin/import` doar cu token, C-001), ieșirea prin POST pe `/iesire`; `AppUsers`: conturile din `users`, înregistrarea după D-032; `AdminAccount`: adminul din mediu la fiecare pornire (D-055); `ReturnTo`: întoarcerea pe pagina de origine (D-032); `/inregistrare` duce la autentificare (D-056) | db |
| favorite și „Acasă” | `src/main/java/ro/autobuze/schedule/Favorites.java`, `web/FavoritesController.java`, `templates/acasa.html` | favoritele (maxim 10, D-062) cu formulare POST pe pagina de stație; „/” pentru cine e logat: fiecare favorită strânsă (`<details>`), cu cea mai apropiată plecare în rând (`HomeStation.nearest()`) și, desfăcută, următoarea plecare pe grup din `NextDepartures`; dedesubt, harta lor (D-022, D-062) | orar, db |
| pagina de linie | `src/main/java/ro/autobuze/schedule/Lines.java`, `LinePage.java`, `web/LineController.java`, `templates/linie.html` | `GET /linie/{route_short_name}` (D-060): pentru fiecare sens, traseul cel mai des, stațiile și shape-ul; orarul din prima stație pe rânduri de oră, din următoarea zi lucrătoare, sâmbătă și duminică (`ServiceCalendar.nextOf` + `activeServices`); harta din `harta-mini.js` | orar, db |
| planificator | `src/main/java/ro/autobuze/schedule/TripPlanner.java`, `Itineraries.java`, `Plan.java`, `web/PlannerController.java`, `templates/planificator.html`, `static/js/planificator.js` | `GET /planificator` (formular GET randat pe server, D-065) și `GET /api/planificator` (C-004): cel mult un transfer (D-002), perechile din `stop_transfers` (D-063), fereastra până la sfârșitul zilei următoare și fără itinerarii dominate (D-064), validarea datei în perioada feed-ului (`ServiceCalendar.validity`, D-033), numele potrivite fără diacritice (`StationDirectory.byName`) | orar, db |
| abateri și admin | `src/main/java/ro/autobuze/schedule/Deviations.java`, `FeedDiff.java`, `web/ReportController.java`, `web/AdminController.java`, `templates/raport.html`, `templates/admin.html`, `db/migration/V5__field_seed.sql` | raportul de abatere de pe pagina de stație, doar logat (`/raport`, D-058), validat pe server (D-069); media pe ora din orar și tip de zi și ultimele 20 de rapoarte pe pagina de linie (D-016, D-035); seed-ul de teren (D-067); `/admin` doar ADMIN: importul cu butonul (același `GtfsImportService.start`), diferențele calculate la citire (D-068), ștergerea definitivă (D-045) | orar, import, db |
| endpoint import | `src/main/java/ro/autobuze/web/ImportController.java` | `POST`/`GET /admin/import` cu token (C-001); importul pe `applicationTaskExecutor` | import |
| workflow import | `.github/workflows/import.yml` | cron zilnic 01:30 UTC + manual: pornește importul pe live și întreabă starea la fiecare minut | endpoint import |
| pagini | `src/main/resources/templates/` | Thymeleaf; fragmentele comune `fragments/head`, `antet` (DS-autobuze-antet), `subsol` (DS-autobuze-subsol, D-008) | — |
| stiluri | `src/main/resources/static/css/` | `tokens.css` (copia tokenilor din DESIGN.md, verificată de `TokensTest`), `app.css` | — |
| tema | `src/main/resources/static/js/tema.js` + scriptul din `fragments/head` | butonul light/dark, alegerea în `localStorage` (D-039) | — |
| db | `src/main/resources/db/migration/` | schema doar prin Flyway; V1 goală; V2: PostGIS, tabelele GTFS pe versiune de feed, utilizatori, favorite, rapoarte de abatere (`docs/schema.md`, D-043, D-044); V3: sărbătorile legale 2026–2027 (D-015); V4: `stop_transfers`, perechile de transfer pe versiune (D-063) | — |
| teste | `src/test/java/ro/autobuze/` | `*Test` unitare, `*IT` cu Testcontainers (PostGIS 17); `ui/*UiTest` cu Playwright pe Compose (D-029), compilate și rulate doar cu profilul Maven `ui` | db, app |

## Data flow
Harta (construită): browser → `GET /` sau `/harta` → `harta.html` → `harta.js` cere `GET /api/statii`
(`StationDirectory.all`: o interogare, rândurile cu vecinii lor de același nume la ≤ 150 m) și desenează
markerele pe tile-urile OSM; căutarea filtrează lista în browser. „Aproape de mine”: locația din browser
→ `GET /api/statii/aproape` → `ST_DWithin` 1 km, ordonat după `ST_Distance` → primele 3 stații.

Pagina de stație (construită): browser → `GET /statie/{stopId}` (sau `/api/statii/{stopId}/plecari`) →
`StationController` cu ora din `Clock` → `NextDepartures.at`: eticheta zilei, versiunea activă,
`Stations.of` (rândurile cu același nume la ≤ 150 m), `Departures.between` de acum până la sfârșitul
zilei de mâine, scoaterea curselor care se termină în stație (ultimul `stop_sequence`), culorile
liniilor, gruparea pe linie + capăt cu primele 3 → `statie.html` sau JSON. 4 interogări pe cerere
(D-066): versiunea activă, serviciile pe toate zilele (`ServiceCalendar.activeServices(fv, from, to)`), plecările
pe toate zilele (`ServiceDays` → un `values` cu zi, fereastră și serviciu), ultimele opriri; stația, culorile,
perioada de valabilitate și sărbătorile stau în memorie (`PerFeedVersion`), golite la `FeedImported`
(DATA.md → Performanță). Planificatorul: 5 interogări pe cerere. D-070: fereastra plecărilor începe cu 15 minute
mai devreme; cea mai recentă plecare trecută a fiecărui grup devine `Group.recent`, cu media din
`Deviations.usual` (o interogare în plus, doar dacă există plecări trecute). D-072 / D-073: pagina le arată în chenarul „Trebuiau să treacă”
(`StationBoard.past()`, fragmentul `trecute.html`), iar cardurile de dedesubt sunt `StationBoard.upcoming()`.

Plan, din deciziile aprobate:
1. **Import (construit):** `import.yml` → `POST /admin/import` (token) → `GtfsImportService` pe un fir separat: descarcă arhiva într-un fișier temporar, calculează SHA-256; același checksum ca versiunea activă → `UNCHANGED`, fără versiune nouă. Altfel, într-o tranzacție: rând nou în `feed_versions`, fișierele în ordinea cheilor străine (agency → stops → routes → calendar → calendar_dates → shapes → trips → stop_times), fiecare printr-un singur `COPY ... FROM STDIN`, activarea, ștergerea versiunilor mai vechi decât cea anterioară, `ANALYZE`. Orice eroare → rollback, starea `FAILED`, versiunea activă rămâne. Starea e în memorie; workflow-ul o întreabă la fiecare minut. Raportul de diferențe (D-003): încă nu.
2. **Orar (construit):** `Departures.between(fv, stopIds, from, until)` → pentru fiecare zi de serviciu de la ziua dinaintea lui `from` până la ziua lui `until`: `ServiceCalendar.activeServices` și plecările cu `departure_sec` în fereastră (indexul `stop_times_stop_departure`); ora reală = miezul nopții zilei de serviciu + secunde (D-047).
3. **Planificator (construit):** importul umple `stop_transfers` (D-063) în tranzacția versiunii noi. La cerere,
   `TripPlanner.plan`: versiunea activă, cele două stații (D-031), perioada de valabilitate (D-033); pentru fiecare zi
   de serviciu din fereastră (de la ora aleasă până la sfârșitul zilei următoare, D-064), cursele care pleacă din
   stația de plecare cu opririle de după și cele care ajung în stația de sosire cu opririle de dinainte (indexul
   `stop_times_stop_departure` + cheia primară); perechile de transfer dintre opririle lor. `Itineraries.best`
   combină în memorie: direct, sau, pentru fiecare primă cursă, transferul fezabil (2 min + mersul la 1,2 m/s, D-012)
   cu sosirea cea mai devreme, căutat în urcările sortate după plecare; apoi fără cele dominate, primele 3 după sosire.
   Căutarea se face întâi pe 3 h de la ora aleasă (cu capătul spre sosire mutat cu D, cea mai mare diferență
   plecare − sosire, D-066); dacă nu ies 3 itinerarii care ajung în fereastră, se reia pe fereastra completă.
4. **Rapoarte (construit):** pagina de stație → „Raportează o abatere” pe grup (logat) → `GET /raport` cu plecările
   grupului din ultimele 60 de minute (`Departures.between`) → `POST /raport` validează plecarea, ora `HH:MM` și
   abaterea −30…+120 min față de ora reală cea mai apropiată (D-069) → `deviation_reports` → înapoi pe pagina stației.
   Pagina de linie citește `Deviations.forLine`: media pe ora din orar și tipul zilei de serviciu (D-061), ultimele 20.
   Adminul: `/admin` (import, `FeedDiff.latest`, toate rapoartele, ștergere).

## State and storage
| What | Where | Owner | Notes |
|---|---|---|---|
| Schema și date | PostgreSQL 17 + PostGIS (Compose local; Neon public) | app | doar prin Flyway (D-001); diagrama în `docs/schema.md`; Neon gratuit: 1 GB (D-037) |
| Alegerea de temă | `localStorage` în browser, cheia `tema` | tema.js | `light` sau `dark` (D-039) |

## Configuration
| Name | Where set | Used by | Notes |
|---|---|---|---|
| `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` | `.env` (niciodată în git; model: `.env.example`) | docker-compose.yml | baza locală |
| `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` | Compose (din `.env`); Render (`render.yaml`, `sync: false`) | app | Neon: conexiunea directă, `sslmode=verify-full` + `DefaultJavaSSLFactory` (D-040) |
| `PORT` | Render | app (`server.port`) | local 8080 |
| `IMPORT_TOKEN` | Render (`sync: false`); secret în GitHub; local `.env` | `ImportController` (`autobuze.import.token`), `import.yml` | gol → `/admin/import` răspunde 404 (C-001) |
| `autobuze.import.feed-url` | `application.properties` | `GtfsImportService` | `https://tursib.ro/trasee/gtfs` (redirect spre arhiva versiunii); testele îl schimbă cu un server local |
| `JAVA_TOOL_OPTIONS` | `Dockerfile` | JVM | `-Xmx300m -XX:+UseSerialGC -XX:MaxMetaspaceSize=128m -XX:ReservedCodeCacheSize=48m -XX:MaxDirectMemorySize=32m -Xss512k` |
| `spring.datasource.hikari.*` | `application.properties` | app | maxim 3 conexiuni; `minimum-idle=0`, `idle-timeout=60000`, ca Neon să poată adormi |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | `.env` (local); Render (`render.yaml`, `sync: false`) | `AdminAccount` (`autobuze.admin.*`) | la fiecare pornire, contul devine ADMIN cu această parolă (D-055); goale: niciun admin |
| `server.forward-headers-strategy` | `application.properties` | app | `framework`: în spatele proxy-ului HTTPS de pe Render, cookie-ul de sesiune e `Secure` |
<!-- names only, never values -->

## Build, deploy, runtime
- Build: Maven prin `./mvnw` (wrapper 3.3.4, Maven 3.9.16), Spring Boot 4.1.2, Java 21 (D-006). Comenzi: AGENTS.md §2.
- CI: `.github/workflows/ci.yml`, la push și PR: `./mvnw -B verify` și lint-ul registrului.
- Import: `.github/workflows/import.yml` (zilnic și manual); nu face nimic cât secretul `IMPORT_TOKEN` lipsește.
- Imagine: `Dockerfile` în două etape (JDK → JRE 21).
- Deploy: Render Blueprint `render.yaml` (plan gratuit, Frankfurt, `autoDeployTrigger: off`, health check pe „/”); deploy doar la cerere, cu acordul autorului. Baza: Neon, PostgreSQL 17, Frankfurt.
- Render gratuit: 0,1 CPU și 512 MB; serviciul adoarme după 15 min fără cereri și pornește în ~1 min.

## Boundaries
Feed-ul GTFS e date din exterior: importul îl validează. Contractele sunt în CONTRACTS.md.
