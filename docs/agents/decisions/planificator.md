# Decisions — itinerarii și transfer

## D-002 · Planificatorul caută itinerarii cu maxim un transfer
- **Status:** approved
- **Date:** 2026-11-18
- **Rule:** Planificatorul întoarce doar itinerarii cu o cursă directă sau cu exact un transfer; niciodată două sau mai multe.
- **Why:** Cerință din catalog: „un planificator simplu cu maxim un transfer”.
- **Rejected:** rutare multi-transfer (de ex. RAPTOR complet) — în afara scopului cerut.
- **Evidence:** cerința utilizatorului la setup, 2026-11-18 (nu există cod încă)
- **Source:** user · confidence high
- **Owner note:** cerință din catalog; se păstrează.
- **Confirmed:** 2026-11-29

## D-012 · Transfer: stații la maxim 150 m; timp minim 2 min plus mersul pe jos la 1,2 m/s
- **Status:** approved
- **Date:** 2026-11-19
- **Rule:** Un transfer se face în aceeași stație sau între două stații aflate la cel mult 150 m în linie dreaptă (PostGIS). Timpul minim de transfer este 2 minute, plus timpul de mers pe jos între stații: distanța în linie dreaptă împărțită la 1,2 m/s.
- **Why:** Variabilele proiectului din fișa P07 („sub 150 m”); răspunsul la Q-005.
- **Rejected:** 100 m; viteza de 1 m/s; distanța reală pe stradă (vezi D-020).
- **Evidence:** interviul de scope, 2026-11-19
- **Source:** user · confidence high
- **Confirmed:** 2026-11-29

## D-013 · Planificatorul arată primele 3 itinerarii, ordonate după sosire
- **Status:** approved
- **Date:** 2026-11-19
- **Rule:** Planificatorul (de la stația A la stația B, acum sau la o oră dată) întoarce cel mult 3 itinerarii, ordonate după ora de sosire, cea mai devreme prima. Fiecare arată plecarea, sosirea, liniile, stația de transfer și timpul de așteptare.
- **Why:** Răspunsul la Q-005; câmpurile afișate vin din fișa P07.
- **Rejected:** un singur itinerariu; itinerariile directe afișate înaintea celor cu transfer.
- **Evidence:** interviul de scope, 2026-11-19
- **Source:** user · confidence high
- **Confirmed:** 2026-11-29

## D-033 · Planificatorul: data și ora alese în perioada de valabilitate a feed-ului; continuă cu ziua următoare
- **Status:** approved
- **Date:** 2026-11-19
- **Rule:** Completează D-002 și D-013. Utilizatorul alege data și ora plecării (implicit: acum), în perioada de valabilitate a versiunii active a feed-ului. Dacă în ziua aleasă nu mai e niciun itinerariu, căutarea continuă cu ziua următoare, ca la D-018.
- **Why:** Răspunsul utilizatorului; SCOPE.md spunea doar „acum sau la o oră dată”.
- **Evidence:** răspunsul utilizatorului la recapitularea din 2026-11-19
- **Source:** user · confidence high
- **Confirmed:** 2026-11-29

## D-063 · Planificatorul: perechile de transfer se precalculează la import, pe versiunea de feed
- **Status:** approved
- **Date:** 2026-11-29
- **Rule:** Completează D-012. La import, în tranzacția versiunii noi, tabelul `stop_transfers` primește perechile de rânduri din `stops` aflate la cel mult 150 m în linie dreaptă (PostGIS), inclusiv rândul cu el însuși la 0 m, cu distanța. Perechile aparțin versiunii de feed: se refac la fiecare versiune nouă și se șterg în cascadă cu ea (D-003, D-019). La cerere, planificatorul citește doar cursele din stația de plecare și cele spre stația de sosire, pe indecși, nu toate cursele.
- **Why:** Fișa cere „fără să scaneze toate cursele la fiecare cerere (ceva precalculat)”; la susținere: ce e precalculat și când se invalidează.
- **Rejected:** un index în memorie cu toate cursele (memorie pe Render, primul apel lent); distanța calculată cu PostGIS la fiecare cerere.
- **Evidence:** răspunsul autorului la /plan pentru punctul 12, 2026-11-29
- **Source:** user · confidence high
- **Confirmed:** 2026-11-29

## D-064 · Planificatorul: fereastra până la sfârșitul zilei următoare, fără itinerarii dominate
- **Status:** approved
- **Date:** 2026-11-29
- **Rule:** Completează D-013 și D-033. Fereastra căutării: de la ora aleasă până la sfârșitul zilei următoare (deci completează cu ziua următoare, ca D-018). Un itinerariu se ascunde dacă altul pleacă la fel sau mai târziu și ajunge la fel sau mai devreme. La egalitate: direct înaintea transferului, apoi mers pe jos mai scurt. Mersul pe jos se arată în minute rotunjite în sus; așteptarea = plecarea cursei a doua − sosirea primei − mersul pe jos.
- **Why:** Între două stații pot exista zeci de combinații pentru aceeași cursă finală.
- **Rejected:** toate combinațiile; una pe cursa finală, fără alte filtre.
- **Evidence:** răspunsul autorului la /plan pentru punctul 12, 2026-11-29
- **Source:** user · confidence high
- **Confirmed:** 2026-11-29

## D-065 · Pagina /planificator: formular GET randat pe server, stațiile potrivite fără diacritice
- **Status:** approved
- **Date:** 2026-11-29
- **Rule:** Completează D-050. `/planificator` e un formular GET randat pe server; același serviciu dă JSON-ul (C-004). Stațiile se scriu în câmpuri cu sugestii (toate numele stațiilor) și se potrivesc fără majuscule și diacritice (ca D-054). „Planificator” apare în antet după „Hartă”, pentru toți. Textele: „Alege stația de plecare.” / „Alege stația de sosire.” (lipsă), „Nu găsim stația „X”. Alege una din listă.”, „Alege două stații diferite.”, „Alege o dată între <prima> și <ultima zi a feed-ului>.” (o dată în afara perioadei sau scrisă greșit), „Scrie ora în formatul HH:MM.” (o oră scrisă greșit); fără itinerarii, textul din mock. Fără stările „Se caută” și „Eroare” din mock (cer JS).
- **Why:** Mock-ul are stări din JS; pagina rămâne randată pe server, iar URL-ul se poate trimite.
- **Rejected:** pagină cu JS care cheamă JSON-ul; doar pagina, fără JSON.
- **Evidence:** răspunsul autorului la /plan pentru punctul 12, 2026-11-29; mesajul pentru oră, cerut de autor după build, 2026-11-29
- **Source:** user · confidence high
- **Confirmed:** 2026-11-29
