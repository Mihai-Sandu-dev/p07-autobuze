# Staționar — când vine autobuzul?

Nume scurt: **Staționar**. Proiectul P07 din catalog: „Când vine autobuzul?”.

Aplicație web pentru transportul public din Sibiu, construită pe orarul GTFS publicat de
Tursib S.A. Proiect educațional (P07), necomercial.

**Live:** https://autobuze.onrender.com · **API docs (Swagger UI):** https://autobuze.onrender.com/swagger-ui.html
(Render gratuit; un keep-alive la 10 minute îl ține treaz, vezi „Deploy”).

- Caută stațiile pe hartă, după nume sau „aproape de mine”.
- Arată următoarele 3 plecări pe fiecare linie și sens dintr-o stație, inclusiv cursele de
  după miezul nopții și excepțiile de calendar (sărbători), plus plecările din ultimele 15 minute
  cu întârzierea obișnuită raportată („Trebuiau să treacă”).
- Arată traseul fiecărei linii, orarul pe tipuri de zi și abaterea medie raportată.
- Planificator de la o stație la alta, cu cel mult un transfer, sub 1 secundă.
- Utilizatorii logați salvează stații la favorite și raportează abateri (o cursă venită mai
  devreme sau mai târziu decât în orar). Adminul pornește importul, vede raportul de diferențe
  dintre versiunile de feed și șterge rapoartele greșite.

Doar orarul static: aplicația nu folosește date în timp real (GTFS-Realtime). Detalii despre
ce intră în proiect și ce nu: [`SCOPE.md`](SCOPE.md).

## Stack
Java 21 + Spring Boot (REST API), PostgreSQL cu PostGIS, migrări Flyway, pagini Thymeleaf cu o
hartă Leaflet care citește din API. Build cu Maven (`./mvnw`); teste cu JUnit 5,
Testcontainers și Playwright. Dezvoltare locală în Docker Compose. Găzduire publică, cu HTTPS:
aplicația pe Render (din `Dockerfile`), baza de date pe Neon (PostgreSQL cu PostGIS).
Documentația API: springdoc-openapi (D-074).

## Arhitectura

```mermaid
flowchart LR
  B["Browser<br/>pagini Thymeleaf + Leaflet"] -->|HTTPS| R
  subgraph R["Render: aplicația Spring Boot (Dockerfile)"]
    P["Pagini: stație, linie, planificator,<br/>Acasă, raport, admin (Thymeleaf)"]
    A["API JSON /api/** (C-002, C-003, C-004)<br/>Swagger UI /swagger-ui.html"]
    S["Orar: ServiceCalendar, Departures,<br/>NextDepartures, TripPlanner, Deviations"]
    I["Import GTFS (C-001)"]
    P --> S
    A --> S
  end
  S -->|JDBC| N[("Neon: PostgreSQL 17 + PostGIS<br/>migrări Flyway")]
  I -->|batch, tranzacțional| N
  T["Feed-ul GTFS Tursib<br/>tursib.ro/trasee/gtfs"] -->|descărcare, checksum| I
  G["GitHub Actions<br/>import zilnic"] -->|POST /admin/import + token| I
  B -->|tile-uri| O["OpenStreetMap"]
```

Modulele, dependențele dintre ele și deciziile din spatele lor: [`docs/agents/ARCHITECTURE.md`](docs/agents/ARCHITECTURE.md).
Schema bazei de date: [`docs/schema.md`](docs/schema.md).

## Rularea locală în 5 minute
Ai nevoie de Docker. Pentru teste: Java 21 (Maven vine prin wrapper-ul `./mvnw`).

```bash
cp .env.example .env            # completează POSTGRES_PASSWORD (și, opțional, ADMIN_EMAIL / ADMIN_PASSWORD)
docker compose up -d --build    # aplicația pe http://localhost:8080, cu PostgreSQL + PostGIS
```

La prima pornire, orarul nu e încă importat. Îl imporți din `/admin` (cu contul din `ADMIN_EMAIL`)
sau cu `curl -X POST -H "Authorization: Bearer $IMPORT_TOKEN" http://localhost:8080/admin/import`
(cu `IMPORT_TOKEN` setat în `.env`; după ce schimbi `.env`, rulează din nou `docker compose up -d`).
Importul feed-ului real durează câteva secunde local (DATA.md). Verificat pe o clonă nouă, 30.11.2026: build și
pornire în ~1 min, importul cu `curl` terminat cu `DONE` (512 stații).

```bash
./mvnw verify                   # build, teste unitare și de integrare (Testcontainers pornește PostGIS singur)
./mvnw test -Pui                # teste de UI și screenshot-uri cu Playwright, pe aplicația din Compose
```

Celelalte comenzi (lint-ul registrului) sunt în [`AGENTS.md`](AGENTS.md), secțiunea 2.

## Variabile de mediu
Lista completă e în [`.env.example`](.env.example); fișierul `.env` e ignorat de git.

| Variabilă | Unde | Ce |
|---|---|---|
| `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` | `.env` (local) | baza din Docker Compose |
| `SPRING_DATASOURCE_URL`, `_USERNAME`, `_PASSWORD` | Compose (din `.env`), Render | conexiunea aplicației; pe Render, la Neon |
| `IMPORT_TOKEN` | `.env`, Render, secretul GitHub Actions | tokenul endpoint-ului `POST /admin/import` (C-001); gol: endpoint-ul răspunde 404 |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | `.env`, Render | primul admin: la fiecare pornire, contul cu acest email devine ADMIN (D-055); goale: niciun admin |
| `PORT` | Render | portul HTTP (local: 8080) |

## Deploy
- **Aplicația:** Render, plan gratuit, din `Dockerfile` ([`render.yaml`](render.yaml)); deploy-ul se pornește manual
  (`autoDeployTrigger: "off"`), după ce CI-ul e verde pe `main`.
- **Baza de date:** Neon (PostgreSQL 17 cu PostGIS); migrările Flyway rulează la pornirea aplicației.
- **Importul zilnic:** GitHub Actions ([`.github/workflows/import.yml`](.github/workflows/import.yml)) apelează
  `POST /admin/import` cu `IMPORT_TOKEN`.
- **Keep-alive:** un Cloudflare Worker cu cron `*/10 * * * *` face `GET https://autobuze.onrender.com/` la 10 minute,
  ca serviciul gratuit de pe Render să nu adoarmă (altfel adoarme după 15 minute fără cereri: prima cerere durează
  ~50 s, iar sesiunile se pierd). Codul: [`infra/cloudflare/keepalive.js`](infra/cloudflare/keepalive.js); rulează în
  contul Cloudflare al autorului, nu din acest repo.

## Variabilele personale ale proiectului
| Variabilă | Valoare | Decizia |
|---|---|---|
| Orașul și feed-ul | Sibiu, Tursib S.A., https://tursib.ro/trasee/gtfs | Q-001, [`DATA.md`](DATA.md) |
| Distanța maximă pentru transfer pe jos | 150 m, în linie dreaptă | D-012 |
| Timpul minim de transfer | 2 min + mersul pe jos la 1,2 m/s (150 m ≈ 2 min) | D-012 |
| Numărul de transferuri | cel mult unul; primele 3 itinerarii, după sosire | D-002, D-013 |
| Traseele observațiilor de teren | liniile 2, 11, 19, 21, 24, 118 | [`FIELD.md`](FIELD.md), D-024 |

Sursa: [`SCOPE.md`](SCOPE.md) → „Variabilele proiectului”. Toate deciziile: [`docs/agents/DECISIONS.md`](docs/agents/DECISIONS.md).

## Ce e gata și ce nu
Starea detaliată, cu dovezile, e în [`TODO.md`](TODO.md) și [`SUBMISSION.md`](SUBMISSION.md).

**Gata**
- Importul GTFS cu versiune și checksum, în batch, tranzacțional; feed-ul real importat local și pe live (DATA.md).
- Serviciile active într-o zi (`calendar` + `calendar_dates`, cu sărbătorile legale) și orele ≥ 24:00, testate pe un
  mini-feed (twist 1 și 2).
- Pagina de stație cu următoarele plecări (interogarea: ~5 ms local, sub pragul de 300 ms; DATA.md → Performanță).
- Harta cu căutare și „aproape de mine”; pagina de linie; „Acasă” cu favorite.
- Planificatorul cu cel mult un transfer, sub 1 s pe live (DATA.md → Planificatorul; twist 3).
- Rapoartele de abatere, media pe intervale orare și seed-ul din cele 20 de observații de teren; admin cu import,
  raportul de diferențe și moderare.
- API JSON documentat (Swagger UI), contractele în [`docs/agents/CONTRACTS.md`](docs/agents/CONTRACTS.md).
- CI pe GitHub Actions (build + teste) și importul zilnic.

**Nu e gata**
- Video demo (punctul 15 din [`docs/ROADMAP.md`](docs/ROADMAP.md)).
- Sugestiile mici din review-ul UX (ținte de atingere de 44 px, reîncărcarea plecărilor etc.): `TODO.md` → „Extra”.
- Capetele liniilor vin din feed cu majuscule și fără diacritice (Q-027); două stații cu același nume în
  planificator (Q-026).
- Restul direcției vizuale D-042 (umbre, mișcare) și versiuni / changelog (nestabilite).

## Date și atribuire
- **Date de transport: Tursib S.A.** Feed-ul GTFS oficial: https://tursib.ro/trasee/gtfs .
  Licența și condițiile de folosire sunt descrise în [`DATA.md`](DATA.md).
- **Hartă: © OpenStreetMap contributors.** Tile-uri OpenStreetMap, folosite cu atribuire și
  conform politicii lor de utilizare.
- **Date de teren:** 20 de observații făcute de autor în Sibiu, în
  [`FIELD.md`](FIELD.md) și [`field/observations.csv`](field/observations.csv).

Aplicația nu e oficială și nu e afiliată cu Tursib S.A.

## Documentație pentru dezvoltare
- [`AGENTS.md`](AGENTS.md): cum se lucrează în acest repo.
- [`docs/agents/`](docs/agents/): decizii, contracte, întrebări deschise și arhitectură.
- [`docs/design/`](docs/design/): reguli de design, tokens, mock-urile și screenshot-urile ecranelor.
- [`CONTEXT.md`](CONTEXT.md): termenii de domeniu.
- [`AI_LOG.md`](AI_LOG.md): jurnalul folosirii AI în proiect.
