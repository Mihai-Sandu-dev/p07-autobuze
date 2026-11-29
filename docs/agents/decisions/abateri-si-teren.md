# Decisions — rapoarte de abatere și date de teren

## D-009 · Rapoartele de abatere: utilizatorii logați raportează, adminul moderează
- **Status:** approved
- **Date:** 2026-11-18
- **Rule:** Un utilizator logat raportează o abatere pentru o linie, într-o stație, la o oră (ex. „a venit cu 7 minute întârziere”). Pagina liniei arată abaterea medie raportată, pe intervale orare. Adminul moderează rapoartele. Observațiile de teren din FIELD.md intră ca seed în aceleași date.
- **Why:** Cerință din catalog. Completează D-004: abaterile vin din rapoarte, nu din GTFS-Realtime.
- **Rejected:** rapoarte anonime (doar utilizatori logați); un depozit separat pentru observațiile de teren.
- **Evidence:** răspunsul utilizatorului la Q-011, 2026-11-18
- **Source:** user · confidence high
- **Confirmed:** 2026-11-29

## D-010 · Datele de teren: FIELD.md în root, observațiile în field/observations.csv
- **Status:** approved
- **Date:** 2026-11-18
- **Rule:** `FIELD.md` stă în root, lângă `DATA.md`, și conține: de ce au fost alese liniile și stațiile, linkul la CSV, pozele și secțiunea „Interviuri navetiști”. Observațiile stau în `field/observations.csv`, cu antetul `data,ora_reala,statie,linie,sens,ora_feed,abatere_min,observatii,poza`. Pozele stau în `field/photos/<data>/`, micșorate la ~1600 px. Datele de teren le completează doar autorul: un agent nu inventează observații, interviuri sau poze.
- **Why:** Răspunsul utilizatorului la Q-013. Observațiile sunt seed pentru rapoartele de abatere (D-009), deci formatul trebuie fixat.
- **Rejected:** observații direct în FIELD.md, fără CSV.
- **Evidence:** răspunsul utilizatorului la Q-013, 2026-11-18 (fișierele nu există încă)
- **Source:** user · confidence high
- **Confirmed:** 2026-11-29

## D-016 · Abaterea medie pe linie: pe intervale de o oră, separat pe tip de zi
- **Status:** approved
- **Date:** 2026-11-19
- **Rule:** Pagina liniei arată abaterea medie raportată pe intervale de o oră (07:00–07:59 ...), separat pentru fiecare tip de zi (D-014). Un raport intră în medie imediat ce e trimis. Adminul poate șterge un raport greșit; un raport șters iese din medie.
- **Why:** Răspunsurile utilizatorului: moderare după publicare, nu înainte.
- **Rejected:** aprobare înainte de publicare; media pe toate zilele; doar ultimele 30 de zile.
- **Evidence:** interviul de scope, 2026-11-19
- **Source:** user · confidence high
- **Confirmed:** 2026-11-30

## D-017 · Raportul de abatere: utilizatorul alege o plecare din orar și scrie ora reală
- **Status:** approved
- **Date:** 2026-11-19
- **Rule:** Din pagina stației, utilizatorul logat alege o plecare din orar (linie, sens, ora din feed) și scrie ora reală de sosire. Aplicația calculează abaterea în minute: ora reală minus ora din feed (pozitiv = întârziere), ca în fișa de teren.
- **Why:** Răspunsul utilizatorului; aceeași formulă ca în Date_Teren_Autobuze.xlsx (H1).
- **Rejected:** abaterea scrisă direct în minute.
- **Evidence:** interviul de scope, 2026-11-19; field/Date_Teren_Autobuze.xlsx, foaia Observații, comentariul H1
- **Source:** user · confidence high
- **Confirmed:** 2026-11-30

## D-028 · Raportul de abatere pornește din grupul de linie și sens; doar plecări din ultimele 60 de minute
- **Status:** approved
- **Date:** 2026-11-19
- **Rule:** Completează D-017. Pe pagina stației, utilizatorul logat vede un singur buton „Raportează o abatere” pe fiecare grup de linie și sens, nu un link pe fiecare plecare. Vizitatorul nu vede butonul, doar rândul cu autentificarea (D-009). Formularul arată plecările acelei linii și acelui sens din stație, cu ora din feed în ultimele 60 de minute; utilizatorul alege una și scrie ora reală. Plecările viitoare nu se pot raporta.
- **Why:** Răspunsul utilizatorului la mock-ul DS-autobuze-statie; înlocuiește răspunsul anterior (link pe fiecare plecare), care permitea raportarea unor plecări care nu au avut loc încă.
- **Rejected:** link „Raportează” pe fiecare plecare.
- **Evidence:** răspunsul utilizatorului, 2026-11-19; docs/design/mocks/DS-autobuze-statie.html
- **Source:** user · confidence high
- **Confirmed:** 2026-11-30

## D-021 · Corespondența dintre datele de teren și feed: un tabel completat de autor
- **Status:** approved
- **Date:** 2026-11-19
- **Rule:** Observațiile de teren rămân scrise ca pe teren (stație, linie, sens). Un tabel de corespondență separat, completat de autor după ce vede feed-ul, leagă fiecare nume de pe teren de stop_id, route_id și sens (direction_id). Seed-ul folosește doar acest tabel; un rând fără corespondență nu se încarcă și apare în raportul seed-ului. Locul și formatul tabelului: Q-020.
- **Why:** Răspunsul la Q-015. Numele de pe teren nu sunt unice în feed (aceeași stație are două sensuri).
- **Rejected:** potrivire automată după nume.
- **Evidence:** interviul de scope, 2026-11-19; field/Date_Teren_Autobuze.xlsx, foaia Instrucțiuni (A11)
- **Source:** user · confidence high
- **Confirmed:** 2026-11-29

## D-024 · Formatul datelor de teren în CSV și DB: dată YYYY-MM-DD, oră HH:MM (în DB: D-043), abatere întreg cu semn
- **Status:** approved
- **Date:** 2026-11-19
- **Rule:** În `field/observations.csv` și în DB, data se scrie YYYY-MM-DD. Ora se scrie HH:MM în CSV și pe ecran; în DB, orele se țin în secunde de la începutul zilei de serviciu (D-043). Abaterea e un întreg cu semn, în minute (+4, -1, 0). Formatul românesc (17.11.2026) rămâne doar în `field/Date_Teren_Autobuze.xlsx`.
- **Why:** Răspunsul la Q-015: un format neambiguu, ușor de citit de seed.
- **Rejected:** formatul românesc din xlsx și în CSV.
- **Evidence:** răspunsul utilizatorului la Q-015, 2026-11-19; partea „DB” schimbată la /plan pentru schema DB, 2026-11-24
- **Source:** user · confidence high
- **Confirmed:** 2026-11-29

## D-025 · Observațiile de teren intră ca rapoarte de abatere cu sursa „teren”
- **Status:** approved
- **Date:** 2026-11-19
- **Rule:** Seed-ul încarcă observațiile din `field/observations.csv` ca rapoarte de abatere obișnuite, cu sursa „teren”. Ele intră în aceeași medie ca rapoartele utilizatorilor (D-016) și sunt vizibile ca abateri în aplicație.
- **Why:** Răspunsul la Q-016; Definition of Done din fișa P07: „FIELD.md are cele 20 de observații și sunt vizibile ca abateri în aplicație”.
- **Rejected:** un depozit separat pentru observațiile de teren; rapoarte fără sursă, ale unui cont de sistem.
- **Evidence:** răspunsul utilizatorului la Q-016, 2026-11-19; SCOPE.md → Definition of done
- **Source:** user · confidence high
- **Confirmed:** 2026-11-29

## D-026 · Coloana `poza`: calea relativă a pozei cu panoul stației, sau goală
- **Status:** approved
- **Date:** 2026-11-19
- **Rule:** În `field/observations.csv`, coloana `poza` conține calea relativă (de la rădăcina repo-ului) a pozei cu panoul stației, în subfolderul zilei din D-010, de ex. `field/photos/2026-11-17/2026-11-17_metro_panou.jpg`. Dacă observația nu are poză, coloana rămâne goală.
- **Why:** Răspunsul la Q-021: seed-ul și FIELD.md leagă observația de poză fără să ghicească numele fișierului.
- **Rejected:** doar numele fișierului, fără cale.
- **Evidence:** răspunsul utilizatorului la Q-021, 2026-11-19
- **Source:** user · confidence high
- **Owner note:** 2026-11-19: pozele rămân în subfolderul zilei (D-010), nu direct în `field/photos/`.
- **Confirmed:** 2026-11-29

## D-035 · Abaterile vizibile pe pagina liniei: media pe ore și ultimele 20 de rapoarte, cu sursa
- **Status:** approved
- **Date:** 2026-11-19
- **Rule:** Completează D-016 și D-025. Pagina liniei arată media abaterilor pe ore (D-016) și o listă cu ultimele 20 de rapoarte de abatere ale liniei, fiecare cu sursa marcată: „teren” sau „utilizator”.
- **Why:** Răspunsul utilizatorului; Definition of done cere ca observațiile de teren să fie vizibile ca abateri în aplicație.
- **Evidence:** răspunsul utilizatorului la recapitularea din 2026-11-19
- **Source:** user · confidence high
- **Confirmed:** 2026-11-29

## D-036 · Raportul fără plecări în ultimele 60 de minute: butonul rămâne, formularul o spune
- **Status:** approved
- **Date:** 2026-11-19
- **Rule:** Completează D-028. Butonul „Raportează o abatere” rămâne vizibil pe fiecare grup. Dacă grupul nu are nicio plecare în ultimele 60 de minute, formularul arată „Nicio plecare în ultimele 60 de minute”.
- **Why:** Răspunsul utilizatorului.
- **Evidence:** răspunsul utilizatorului la recapitularea din 2026-11-19
- **Source:** user · confidence high
- **Confirmed:** 2026-11-29

## D-045 · Adminul șterge un raport de abatere definitiv (DELETE), fără marcare
- **Status:** approved
- **Date:** 2026-11-24
- **Rule:** Completează D-016. Când adminul șterge un raport de abatere, rândul se șterge din `deviation_reports` (DELETE). Nu există coloană de marcare (`deleted_at`) și nici istoric al rapoartelor șterse.
- **Why:** Răspunsul utilizatorului la Q-023.
- **Rejected:** marcarea cu `deleted_at` și `deleted_by`.
- **Evidence:** răspunsul utilizatorului la /plan pentru schema DB, 2026-11-24
- **Source:** user · confidence high
- **Confirmed:** 2026-11-29

## D-067 · Seed-ul de teren: migrarea Flyway V5, din observații și tabelul de corespondență
- **Status:** approved
- **Date:** 2026-11-29
- **Rule:** Completează D-021 și D-025; răspunde la Q-020. Tabelul de corespondență e `field/corespondenta.csv`, cu antetul `statie,linie,sens,stop_id,direction_id`, câte un rând pe combinația stație + linie + sens din `field/observations.csv` (19). Agentul îl precompletează din feed, autorul îl verifică. Seed-ul e migrarea Flyway `V5__field_seed.sql`, scrisă din cele două fișiere: rulează o singură dată (și pe Neon), deci un raport de teren șters de admin rămâne șters. Rândurile fără corespondență nu intră și sunt listate în capul migrării și în DATA.md. Un test compară rândurile „teren” din DB cu CSV-ul.
- **Why:** Răspunsurile autorului la /plan pentru punctul 13.
- **Rejected:** încărcarea la pornire (reapariția rapoartelor șterse, împachetarea `field/` în jar); tabelul completat de autor de la zero.
- **Evidence:** răspunsurile autorului la /plan pentru punctul 13, 2026-11-29
- **Source:** user · confidence high
- **Confirmed:** 2026-11-29

## D-069 · Validarea raportului de abatere: plecare din listă, ora HH:MM, abaterea între −30 și +120 min
- **Status:** approved
- **Date:** 2026-11-29
- **Rule:** Completează D-017, D-028 și D-036. Serverul acceptă un raport doar dacă: plecarea aleasă e una din plecările grupului din ultimele 60 de minute; ora reală e scrisă `HH:MM`; abaterea, calculată față de ora reală cea mai apropiată de ora din orar (23:55 → 00:05 = +10), e între −30 și +120 de minute. Mesaje: „Scrie ora în formatul HH:MM.”, „Alege o plecare din listă.”, „Ora reală trebuie să fie între 30 de minute înainte și 2 ore după ora din orar.”; după trimitere, pe pagina stației: „Raportul a fost trimis.” Fără limită de rapoarte pe utilizator.
- **Why:** Răspunsul autorului la /plan pentru punctul 13.
- **Rejected:** fără limite; un singur raport al aceluiași utilizator pe plecare.
- **Evidence:** răspunsul autorului la /plan pentru punctul 13, 2026-11-29
- **Source:** user · confidence high
- **Confirmed:** 2026-11-30
