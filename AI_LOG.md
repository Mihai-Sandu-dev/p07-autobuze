# AI_LOG — p07-autobuze

> Jurnalul folosirii AI în proiect: pentru fiecare sesiune, ce am cerut, ce am primit
> și ce am făcut cu răspunsul. Cele mai noi intrări sunt primele.

## 2026-12-02 · Iconița nouă și scurtătura de pe Android (D-081)
**Unealta:** Claude Code (model Claude Opus 5.5), prompt liber.

**Ce am cerut**
- Iconița mea rotunjită (`stationar_icon_original_android16Rounded.png`) ca favicon, să arate bine și ca
  scurtătură pe ecranul Android; apoi scurtătura fără bara browserului, cu bara de sus în culoarea temei.

**Ce am primit**
- Iconițele regenerate din pătratul rotunjit (decupat din marginea transparentă): `favicon.ico` 16/32/48,
  PNG 32 px, `apple-touch-icon` 180 px opac (colțurile umplute cu galbenul marginii, iOS le rotunjește),
  192 și 512 px transparente. Generate cu un mic program Java în afara repo-ului (Docker era oprit, fără pip),
  nu o dependență a proiectului. Originalul în `docs/design/brand/stationarIconRounded.png`.
- O PROPOSAL (D-081): `manifest.webmanifest` cu `display: standalone`, iar bara de sus prin două
  `<meta name="theme-color">` (light / dark după sistem), suprascrise de butonul de temă (D-039).
- Observat: `.webmanifest` pleacă de la server ca `application/octet-stream` (nu e în tabelele de MIME ale
  Spring / Tomcat); specificația spune că browserul ignoră tipul, deci nu am adăugat configurare.

**Ce am făcut cu răspunsul**
- Am aprobat D-081, commit și push pe `main`, ca să testez pe telefon după deploy.
- Verificat: `./mvnw verify` (73 de teste unitare, 208 de integrare, 0 eșecuri; `MapControllerIT` a picat
  înainte de cod), `TemaUiTest` pe aplicația din Compose (5 teste, 0 eșecuri), lint-ul registrului. Fără
  screenshot-uri noi: nu se schimbă niciun ecran, doar `<head>` și fișierele statice.

## 2026-12-01 · Quick win-urile UX alese (D-080)
**Unealta:** Claude Code (model Claude Opus 5.5), prompt liber.

**Ce am cerut**
- QW1, QW2, QW14, QW5 și QW7 din `UX-REVIEW.md`, exact cum sunt descrise, cu teste UI (zoom ≥ 44 px, ținte ≥ 24 px,
  numele favoritei nerupt, `role="alert"`, poziția primei plecări la QW14); capturile citate în raport copiate în
  repo, comprimate; propunere dacă ceva atinge o decizie, altfel o singură intrare nouă.

**Ce am primit**
- QW1, QW2, QW5, QW7 făcute (CSS și `raport.html`), D-080, `UxQuickWinsUiTest` (a picat pe codul vechi la toate
  cele trei teste).
- QW14 nu: D-073 cere explicit rândurile din „Trebuiau să treacă” „la `--text-md`” (sub-agentul o citise greșit),
  deci o PROPOSAL. Măsurat cu stilul injectat în pagină, la 360 × 780: prima plecare urcă doar 16 px (866 → 850 la
  Casa Armatei, 888 → 872 la Gară), tot sub prima ecranare.
- Cele 28 de capturi citate, în `docs/design/ux-review/` (4,3 MB → 1,4 MB, PNG cu paletă); restul au fost temporare.

**Ce am făcut cu răspunsul**
- Am respins QW14: 16 px nu aduc prima plecare în primul ecran, nu merită amendarea D-073 azi; soluția reală e
  reorganizarea primului ecran din stație, după susținere (notat în UX-REVIEW.md și REJECTED.md). Un singur push.
- Verificat: `./mvnw verify` (207 teste de integrare, 0 eșecuri), `./mvnw test -Pui` (90 de teste, 0 eșecuri,
  6 sărite ca înainte, după date; `UxQuickWinsUiTest` rulat complet), screenshot-urile ecranelor atinse (Acasă,
  hartă, linie, stație, raport, autentificare, înregistrare) light / dark la 360 și 1280, lint-ul registrului.

## 2026-12-01 · Analiză UX independentă înainte de predare
**Unealta:** Claude Code (model Claude Opus 5.5), cu un sub-agent nou (context curat), rol de designer UX senior
pe aplicații de transport public; sub-agentul nu a modificat nimic în afară de raport.

**Ce am cerut**
- Capturi Playwright pentru toate ecranele și stările speciale (360 / 1280, light / dark), evaluate după
  convențiile aplicațiilor de transport, euristicile Nielsen, WCAG 2.2 AA, consistența vizuală și microcopy-ul în
  română. Un raport cu verdict, ce e deja bine, probleme cu severitate și cost, „QUICK WINS” (doar CSS / HTML /
  text, sub ~30 de linii, fără să schimbe decizii aprobate) și „După susținere”.

**Ce am primit**
- `docs/design/UX-REVIEW.md`: nota 6,5 / 10 față de o aplicație lansată, problemele P1–P15, QW1–QW14 și secțiunea
  „După susținere”. Principala problemă: prima plecare din stație e sub prima ecranare (la ~870 px) pe telefon și
  pe desktop. Contrastul, focusul și etichetele pentru cititoare de ecran sunt în regulă.
- 148 de capturi, în scratchpad-ul sesiunii (temporar, nu în repo). Sub-agentul a creat un cont local de unică
  folosință (`ui-uxreview-…@example.test`) și a văzut `/admin` doar pe live, cu contul demo de admin (Compose-ul
  local nu are admin); parolele nu sunt scrise nicăieri.

**Ce am făcut cu răspunsul**
- Commit doar cu raportul și AI_LOG; nimic implementat până nu aleg eu (maxim 5 quick wins).

## 2026-12-01 · Fără bandă colorată pe tot site-ul (D-078 extins)
**Unealta:** Claude Code (model Claude Opus 5.5), prompt liber.

**Ce am cerut**
- Inventarul benzilor colorate pe margine (CSS și template-uri), cu ecranul, culoarea și rolul (sens sau decor).
- Benzile decorative scoase: cu nuanța D-078 dacă elementul ține de o linie, fără nuanță altfel. Cele cu rol de
  sens doar propuse. D-078 amendat „pe tot site-ul”, un test care verifică lipsa benzii în ambele teme.

**Ce am primit**
- Inventarul: singura bandă decorativă rămasă era `.sens-bloc` (pagina liniei, `border-top` 4 px în culoarea
  liniei). Cu rol de sens: bara accent a orei curente din orarul liniei (D-075), neatinsă, cu o propunere de
  înlocuire. Pe pagina stației nu mai era nicio bandă (nici în CSS-ul de pe live). Restul erau chenare complete
  (avertizare, eroare, succes, favorita apăsată, focus), separatori neutri de 1 px sau linia traseului din lista
  de stații: nu sunt benzi pe margine.
- `.sens-bloc` cu aceeași nuanță ca `.grup` (aceleași selectoare, fără token nou); mock-ul liniei; D-078 amendat;
  `FaraBandaUiTest` nou (stația, liniile 19 și 117, light și dark): a picat pe codul vechi, la `.sens-bloc`.

**Ce am făcut cu răspunsul**
- Bara orei curente (D-075) rămâne până răspund la propunere.
- Verificat: `./mvnw verify` (207 teste de integrare, 0 eșecuri), `./mvnw test -Pui` (87 de teste, 0 eșecuri,
  6 sărite ca înainte, după date), screenshot-urile liniei light / dark la 360 și 1280, lint-ul registrului.

## 2026-12-01 · Cardul de plecări: ierarhia orelor prin tipografie (amendament D-078)
**Unealta:** Claude Code (model Claude Opus 5.5), prompt liber.

**Ce am cerut**
- După testul pe live, ora principală nu mai ieșea în evidență față de celelalte două. Fără cutie la loc, doar CSS:
  ora principală ~1,7× mai mare, 700; „în X min” de sub ea 600, în culoarea textului; orele 2 și 3 puțin mai mici,
  400, estompate, cu „în X min” estompat. Contrast ≥ 4,5:1 în ambele teme, nimic pe două rânduri la 360 px.
  Amendament în D-078, nu decizie nouă.

**Ce am primit**
- CSS doar pe cardul stației (`.urmatoarea`, `.altele`; Acasă și formularul de raport neschimbate): ora principală
  28 px / 700, orele 2 și 3 la `--text-md` (16 px, raport 1,75×) / 400 în `--color-text-muted`, fără token nou.
- Contrastul calculat pe cel mai defavorabil fundal de card: textul estompat 5,18:1 în light (linia neagră) și
  6,50:1 în dark (linia albă).
- D-078 amendat în aceeași intrare (câmpul `Amended`; lint-ul îl acceptă), mock-ul, registry-ul, DESIGN.md;
  `CardPlecariUiTest` extins cu grosimile, culorile, raportul 1,6–1,8× și rândul unic, la 360 și 1280 px.

**Ce am făcut cu răspunsul**
- Am cerut exact varianta asta, cu amendament în D-078 și commit + push; deploy-ul îl fac eu.
- Verificat: `./mvnw verify` (207 teste de integrare, 0 eșecuri), `./mvnw test -Pui` (86 de teste, 0 eșecuri,
  6 sărite ca înainte, după date), screenshot-urile stației light / dark la 360 și 1280, lint-ul registrului.

## 2026-12-01 · Verificarea de predare, orele duplicate și cardul de plecări (D-078)
**Unealta:** Claude Code (model Claude Opus 5.5), prompt liber.

**Ce am cerut**
- O verificare finală, fără funcționalități noi: CI pe main, „aproape de mine” (`enableHighAccuracy:false`,
  `maximumAge`, „Te localizăm…”), „de obicei la timp”, conturile demo din SUBMISSION.md, urme de secrete,
  `input_uman/` ignorat, punctele „După susținere” din TODO.
- Diagnosticul orelor duplicate (liniile 111, 114, 115 spre EUROPA UNITA - MARQUARDT: 13:55 / 13:55 pe 01.12), doar
  citire, cu fixul propus, nu aplicat.
- Cardul de plecări fără banda de sus, cu o nuanță discretă din culoarea liniei pe fundal, fără cutia orei
  principale, ceasul doar la ora principală; contrast ≥ 4,5:1 în ambele teme.

**Ce am primit**
- Verificarea: toate punctele în regulă (CI verde pe `96985db`, ambele conturi demo se autentifică pe live, admin-ul
  vede `/admin`, user-ul primește 403; nicio urmă de secret; TODO avea deja cele două puncte).
- Diagnosticul: feed-ul Tursib v4.9 are 24 de perechi de curse identice (aceeași linie, serviciu `3`, sens, capăt,
  formă și toate orele), diferite doar prin sufixul `_1` / `_2` din `trip_id` (de ex. `111_48900_3_1_1` și
  `111_48900_3_1_2`, 13:55 în stația 4102). Pe 01.12 e activ un singur serviciu pentru aceste linii (`3`;
  `E2026` e scos prin `calendar_dates`); `NextDepartures` nu dublează nimic, doar arată ambele curse. Fixul propus
  e o PROPOSAL separată, neaplicată.
- PROPOSAL D-078: 6% în light ar fi coborât eticheta „mâine” la 4,42:1 pe linia neagră, deci 5% în light și 4% în
  dark (nuanța la fel de vizibilă în ambele teme); CSS, șablonul stației, mock-ul, registry-ul și un test UI nou
  (`CardPlecariUiTest`).

- PROPOSAL D-079: dedublarea la citire, în `Departures.between` (cheia: zi, stație, linie, sens, capăt, oră; rămâne
  `trip_id`-ul cel mai mic), cu lista ecranelor: stația, „Acasă”, API-ul C-002 și formularul de raport se repară;
  orarul liniei (`Lines`, interogare proprie) ar fi rămas cu „05: 37 37”; planificatorul nu folosește `between`.

**Ce am făcut cu răspunsul**
- Am aprobat D-078 cu 5% în light și 4% în dark.
- Am respins dedublarea la import (re-import pe live în ziua predării, cifrele din DATA.md) → REJECTED.md.
- Am aprobat D-079 cu `stop_id` în cheie și am cerut extinderea la orarul liniei, doar la afișare, dacă e o
  schimbare mică (a fost: un filtru pe zi în `Lines`). Am cerut nota din DATA.md → Curățare și Q-028 („Pleacă două
  autobuze la aceeași oră pe 111–115 la schimbul de tură?”), de întrebat Tursib.
- Verificat: `./mvnw verify` (toate testele, inclusiv `DeparturesIT` și `LinesIT` cu două curse identice), toate
  testele UI (`CardPlecariUiTest` nou), screenshot-urile stației light / dark la 360 și 1280.

## 2026-12-01 · Keep-alive pentru Render (Cloudflare Worker)
**Unealta:** Claude Code (model Claude Opus 5.5), prompt liber.

**Ce am cerut**
- Am făcut eu un Cloudflare Worker de keep-alive (cron `*/10 * * * *`, `fetch` pe https://autobuze.onrender.com/), ca
  Render gratuit să nu adoarmă (pornire ~50 s, sesiuni pierdute). Cererea: codul în `infra/cloudflare/keepalive.js`,
  decizia ca PROPOSAL, README (deploy) și AI_LOG, fără alte schimbări de cod.

**Ce am primit**
- Fișierul (doar copia codului: Worker-ul rulează în contul meu Cloudflare), secțiunea „Deploy” din README și
  PROPOSAL D-077, cu impactul: ~744 de ore de instanță pe o lună de 31 de zile, sub cele 750 ale planului gratuit
  Render; `GET /` nu citește din baza de date, deci Neon poate adormi în continuare.

**Ce am făcut cu răspunsul**
- Am aprobat D-077. Am confirmat cifra din documentația Render („750 Free instance hours to each workspace per calendar
  month”; la depășire, toate serviciile gratuite din workspace sunt suspendate până luna următoare) și am cerut ca
  decizia să spună că cron-ul se oprește după susținere, sau înainte de un al doilea serviciu gratuit în același
  workspace (de ex. P2).

## 2026-11-30 · Tab-urile orarului fără reîncărcare (D-076)
**Unealta:** Claude Code (model Claude Opus 5.5), pe branch-ul `fix/orar-tab`.

**Ce am cerut**
- Pe telefon, tab-urile Lucrătoare / Sâmbătă / Duminică reîncărcau pagina (1–2 s pe Render) și o duceau sus. Un JS mic,
  ca îmbunătățire progresivă: coloana aleasă pe loc, fără reîncărcare și fără mișcarea paginii, URL-ul cu
  `history.replaceState`, focusul pe tab; fără JS, linkurile cu ancoră spre orar.

**Ce am primit**
- PROPOSAL D-076 (înlocuiește D-075), cu observația că doar primul sens e deschis după reîncărcare, deci ancora singură
  ar ținti un orar închis: linkurile fără JS poartă și `?sens=<n>`, iar serverul deschide acel sens.
- `static/js/orar.js` (pentru toate sensurile), `?sens` în `LineController`, `id="orar-<n>"` pe orarul fiecărui sens;
  teste UI cu JS (fără navigare, fără schimbarea poziției de scroll) și fără JS (reîncărcare la `#orar-1`, sensul deschis).

**Ce am făcut cu răspunsul**
- Am aprobat D-076 cu `?sens` și ancora.
- **Aserțiuni existente actualizate, cu acordul meu:** în `LineControllerIT`, href-ul tab-urilor (acum cu
  `&sens=…#orar-…`); în `RafinareUiTest`, același href și așteptarea după click (cu JS nu mai e navigare, doar
  `history.replaceState`).

## 2026-11-30 · Verificările de predare și rafinarea designului
**Unealta:** Claude Code (model Claude Opus 5.5); partea 1 direct, partea 2 cu `/plan` și `/build`, pe branch-urile
`test/securitate` și `design/rafinare`.

**Ce am cerut**
- Partea 1: teste cu input malițios (SQL injection și XSS), căutarea de secrete în tot istoricul, o clonă nouă cu
  `docker compose up` după README.
- Partea 2, doar aspect: restul D-042 (plutirea butoanelor și a cardurilor), pastila secțiunii curente în antet pe
  fiecare pagină, orarul de pe pagina de linie (tab-uri pe mobil, minutele mai mari, ora curentă și „următoarea”).

**Ce am primit**
- `MaliciousInputIT` (7) și un test UI pe căutarea de pe hartă; istoricul curat; clona pornește în ~1 min, iar
  README-ului îi lipsea un pas (repornirea după schimbarea `.env`). Rândurile din SUBMISSION au trecut pe OK.
- Planul cu PROPOSAL D-075 (înlocuiește D-060) și două întrebări: `aria-current` pe secțiune și ridicarea cardurilor
  neclicabile. Mock-urile pentru antet și linie, randate la 360 px.

**Ce am făcut cu răspunsul**
- Am aprobat D-075; `aria-current="page"` pe pagina exactă și `"true"` pe secțiune; ridicarea la hover doar pe
  butoane și pe cardurile clicabile, pentru că un card care se ridică pare clicabil (ajustare notată la D-042).
- Am confirmat mock-urile. Două teste existente au fost adaptate la ce am aprobat (textul scurt de pe stație, ieri;
  `aria-current="true"` pe „Hartă” de pe stație, azi).

## 2026-11-30 · Predarea scrisă (punctul 14): API docs, README final, SUBMISSION.md
**Unealta:** Claude Code (model Claude Opus 5.5), `/plan` și `/build`, pe branch-urile `feat/predare` și `docs/submission`.

**Ce am cerut**
- API docs cu Swagger UI pe live pentru endpoint-urile JSON (C-001…C-004), cu link din fiecare C-; README final;
  SUBMISSION.md în formatul din catalog (secțiunea 5), cu self-check pe DoD-ul P07 și pe cerințele comune, fiecare
  rând cu dovadă; verificarea pragurilor (commit-uri, zile, AI_LOG, decizii, CI, ledger-lint).

**Ce am primit**
- PROPOSAL D-074 (springdoc-openapi 3.2.0, construit pe aceeași versiune de Spring Boot), `ApiDocsIT` picat întâi,
  adnotări minime pe 4 controllere, linkul „Docs” la fiecare contract; README rescris (diagramă Mermaid, rularea în
  5 minute, variabilele personale, ce e gata și ce nu); SUBMISSION.md cu dovezi pe fiecare rând. Trei rânduri au
  rămas PARTIAL, cinstit: verificarea cu panoul, 7 zile de commit-uri din 8, lipsa unui test dedicat SQLi/XSS
  (plus secretele în istoric, la punctul 15).
- O întrebare despre conturile de test: regula din AGENTS.md interzice parolele în fișiere.

**Ce am făcut cu răspunsul**
- Am aprobat D-074 și Swagger UI public.
- **Excepție de la regula „fără parole în repo”, cu acordul meu explicit:** parolele celor două conturi de demo
  (admin și user, diferite de contul meu real) sunt scrise în SUBMISSION.md, pentru că exemplul din catalog listează
  conturile de test, iar evaluatorul AI nu vede Classroom-ul. Parola de admin se schimbă după evaluare. Agentul a
  verificat pe live că ambele conturi intră, fără să salveze nimic.
- Am pus extrasul din catalog în `docs/catalog-predare.md`; deploy-ul și verificarea cu panoul le fac eu.

## 2026-11-30 · Review UX pe toate paginile (cerut de profesor), cinci corecturi aplicate
**Unealta:** Claude Code (model Claude Opus 5.5). Review-ul l-a făcut un subagent separat, cu rolul de „UX reviewer”
(setup-ul are doar agenții `planner` și `builder`, deci un agent general cu criterii date), doar în citire. Build-ul s-a
făcut pe branch-ul `fix/ux-review`.

**Ce am cerut**
- Un review UX pe toate paginile (hartă cu căutare și „Aproape de mine”, stație, linie, planificator, „Acasă”,
  autentificare, înregistrare, raport, admin), la 360 și 1280 px, light și dark. Criterii: lizibilitate pe mobil,
  ierarhie vizuală, stări goale și de eroare, mesaje, accesibilitate (tastatură, label-uri, contrast), consecvență.
- Lista ordonată după impact; eu aleg 3–5 de aplicat.

**Ce a sugerat reviewer-ul** (18 sugestii; a citit șabloanele, CSS-ul, JS-ul și cele 36 de capturi, a făcut `curl` pe
aplicația din Compose și a calculat contrastul pe tokeni; tastatura n-a testat-o live)
1. 404/500 apar ca „Whitelabel Error Page”, în engleză, fără antet și fără atribuirea Tursib.
2. Pe stație, la 360 px, prima plecare viitoare începea la ~890 px (textul pentru vizitator pe 3 rânduri, „Vezi pe hartă”
   lângă harta mică, care e deja link).
3. Căutarea pe hartă: „a” dă 366 de stații, toate randate și citite de cititorul de ecran la fiecare tastă (`aria-live`).
4. Hartă: după alegerea unei stații, focusul se pierde și „Vezi plecările” e greu de găsit.
5. „În X min” rămâne fix pe o pagină lăsată deschisă.
6. Ținte de atingere sub 44 px (antet 36 px, „Arată încă N” 36 px, eticheta liniei ~26 px).
7. Raportul se poate trimite de două ori (dubluri vizibile în admin).
8. Planificator: eroarea nu stă sub câmpul greșit și nu e legată de el (`aria-describedby`).
9. Emailul se pierde după o parolă greșită. 10. Erorile din formularele de cont nu mută focusul.
11. Capetele liniilor vin cu majuscule și fără diacritice. 12. Harta de pe linie blochează derularea pe mobil.
13. Antetul tăiat pe 360 px fără semn. 14. Ștergerea unui raport în admin fără confirmare. 15. Tabelul cu medii tăiat
    pe 360 px. 16. Stația pe desktop: o coloană de ~3600 px. 17. Capturile în format american (11/30/2026, PM).
18. În dark, etichetele aproape negre se confundă cu cardul.
- Ce merge bine, după reviewer: contrastul tokenilor, stările goale cu pas următor, paginile fără JS, ierarhia
  cardurilor de plecare, căutarea fără diacritice.

**Ce am aplicat** (prin `/plan`, aprobat; teste întâi)
- 1: `error.html` pentru 403/404/500, cu antet, subsol și „Caută o stație pe hartă” / „Planificator”; textele le-am
  confirmat în plan, fără mock separat. `ErrorPageIT` (primul test cu server real, pentru că MockMvc nu face
  dispatch-ul de eroare).
- 2: textul pentru vizitator pe un rând („Autentifică-te ca să raportezi întârzieri sau să salvezi stația.”), sus;
  „Vezi pe hartă” ascuns sub 600 px când există harta mică.
- 3: lista arată primele 20 de stații, cu „Scrie mai mult ca să restrângi lista (N stații).”; regiunea live e separată
  și anunță doar numărul sau mesajul.
- 7: formularul de raport nu mai pleacă de două ori (butonul se dezactivează, ca la autentificare). Fără oră
  precompletată: oamenii ar trimite-o fără să se gândească și ar strica media.
- 8: eroarea stă sub câmpul ei și câmpul o are în `aria-describedby`.
- 17: capturile în ro-RO. N-a fost „o linie”: locale-ul contextului Playwright nu schimbă câmpurile de dată și oră din
  Chromium headless; a fost nevoie și de `LANG=ro_RO.UTF-8` la pornirea browserului.

**Ce am respins acum, și de ce**
- 5 (reîncărcare automată): comportament nou, nu încape în timp; în TODO la extra.
- 6 (ținte de 44 px): util, dar 36 px e utilizabil; primul la extra dacă rămâne timp.
- 11 (capete cu majuscule): vin așa din feed-ul Tursib și ating D-051; Q-027.
- 12 (harta de pe linie pe mobil) și 16 (două coloane pe desktop): schimbări de layout, nu acum.
- 4, 9, 10, 13, 14, 15, 18: mici, în TODO la extra (18 ar atinge D-071, deci PROPOSAL).

**Îmbunătățirile UX de azi venite din testele mele pe teren și pe telefon**
- Plecările trecute: D-070 (joi 26.11, autobuzul de la 16:41 a venit la 16:55, iar plecarea dispăruse la 16:42) →
  D-072 (Poliție, 10:47: rândul mic se pierdea și cobora cu cardul liniei lui) → D-073 (Casa Armatei, 19:58: 9 plecări
  trecute ocupau un ecran; acum un chenar compact, 2 vizibile, restul în „Arată încă N”).
- Culorile etichetelor: D-071 (tema dark, noaptea: negrul pe culori saturate obosea ochii; în dark culoarea amestecată
  cu suprafața și text alb, în light alb sau negru la 4,5:1).
- Antetul pe mobil: două rânduri fixe, linkurile pe un rând care se derulează, cu cel curent în vedere.
- Admin pe mobil: același aranjament al rapoartelor la orice lățime, cu „Șterge” secundar.
- „Acasă” strâns (D-062, 29.11): fiecare favorită strânsă, cu cea mai apropiată plecare în rând.

## 2026-11-30 · „Trebuiau să treacă” compact
**Unealta:** Claude Code (model Claude Opus 5.5), pe `main`.

**Ce am cerut**
- Ajustare la D-072, după testul meu pe mobil (Casa Armatei, 30.11, 19:58): cu 9 plecări trecute, zona ocupa un
  ecran întreg și împingea plecările viitoare jos. În loc: un singur chenar gri, „Trebuiau să treacă (N)”, rânduri
  compacte, primele 2 vizibile și restul într-un `<details>` „Arată încă N”, fără JS.

**Ce am primit**
- PROPOSAL D-073 (înlocuiește D-072), cu testele propuse (1, 2 și 9 plecări, plus tastatura și contrastul în UI) și o
  întrebare: ce spune `<summary>` după deschidere.

**Ce am făcut cu răspunsul**
- Am aprobat D-073: „Arată încă N” când e strâns, „Arată mai puțin” când e deschis. Am cerut testele,
  screenshot-urile, merge și push.

## 2026-11-30 · „Trebuiau să treacă”: plecările trecute într-o zonă separată
**Unealta:** Claude Code (model Claude Opus 5.5), pe `main`.

**Ce am cerut**
- Schimbare la D-070, după testul meu pe telefon (Poliție, 30.11, 10:47): rândul „trebuia acum X min” e mic, se
  pierde între titlu și ora mare și coboară în pagină cu cardul liniei lui când următorul autobuz e pe altă linie
  (11 întârzie, dar 21 vine primul). În loc: o zonă separată deasupra tuturor cardurilor, cu un card gri pe fiecare
  plecare trecută, de pe orice linie, cea mai recentă primul; C-002 neschimbat.

**Ce am primit**
- PROPOSAL D-072 (înlocuiește D-070), cu trei întrebări: un card pe linie + capăt (C-002 are un singur `recent` pe
  grup), token nou gri neutru `--color-past` sau `--color-divider` (nuanță rece, link 4,68:1 în light), grupul doar
  cu plecarea trecută numai în zonă.

**Ce am făcut cu răspunsul**
- Am aprobat D-072: un card pe linie + capăt, `--color-past` (#e3e5e8 / #24282d), grupul doar cu plecarea trecută
  numai în zonă. Am cerut testele, screenshot-urile, merge și push.

## 2026-11-30 · Eticheta liniei: confort vizual în dark
**Unealta:** Claude Code (model Claude Opus 5.5), pe `main`.

**Ce am cerut**
- Îmbunătățire UX din testul meu pe telefon (tema dark, noaptea): textul negru pe culori saturate obosește
  ochii, albul e mult mai comod. WCAG 2 alege negrul pe culori medii (corectat de APCA). Dark: culoarea liniei
  amestecată cu suprafața, text alb; light: text alb dacă trece pragul, altfel negru. Peste tot unde apar etichete.

**Ce am primit**
- PROPOSAL D-071 (schimbă regula etichetei din D-042), cu contrastul calculat pe câteva culori: la 40%, o linie
  fără culoare (alb) dă doar 4,2:1 cu text alb, deci coboară la 35% (4,8:1).
- Semnalat că 3:1 nu ajunge: eticheta are 16 px bold, nu e text mare în WCAG; admin și harta nu au etichete de
  linie, pagina de raport are.

**Ce am făcut cu răspunsul**
- Am aprobat D-071 cu pragul de 4,5:1 în light (fără excepția de 3:1), dark exact ca în propunere, pe cele cinci
  ecrane (stație, Acasă, linie, planificator, raport). Am cerut verify, testele UI, screenshot-urile, merge și push.

## 2026-11-30 · Plecarea trecută rămâne vizibilă 15 minute (D-070), din testul pe teren
**Unealta:** Claude Code (model Claude Opus 5.5), pe branch-ul `feat/plecare-trecuta`.

**Ce am cerut**
- O îmbunătățire care vine **din testul meu pe teren de joi, 26.11.2026**: autobuzul din orar la 16:41 a venit la
  16:55, iar în aplicație plecarea dispăruse la 16:42. `/plan`: plecarea rămâne încă 15 minute, ca rând estompat, cu
  întârzierea obișnuită raportată (aceeași linie, oră din orar, tip de zi) și „A venit? Raportează” pentru logat.

**Ce am primit**
- Planul, cu D-070 și câmpul `recent` în C-002; presupunerile (un rând pe grup, 1–15 minute, minute întregi).
- Testele întâi (fereastra, media cu și fără rapoarte, miezul nopții, grupul doar cu rândul trecut, linkul doar
  pentru logat, JSON, „Acasă”), apoi codul; testele vechi neschimbate.

**Ce am făcut cu răspunsul**
- **Am ajustat o presupunere:** un grup fără plecări viitoare, dar cu una în ultimele 15 minute, apare doar cu rândul
  trecut („ultimul autobuz din seară întârzie”). Am confirmat mock-urile din descriere.

## 2026-11-30 · „Aproape de mine” mai rapid
**Unealta:** Claude Code (model Claude Opus 5.5), pe branch-ul `fix/aproape-rapid`.

**Ce am cerut**
- Delay vizibil la „Aproape de mine”: măsurat separat `getCurrentPosition` și `/api/statii/aproape`; apoi
  `enableHighAccuracy: false`, `maximumAge: 60000`, `timeout: 8000` și „Te localizăm…” imediat la apăsare.

**Ce am primit (cifrele)**
- `/api/statii/aproape` (Gară), 10 cereri calde după 3, `curl -w %{time_starttransfer}`, 30.11.2026, 00:44:
  local mediana 2 ms (maxim 3 ms); live mediana 113 ms (maxim 593 ms). Schimbarea e doar în browser, deci
  cifrele API rămân aceleași după.
- `getCurrentPosition`: nemăsurat. Pe un telefon real nu se poate măsura din mediul agentului; în Chromium headless,
  cu locație emulată, bucla de măsurare a expirat (10 s), iar o locație emulată nu spune nimic despre GPS. Înainte,
  opțiunile erau doar `{ timeout: 10000 }`: `maximumAge` implicit 0 cerea de fiecare dată o poziție nouă, cel mai
  probabil sursa delay-ului. **De măsurat de autor pe telefon**, în consola paginii `/harta`, cu opțiunile vechi
  (`{timeout: 10000}`) și cu cele noi (`{enableHighAccuracy: false, maximumAge: 60000, timeout: 8000}`):
  `const t = performance.now(); navigator.geolocation.getCurrentPosition(p => console.log(Math.round(performance.now() - t), "ms"), e => console.log("eroare", e.code), {timeout: 10000});`
  Înainte: … ms; după: … ms (prima apăsare și a doua, în același minut).
- Un test UI care verifică mesajul imediat și opțiunile trimise (`getCurrentPosition` înlocuit în test).

**Ce am făcut cu răspunsul**
- Am cerut merge și push după teste; măsurarea pe telefon o fac eu.

## 2026-11-30 · Antetul pe mobil
**Unealta:** Claude Code (model Claude Opus 5.5), pe branch-ul `fix/antet-mobil`.

**Ce am cerut**
- Sub ~700 px, antetul pe două rânduri fixe: logo + butonul de temă, apoi toate linkurile pe un rând care se derulează,
  cu linkul curent vizibil; fără JS; desktop neschimbat. Test UI la 360 px, mock-ul actualizat.

**Ce am primit**
- D-030 nu e atins (doar unde duce „Hartă”), deci fără PROPOSAL. Grilă CSS sub 700 px; linkul curent derulat în vedere
  cu `scroll-initial-target` (CSS, fără JS). `AntetUiTest` (3), picat întâi; verificat la 320, 360, 390 și 1280 px,
  light și dark, pentru vizitator, logat și admin.

**Ce am făcut cu răspunsul**
- Am cerut merge și push după teste.

## 2026-11-30 · Lista adminului și „După linie” pe pagina de stație
**Unealta:** Claude Code (model Claude Opus 5.5), pe branch-ul `feat/ordine-linie`.

**Ce am cerut**
- Două schimbări mici, fără `/plan`: pe /admin, același aranjament al rapoartelor la 360 și 1280 px, cu „Șterge” mai
  mic, secundar; pe pagina de stație, comutatorul „După oră” | „După linie” (sortare numerică, „11b” după 11).

**Ce am primit**
- Verificarea că D-018 și D-051 nu fixează ordinea grupurilor (deci fără PROPOSAL); teste întâi (unitar + IT); codul,
  mock-urile actualizate, screenshot-urile. JSON-ul paginii de stație (C-002) rămâne în ordinea orei.

**Ce am făcut cu răspunsul**
- Am cerut merge și push după teste.

## 2026-11-29 · Abateri raportate și admin (punctul 13), D-067–D-069
**Unealta:** Claude Code (model Claude Opus 5.5), pe branch-ul `feat/abateri-admin`.

**Ce am cerut**
- `/plan` pentru punctul 13, cât mai mic: raportul de abatere de pe pagina de stație, media pe ore pe pagina de linie,
  seed-ul de teren, pagina de admin (import, diferențe, moderare). Apoi `/build`.

**Ce am primit**
- Patru întrebări: cine completează tabelul de corespondență (Q-020), cum intră seed-ul, ce e un „traseu schimbat”,
  ce validează serverul. Planul, cu D-058 schimbat (`/raport/**`) și D-067–D-069.
- Pasul 0: tabelul precompletat din feed (18 din 20 de observații potrivite la minut; linia 21 lăsată mie) și 3 mock-uri.
- Testele întâi, apoi codul; o aserțiune veche în conflict cu planul, adusă mie înainte de schimbare; un defect găsit
  în screenshot-uri (capătul greșit în lista adminului), cu test care îl reproduce, apoi reparat.

**Ce am făcut cu răspunsul**
- **Am corectat riscurile planului:** traseele schimbate nu se taie din raportul de diferențe (cerință din fișă).
- Am ales sensul 1 („AEROPORT”) pentru linia 21 și am păstrat observațiile neschimbate; discrepanța de ore e notată
  în FIELD.md și DATA.md. Am confirmat tabelul și mock-urile.
- Am aprobat înlocuirea aserțiunii din `LineControllerIT` („fără abateri”), care se schimbă odată cu D-035.

## 2026-11-29 · Măsurarea pe live, „Ieșire” roșu, fereastra scurtă a planificatorului
**Unealta:** Claude Code (model Claude Opus 5.5), pe `main` și pe branch-urile `fix/iesire-rosu` și `perf/fereastra-scurta`.

**Ce am cerut**
- Măsurarea pe live după comasare; textul „Ieșire” roșu; apoi `/plan` și `/build` pentru căutarea întâi pe o
  fereastră scurtă, cu revenire la fereastra completă sub 3 itinerarii, cu testele vechi neschimbate.

**Ce am primit**
- Pe live, comasarea n-a ajutat planificatorul (1.093 ms); cauza, verificată local cu `--cpus 0.1`: procesorul
  de 0,1 CPU și rândurile procesate. Nu a bifat punctul 12.
- Pentru „Ieșire”: un PROPOSAL, pentru că `--color-danger` era doar pentru erori și ștergere.
- Fereastra scurtă: rezultate identice (argumentul în DATA.md), 2 teste noi; local cu 0,1 CPU, 81 ms dimineața
  și 195 ms seara, cu revenire.

**Ce am făcut cu răspunsul**
- Am aprobat „Ieșire” roșu, planul ferestrei scurte și D în D-066. Deploy-ul îl fac eu; măsurarea pe live, după.

## 2026-11-29 · Mai puține drumuri până la Neon, D-066
**Unealta:** Claude Code (model Claude Opus 5.5), pe branch-ul `perf/neon-drumuri`.

**Ce am cerut**
- Pe live, planificatorul avea mediana 993 ms (4 din 10 cereri peste 1 s). `/plan` pentru: serviciile pe toate
  zilele într-o interogare, cursele de plecare și de sosire câte o interogare, stațiile și perioada de valabilitate
  în memorie per versiune; dacă e simplu, la fel la pagina de stație. Ținta: mediana pe live sub 500 ms, niciuna
  din 10 cereri calde peste 1 s. Testele existente, fără aserțiuni schimbate. Apoi `/build`.

**Ce am primit**
- Numărătoarea: 17 interogări la planificator, 13 la pagina de stație. Planul cu 5 și 4; D-066 ca PROPOSAL, cu
  culorile liniilor și sărbătorile în plus față de lista mea.
- Testele întâi; codul; `./mvnw verify` cu 157 de teste IT trecute, 0 linii șterse din teste. Local, timpii
  rămân aproape aceiași (câștigul e în drumurile până la Neon).

**Ce am făcut cu răspunsul**
- Am aprobat planul și D-066, inclusiv culorile și sărbătorile. Deploy-ul îl fac eu; măsurarea pe live, după.

## 2026-11-29 · Planificatorul (punctul 12), D-063–D-065, C-004
**Unealta:** Claude Code (model Claude Opus 5.5), pe branch-ul `feat/planificator`.

**Ce am cerut**
- `/plan` pentru punctul 12: planificatorul cu cel mult un transfer, sub 1 s, teste pe mini-feed. Apoi `/build`.
- 2–3 perechi reale de stații din FIELD.md fără linie directă, ca să aleg una pentru DATA.md și demo.

**Ce am primit**
- Patru întrebări înainte de plan: ce se precalculează, care sunt „primele 3”, cum se face pagina, ce se întâmplă cu
  un nume scris greșit.
- Planul, cu D-063, D-064, D-065 și C-004 ca PROPOSAL; testele întâi (47 noi), apoi codul; `./mvnw verify` și
  testele de UI trecute; screenshot-urile `DS-autobuze-planificator`.
- Un test vechi (`MapControllerIT`) cerea ca antetul să nu aibă „Planificator”; mi-a cerut acordul înainte să-l schimbe.
- Prima variantă a combinării era lentă pe feed-ul real (~425 ms local pentru Zidul Cetății → Teatru); a doua, cu
  urcările sortate după plecare, dă aceleași itinerarii în 29–69 ms.
- Perechile: Casa Armatei → Turnișor, Zidul Cetății → Teatru, Metro → Turnișor.

**Ce am făcut cu răspunsul**
- Am ales: perechile de transfer precalculate în DB (D-063); fără itinerarii dominate (D-064); pagină randată pe
  server plus JSON (D-065, C-004); nume potrivite fără diacritice.
- Am aprobat înlocuirea aserțiunii din `MapControllerIT` (antetul fără „Planificator”): era scrisă când pagina nu
  exista și se schimbă odată cu D-065, care pune „Planificator” în antet.
- Am ales perechea pentru demo: Casa Armatei → Turnișor. Transferul pe aceeași linie în sens invers (Metro → Lidl →
  linia 11 înapoi) rămâne: e corect după feed, explicat în DATA.md.
- **Am cerut eu un mesaj separat pentru oră:** „Scrie ora în formatul HH:MM.”, adăugat în D-065, cu test în
  `PlannerControllerIT`.

## 2026-11-29 · „Acasă” cu favoritele strânse, D-062
**Unealta:** Claude Code (model Claude Opus 5.5), pe branch-ul `feat/acasa-restrans`.

**Ce am cerut**
- Cu mai multe favorite, lista de pe „Acasă” e lungă: din prima să se vadă doar cea mai apropiată plecare a fiecărei stații.

**Ce am primit**
- Un PROPOSAL (D-057 → D-062): fiecare favorită strânsă într-un `<details>`, fără JS, cu cea mai apropiată plecare în rând;
  linkul cu numele lângă `<summary>`, nu în el (altfel axe semnalează `nested-interactive`).
- Mock-ul actualizat, testele întâi, apoi codul; `./mvnw verify` cu 121 de teste IT și 46 de teste de UI trecute;
  screenshot-urile `DS-autobuze-acasa`.

**Ce am făcut cu răspunsul**
- Am aprobat PROPOSAL-ul (D-062 înlocuiește D-057).

## 2026-11-26 · Pagina de linie (punctul 11), D-060, D-061
**Unealta:** Claude Code (model Claude Opus 5.5), pe branch-ul `feat/linie`.

**Ce am cerut**
- `/plan` pentru punctul 11: traseul pe hartă, stațiile în ordine pe fiecare sens, orarul complet pe tipuri de zi,
  link din eticheta liniei; fără abaterile medii. Apoi `/build`.

**Ce am primit**
- Fapte din feed înainte de plan: linia 19 are 6 capete; 18 din 160 de sensuri au mai multe trasee; pe 30.11 și
  01.12 (sărbători) feed-ul rulează orarul lucrător, nu pe cel de duminică.
- Patru întrebări: orarul din ce stație, ce traseu pentru sensurile cu variante, din ce zile, numele coloanei a treia.
- Mock-ul DS-autobuze-linie, confirmat de mine; testele picate întâi pe stub-uri; `./mvnw verify` cu 118 teste IT
  și 40 de teste de UI trecute.

**Ce am făcut cu răspunsul**
- Am ales: orarul din capătul de plecare, traseul cel mai des (cursele pe alt traseu marcate), următoarea zi de
  fiecare tip, coloana „Duminică” cu notă (→ D-060; D-014 înlocuit de D-061).
- **Am cerut eu formatul orarului:** câte un rând pe oră, ora în stânga și minutele în dreapta, ca pe orarele din stații.
- Am adăugat în TODO un exercițiu pe care îl scriu fără AI (sortarea grupurilor după numărul liniei).

## 2026-11-26 · Culorile D-042 (nuanța rece) și tile-urile întunecate în dark, D-059
**Unealta:** Claude Code (model Claude Opus 5.5), pe branch-ul `feat/d042-culori`.

**Ce am cerut**
- `/plan`: D-042 aplicat doar pe valorile din `tokens.css` și DESIGN.md, fără schimbări de pagini, clase sau
  componente; tile-uri întunecate în dark, dacă e simplu; contrast minim 4,5:1 pe text; screenshot-uri noi.

**Ce am primit**
- Contrastul calculat pentru toate culorile, pe bg și pe surface, în ambele teme (toate peste 4,5:1; bordurile peste 3:1).
- O întrebare: tile-urile întunecate cer o regulă în `app.css`; am acceptat-o (→ D-059).
- Build-ul: `./mvnw verify` cu 106 teste IT trecute, 34 de teste de UI trecute, 28 de screenshot-uri refăcute.
- Un defect găsit în screenshot-urile dark (exista din punctul 9): atribuirea OSM avea fundalul alb din
  `leaflet.css`, cu text deschis peste; reprodus întâi cu un test, apoi reparat (specificitate mai mare în `app.css`).

**Ce am făcut cu răspunsul**
- **Am aprobat schimbarea aserțiunilor din `TemaUiTest`:** testul verifica exact culorile de fundal din D-027
  (alb și #121417); cu restilizarea D-042 fundalurile sunt #f3f8fc și #111a23. Comportamentul testat (tema după
  sistem, butonul, alegerea salvată) e același.
- Restul D-042 (`--color-time`, umbre, mișcare) l-am lăsat în TODO, la extra.

## 2026-11-26 · Autentificarea, favoritele și „Acasă” (punctul 10), D-055–D-058
**Unealta:** Claude Code (model Claude Opus 5.5), pe branch-ul `feat/auth`.

**Ce am cerut**
- `/plan` pentru punctul 10: autentificare cu USER + ADMIN, rute protejate pe server, favorite și „Acasă”. Apoi `/build`.

**Ce am primit**
- Patru întrebări înainte de plan: `/admin/import` cu sesiune sau doar cu token, primul admin dacă emailul există,
  ce urmează după înregistrare, cât de detaliată e „Acasă”.
- Planul: Spring Security peste tabelul `users`, `/admin/import` neschimbat (C-001), favoritele cu formulare POST,
  „Acasă” la „/”; două mock-uri noi de desenat întâi (cont nou, „Acasă”).
- Build-ul: mock-urile, confirmate de mine; testele picate întâi pe stub-uri; `./mvnw verify` cu 106 teste IT
  trecute și 33 de teste de UI trecute; screenshot-urile pentru autentificare, cont nou și „Acasă”.

**Ce am făcut cu răspunsul**
- **Primul admin (D-055) am ales eu:** la fiecare pornire, contul cu `ADMIN_EMAIL` primește rolul ADMIN și parola
  din `ADMIN_PASSWORD`. Motivul meu: înregistrarea e publică, iar cine s-ar înregistra primul cu emailul adminului
  ar deveni admin cu parola lui.
- La „după înregistrare” am răspuns întâi „login direct”, apoi, la aprobare, am corectat: pagina de autentificare
  cu „Contul a fost creat. Autentifică-te.” (D-056); „login direct” a rămas în TODO, la extra.
- **Am adăugat limita de 10 favorite** și textul „Ai deja 10 stații favorite. Șterge una ca să adaugi alta.” (D-057).
- `/admin/import` rămâne doar cu token (D-058); „Acasă” compactă (D-057).
- Am observat că nuanța „rece” din mock-uri lipsește pe site: e D-042, aprobat dar neaplicat; urmează un `/plan`.

## 2026-11-26 · Harta Leaflet, căutarea și „aproape de mine” (punctul 9), D-053, D-054, C-003
**Unealta:** Claude Code (model Claude Opus 5.5), pe branch-ul `feat/harta`.

**Ce am cerut**
- Timpii EXPLAIN ANALYZE de pe Neon trecuți în DATA.md; corectura sursei pragului de 300 ms (fișa P07,
  „Cerințe tehnice specifice”, nu D-018) în DATA.md, TODO.md și `docs/perf/next-departures.sql`; merge și push.
- `/plan` pentru punctul 9: harta Leaflet cu stațiile din API, căutare după nume fără diacritice,
  „aproape de mine” cu PostGIS și harta mică pe pagina de stație. Apoi `/build`.

**Ce am primit**
- Suma pe Neon: 147,4 ms (o rulare), sub prag; punctul 8 bifat.
- Patru întrebări înainte de plan: cum servim Leaflet, unde se caută, câte rezultate, coordonatele în C-002.
- Planul: `StationDirectory` peste regula D-031, `MapController` cu C-003, `harta.js` și `harta-mini.js`,
  pagina „hello” înlocuită de hartă.
- Build-ul: testele noi picate întâi pe stub-uri (404, `UnsupportedOperationException`, `lat` 0, `noindex`),
  apoi `./mvnw verify` cu 95 de teste trecute și 19 teste de UI trecute; screenshot-urile pe feed-ul real.
- Observație din feed-ul real: gruparea D-031 nu unește nimic, toate cele 512 rânduri au nume diferite,
  deci harta are 512 stații (estimarea din plan era ~250).

**Ce am făcut cu răspunsul**
- Am ales: Leaflet copiat în `static/vendor/leaflet` (→ D-053), căutarea în browser cu toate rezultatele
  (→ D-054), `station.lat/lon` în C-002; am aprobat C-003 și presupunerile (distanța la 10 m, încadrarea
  hărții, mesajul fără feed).
- **Am aprobat schimbarea aserțiunilor din `HelloPageIT`:** pagina „hello” a dispărut, deci textul ei și
  `<h1>Staționar — când vine autobuzul?</h1>` nu mai au ce verifica; `noindex` era temporar și testul spunea
  chiar că se scoate odată cu harta (D-022), deci devine „fără `noindex`”. Aserțiunile despre antet, subsol,
  logo și favicon s-au mutat neschimbate în `MapControllerIT`.
- Gruparea netranzitivă: am verificat-o eu pe feed-ul real la punctul 8 (nicio stație cu același nume la
  150–400 m), deci fără Q-026; rezultatul e acum în DATA.md.

## 2026-11-26 · Logo și favicon
**Unealta:** Claude Code (model Claude Opus 5.5), pe branch-ul `feat/logo`.

**Ce am cerut**
- Logo-ul meu (`logoStationar.png`, lat, cu numele) peste tot în aplicație și `logoStationarHero.png`
  (pătratul cu autobuzul) ca favicon.

**Ce am primit**
- Trei întrebări: numele din logo-ul lat e bleumarin și nu se vede pe tema întunecată; fișierele au
  264–434 KB; pe ce branch. Și o cerere de acord: `HelloPageIT:35` verifica iconița SVG din antet.
- Build-ul: în antet, pătratul cu autobuzul (32 px, fișier de 64 px, 7 KB) lângă numele „Staționar”
  ca text; favicon-urile (`favicon.ico` 16/32/48, PNG 32 px, `apple-touch-icon` 180 px) generate cu
  Pillow într-un container Docker, nu o dependență a proiectului. Originalele în `docs/design/brand/`.

**Ce am făcut cu răspunsul**
- Am ales pătratul + numele ca text (se vede în ambele teme), setul standard de favicon-uri, un
  branch nou cu merge în `main` și push. Am aprobat schimbarea aserțiunii din `HelloPageIT:35`.

## 2026-11-25 · Pagina de stație și „următoarele plecări” (punctul 8), D-049–D-051, C-002
**Unealta:** Claude Code (model Claude Opus 5.5), în repo-ul local `p07-autobuze`, pe branch-ul
`feat/pagina-statie`.

**Ce am cerut**
- `/plan` pentru punctul 8: endpoint + pagina de stație cu `Departures` și `ServiceCalendar`, ora
  din Europe/Bucharest, regula D-018, sub 300 ms pe feed-ul real cu EXPLAIN ANALYZE, documentat.
- Apoi `/build` pe planul aprobat.

**Ce am primit**
- Patru întrebări înainte de plan: randarea (server sau browser), harta mică (acum sau la punctul 9),
  Q-022 (cum spun paginile că aplicația e neoficială) și gruparea (linie + capăt sau linie + `direction_id`).
- Planul: `NextDepartures` peste `Departures` (neschimbat, D-048), fereastra „acum → sfârșitul zilei
  de mâine”, gruparea stației după nume și 150 m, contractul C-002, 7 teste de twist pe mini-feed.
- Build-ul: 22 de teste noi, picate întâi pe cod lipsă, apoi `./mvnw verify` cu 81 de teste trecute;
  screenshot-urile pe Gară (1051); `docs/perf/next-departures.sql` cu cele 13 interogări ale unei cereri.
  Local: 9,5–9,7 ms în total cu EXPLAIN ANALYZE; toate plecările pe indexul `stop_times_stop_departure`.
- Observații din feed-ul real: 33 de perechi linie + sens au mai multe capete (D-051 contează); nicio
  stație cu același nume la 150–400 m (gruparea D-031 nu are lanțuri). Totalul din DATA.md era greșit:
  în DB intră 183.886 de rânduri, nu 183.887 (`feed_info.txt` nu se importă).

**Ce am făcut cu răspunsul**
- Am ales: randare pe server (→ D-050), harta mică la punctul 9, gruparea pe linie + capăt (→ D-051).
- **La Q-022 am dat eu textul:** în subsolul fiecărei pagini, „Aplicație neoficială. Nu este afiliată
  cu Tursib S.A.”, deci pagina de stație nu mai are nevoie de `noindex` (→ D-049).
- Am aprobat planul, C-002 și presupunerile. Am precizat măsurarea: pragul de 300 ms e pe interogare
  (EXPLAIN ANALYZE pe Neon); cererea pe live se notează separat, cu explicația, și nu se optimizează acum.
- Am pornit Docker Desktop în WSL și am refăcut `.env` cu o parolă nouă; volumul local recreat, importul
  refăcut (`DONE` în 1,9 s, același checksum).
- De făcut de mine: `docs/perf/next-departures.sql` în Neon SQL Editor; acordul pentru deploy.

## 2026-11-25 · Twist 1+2: serviciile active și orele ≥ 24:00 (punctul 7), D-047
**Unealta:** Claude Code (model Claude Opus 5.5), în repo-ul local `p07-autobuze`, pe branch-ul
`feat/twist-calendar`.

**Ce am cerut**
- `/plan` pentru punctul 7 din ROADMAP.

**Ce am primit**
- Planul: serviciile active la o dată (calendar ∪ adăugate − scoase, într-un singur SQL), plecările
  dintr-o listă de stații într-un interval, căutate în toate zilele de serviciu care îl ating,
  sărbătorile 2026–2027 în V3 și tipul de zi. Granița cu punctul 8 (pagina, „primele 3”, 300 ms) explicită.
- Lista sărbătorilor, cu Paștele ortodox calculat: 16 date în 2026, 17 în 2027.
- Build-ul: testele întâi (picate pe cod lipsă), apoi codul; `./mvnw verify` cu 59 de teste trecute.
  O întrebare nouă pentru punctul 8: Q-024 (cursele care se termină în stație).

**Ce am făcut cu răspunsul**
- Am aprobat planul și cele 4 presupuneri; am verificat eu lista sărbătorilor.
- Am confirmat că orele din feed se citesc ca oră de pe ceas, ca pe panou → D-047.
- **Am adăugat în mini-feed serviciul `DUM`** (doar duminica), cu o cursă de noapte din `S_NOAPTE`
  la 24:35:00, și testul care răspunde la întrebarea din fișă: „următoarele plecări la 00:30 într-o
  zi de luni, sărbătoare legală”. Luni 30.11.2026, 00:30: pleacă doar cursa de duminică de la 00:35;
  nimic din serviciul luni–vineri, scos pe 30.11.
- La Q-024 (punctul 8) am răspuns: „Următoarele plecări” nu arată cursele în stația în care se termină,
  ca la panoul din stație → D-048. Am aprobat merge-ul în `main` și push-ul.
- Deploy manual pe Render al commit-ului `fd5bfbe` (făcut de mine). În log: „Migrating schema "public"
  to version "3 - public holidays"” și „Successfully applied 1 migration ... now at version v3”
  (0,354 s); aplicația a pornit în 79 s. Numărul de rânduri din `public_holidays` pe Neon nu l-am
  verificat separat cu SQL.

## 2026-11-25 · Primul import real, pe live și local (punctul 6)
**Unealta:** Claude Code (model Claude Opus 5.5), în repo-ul local `p07-autobuze`, pe `main`
(doar documentație; deploy-ul, variabilele și workflow-ul le-am făcut eu).

**Ce am făcut eu**
- Deploy pe Render al commit-ului `d2ea174`; `IMPORT_TOKEN` pe Render și ca secret în GitHub; am
  pornit manual workflow-ul „Import GTFS”.
- **Greșeala:** prima încercare a picat cu 404. Pusesem `IMPORT_TOKEN` pe Render la „Secret Files”
  în loc de „Environment Variables”. Aplicația nu vedea variabila, deci endpoint-ul răspundea 404,
  cum cere C-001 când tokenul nu e configurat. **Corectura:** am mutat tokenul la Environment
  Variables, am redat deploy-ul, iar a doua rulare a mers: `POST` 202, `DONE` după primul minut.

**Ce am cerut**
- Durata, rândurile pe fișier și memoria în DATA.md; precizarea că feed-ul are 183.887 de rânduri
  (93.218 în `stop_times`), sub pragul de 200.000 din catalog; punctul 6 bifat.

**Ce am primit**
- Cifrele de pe live luate din capturile mele: 22,8 s, versiunea 1, rândurile pe fișier. Agentul a
  observat că lăsasem necompletate memoria și verificarea pe Neon. Memoria pe Render nu se vede pe
  planul gratuit, așa că în DATA.md apare ca nemăsurată.
- Importul local, rulat de agent în Docker Compose cu un token temporar ținut doar în shell (nescris
  în fișiere): `DONE` în 5,9 s, același checksum, rândurile verificate cu SQL, maxim ~332 MiB pentru
  container.

## 2026-11-25 · Importul GTFS (punctul 5), D-046, C-001
**Unealta:** Claude Code (model Claude Opus 5.5), în repo-ul local `p07-autobuze`, pe branch-ul
`feat/import-gtfs`.

**Ce am cerut**
- `/plan` pentru punctul 5: descărcarea feed-ului printr-un job, cu versiune și checksum; insert în
  batch, nu rând cu rând; totul într-o tranzacție; indecși expliciți; mini-feed de test construit de
  noi. Doar importul: fără raportul de diferențe, fără pagini și fără plecări.

**Ce am primit**
- Planul: descărcare + SHA-256, o tranzacție, câte un `COPY` pe fișier (D-038), endpoint cu token și
  stare (C-001), workflow cu cron, test că fiecare cheie străină are index; un cititor CSV scris de mână.
- Înainte de build, analiza arhivei reale (`tursib.gtfs_2026-10-v4.9.zip`): are `shapes.txt`
  (84.954 de puncte), `stop_times.txt` are 93.218 rânduri (183.887 în total), `stop_code` lipsește
  la toate cele 512 stații, iar `parent_station` e gol.
- Build-ul: testele întâi (16 unitare picate pe cod lipsă), apoi codul; `./mvnw verify` cu 42 de teste
  trecute. Două reguli stricate intenționat (păstrarea a 2 versiuni, verificarea checksum-ului) au
  fost prinse de teste.

**Ce am făcut cu răspunsul**
- Am aprobat planul, C-001 și presupunerile (pornire prin endpoint + cron; același checksum notat
  doar în stare și în log, fără migrare).
- Am înlocuit cititorul CSV scris de mână cu Apache Commons CSV (D-046): mai puțin cod de întreținut
  și de explicat. Testul cititorului a devenit un test pe maparea noastră.
- **Scenariile mini-feed-ului sunt ale mele:** a) serviciu luni–vineri scos pe 01.12.2026; b) serviciu
  doar în `calendar_dates`; c) cursă 23:50 → 25:10:00; d) două stații la ~100 m pe linii diferite;
  e) o stație la peste 150 m, care nu e transfer; f) un `stop_name` cu virgulă. Agentul a scris
  fișierele după ele; le-am verificat rând cu rând înainte de commit și am cerut două ajustări:
  o stație intermediară pe cursa de noapte (`S_NOAPTE`, plecare la 24:40:00 dintr-o stație care nu
  e capăt) și 30.11.2026 (Sf. Andrei) scos din serviciul luni–vineri.
- Am cerut închiderea Q-010 după verificarea arhivei. Pentru Q-019 agentul a propus `stop_id`;
  am confirmat și am închis-o. Am aprobat D-046 și cele două abateri de la plan (driverul PostgreSQL
  la compilare, `IMPORT_TOKEN` în `docker-compose.yml`). PATTERN-002 e marcat outdated: gazda are
  acum JDK 21.

## 2026-11-24 · V2 pe Neon (punctul 2 încheiat), D-045
**Unealta:** Claude Code (model Claude Opus 5.5), în repo-ul local `p07-autobuze`, pe `main`
(doar documentație; deploy-ul l-am făcut eu, din consola Render).

**Ce am făcut eu**
- Deploy manual pe Render al commit-ului `c863401`. În log: „Migrating schema "public" to version
  "2 - schema"” și „Successfully applied 1 migration ... now at version v2” (1,1 s).
- În Neon (SQL Editor, `main_db`): `flyway_schema_history` are 1 `init` și 2 `schema`, ambele
  `success = t`; PostGIS 3.5.7. Agentul nu are acces la Render sau Neon, deci aceste date vin de la mine.

**Ce am cerut**
- Verificarea paginii pe HTTPS, punctul 2 bifat, intrarea asta, commit și push; ștergerea
  branch-ului local `feat/schema-db`. Am aprobat D-045 (raportul șters de admin: DELETE definitiv).

**Ce am primit**
- Verificarea: https://autobuze.onrender.com răspunde 200 pe HTTPS după deploy; HTTP face 301.
- D-045 aprobată; Q-023 trimite la ea. Punctul 2 bifat în TODO.md, cu dovada de pe Neon.
- Semnalarea că rândul meu despre diagramă a rămas necompletat (am lipit textul cu ambele
  variante), deci diagrama nu era încă confirmată.

**Ce am făcut cu răspunsul**
- Am verificat pe GitHub: diagrama Mermaid din `docs/schema.md` se vede corect.

## 2026-11-24 · Schema DB: V2, diagrama, D-043 și D-044 (punctul 2)
**Unealta:** Claude Code (model Claude Opus 5.5), în repo-ul local `p07-autobuze`, pe branch-ul
`feat/schema-db`, apoi pe `main`.

**Ce am cerut**
- `/plan` pentru punctul 2: tabelele GTFS legate de o versiune de feed, plus utilizatori,
  favorite și rapoarte de abatere; o migrare Flyway nouă (V1 rămâne), PostGIS activat în migrare
  și pentru Neon, diagramă Mermaid în `docs/schema.md`, test că migrarea se aplică. Doar schema.

**Ce am primit**
- Patru întrebări înainte de plan: identificatorul stației cât timp Q-019 e deschisă, cum se țin
  orele ≥ 24:00, ștergerea rapoartelor, limba numelor de tabele.
- Planul (12 tabele, 6 teste de schemă) și două propuneri: D-043 (orele în secunde de la începutul
  zilei de serviciu) și D-044 (tabele GTFS pe versiune, datele utilizatorilor fără chei spre GTFS).
- Build-ul: `V2__schema.sql`, `SchemaIT` (scris întâi, picat pe „relation does not exist”, apoi
  verde), `docs/schema.md`; `./mvnw verify` cu 11 teste trecute.
- Testele n-au mers din prima: WSL nu avea JDK, iar Docker Desktop era oprit. După ce l-am pornit,
  `./mvnw` a rulat în imaginea `eclipse-temurin:21-jdk`, cu socket-ul Docker montat pentru
  Testcontainers.

**Ce am făcut cu răspunsul**
- La întrebarea despre ștergerea rapoartelor am răspuns de fapt despre versiunile vechi de feed
  (trebuie să rămână cea anterioară, pentru raportul de diferențe: era deja D-019). Agentul a
  notat întrebarea ca Q-023; am răspuns apoi: ștergere definitivă → D-045, propusă.
- Am cerut corectura „11 tabele” → 12 în plan; am aprobat planul, D-043, D-044, schimbarea lui
  D-024 (partea „DB” trimite la D-043) și cele două presupuneri.
- Am dat acordul pentru merge pe `main` și deploy pe Neon după ce testele trec local.

## 2026-11-24 · Deploy-ul „hello” pe Render + Neon (punctul 1)
**Unealta:** Claude Code (model Claude Opus 5.5), în repo-ul local `p07-autobuze`, pe `main`
(doar documentație; deploy-ul l-am făcut eu, din consolele Render și Neon).

**Ce am făcut eu**
- Proiectul Neon: PostgreSQL 17.12, Frankfurt, baza `main_db`, conexiunea directă.
- Render → Blueprint din repo (`render.yaml`: Docker, Frankfurt, plan gratuit), cu cele trei
  variabile `SPRING_DATASOURCE_*` completate în Render, nu în git.
- **Greșeala:** prima încercare a picat. În `SPRING_DATASOURCE_URL` rămăsese `HOST` din exemplu
  în locul host-ului real de la Neon, deci aplicația nu avea la ce server să se conecteze.
- **Cum am reparat-o:** am corectat variabila în Render, cu host-ul din conexiunea directă Neon,
  și am pornit din nou deploy-ul manual. A doua încercare a mers: în log, conexiunea cu
  `sslmode=verify-full` (D-040), Flyway a aplicat V1, pornire în ~57 s.

**Ce am cerut**
- Verificarea paginii pe HTTPS, URL-ul în README, intrarea asta în AI_LOG, punctul 1 bifat în
  TODO.md, commit și push.

**Ce am primit**
- Verificarea: https://autobuze.onrender.com răspunde 200 pe HTTPS, cu pagina „hello”
  (certificat Google Trust Services, valabil până la 17.02.2027); HTTP face 301 spre HTTPS.
- Întrebarea despre ce nu avea dovadă: regiunea Neon și conexiunea directă (confirmate de mine)
  și memoria pe Render (nemăsurată; serviciul rulează pe planul de 512 MB fără să cadă).
- URL-ul live în README, punctul 1 bifat în TODO.md, cu ce s-a verificat și ce nu.

**Ce am făcut cu răspunsul**
- Am acceptat bifarea cu nota despre memorie și am cerut un singur commit, împreună cu
  `docs/ROADMAP.md` și TODO.md rescris după el.
- De reținut: înainte de deploy, verific că în variabile nu a rămas niciun placeholder din exemplu.

## 2026-11-19 · Design mai viu: variante de culoare, D-042, mock-urile actualizate
**Unealta:** Claude Code (model Claude Opus 5.5), în repo-ul local `p07-autobuze`, pe `main`
(doar documentație).

### 1. Variantele
**Ce am cerut**
- Un design mai viu și mai primitor, fără să schimb organizarea și poziția elementelor: fundal
  și suprafețe nuanțate, un accent mai prietenos, dark fără negru pur; umbre moi, stratificate,
  ca tokens noi; animații line pe butoane, carduri și la comutarea temei, oprite la
  prefers-reduced-motion. Contrast minim 4,5:1 pentru text și 3:1 pentru borduri, pe bg și pe
  surface, în ambele teme; orele de plecare cu contrast maxim și fără animații. 2–3 variante
  una lângă alta, într-un mock separat al paginii de stație; DESIGN.md și tokens.css neatinse.

**Ce am primit**
- Semnalarea că o bază colorată contrazice D-027 („bază neutră”), deci o propunere de înlocuire.
- `DS-autobuze-statie.variante.html`: pagina de acum lângă trei variante (cald, rece, salvie),
  cu contrastul calculat în pagină; toate pragurile trec, orele la ~17:1 cu `--color-time`.
- Două propuneri: D-042 în locul lui D-027 și tokens-urile noi (culori, `--color-time`, patru
  umbre, `--ease-out`, regulile de mișcare).

**Ce am făcut cu răspunsul**
- Am aprobat ambele propuneri și am ales varianta „rece” (cer + azur) → D-042; D-027 înlocuită.

### 2. Mock-urile
**Ce am cerut**
- Cele 5 mock-uri actualizate la D-042, cu valorile scrise direct în ele, pe draft până le
  reconfirm; DESIGN.md și tokens.css rămân până la /plan-ul care aplică D-042.

**Ce am primit**
- Mock-urile stației, hărții, planificatorului, autentificării și antetului, cu culorile
  „rece”, umbrele, mișcarea și orele pe `--color-time`; toate pe `draft` în registry.yaml.
- Două defecte vechi ale mock-urilor, găsite la verificarea capturilor și reparate: în mock-ul
  antetului, navigarea apărea și în varianta „doar numele”, iar în mock-ul de login eroarea
  apărea la formularul gol (`display` anula atributul `hidden`). Aplicația nu era afectată.

**Ce am făcut cu răspunsul**
- Am cerut commit pe `main` (doar documentație), lint, AI_LOG și push, cu comanda arătată înainte.

## 2026-11-19 · Redenumirea aplicației: „Staționar — când vine autobuzul?”
**Unealta:** Claude Code (model Claude Opus 5.5), în repo-ul local `p07-autobuze`, pe branch-ul
`feat/nume-stationar`.

**Ce am cerut**
- Schimbarea numelui aplicației din „Când vine autobuzul?” în „Staționar — când vine autobuzul?”,
  cu numele scurt „Staționar” unde e loc puțin; titlul proiectului din catalog (P07) rămâne.
  Întâi ca PROPOSAL; după aprobare, schimbarea peste tot, teste, push pe branch și PR.

**Ce am primit**
- Propunerea D-041, cu lista celor 13 fișiere în care apare numele, și trei întrebări: unde
  apare numele scurt (numele complet nu încape în antet la 360 px), dacă mock-urile trec pe
  draft și semnalarea că „staționar” înseamnă și „care nu se mișcă”.
- După aprobare: testul schimbat întâi (`HelloPageIT`, la cererea mea) și văzut picând; apoi
  antetul, `<title>`, `<h1>`, cele 5 mock-uri, README.md, SCOPE.md, `pom.xml`; screenshot-uri
  refăcute și verificate; `./mvnw clean verify` (5 teste), 7 teste UI și lint-ul verzi;
  PR-ul #2, cu CI-ul verde.

**Ce am făcut cu răspunsul**
- Am aprobat D-041 și am ales: antetul arată mereu „Staționar”; `<title>`, `<h1>` și README au
  numele complet; mock-urile rămân `approved`, pentru că se schimbă doar textul aprobat;
  numele e un joc de cuvinte voit (stație + „-ar”).
- Am cerut merge-ul PR-ului #2 prin fast-forward și ștergerea branch-ului, cu comenzile
  arătate înainte.

## 2026-11-19 · Review-ul PR-ului #1 și reparațiile
**Unealta:** Claude Code (model Claude Opus 5.5), în repo-ul local `p07-autobuze`, pe branch-ul
`chore/schelet-proiect`.

### 1. Pull request-ul
**Ce am cerut**
- Push pe branch și un pull request spre `main` cu `gh`, cu comenzile arătate înainte.

**Ce am primit**
- Comenzile și descrierea PR-ului; după aprobarea mea, PR-ul #1. Un run CI a picat la
  descărcarea Maven pe runner (eroare de rețea trecătoare); repornit, a trecut.

### 2. Review-ul cu trei sub-agenți
**Ce am cerut**
- Trei sub-agenți în paralel, fără să modifice fișiere: performanță, securitate, SEO și GEO;
  doar probleme care afectează corectitudinea, cu fișier și linie.

**Ce am primit**
- Nicio problemă de prioritate mare. Constatările, verificate în cod: tokenul CI fără limită de
  permisiuni, portul Postgres deschis pe toate interfețele, conexiunile Hikari care țin Neon
  treaz, build-ul Docker care descărca Playwright (196 MB), memoria JVM nelimitată în afara
  heap-ului, `sslmode=require` fără verificarea certificatului, pagina temporară indexabilă.
  Două referințe greșite din rapoarte corectate (o linie inexistentă, Q-012 depășită).

**Ce am făcut cu răspunsul**
- Am cerut reparațiile 1–5, `noindex` doar pe pagina „hello”, cache pentru distribuția Maven în
  CI, Q-022 pentru mențiunea „aplicație neoficială” pe paginile reale și o PROPOSAL pentru
  `sslmode=verify-full`.
- Am primit reparațiile, cu un test nou pentru `noindex` și o abatere explicată: Playwright și
  testele UI mutate în profilul Maven `ui`, pentru că simpla sărire a testelor tot descărca
  Playwright. CI verde pe ambele run-uri.
- Am aprobat D-040 (`sslmode=verify-full` spre Neon).
- Am cerut merge-ul PR-ului în `main` și ștergerea branch-ului, cu comanda arătată înainte.

## 2026-11-19 · /build: scheletul proiectului
**Unealta:** Claude Code (model Claude Opus 5.5), în repo-ul local `p07-autobuze`, pe branch-ul
`chore/schelet-proiect`.

### 1. Mock-ul antetului
**Ce am cerut**
- Rularea `/build` pe planul aprobat pentru scheletul proiectului.

**Ce am primit**
- Întâi mock-ul DS-autobuze-antet cu butonul de temă (D-039), cum cerea planul, și oprirea
  până la confirmare.

**Ce am făcut cu răspunsul**
- L-am deschis în browser și l-am confirmat.

### 2. Construcția
**Ce am cerut**
- Continuarea planului.

**Ce am primit**
- Versiunile alese pe Maven Central, publicate cu cel puțin 2 săptămâni în urmă: Spring Boot
  4.1.2, Maven 3.9.16 prin wrapper-ul oficial 3.3.4, Playwright 1.64.0.
- Testele scrise întâi și văzute picând din motivul corect (404, `tokens.css` lipsă, 0 migrări);
  apoi codul: pagina „hello” cu antetul, textul aprobat și subsolul Tursib, `tokens.css` verificat
  față de DESIGN.md, butonul de temă, Flyway cu V1 goală, `Dockerfile` cu `-Xmx300m`,
  `docker-compose.yml`, `render.yaml`, CI, documentația rescrisă după cod.
- Rezultate: `./mvnw verify` verde (4 teste), 7 teste de UI verzi, 4 screenshot-uri verificate cu
  mock-ul; aplicația pornește în Compose în 2,4 s și folosește ~303 MB.
- O problemă de rețea: Chromium pentru Playwright nu s-a putut descărca de pe Google Storage;
  testele de UI au rulat în imaginea oficială Playwright (PATTERN-001, candidate). Testele de UI
  nu au putut fi văzute picând înainte de cod.
- O abatere de la plan: `autoDeployTrigger: "off"` în locul câmpului depreciat `autoDeploy: false`.

**Ce am făcut cu răspunsul**
- Nu am făcut merge: urmează review-ul din laborator. Am cerut push pe branch și un pull request
  spre `main`, cu comenzile arătate înainte.

## 2026-11-19 · Aprobarea D-037 (găzduire)
**Unealta:** Claude Code (model Claude Opus 5.5), în repo-ul local `p07-autobuze`.

**Ce am cerut**
- Aprobarea D-037: Render (aplicația din Dockerfile) + Neon (PostgreSQL cu PostGIS).

**Ce am primit**
- D-037 aprobată; SCOPE.md și Q-012 actualizate.

**Ce am făcut cu răspunsul**
- Am aprobat commit-ul și push-ul. Continui cu primul /plan într-o conversație nouă.

## 2026-11-19 · Aprobarea D-029 – D-036, tokens noi, găzduirea
**Unealta:** Claude Code (model Claude Opus 5.5), în repo-ul local `p07-autobuze`.

**Ce am cerut**
- Aprobarea D-029 – D-036 și a tokens-urilor noi. La D-032: limita parolei e de maxim 72 de
  octeți UTF-8, verificată pe server, cu mesajul „Parola e prea lungă”; minimul rămâne
  8 caractere. La D-035: lista de rapoarte e pe pagina liniei.
- Q-012: rămâne Render + Neon; riscurile se rezolvă în /plan.
- Confirmarea din nou a mock-urilor DS-autobuze-statie și DS-autobuze-harta.

**Ce am primit**
- D-029 – D-036 aprobate; D-032 rescrisă cu limita în octeți. La D-031, „stopurile” a
  devenit „rândurile din stops.txt” („stop” e termen de evitat în CONTEXT.md).
- Tokens noi în DESIGN.md (`--text-time-sm`, `--size-page`, `--size-form`, `--size-panel`),
  folosite în cele 4 mock-uri, fără schimbări vizuale; numele screenshot-urilor după D-029.
- SCOPE.md și definiția „Stație” din CONTEXT.md, actualizate după D-030, D-031, D-033, D-034.
- Q-012 răspunsă și propunerea D-037 (găzduire pe Render + Neon), încă neaprobată.
- DS-autobuze-statie și DS-autobuze-harta înapoi pe `approved`.

**Ce am făcut cu răspunsul**
- Am aprobat commit-ul și push-ul.

## 2026-11-19 · Recapitulare: ce lipsea, ce se contrazicea; FIELD.md, README.md
**Unealta:** Claude Code (model Claude Opus 5.5), în repo-ul local `p07-autobuze`.

### 1. Recapitularea
**Ce am cerut**
- Recitirea README.md, SCOPE.md, CONTEXT.md, a întrebărilor deschise și a mock-urilor:
  ce e neclar, ce lipsește, ce se contrazice; întrebările rămase.

**Ce am primit**
- Trei corecturi mici făcute direct (SCOPE.md și Q-005 depășite).
- 19 întrebări: găzduirea și screenshot-urile (urgent), 3 contradicții (harta pentru
  utilizatorul logat, accentul pe markerul hărții, definiții din CONTEXT.md), lipsuri
  (ce e o stație, ieșirea din cont, intrarea spre pagina liniei, raportul fără plecări,
  întoarcerea după login, regulile de înregistrare, data în planificator, „aproape de
  mine”), plus sărbătoarea pe pagina de stație, abaterile vizibile, tokens lipsă,
  README.md, FIELD.md și cererea către Tursib.

**Ce am făcut cu răspunsul**
- Am răspuns la toate 19 și am cerut fiecare decizie nouă ca PROPOSAL.

### 2. Ce a rezultat
**Ce am primit**
- D-029 – D-036, toate `proposed`: screenshot-uri cu Playwright, harta la /harta, ce e o
  stație, autentificare și înregistrare, data în planificator, „aproape de mine”,
  abaterile vizibile pe pagina liniei, raportul fără plecări. Q-007 răspunsă; la Q-012 un
  răspuns propus (Render + Neon), cu limitele planurilor gratuite verificate și riscurile
  pentru /plan.
- O propunere de tokens noi pentru DESIGN.md (nescrisă în fișier până la aprobare).
- CONTEXT.md: două definiții corectate și termenul „Sens”.
- Mock-urile: „Ieșire” în antet, eticheta liniei ca link, starea „luni, sărbătoare
  legală”, markerul hărții pe culoarea textului, data în planificator, „nicio stație în
  1 km”. Pagina de stație și harta au trecut înapoi pe `draft`.
- `field/observations.csv` și `FIELD.md`, generate din xlsx; toate cele 20 de abateri
  recalculate se potrivesc cu fișa. `README.md`.
- Semnalări: limita BCrypt e de 72 de octeți, nu de caractere; jobul zilnic de import nu
  rulează cât timp serviciul Render gratuit doarme.

**Ce am făcut cu răspunsul**
- Am aprobat commit-ul și push-ul. Cererea către Tursib (Q-009) o trimit azi.

## 2026-11-19 · Mock-uri: stația refăcută, planificator, autentificare, hartă
**Unealta:** Claude Code (model Claude Opus 5.5), în repo-ul local `p07-autobuze`.

### 1. Pagina de stație refăcută
**Ce am cerut**
- Un mock mai puțin simplu, doar cu tokens din DESIGN.md: prima plecare din grup mare, ca
  pe panou, celelalte două mai mici; fiecare grup un card cu o linie în culoarea liniei;
  sensul ca săgeată + capăt de linie; o hartă mică cu stația sus; iconițe simple
  (autobuz, ceas, stea); mock-ul înapoi pe draft. Și o verificare a barei de control.
- Apoi: linia colorată deasupra card-ului, nu în stânga.

**Ce am primit**
- Mock-ul refăcut, cu harta ca desen schematic (fără coordonate reale ale stației).
- Două erori găsite în bara de control: previzualizarea la 360 px folosea stilurile de
  desktop pe un ecran lat, iar la reîncărcare selecturile și pagina nu se mai potriveau.
  Ambele reparate.
- Semnalarea că nu există token pentru „ora mai mică” (am folosit mărimea din `--text-lg`).

### 2. Mock-uri noi: planificator, autentificare, hartă
**Ce am cerut**
- Exemple simple pentru planificator și autentificare, apoi pentru pagina hărții.
- Să pot naviga între ele: linkurile din mock-uri nu duceau nicăieri.

**Ce am primit**
- `DS-autobuze-planificator`, `DS-autobuze-login` și `DS-autobuze-harta`, cu stări și
  date de exemplu marcate ca inventate.
- Mock-urile legate între ele din antet și din butoane, cu tema și lățimea păstrate.
- Răspunsuri la două întrebări: pagina Acasă nu a existat niciodată ca mock; starea
  „Utilizator logat” e doar în meniul „Stare” al paginii de stație.

**Ce am făcut cu răspunsul**
- Am amânat mock-ul paginii Acasă și comutatorul vizitator / logat până înainte de
  build-ul ecranelor respective; sunt notate ca pași următori în `registry.yaml`.
- Am confirmat în browser DS-autobuze-statie și DS-autobuze-harta → `approved`.
  Planificatorul și autentificarea rămân `draft`.
- Am aprobat commit-ul și push-ul.

## 2026-11-19 · Pagina de stație: răspunsurile la mock, D-028, confirmarea în browser
**Unealta:** Claude Code (model Claude Opus 5.5), în repo-ul local `p07-autobuze`.

### 1. Răspunsurile la cele 4 întrebări din mock
**Ce am cerut**
- Actualizarea mock-ului DS-autobuze-statie cu răspunsurile mele: numele rămâne
  „Când vine autobuzul?”; ora exactă mare, „în X min” mic dedesubt; 24:41 apare ca
  „00:41”, fără altă notă; link „Raportează” la fiecare plecare. Plus intrarea din
  AI_LOG pentru sesiunea de design.

**Ce am primit**
- Constatarea că 3 din 4 răspunsuri erau deja în mock; singura schimbare de aranjare a
  fost „în X min” sub oră. O corectură necerută: linkul de raport mărit la 44 × 44 px
  (regula de țintă din DESIGN.md).
- Intrarea din AI_LOG, reconstituită din commit-uri și D-027, cu avertismentul că partea
  „Ce am cerut” trebuie verificată de mine.
- Două semnalări: dacă vizitatorii văd „Raportează” și faptul că un link pe fiecare
  plecare permitea raportarea unor plecări care nu au avut loc încă.

**Ce am făcut cu răspunsul**
- Am confirmat că vizitatorii nu văd „Raportează”, doar rândul cu autentificarea (D-009).
- Am schimbat răspunsul 4: un singur buton „Raportează o abatere” pe fiecare grup de
  linie și sens; formularul arată plecările din ultimele 60 de minute; plecările viitoare
  nu se pot raporta → propus ca D-028, care completează D-017.
- Am păstrat data intrării din AI_LOG; partea „Ce am cerut” o verific eu.

### 2. Aprobări
**Ce am primit**
- Propunerea D-028 (cu întrebarea dacă formularul se limitează la sensul grupului) și o
  propunere de schimbare în DESIGN.md: fără board de design, confirmarea în browser.

**Ce am făcut cu răspunsul**
- Am aprobat D-028, cu sensul limitat la grup.
- Am aprobat schimbarea din DESIGN.md și registry.yaml: nu avem board, conform
  laboratorului confirm mock-ul din browser.
- Am confirmat mock-ul paginii de stație → DS-autobuze-statie are status `approved`.
- Am aprobat fiecare commit și push.

## 2026-11-19 · Design: direcția vizuală, tokens, registrul de ecrane, primul mock
**Unealta:** Claude Code (model Claude Opus 5.5), în repo-ul local `p07-autobuze`.

### 1. Direcția vizuală și tokens
**Ce am cerut**
- Direcția vizuală a aplicației și tokens de design (culori, fonturi, spațieri) pentru
  `docs/design/DESIGN.md`.

**Ce am primit**
- Variante de direcție vizuală; propunerea D-027 și tabelele de tokens pentru light și
  dark, cu contrastul fiecărei culori.

**Ce am făcut cu răspunsul**
- Am ales baza neutră cu un singur accent, cu stil de panou de stație doar la orele de
  plecare și la eticheta liniei (culoarea din `route_color` / `route_text_color`), fără
  culorile sau logo-ul Tursib → D-027 aprobat.
- Am cerut o corectură: contrastul fiecărei culori verificat pe ambele fundaluri,
  `--color-bg` și `--color-surface`; apoi am aprobat tokens.
- Am spus că feed-ul Tursib are `route_color` / `route_text_color`; încă neverificat în feed.

### 2. Registrul de ecrane
**Ce am primit**
- `docs/design/registry.yaml` construit din `SCOPE.md` → Ecrane: 12 ecrane, 7 componente
  și fundația de tokens.

**Ce am făcut cu răspunsul**
- Am aprobat lista, cu pagina comună de eroare (DS-autobuze-eroare, pentru 403, 404 și
  500) și fără pagină „Despre”. Primul mock: pagina de stație.

### 3. Primul mock: pagina de stație
**Ce am primit**
- `docs/design/mocks/DS-autobuze-statie.html` (status `draft`): plecările pe linie și
  sens, toate stările (vizitator, logat, „mâine”, după miezul nopții, text lung, gol,
  încărcare, eroare), light și dark, la 360 px; date de exemplu pornind de la stația
  Turnișor din fișa de teren.
- 4 întrebări rămase deschise: numele aplicației, cum se afișează ora, eticheta curselor
  de după miezul nopții și linkul de raport la fiecare plecare.

**Ce am făcut cu răspunsul**
- Am lăsat mock-ul ca draft, cu cele 4 întrebări deschise, pentru sesiunea următoare.

## 2026-11-18 – 2026-11-19 · Setup agentic + interviu de scope
**Unealta:** Claude Code (model Claude Opus 5.5), în repo-ul local `p07-autobuze`.

### 1. Setup (2026-11-18)
**Ce am cerut**
- Rularea skill-ului `/graffino-agentic-code-setup` pe repo-ul gol (fără commit-uri, fără cod).

**Ce am primit**
- Întrebări despre scop, stack, oraș, addon-ul de echipă și limba documentelor.
- Fișierele de lucru: `AGENTS.md`, `CLAUDE.md`, `CONTEXT.md`, registrul din `docs/agents/`
  (decizii, pattern-uri, contracte, întrebări, arhitectură), `docs/design/`, skill-urile
  `/plan` și `/build`, agenții planner și builder.
- Propuneri de decizii (PROPOSAL) și întrebări deschise (Q-) pentru tot ce nu era stabilit.
- Semnalări pe care nu le cerusem: D-001 („totul local”) contrazicea găzduirea publică
  (D-007); o regulă din `AGENTS.md` rămăsese depășită; `.env` trebuia ignorat de git;
  emailul de universitate ar fi devenit public în commit-uri.

**Ce am făcut cu răspunsul**
- Am ales stack-ul (Java 21 + Spring Boot, PostgreSQL/PostGIS, Flyway, Thymeleaf + Leaflet,
  Docker Compose), documentele în română și fără addon-ul de echipă.
- Am dat orașul și feed-ul (Sibiu, Tursib S.A.) și textul pentru licență → `DATA.md`.
- Am răspuns la întrebări și am aprobat D-001 – D-011 (stack, maxim un transfer, import
  versionat, doar orar static, tile-uri OSM, Maven, găzduire HTTPS, atribuirea Tursib,
  rapoarte de abatere, formatul datelor de teren, autentificarea).
- Am acceptat reformularea D-001, ștergerea regulii depășite și `.env` în `.gitignore`.
- Am schimbat contul GitHub pe Mihai-Sandu-dev, cu adresa noreply ca autor al
  commit-urilor; repo-ul public a fost creat și urcat pe `main`. Fiecare comandă de push
  mi-a fost arătată înainte și am aprobat-o.

### 2. Interviu de scope (2026-11-19)
**Ce am cerut**
- Un interviu cu întrebări una câte una, fără cod, despre variabile, roluri, date, ecrane
  și ce nu intră în proiect, sărind peste ce era deja decis. Datele de teren din
  `field/Date_Teren_Autobuze.xlsx` folosite exact cum sunt; ce nu știu devine Q-.

**Ce am primit**
- Un rezumat al fișei de teren: 20 de observații (numerotate 1–12 și 14–21), 6 linii,
  9 stații, 1 interviu din 3, plus diferențele găsite (foaia „Stații” are 6 din cele
  9 stații, numele fișierului de poză doar la Metro).
- 18 întrebări cu variante de răspuns.
- `SCOPE.md`; propunerile D-012 – D-023; întrebările Q-016 – Q-020; registrul împărțit
  pe teme (`docs/agents/decisions/`, `docs/agents/questions/`); 3 termeni noi în
  `CONTEXT.md`.

**Ce am făcut cu răspunsul**
- Am ales variantele: transfer la 150 m, 2 min + mers la 1,2 m/s, primele 3 itinerarii
  după sosire, tipuri de zi lucrătoare / sâmbătă / duminică + sărbătoare, următoarele 3
  plecări completate cu ziua următoare, job zilnic + buton admin, pagina „/” hartă /
  „Acasă”, formularul de raport cu ora reală, ce nu intră în proiect.
- Am completat două răspunsuri cu reguli proprii: lista sărbătorilor nu modifică
  plecările (D-015); rapoartele și favoritele se leagă de identificatori stabili, ca să
  nu se piardă la ștergerea unei versiuni (D-020).
- La o întrebare am răspuns „nu știu încă” (cum apar observațiile de teren); a rămas Q-016.
- Am aprobat D-012 – D-023 și termenii noi. Am răspuns la Q-015 (dată YYYY-MM-DD, oră
  HH:MM, abatere întreg cu semn) și Q-016 (sursa „teren”) → propuse ca D-024 și D-025.
- Q-017 (poze) și Q-018 (interviuri) rămân la mine: completez foaia „Stații” și fac
  celelalte 2 interviuri.
- Am hotărât ca xlsx-ul să intre în repo, ca dovadă de teren (are doar inițiale).
