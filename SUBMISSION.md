# SUBMISSION · P07 · Mihai Sandu

- **Live URL:** https://autobuze.onrender.com (planul gratuit Render: prima cerere după o pauză poate dura până la un minut)
- **API docs (Swagger UI):** https://autobuze.onrender.com/swagger-ui.html
- **Repo:** https://github.com/Mihai-Sandu-dev/p07-autobuze
- **Conturi de test (de demo, diferite de contul real al autorului):** admin: `admin@stationar.ro` / `ParolaAdmin1` ·
  user: `user@stationar.ro` / `ParolaUser1`. Parola de admin se schimbă după evaluare. Sunt scrise aici, ca excepție
  de la regula „fără parole în repo” din AGENTS.md, cu acordul autorului (AI_LOG, 30.11.2026).
- **Rulare locală:** `docker compose up -d --build` (vezi [README](README.md) → „Rularea locală în 5 minute”)
- **Comanda de teste:** `./mvnw verify` (unitare + integrare cu Testcontainers PostGIS); UI: `./mvnw test -Pui`
- **Dataset:** feed-ul GTFS oficial Tursib S.A., Sibiu, https://tursib.ro/trasee/gtfs ([DATA.md](DATA.md));
  date de teren: 20 de observații pe 6 linii și 9 stații, 3 navetiști ([FIELD.md](FIELD.md), [field/observations.csv](field/observations.csv))
- **Variabile:** Sibiu / Tursib; transfer pe jos ≤ 150 m în linie dreaptă; timp minim de transfer 2 min + mersul la
  1,2 m/s (D-012); traseele de teren: liniile 2, 11, 19, 21, 24, 118 (README → „Variabilele personale”)

## Self-check Definition of Done (fișa P07)

| Item DoD | Status | Dovadă |
|---|---|---|
| Feed-ul real e importat pe live | OK | DATA.md → „Import” (live: 22,8 s, 183.886 de rânduri); importul zilnic `.github/workflows/import.yml`; `/admin` arată ultimul import |
| O stație reală arată plecările corecte acum, verificat cu panoul din stație | PARTIAL | Pagina merge pe live (`/statie/1051`, Gară); verificarea cu panoul din stație se face pe 01.12.2026 și se notează în FIELD.md |
| Cursele de după miezul nopții sunt corecte (teste pe mini-feed) | OK | `DeparturesIT.afterMidnightTheTripOfYesterdaysServiceDayLeaves`, `.saturdayNightBelongsToFriday`; `NextDeparturesIT.afterMidnightYesterdaysServiceDayComesFirstWithoutTomorrow`; `GtfsImportIT.scenarioC_tripAfterMidnightIsStoredInSeconds`; mini-feed în `src/test/resources/gtfs/mini/`; commit `bdf253f` |
| Excepțiile de calendar sunt corecte (teste pe mini-feed) | OK | `ServiceCalendarIT` (9: `removedDatesRunNothing`, `serviceOnlyInCalendarDatesRunsOnItsDate`, `validityPeriodBoundaries`, …); `DeparturesIT.mondayHolidayAt0030OnlyTheSundayNightTrip`, `.removedServiceDayHasNoNightTrip`; `NextDeparturesIT.mondayHolidayAt0030ShowsOnlyTheSundayNightTrip`; D-014, D-015 |
| Planificatorul găsește o rută cu transfer între 2 stații reale în sub 1 s | OK | Casa Armatei → Turnișor (7 până la A. Șaguna, 19 până la Turnișor); live: mediana 394 ms, maxim 492 ms, 0 din 10 peste 1 s (DATA.md → „Planificatorul”, deploy `ee5434d`); `TripPlannerIT` (15), `ItinerariesTest`; perechile precalculate la import (D-063, `V4__stop_transfers.sql`) |
| Re-importul produce un raport de diferențe | OK | `AdminIT.theDifferencesAreNewAndGoneStopsAndChangedRoutes`, `.sameFeedTwiceHasNoDifferences`; `src/main/java/ro/autobuze/schedule/FeedDiff.java`; `/admin` → „Diferențe”; D-068 |
| FIELD.md are cele 20 de observații, vizibile ca abateri în aplicație | OK | FIELD.md + `field/observations.csv` (20 de rânduri); seed `V5__field_seed.sql` (D-067); `FieldSeedIT.everyFieldObservationIsAFieldReport`; pagina de linie, media pe intervale orare: `LineControllerIT.theLinePageShowsTheAverageDeviationPerHourAndDayType` |

## Self-check cerințe comune (catalog, secțiunea 2)

| Cerință | Status | Dovadă |
|---|---|---|
| Setup agentic (AGENTS.md, CLAUDE.md, CONTEXT.md, `docs/agents/`), ledger-lint trece | OK | fișierele din root și `docs/agents/`; `python3 docs/agents/tools/ledger-lint.py` → „✓ ledger ok”; pasul din `.github/workflows/ci.yml:29-30` |
| Backend cu API documentat, contract C- cu link spre documentație | OK | Swagger UI `/swagger-ui.html` (D-074); `ApiDocsIT` (3); `docs/agents/CONTRACTS.md`: C-001…C-004, fiecare cu rândul „Docs” |
| Bază de date relațională, migrări versionate, seed real, minim 6 tabele cu relații | OK | PostgreSQL 17 + PostGIS; Flyway `V1`…`V5` în `src/main/resources/db/migration/`; 14 tabele (diagramă: [docs/schema.md](docs/schema.md)); seed: feed-ul real + observațiile de teren (V5) |
| Docker Compose local | OK | `docker-compose.yml` (PostGIS + aplicația); README → „Rularea locală în 5 minute” |
| Autentificare și autorizare: 2 roluri, parole hash-uite, rute protejate pe server | OK | `SecurityConfig.java:24-26` (rute), `:46` (BCrypt); roluri USER și ADMIN (D-011, D-055); `SecurityIT.favoritesNeedALogin`, `.adminRoutesNeedTheAdminRole`; `AdminIT.onlyTheAdminSeesThePage`; `ErrorPageIT.aUserWithoutTheAdminRoleSeesTheNoAccessPage` |
| Validare pe server, mesaje utile | OK | `RegistrationIT` (email, parola 8–72 de octeți, parole diferite); `ReportIT.aBadlyWrittenTimeIsRejected`, `.aDeviationOutsideTheIntervalIsRejected` (D-069); `PlannerControllerIT.anUnknownStationIsNamed`, `.aDateOutsideTheFeed` |
| Protecție la SQL injection și XSS | OK | `MaliciousInputIT` (7): `sqlInThePlannerFieldsIsAStationNameThatIsNotFound`, `sqlInTheStationIdIsAnUnknownStation`, `sqlInTheReportIsRejectedAndNothingIsSaved`, `sqlInTheLoginDoesNotLogAnyoneIn` (`'; DROP TABLE users; --` și `' OR '1'='1`: respinse, tabelele rămân cu aceleași rânduri), `scriptInThePlannerIsShownEscaped`, `scriptInTheRegistrationEmailIsRefusedAndShownEscaped`, `scriptInTheReportHeadsignIsShownEscaped` (`<script>alert(1)</script>` afișat ca `&lt;script&gt;`); UI: `HartaUiTest.aScriptInTheSearchIsShownAsTextAndNeverRuns` (niciun dialog, niciun element creat). Interogări parametrizate (`JdbcTemplate`), `th:text` (0 × `th:utext`), 0 × `innerHTML`, CSRF pe formulare |
| Minim 10 teste relevante, minim 4 pe twist; CI rulează testele și ledger-lint la fiecare push | OK | `./mvnw verify`: 67 unitare + 203 de integrare (30.11.2026); pe twist: `ServiceCalendarIT` (9), `DeparturesIT` (7), `NextDeparturesIT`, `TripPlannerIT` (15), `ItinerariesTest`; `.github/workflows/ci.yml:27-30` |
| Deploy live pe HTTPS | OK | https://autobuze.onrender.com (Render + Neon, D-007, D-037) |
| Git real: repo public, minim 25 de commit-uri pe minim 8 zile | PARTIAL | repo public; 151 de commit-uri (30.11.2026), dar în **7 zile** distincte la 30.11.2026 (18, 19, 24, 25, 26, 29, 30.11); a 8-a zi vine cu commit-urile din 01.12 |
| README: ce face, rularea în 5 minute, variabile de mediu, diagramă, ce e gata și ce nu | OK | [README.md](README.md): „Rularea locală în 5 minute”, „Variabile de mediu”, „Arhitectura” (Mermaid), „Ce e gata și ce nu” |
| SUBMISSION.md | OK | acest fișier |
| `docs/agents/DECISIONS.md`: minim 8 decizii D- aprobate | OK | 69 de decizii D- în index; formatul din catalog (Status, Date, Rule, Why, Rejected, Evidence, Source) |
| AI_LOG.md: minim 10 intrări | OK | [AI_LOG.md](AI_LOG.md): 37 de intrări (30.11.2026) |
| Responsive și accesibil la nivel de bază | OK | screenshot-uri la 360 și 1280 px, light și dark, pentru fiecare ecran (`docs/design/screens/`); `AntetUiTest`, `TrecuteUiTest` (tastatură + contrast ≥ 4,5:1), `HartaUiTest` (regiunea live); review UX din 30.11 (AI_LOG). Lighthouse nemăsurat |
| Secrete în `.env`, niciodată în repo | OK | `.gitignore:3` (`.env`); `.env.example` fără valori. Căutare în tot istoricul (`git log --all -p`, 30.11.2026): `.env` n-a fost niciodată comis; nicio parolă Neon, șir de conexiune cu parolă, `IMPORT_TOKEN`, cheie privată sau token GitHub. Singurele parole: fixture-ul de test `parola-de-test` și parolele conturilor de demo de mai sus (excepție declarată) |

## Ce nu am terminat și de ce
- **Verificarea cu panoul din stație** pentru „plecările corecte acum”: se face pe teren pe 01.12.2026 (PARTIAL mai sus).
- **8 zile de commit-uri:** la 30.11 sunt 7; pragul se atinge cu lucrul din 01–02.12.
- **Punctul 15 din ROADMAP:** video demo (03.12). Verificarea pe o clonă nouă și căutarea de secrete sunt făcute (30.11).
- **Sugestiile mici din review-ul UX** (ținte de atingere de 44 px, reîncărcarea plecărilor pe o pagină lăsată
  deschisă etc.): `TODO.md` → „Extra”; nu încap în timp.
- **Capetele liniilor** vin din feed cu majuscule și fără diacritice („PIATA CIBIN”): Q-027; schimbarea afișării
  ar atinge gruparea după `trip_headsign` (D-051).
- **Planificatorul seara, pe live:** sub 1 s, dar mediana 589 ms la 23:30 (ținta proprie: sub 500 ms; DATA.md).

## Cum verifici twist-ul în 2 minute
1. **00:30 într-o luni de sărbătoare (calendar + miezul nopții).** Rulează
   `./mvnw verify -Dtest=none -Dsurefire.failIfNoSpecifiedTests=false -Dit.test='DeparturesIT,NextDeparturesIT'`
   (Docker pornit). `DeparturesIT.mondayHolidayAt0030OnlyTheSundayNightTrip`: luni 30.11.2026 (Sf. Andrei), la
   00:30, pleacă doar cursa de duminică noaptea (00:35, ziua de serviciu 29.11); serviciul de zi lucrătoare e scos
   prin `calendar_dates`. Același caz pe pagina de stație: `NextDeparturesIT.mondayHolidayAt0030ShowsOnlyTheSundayNightTrip`.
2. **Planificatorul cu un transfer, pe live:** deschide
   https://autobuze.onrender.com/planificator?de=Casa%20Armatei&la=Turni%C8%99or → itinerarii cu un transfer
   (de ex. 7 până la A. Șaguna, aștepți, 19 până la Turnișor), cu plecare, sosire, linii, stația de transfer și
   așteptarea. JSON: https://autobuze.onrender.com/api/planificator?de=1054&la=4181 (sau din Swagger UI).
3. **Ziua de azi pe live:** https://autobuze.onrender.com/statie/1051 (Gară) arată eticheta zilei (de ex.
   „sărbătoare legală” pe 30.11 și 01.12) și următoarele plecări, cu cele după miezul nopții marcate „mâine” sau
   din ziua de serviciu de ieri.
