# Catalog · extras pentru predare (P07)

> Copiat din „Catalog de proiecte · Web Avansat · Anul 3” (documentul cursului): cerințele comune (secțiunea 2), livrabilele și formatul SUBMISSION.md (secțiunea 5), evaluarea (secțiunea 6) și fișa P07.

# 2. Cerințe tehnice comune (toate proiectele)

Stack-ul e la alegerea ta (Laravel, Node/Express/Nest, Next/Nuxt, Django, Rails, .NET, Go, ce vrei). Nu contează limbajul, contează că ai făcut tu arhitectura și că merge. Indiferent de stack, fiecare proiect trebuie să aibă:

- **Setup agentic:** skill-ul *Graffino Agentic Code Setup* rulat la începutul proiectului: AGENTS.md, CLAUDE.md, CONTEXT.md și registrul din docs/agents/ (DECISIONS, PATTERNS, CONTRACTS, OPEN-QUESTIONS, ARCHITECTURE). Comanda python3 docs/agents/tools/ledger-lint.py trece.

- **Backend cu API** (REST sau GraphQL) cu rute documentate (OpenAPI/Swagger sau măcar un API.md cu exemple de request/response). API-ul pe care îl oferi este un contract: îl înregistrezi în docs/agents/CONTRACTS.md (intrare C-) cu link către documentație.

- **Bază de date relațională** (PostgreSQL / MySQL / MariaDB; SQLite acceptat doar în dev) cu migrări versionate și seed cu date reale (anonimizate dacă e cazul). Fără lorem ipsum. Minim 6 tabele cu relații reale.

- **Docker Compose local:** baza de date și orice alt serviciu (cache, cozi, mail de test) rulează în Docker. docker compose up pornește tot ce îți trebuie local.

- **Autentificare și autorizare:** minim 2 roluri cu permisiuni diferite, parole hash-uite (bcrypt/argon2), sesiuni sau JWT, rute protejate și verificate pe server (nu doar ascunse în UI).

- **Validare pe server** pentru orice input, mesaje de eroare utile, protecție la SQL injection și XSS. La susținere îți cerem să demonstrezi.

- **Teste automate:** minim 10 teste relevante (unit + integrare), dintre care minim 4 pe regulile de business / twist. CI pe GitHub Actions rulează testele și ledger-lint.py la fiecare push. Testele fără aserțiuni sau care testează biblioteci în loc de codul tău nu se numără.

- **Deploy live** pe un URL public cu HTTPS (Render, Railway, Fly.io, Vercel + Neon/Supabase, un VPS, orice). La susținere demonstrezi pe URL-ul live, nu pe localhost.

- **Git real:** repo **public** pe GitHub, creat de agentul tău cu gh. Minim 25 de commit-uri distribuite pe minim 8 zile diferite, mesaje descriptive. Branch-uri pe feature sunt recomandate.

- **README.md:** ce face aplicația, cum o rulezi local în 5 minute (docker compose up), variabile de mediu (.env.example), o diagramă de arhitectură, ce e gata și ce nu.

- **SUBMISSION.md:** fișa de predare cu self-check-ul Definition of Done. Format în secțiunea 5. E ce citește primul evaluatorul AI.

- **docs/agents/DECISIONS.md** (registrul de decizii): minim 8 decizii **D-** aprobate, în formatul de mai jos.

- **AI_LOG.md:** vezi Politica AI. Minim 10 intrări.

- **Responsive și accesibil** la nivel de bază: navigare din tastatură, label-uri pe inputuri, contrast decent. Ghidul din docs/design/DESIGN.md te ajută.

- **Secrete în .env**, niciodată în repo. Dacă găsim o cheie în istoricul Git, -1 punct și o rotești pe loc.

Numele fișierelor sunt fixe. README.md, SUBMISSION.md, AI_LOG.md stau în root-ul repo-ului. Registrul stă în docs/agents/. Evaluatorul AI le caută exact așa; ce nu găsește, nu există. Oriunde o fișă de proiect spune „DECISIONS.md”, este vorba de docs/agents/DECISIONS.md.

| 💡 Format docs/agents/DECISIONS.md Formatul vine din skill. Agentul propune decizia (PROPOSAL), tu o aprobi, apoi agentul o scrie. O decizie pe care nu o poți explica nu este a ta. ## D-003 · Postgres în loc de MySQL - **Status:** approved - **Date:** 2026-11-12 - **Rule:** Folosim PostgreSQL pentru toate datele aplicației. - **Why:** Rezervările au nevoie de intervale (tsrange) și de constrângeri de excludere, ca două rezervări să nu se suprapună. - **Rejected:** MySQL. Îl știu, dar ar trebui să verific suprapunerile manual, în cod. - **Evidence:** database/migrations/2026_11_12_create_bookings.sql:14, commit a1b2c3d - **Source:** user · confidence high După orice schimbare în registru: python3 docs/agents/tools/ledger-lint.py --fix, apoi fără --fix. Trebuie să treacă. |
| --- |

| 💡 Format AI_LOG.md ## 2026-11-14 · Algoritm disponibilitate sloturi Unealta: Claude Code / Codex / Antigravity / Cursor / Grok (și comanda: /plan, /build sau prompt liber). Ce am cerut (pe scurt): un algoritm care găsește sloturi libere cu servicii „split”. Ce am primit: o funcție care ignoră complet pauza din mijlocul serviciului. Ce am făcut cu ea: am păstrat structura de iterare, am rescris partea de intervale și am adăugat 3 teste care picau pe varianta AI-ului. |
| --- |


# 5. Livrabile per proiect

| ✅ Checkpoint (duminica primei săptămâni din rundă, 23:59) Repo **public** creat de agent cu gh, cu push-ul setup-ului: AGENTS.md, CLAUDE.md, CONTEXT.md, docs/agents/, .claude/. README cu: scope, stack ales, variabilele personale completate, clientul / dataset-ul identificat. Dovada de input uman (INTERVIEW.md / DATA.md / FIELD.md) cel puțin începută: cu cine ai vorbit sau ce date ai luat. Schema DB (diagramă + migrările inițiale), cu baza de date pornită din docker compose up. CI configurat (teste + ledger-lint.py) și aplicația deployată pe URL-ul live (chiar dacă e doar un „hello” cu login). docs/agents/DECISIONS.md cu minim 3 decizii aprobate. Lista de task-uri (GitHub Issues / Projects sau TODO.md). Punctele neclare stau ca întrebări Q- în docs/agents/OPEN-QUESTIONS.md. |
| --- |

| ✅ Livrare finală (duminica săptămânii 3 din rundă, 23:59) SUBMISSION.md complet (format mai jos), în root-ul repo-ului. README.md, docs/agents/DECISIONS.md (min 8), AI_LOG.md (min 10), API docs + docs/agents/CONTRACTS.md. INTERVIEW.md / DATA.md / FIELD.md complete, cu dovezi. Video demo 3–5 minute (Loom / OBS), cu vocea ta, pe URL-ul live: ce face, cum ai rezolvat twist-ul. CI verde pe ultimul commit (teste + ledger-lint.py). Formularul de predare din Classroom completat (link repo + URL live). După termen, repo-ul se îngheață: se evaluează ultimul commit de dinainte de 23:59. |
| --- |

### SUBMISSION.md — fișa de predare

E primul lucru pe care îl citește evaluatorul AI și primul lucru pe care îl verifică. Tu afirmi, el verifică. Fiecare rând din self-check are o dovadă concretă: un test (fișier și nume), un fișier cu linii, un endpoint, un commit.

| # SUBMISSION · P17 · Popescu Ana - Live URL: https://licitatii-ana.fly.dev - Repo: https://github.com/ana-p/licitatii - Conturi de test: admin / Parola1! · ofertant / Parola2! - Rulare locală: docker compose up (vezi README) - Comanda de teste: npm test - Client real: Asociația X (INTERVIEW.md) - Variabile: increment pe trepte, N = 2 min, taxă 5% ## Self-check Definition of Done │ Item DoD                         │ Status     │ Dovadă                                        │ │----------------------------------│------------│-----------------------------------------------│ │ Licitație reală, minim 3 zile    │ OK         │ EVENT.md, loturi 1-12, 20-23 nov              │ │ 20 de oferte concurente, test    │ OK         │ tests/bids.concurrency.test.ts                │ │ Reguli proxy, minim 8 teste      │ OK         │ tests/proxy.test.ts (9), src/proxy.ts         │ │ Resincronizare după deconectare  │ PARTIAL    │ src/ws/client.ts:40; docs/agents D-011        │ │ Feedback participanți -> decizii │ OK         │ INTERVIEW.md s3, docs/agents D-009, D-010     │ ## Ce nu am terminat și de ce - ... ## Cum verifici twist-ul în 2 minute 1. Login ofertant1, lotul 3, proxy 100. 2. Alt browser, ofertant2, proxy 120. 3. Ofertant2 conduce cu 105, nu cu 120. |
| --- |

Un PARTIAL sincer cu explicație e în regulă și nu se penalizează în plus față de funcționalitatea lipsă. Un OK fals se penalizează.


# 6. Evaluare

Fiecare proiect primește o notă de la 1 la 10. Nota finală a cursului = media celor 2 proiecte. Evaluarea are trei straturi, în ordinea asta:

### Stratul 1 · Raportul AI (nota AI, informativă)

După livrare, un evaluator AI primește fișa ta de proiect (cerințe, twist, Definition of Done), grila de mai jos, repo-ul înghețat, log-urile CI, URL-ul live și SUBMISSION.md. Produce un raport cu dovezi: pentru fiecare criteriu, un punctaj și de ce — fișier și linie, numele testului, hash-ul commit-ului, răspunsul HTTP. Plus o listă de semnale (secrete în istoric, teste fără aserțiuni, commit-uri concentrate, afirmații din self-check care nu se confirmă). Raportul acoperă criteriile 1–5 (80 de puncte). Nu judecă autenticitatea input-ului uman (doar că există și e datat) și nu acoperă susținerea.

Primești raportul marți, cu 48 de ore înainte de susținere. Până miercuri 23:59 poți răspunde în scris (maxim o pagină, în repo ca RESPONSE.md): ce e greșit în raport, cu dovezi. Raportul și răspunsul tău sunt pe masa comisiei.

### Stratul 2 · Susținerea live (comisia)

Comisia = profesorul + minim 2 evaluatori (cadre didactice sau developeri din industrie). 12 minute, format în secțiunea 7. Comisia dă punctajul criteriului 6 (20 de puncte) și verifică autenticitatea prin sondaj: pentru minim 5 proiecte pe rundă, contactează clientul sau verifică dataset-ul.

### Stratul 3 · Nota finală (comisia)

Comisia decide nota finală pornind de la raportul AI, răspunsul tău și susținere. Poate confirma sau modifica orice punctaj din raport; o diferență mai mare de un punct față de nota AI vine cu o justificare scrisă. Primești ambele: nota AI și nota finală, cu justificarea.

| Criteriu | Puncte | Cine | Ce urmărim |
| --- | --- | --- | --- |
| 1. Funcționalitate și reguli de business | 25 | AI + comisia | Toate cerințele „must” merg pe live. Twist-ul e implementat corect, cu edge cases. Self-check-ul se confirmă. |
| 2. Arhitectură și calitatea codului | 15 | AI | Structură clară, separare de responsabilități, naming, fără duplicare, erori tratate, fără cod mort. docs/agents/ARCHITECTURE.md corespunde codului. |
| 3. Input uman și date reale | 15 | AI (existența) + comisia (autenticitatea) | Clientul / dataset-ul e real și documentat. Variabilele personale sunt setate și justificate. Seed-ul e real. |
| 4. Teste, CI, deploy, securitate | 15 | AI | Minim 10 teste relevante, CI verde, URL live funcțional, auth și validare verificate pe server, fără secrete în repo. |
| 5. Proces: Git, registru, AI_LOG, checkpoint | 10 | AI | Istoric Git real și distribuit, decizii documentate în docs/agents/ (ledger-lint trece), log AI sincer, checkpoint predat la timp. |
| 6. Susținere live | 20 | comisia | Explici codul ales de comisie, faci modificarea surpriză, aperi deciziile și răspunzi la raportul AI. |

Nota = puncte / 10, rotunjit la 0.5. Exemple: 83 puncte → 8.5; 76 → 7.5.

### Condiții minime (gate-uri)

Dacă oricare dintre astea lipsește, nota pe proiect e maxim 4, indiferent de rest:

- Aplicația merge pe URL-ul live la susținere.

- Există dovadă reală de input uman (și trece verificarea prin sondaj, dacă ai fost ales).

- Poți explica codul pe care ți-l arată comisia.

- Există minim 10 teste care trec în CI.

### Bonusuri (maxim +1 punct / proiect, acordate de comisie)

- Clientul real folosește aplicația după predare și confirmă (mesaj / email / screenshot): +0.5

- Coverage peste 70% pe modulul de business logic: +0.25

- Lighthouse peste 90 pe Performance și Accessibility pe pagina principală: +0.25

| 💡 Cum să îți folosești raportul AI Citește-l ca pe un code review de la un coleg exigent, nu ca pe o sentință. Dacă are dreptate, spune asta la susținere și explică ce ai fi făcut cu încă 2 zile. Dacă greșește, arată exact unde (test, linie, request) în RESPONSE.md. Comisia punctează și felul în care răspunzi la review: e o competență de job. |
| --- |


## P07 · "Când vine autobuzul?" cu date GTFS reale

Categoria B · Date publice · Dificultate ★★★★★ · Efort estimat ~45h · Runda 1 · 1 student

**Pe scurt:** aplicație de transport public pentru un oraș din România care publică date GTFS: import complet, căutare de stații pe hartă, următoarele plecări, vizualizare de trasee și un planificator simplu cu maxim un transfer.

| 🧑 Input uman obligatoriu Un oraș real cu **feed GTFS public** (caută operatorul local, Transport Open Data, tranzy.ai, portaluri de date deschise ale primăriilor). **Fișa de teren obligatorie:** mergi pe minim 3 trasee diferite, în minim 6 stații, și notezi ora reală de sosire față de cea din feed, în minim 20 de observații; pozele cu panourile din stații merg la FIELD.md. Datele astea le folosești ca seed pentru secțiunea "abateri raportate". Vorbești cu 3 navetiști despre ce i-ar ajuta. |
| --- |

### Context real

Aplicațiile mari acoperă orașele mari și prost pe cele mici. Un feed GTFS are zeci sau sute de mii de rânduri în stop_times.txt, excepții de calendar, curse care trec de miezul nopții și stații cu același nume în puncte diferite. Să faci asta să răspundă sub o secundă e inginerie, nu CRUD.

### Cerințe funcționale (must)

- Import complet al feed-ului GTFS (agency, routes, trips, stops, stop_times, calendar, calendar_dates, shapes dacă există), cu **re-import** la o versiune nouă și raport de diferențe (stații noi / dispărute, trasee schimbate).

- Harta cu stații, căutare după nume și după "aproape de mine" (geolocație din browser).

- Pagina de stație: **următoarele plecări** pe fiecare linie, pentru ziua și ora curentă, cu excepțiile de calendar aplicate corect.

- Pagina de linie: traseul pe hartă, lista stațiilor în ordine, orarul complet pe tipuri de zi.

- Planificator: de la stația A la stația B, acum sau la o oră dată, cu **maxim un transfer**, afișând plecare, sosire, linii, stația de transfer și timpul de așteptare.

- Favorite pentru utilizatori logați; pagina "acasă" cu plecările de la stațiile favorite.

- Utilizatorii raportează abateri ("a venit cu 7 minute întârziere"); pagina de linie arată abaterea medie raportată pe intervale orare.

- Admin: import feed, vizualizare raport de diferențe, moderare rapoarte.

### Cerințe tehnice specifice

- Importul a 200.000+ rânduri trebuie să dureze minute, nu ore: insert în batch, indecși definiți explicit, fără ORM "un rând pe dată".

- Interogarea "următoarele plecări" răspunde **sub 300 ms** pe feed-ul real (măsurat și documentat).

- Harta cu Leaflet / MapLibre, cu date din API-ul tău, nu din fișiere statice.

- Feed-ul se descarcă printr-un job, cu versiune și checksum; importul e tranzacțional (fie tot, fie nimic).

| 🌀 Twist: calendarul, miezul nopții și transferul Trei lucruri pe care GTFS le face greu: (1) **calendar.txt + calendar_dates.txt** — serviciile active într-o zi depind de tipul zilei, de intervalele de valabilitate și de excepțiile adăugate / scoase (sărbători legale românești); (2) **cursele de noapte** au ore ca 25:10:00, adică "ieri după miezul nopții", iar "următoarele plecări" la 00:30 trebuie să combine serviciile de azi cu cele de ieri; (3) **planificatorul cu un transfer** trebuie să găsească stațiile comune (sau apropiate, sub 150 m) între linii și să aleagă plecările fezabile, fără să scaneze toate cursele la fiecare cerere (precalculezi ceva). Toate trei, cu teste pe un mini-feed construit de tine. |
| --- |

### Variabilele tale

- Orașul și feed-ul GTFS.

- Distanța maximă considerată "transfer pe jos" și timpul minim de transfer.

- Traseele pe care ai făcut observațiile de teren.

| ✅ Definition of Done Feed-ul real e importat pe live; o stație reală arată plecările corecte acum (verificat cu panoul din stație). Cursele de după miezul nopții și excepțiile de calendar sunt corecte (teste pe mini-feed). Planificatorul găsește o rută cu transfer între 2 stații reale în sub 1 secundă. Re-importul produce un raport de diferențe. FIELD.md are cele 20 de observații și sunt vizibile ca abateri în aplicație. |
| --- |
