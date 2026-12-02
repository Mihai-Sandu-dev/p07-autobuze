# Decisions — hartă, pagini, atribuire, ce nu intră

## D-005 · Harta folosește tile-uri OpenStreetMap, cu atribuire
- **Status:** approved
- **Date:** 2026-11-18
- **Rule:** Fundalul hărții Leaflet vine din tile-urile OpenStreetMap. Harta afișează mereu atribuirea „© OpenStreetMap contributors”.
- **Why:** Alegerea utilizatorului; atribuirea e cerută de licența OSM.
- **Rejected:** alți furnizori de tile-uri.
- **Evidence:** răspunsul utilizatorului la Q-004, 2026-11-18
- **Source:** user · confidence high
- **Confirmed:** 2026-11-18

## D-008 · Fiecare pagină afișează în subsol „Date de transport: Tursib S.A.”
- **Status:** approved
- **Date:** 2026-11-18
- **Rule:** Subsolul fiecărei pagini afișează textul „Date de transport: Tursib S.A.”.
- **Why:** Atribuirea cerută pentru datele Tursib (DATA.md → Licență).
- **Rejected:** atribuire doar pe o pagină „Despre”.
- **Evidence:** cerința utilizatorului, 2026-11-18; DATA.md
- **Source:** user · confidence high
- **Confirmed:** 2026-11-30

## D-022 · Pagina principală: hartă pentru vizitatori, „Acasă” pentru utilizatorii logați
- **Status:** approved
- **Date:** 2026-11-19
- **Rule:** Pe pagina „/”, un vizitator nelogat vede harta cu stații și căutarea. Un utilizator logat vede „Acasă”: plecările de la stațiile favorite, cu harta dedesubt.
- **Why:** Răspunsul utilizatorului.
- **Rejected:** hartă pentru toți și „Acasă” pe o pagină separată.
- **Evidence:** interviul de scope, 2026-11-19
- **Source:** user · confidence high
- **Confirmed:** 2026-11-19

## D-023 · În afara scopului: alte orașe, rutare pe străzi, notificări, aplicație mobilă, bilete, alte limbi
- **Status:** approved
- **Date:** 2026-11-19
- **Rule:** Proiectul acoperă doar Sibiu, cu un singur feed (Tursib). Nu calculează drumul pe jos pe străzi (doar distanța în linie dreaptă, D-012). Nu are notificări push sau email, aplicație mobilă nativă sau cumpărare de bilete. Interfața e doar în română. GTFS-Realtime e exclus prin D-004.
- **Why:** Răspunsul utilizatorului.
- **Rejected:** —
- **Evidence:** interviul de scope, 2026-11-19
- **Source:** user · confidence high
- **Confirmed:** 2026-11-29

## D-027 · Direcția vizuală: bază neutră, un accent, stil de panou doar la plecări și linii
- **Status:** superseded-by D-042
- **Date:** 2026-11-19
- **Rule:** Interfața are o bază neutră (alb / gri închis) și un singur accent, folosit doar pentru acțiuni. Stilul de panou de stație apare doar unde contează: orele de plecare sunt mari, cu cifre monospace, iar numărul liniei stă într-o etichetă colorată. Culoarea etichetei vine din `route_color` / `route_text_color` din feed; dacă textul nu are contrast de cel puțin 4,5:1, trece pe alb sau negru, care dintre ele contrastează mai bine. Nu se folosesc culorile sau logo-ul Tursib.
- **Why:** Alegerea utilizatorului. Aplicația nu e oficială Tursib și nu trebuie să pară; orele trebuie citite repede, ca pe panou.
- **Rejected:** stil de panou pe toată interfața; culorile Tursib.
- **Evidence:** răspunsul utilizatorului la designul din 2026-11-19 (după el, feed-ul Tursib are route_color / route_text_color; neverificat încă în feed)
- **Source:** user · confidence high
- **Owner note:** 2026-11-19: tokens aprobate cu corectura de contrast: fiecare culoare trece și pe --color-bg, și pe --color-surface (docs/design/DESIGN.md).

## D-030 · Harta e și la /harta, pentru toți; „Hartă” din antet duce acolo
- **Status:** approved
- **Date:** 2026-11-19
- **Rule:** Completează D-022. Pagina hărții (stații, căutare, „aproape de mine”) există și la `/harta`, pentru vizitatori și pentru utilizatorii logați. Linkul „Hartă” din antet duce la `/harta`. Pagina „/” rămâne ca în D-022.
- **Why:** Răspunsul utilizatorului: un utilizator logat vede „Acasă” la „/” și avea nevoie de o cale spre hartă.
- **Evidence:** răspunsul utilizatorului la recapitularea din 2026-11-19
- **Source:** user · confidence high
- **Confirmed:** 2026-11-30

## D-034 · „Aproape de mine”: cele mai apropiate 3 stații, pe o rază de maxim 1 km
- **Status:** approved
- **Date:** 2026-11-19
- **Rule:** Butonul „aproape de mine” de pe hartă arată cele mai apropiate 3 stații (D-031) aflate la cel mult 1 km de locația utilizatorului. Dacă nu e niciuna, pagina arată un mesaj.
- **Why:** Răspunsul utilizatorului; mock-ul DS-autobuze-harta arăta deja 3 stații.
- **Evidence:** răspunsul utilizatorului la recapitularea din 2026-11-19
- **Source:** user · confidence high
- **Confirmed:** 2026-11-19

## D-039 · Tema: după sistem, cu un buton light/dark în antet, ținut în browser
- **Status:** approved
- **Date:** 2026-11-19
- **Rule:** Tema urmează sistemul (`prefers-color-scheme`). Un buton din antet comută între light și dark; alegerea se ține în browser (`localStorage`) și are prioritate față de sistem. Butonul are două stări; nu există o opțiune „înapoi la sistem”.
- **Why:** Răspunsul utilizatorului la /plan pentru scheletul proiectului.
- **Rejected:** doar după sistem, fără buton; trei stări (sistem / light / dark).
- **Evidence:** răspunsul utilizatorului, 2026-11-19
- **Source:** user · confidence high
- **Confirmed:** 2026-11-30

## D-041 · Numele aplicației: „Staționar — când vine autobuzul?”, scurt „Staționar”
- **Status:** approved
- **Date:** 2026-11-19
- **Rule:** Numele aplicației e „Staționar — când vine autobuzul?”; numele scurt, „Staționar”, se folosește unde e loc puțin. Antetul arată mereu „Staționar”; `<title>`, `<h1>` și README folosesc numele complet. Titlul proiectului din catalog, P07 „Când vine autobuzul?”, rămâne acolo unde e numit proiectul. Mock-urile confirmate rămân `approved`: se schimbă doar textul aprobat prin această decizie, nu designul.
- **Why:** Alegerea autorului; „Staționar” e un joc de cuvinte voit (stație + „-ar”). Numele complet nu încape în antet la 360 px lângă iconiță și butonul de temă.
- **Rejected:** antetul cu numele complet de la 600 px în sus și scurt pe mobil; păstrarea numelui „Când vine autobuzul?”.
- **Evidence:** răspunsul autorului, 2026-11-19 (înlocuiește răspunsul 1 la mock-ul DS-autobuze-statie: „Numele rămâne «Când vine autobuzul?»”)
- **Source:** user · confidence high
- **Confirmed:** 2026-11-19

## D-042 · Direcția vizuală: bază ușor colorată „rece”, umbre moi și mișcare lină; orele rămân de contrast maxim
- **Status:** approved
- **Date:** 2026-11-19
- **Rule:** Înlocuiește D-027. Interfața are o bază ușor colorată, varianta „rece” (cer + accent azur): fundal și suprafețe nuanțate, în dark fără negru pur. Rămân din D-027: un singur accent, folosit doar pentru acțiuni; stilul de panou de stație doar la plecări și linii (ore mari, monospace; numărul liniei în eticheta colorată, cu regula de contrast, care din 2026-11-30 e cea din D-071); fără culorile sau logo-ul Tursib. Orele de plecare au o culoare proprie de contrast maxim (`--color-time`) și nu au nicio animație. Cardurile și butoanele au umbre moi, stratificate; butoanele și cardurile au focus animat; la hover, butoanele și cardurile clicabile (linkuri-card) se ridică 1 px, cu umbra de hover și efect de apăsare la `:active`, iar cardurile neclicabile au doar umbra moale, fără ridicare (ajustare a autorului, 2026-11-30: un card care se ridică pare clicabil), cardurile apar cu un fade scurt, iar tema se comută lin; toate se opresc la `prefers-reduced-motion`. Contrastul rămâne: text ≥ 4,5:1 și borduri ≥ 3:1, pe bg și pe surface, în ambele teme.
- **Why:** Alegerea autorului: un design mai viu și mai primitor, fără să schimbe organizarea și poziția elementelor; „varianta bună e cea care rămâne ușor de citit dintr-o privire în stație”.
- **Rejected:** varianta „cald” (nisip + teracotă); varianta „salvie” (verde pal + petrol); baza neutră din D-027.
- **Evidence:** `docs/design/mocks/DS-autobuze-statie.variante.html` (coloana „B · Rece”, cu valorile light și dark și contrastul calculat în pagină); răspunsul autorului, 2026-11-19
- **Source:** user · confidence high
- **Owner note:** 2026-11-19: aprobată și propunerea de tokens (culorile variantei „rece”, `--color-time`, `--shadow-card`, `--shadow-card-hover`, `--shadow-button`, `--shadow-button-hover`, `--ease-out` și regulile de mișcare). Până la /plan-ul care le aplică, DESIGN.md și `tokens.css` rămân neschimbate (altfel pică TokensTest); valorile sunt în mock-ul de mai sus.
- **Confirmed:** 2026-11-30


## D-049 · Subsolul spune că aplicația e neoficială, lângă atribuirea Tursib
- **Status:** approved
- **Date:** 2026-11-25
- **Rule:** Completează D-008. Subsolul fiecărei pagini afișează, lângă „Date de transport: Tursib S.A.”, textul „Aplicație neoficială. Nu este afiliată cu Tursib S.A.”. Cu el, paginile reale nu mai au nevoie de `noindex`; pagina temporară „hello” îl păstrează până la hartă (D-022).
- **Why:** Răspunsul utilizatorului la Q-022: un motor de căutare sau un asistent AI nu trebuie să prezinte aplicația drept serviciul Tursib.
- **Rejected:** `noindex` pe paginile reale până la un răspuns.
- **Evidence:** răspunsul utilizatorului la /plan pentru punctul 8, 2026-11-25
- **Source:** user · confidence high
- **Confirmed:** 2026-11-30

## D-050 · Paginile cu plecări se randează pe server; același serviciu dă endpoint-ul JSON
- **Status:** approved
- **Date:** 2026-11-25
- **Rule:** Completează D-001. Paginile cu plecări (pagina de stație; mai târziu „Acasă”) se randează pe server, cu Thymeleaf, fără JS pentru date. Același serviciu dă și endpoint-ul JSON (C-002), pentru hartă și alți consumatori. Stările „se încarcă” și „eroare cu Reîncearcă” din mock nu se aplică acestor pagini.
- **Why:** Răspunsul utilizatorului la /plan pentru punctul 8: mai puțin cod și mai puține teste decât o pagină care citește JSON-ul din browser.
- **Rejected:** pagina goală care citește endpoint-ul JSON cu JS.
- **Evidence:** răspunsul utilizatorului la /plan pentru punctul 8, 2026-11-25
- **Source:** user · confidence high
- **Confirmed:** 2026-11-30

## D-052 · O plecare la mai puțin de un minut apare „acum” pe pagina de stație
- **Status:** approved
- **Date:** 2026-11-25
- **Rule:** Pe pagina de stație, o plecare care nu e „mâine” și e la mai puțin de un minut (`minutes` = 0, minutele rotunjite în jos) afișează „acum” în loc de „în 0 min”. JSON-ul (C-002) nu se schimbă: `minutes` rămâne 0; textul e doar al paginii.
- **Why:** Răspunsul utilizatorului la Q-025: „în 0 min” a apărut pe feed-ul real (Gară, 1051).
- **Rejected:** „în 0 min”; „sub 1 min”; minutele rotunjite în sus.
- **Evidence:** răspunsul utilizatorului la Q-025, 2026-11-25
- **Source:** user · confidence high
- **Confirmed:** 2026-11-30

## D-054 · Căutarea stațiilor după nume se face în browser, fără diacritice
- **Status:** approved
- **Date:** 2026-11-26
- **Rule:** Pe hartă, căutarea filtrează în browser lista de stații din `GET /api/statii` (C-003). Comparația ignoră diacriticele și majusculele (`normalize("NFD")`, fără semnele combinate, litere mici) și caută textul oriunde în nume („conține”). Lista arată toate stațiile potrivite, ordonate după nume, ca în mock-ul DS-autobuze-harta.
- **Why:** Alegerea utilizatorului la /plan pentru punctul 9: harta încarcă oricum toate stațiile (~250) pentru markere, deci căutarea nu mai are nevoie de un endpoint sau de extensia `unaccent`.
- **Rejected:** căutarea pe server cu `unaccent`; doar primele 10 rezultate.
- **Evidence:** răspunsul utilizatorului la /plan pentru punctul 9, 2026-11-26
- **Source:** user · confidence high
- **Confirmed:** 2026-11-30

## D-056 · După înregistrare, utilizatorul ajunge pe autentificare, cu „Contul a fost creat. Autentifică-te.”
- **Status:** approved
- **Date:** 2026-11-26
- **Rule:** Completează D-032. După o înregistrare reușită, utilizatorul ajunge pe `/autentificare` cu mesajul „Contul a fost creat. Autentifică-te.”, iar parametrul `inapoi` se păstrează; după autentificare ajunge pe pagina de origine (sau pe „Acasă”). Fără login programatic la înregistrare.
- **Why:** Alegerea utilizatorului la /plan pentru punctul 10 (corectura de la aprobare).
- **Rejected:** login direct după înregistrare (rămâne o idee în TODO, la extra).
- **Evidence:** răspunsul utilizatorului la aprobarea planului pentru punctul 10, 2026-11-26
- **Source:** user · confidence high
- **Confirmed:** 2026-11-26

## D-057 · „Acasă”: următoarea plecare pe grup pentru fiecare favorită, harta favoritelor dedesubt; maxim 10 favorite
- **Status:** superseded-by D-062
- **Date:** 2026-11-26
- **Rule:** Completează D-022. Pe „Acasă”, pentru fiecare stație favorită (ordonate după nume): numele, ca link spre pagina stației, și următoarea plecare din fiecare grup linie + capăt (D-018, D-051), din aceleași date ca pagina de stație; dedesubt, o hartă cu favoritele. Un utilizator are cel mult 10 favorite; la a 11-a, pagina de stație arată „Ai deja 10 stații favorite. Șterge una ca să adaugi alta.” și favorita nu se salvează.
- **Why:** Alegerea utilizatorului la /plan pentru punctul 10: o pagină scurtă; limita ține „Acasă” sub câteva secunde pe live (13 interogări pe favorită).
- **Rejected:** toate grupurile cu primele 3 plecări pentru fiecare favorită; favorite nelimitate.
- **Evidence:** răspunsul utilizatorului la /plan și la aprobarea planului pentru punctul 10, 2026-11-26
- **Source:** user · confidence high

## D-059 · În tema dark, tile-urile OSM sunt întunecate în browser cu un filtru CSS
- **Status:** approved
- **Date:** 2026-11-26
- **Rule:** Completează D-005 și D-042. În tema dark (după sistem sau după buton, D-039), stratul de tile-uri al hărților Leaflet (`.leaflet-tile-pane`) primește filtrul din tokenul `--filter-tiles` (`tokens.css`, DESIGN.md → Tokens); în light, `--filter-tiles` e `none`. Furnizorul (OSM), tile-urile descărcate și atribuirea nu se schimbă. Markerele, controalele și atribuirea nu sunt filtrate.
- **Why:** Cererea autorului la /plan pentru restilizarea D-042: harta albă strica tema dark; un filtru e o regulă CSS, fără alt furnizor de tile-uri.
- **Rejected:** alt furnizor de tile-uri întunecate (ar schimba D-005); tile-urile deschise și în dark.
- **Evidence:** răspunsul autorului la /plan pentru restilizarea D-042, 2026-11-26
- **Source:** user · confidence high
- **Confirmed:** 2026-11-26

## D-060 · Pagina de linie: traseul cel mai des pe fiecare sens, orarul din capăt pe trei zile reale
- **Status:** superseded-by D-075
- **Date:** 2026-11-26
- **Rule:** Pagina de linie e la `/linie/{route_short_name}` (D-020). Pentru fiecare sens (linie + capăt, D-051): stațiile în ordine și shape-ul traseului pe care merg cele mai multe curse (la egalitate, traseul cu mai multe stații, apoi cel mai mic `trip_id`; shape-ul e cel mai des `shape_id` al acestor curse). Orarul: ora de plecare din prima stație a fiecărei curse, în trei coloane, din următoarea zi lucrătoare, sâmbătă și duminică de azi încolo, cu excepțiile din calendar și cu data în titlu; cursele pe alt traseu au semnul „traseu diferit”; orele de după miezul nopții apar ca „00:40”, la sfârșitul coloanei. Coloana a treia se numește „Duminică”, cu nota „De sărbători, Tursib poate circula după alt orar: vezi pagina stației pentru ziua aceea.” Eticheta liniei de pe pagina de stație duce aici.
- **Why:** Răspunsurile utilizatorului la /plan pentru punctul 11: orarul ca la capăt; feed-ul are până la 4 trasee pe un sens; orarul depinde de dată (E2026, sărbătorile).
- **Rejected:** orele din stația aleasă; toate traseele unui sens; serviciile din `calendar.txt` fără excepții; coloana „Duminică și sărbătoare”.
- **Evidence:** răspunsul utilizatorului la /plan pentru punctul 11, 2026-11-26
- **Source:** user · confidence high

## D-062 · „Acasă”: fiecare favorită e o secțiune strânsă, cu cea mai apropiată plecare în rând; maxim 10 favorite
- **Status:** approved
- **Date:** 2026-11-29
- **Rule:** Completează D-022 și înlocuiește D-057. Pe „Acasă”, stațiile favorite sunt ordonate după nume și fiecare e o secțiune strânsă implicit, desfăcută cu un `<details>`, fără JS (ca sensurile de pe pagina de linie, D-060). Rândul strâns arată steaua, numele stației ca link spre `/statie/{id}` și, în dreapta, cea mai apropiată plecare dintre toate grupurile stației: eticheta liniei, ora și „în X min” (sau „acum” sub un minut, D-052, ori „mâine”), plus săgeata. Linkul cu numele stă **lângă** `<summary>`, nu în el: arată la fel și se comportă la fel la click (pe nume → pagina stației; în rest pe rând → se desface lista), dar fără element interactiv în alt element interactiv. Din tastatură se ajung separat linkul și comutatorul (Enter / Space desface). Lista desfăcută e cea de până acum: următoarea plecare din fiecare grup linie + capăt (D-018, D-051), din aceleași date ca pagina de stație. Fără plecări, rândul spune „Nicio plecare azi sau mâine” și nu se desface. O favorită care nu mai e în feed rămâne ca înainte: nota și „Șterge din favorite”. Dedesubt, harta favoritelor. Un utilizator are cel mult 10 favorite; la a 11-a, pagina de stație arată „Ai deja 10 stații favorite. Șterge una ca să adaugi alta.” și favorita nu se salvează.
- **Why:** Cererea autorului (2026-11-29): cu mai multe favorite, lista desfăcută e lungă; din prima trebuie să se vadă doar cea mai apropiată plecare. Accesibilitatea e cerință din catalog (Lighthouse Accessibility e bonus), deci fără link în `<summary>`.
- **Rejected:** linkul cu numele în `<summary>` (element interactiv în altul, semnalat de axe ca `nested-interactive`); lista desfăcută implicit (D-057).
- **Evidence:** răspunsul autorului la PROPOSAL, 2026-11-29
- **Source:** user · confidence high
- **Confirmed:** 2026-11-30

## D-071 · Eticheta liniei după temă: în light alb sau negru la 4,5:1, în dark culoarea liniei amestecată cu suprafața și text alb
- **Status:** approved
- **Date:** 2026-11-30
- **Rule:** Înlocuiește regula de contrast a etichetei din D-042 (păstrată din D-027). **Light:** fundalul e `route_color`; textul e alb dacă albul are contrast ≥ 4,5:1 pe fundal, altfel negru (`route_text_color` din feed nu se mai folosește). **Dark:** fundalul e `route_color` amestecat cu `--color-surface` din dark (#1a2734), 40% culoarea liniei; textul e mereu alb; dacă albul iese sub 4,5:1, procentul scade cu câte 5 puncte până trece. Culorile se calculează în `LineColors`; șabloanele pun variabilele CSS ale etichetei, iar `app.css` alege perechea după temă (aceeași regulă ca `tokens.css`). O linie fără culoare păstrează bordura `--color-border`. Se aplică peste tot unde apare eticheta: stație, Acasă, linie, planificator, raport.
- **Why:** Testul autorului pe telefon, tema dark, noaptea: negrul pe culori saturate obosește ochii, albul se citește mult mai ușor. WCAG 2 alege negrul pe culori medii (problemă cunoscută, corectată de APCA).
- **Rejected:** prag de 3:1 în light (16 px bold nu e text mare în WCAG; Lighthouse / axe l-ar semnala); eticheta mărită la `--text-lg`; `route_text_color` din feed cu fallback alb / negru (regula veche).
- **Evidence:** răspunsul autorului la PROPOSAL, 2026-11-30
- **Source:** user · confidence high
- **Confirmed:** 2026-11-30

## D-075 · Pagina de linie: orarul în trei coloane pe desktop, tab-uri pe mobil, ora curentă și „următoarea” în coloana de azi
- **Status:** superseded-by D-076
- **Date:** 2026-11-30
- **Rule:** Înlocuiește D-060 și păstrează tot ce spune ea: pagina de linie e la `/linie/{route_short_name}` (D-020); pentru fiecare sens (linie + capăt, D-051), stațiile în ordine și shape-ul traseului pe care merg cele mai multe curse (la egalitate, traseul cu mai multe stații, apoi cel mai mic `trip_id`; shape-ul e cel mai des `shape_id` al acestor curse); orarul: ora de plecare din prima stație a fiecărei curse, din următoarea zi lucrătoare, sâmbătă și duminică de azi încolo, cu excepțiile din calendar și cu data în titlu; cursele pe alt traseu au semnul „traseu diferit”; orele de după miezul nopții apar ca „00:40”, la sfârșitul coloanei; coloana a treia se numește „Duminică”, cu nota „De sărbători, Tursib poate circula după alt orar: vezi pagina stației pentru ziua aceea.”; eticheta liniei de pe pagina de stație duce aici. Nou: de la 700 px, cele trei coloane; sub 700 px, o singură coloană vizibilă, aleasă cu tab-urile „Lucrătoare / Sâmbătă / Duminică”, linkuri `?zi=lucratoare|sambata|duminica`, fără JS, cu `aria-current`, aplicate tuturor sensurilor. Tab-ul implicit e coloana a cărei dată e azi; dacă nicio coloană nu e azi (de ex. o sărbătoare), coloana cu data cea mai apropiată. Doar în coloana zilei de azi: rândul orei curente e evidențiat (bară și ora în `--color-accent`, celula pe `--color-surface`), iar prima plecare de la ora curentă încolo e marcată „următoarea”; fără coloana de azi, nicio evidențiere. Minutele sunt la `--text-md`, mai aerisite. Contrast ≥ 4,5:1.
- **Why:** Cererea autorului (rafinarea designului, 2026-11-30): pe mobil, trei coloane înghesuite; ora curentă se găsea greu.
- **Rejected:** tab-uri cu JS; evidențierea într-o coloană care nu e azi.
- **Evidence:** PROPOSAL D-075, aprobat de autor 2026-11-30; mock-ul `docs/design/mocks/DS-autobuze-linie.html`
- **Source:** user · confidence high

## D-076 · Tab-urile orarului: instant cu JS (fără reîncărcare), iar fără JS linkuri care duc la orarul sensului
- **Status:** approved
- **Date:** 2026-11-30
- **Rule:** Înlocuiește D-075 și păstrează tot ce spune ea (orarul din capăt pe trei zile reale, ca în D-060; de la 700 px, trei coloane; sub 700 px, o singură coloană aleasă cu tab-urile „Lucrătoare / Sâmbătă / Duminică”, cu `aria-current`, aplicate tuturor sensurilor; tab-ul implicit e coloana de azi, altfel data cea mai apropiată; doar în coloana de azi, rândul orei curente și „următoarea”; minutele la `--text-md`; contrast ≥ 4,5:1). Nou: cu JS, ca îmbunătățire progresivă (`static/js/orar.js`, doar pe pagina de linie), click-ul pe un tab arată coloana aleasă instant în toate sensurile, fără reîncărcare și fără să se miște pagina; URL-ul primește `?zi=…` prin `history.replaceState`, iar focusul rămâne pe tab. Fără JS, tab-urile sunt linkuri `?zi=…&sens=<n>#orar-<n>`: serverul deschide sensul `<n>` (un `?sens` lipsă sau greșit lasă deschis primul sens), iar orarul lui are `id="orar-<n>"`.
- **Why:** Testul autorului pe telefon: pe Render, reîncărcarea dura 1–2 s și ducea pagina sus, deci trebuia derulat din nou până la orar.
- **Rejected:** doar ancora spre primul sens, fără `?sens` (un sens închis după reîncărcare); tab-uri doar cu JS (fără variantă fără JS).
- **Evidence:** PROPOSAL D-076, aprobat de autor 2026-11-30
- **Source:** user · confidence high
- **Confirmed:** 2026-11-30


## D-078 · Cardul de plecări: fundal plat cu nuanța liniei, fără bandă sus și fără cutia orei principale
- **Status:** approved
- **Date:** 2026-12-01
- **Rule:** Pe pagina de stație, cardul fiecărui grup (linie + capăt) nu mai are banda colorată de sus. Fundalul lui e o culoare plată, fără gradient: `color-mix(in srgb, <culoarea liniei> 5%, var(--color-surface))` în light și 4% în dark (amestecat cu suprafața închisă, #1a2734), ca nuanța să se vadă la fel de discret în ambele teme (ΔE OKLab mediană 0,019 / 0,018 pe cele 36 de culori din feed). Procentul se alege după temă cu aceleași selectoare ca `.eticheta` (D-071), fără token nou. Ora principală nu mai are cutie (fundal `--color-bg`); padding-ul rămâne, aliniat cu celelalte plecări. Iconița de ceas apare doar la ora principală. Tot textul de pe card (sensul, orele, „în X min”, „mâine”) rămâne la contrast ≥ 4,5:1 în ambele teme, cu toate culorile de linie din feed (cel mai slab: „mâine” 4,52:1 pe linia neagră, în light). Eticheta liniei rămâne ca în D-071. Ierarhia orelor se face doar prin tipografie (amendament 2026-12-01): ora principală `--text-time` (28 px) / 700, cu „în X min” de sub ea la 600 în `--color-text`; orele 2 și 3 la `--text-md` (16 px, ≈ 1,75× mai mică) / 400 în `--color-text-muted`, iar „în X min” de sub ele rămâne în `--color-text-muted`. Fără token nou; `--text-time-sm` rămâne pentru celelalte ecrane. La 360 px orele și „în X min” rămân pe un singur rând. Regula se aplică pe tot site-ul (amendament 2026-12-01): niciun card nu are bandă colorată decorativă pe margine (bordură groasă, umbră inset, pseudo-element). Un card care ține de o linie primește aceeași nuanță plată 5% / 4% și eticheta neschimbată (acum: `.grup` pe stație, `.sens-bloc` pe pagina liniei); un card care nu ține de o linie rămâne fără bandă și fără nuanță. Benzile cu rol de sens (de ex. ora curentă din orarul liniei, D-075) nu intră sub regula asta. Ierarhia orelor se aplică doar pe cardurile de plecări.
- **Why:** Banda de sus dubla informația din etichetă și arăta ca un șablon generic (autor, 2026-12-01).
- **Rejected:** 6% în light (eticheta „mâine”, `--color-warning`, coboară la 4,42:1 pe linia `#000000`); același procent în ambele teme.
- **Evidence:** PROPOSAL D-078, aprobat de autor 2026-12-01, cu 5% în light și 4% în dark; contrastul calculat pe culorile liniilor de pe site-ul live.
- **Amended:** 2026-12-01 — după testul pe live ora principală nu mai ieșea în evidență față de celelalte două; autorul a cerut ierarhia prin tipografie, fără cutia la loc, ca amendament în aceeași decizie. Contrast calculat: textul estompat ≥ 5,18:1 în light și ≥ 6,50:1 în dark pe cel mai defavorabil fundal de card (linia #000000, respectiv #ffffff); `CardPlecariUiTest` verifică grosimile, culorile, raportul 1,6–1,8× și rândul unic la 360 și 1280 px.
- **Amended (2):** 2026-12-01 — autorul a cerut regula pe tot site-ul. Inventarul: singura bandă decorativă rămasă era `border-top` cu culoarea liniei pe `.sens-bloc` (pagina liniei); bara accent a orei curente din orar (D-075) are rol de sens și a rămas. Accentul din orar pe fundalul nuanțat: ≥ 4,80:1 light, ≥ 6,67:1 dark. `FaraBandaUiTest` verifică stația și linia în ambele teme.
- **Source:** user · confidence high
- **Confirmed:** 2026-12-01

## D-080 · Quick win-urile alese din analiza UX (UX-REVIEW.md) înainte de predare
- **Status:** approved
- **Date:** 2026-12-01
- **Rule:** Din `docs/design/UX-REVIEW.md` se aplică doar QW1, QW2, QW5 și QW7, exact cum sunt descrise acolo, doar CSS / HTML: QW1, pe „Acasă”, nota „Nicio plecare azi sau mâine.” stă pe un rând al ei sub numele favoritei (`grid-column: 1 / -1`), iar titlul are `overflow-wrap: break-word`, deci nu se rupe în interiorul unui cuvânt; QW2, butoanele de zoom Leaflet au 44 × 44 px și pe touch (selectorul cu `.leaflet-touch`); QW5, „Arată încă N” are cel puțin 44 px înălțime, iar „A venit? Raportează” și linkurile din `.alt` (sub formulare) au padding vertical (ținte ≥ 24 px); QW7, erorile din formularul de raport au `role="alert"`. QW14 schimbă D-073, deci e o propunere separată. Celelalte quick win-uri și problemele din raport rămân pentru după susținere. Capturile citate în raport stau în `docs/design/ux-review/`.
- **Why:** Analiza UX independentă dinainte de predare (sub-agent, 2026-12-01); autorul a ales maxim 5 quick win-uri, fără să schimbe decizii aprobate.
- **Evidence:** `docs/design/UX-REVIEW.md` (P2, P3, P5, P6); `UxQuickWinsUiTest` pică pe codul dinainte și trece după.
- **Source:** user · confidence high
- **Confirmed:** 2026-12-01

## D-081 · Scurtătura de pe ecranul Android se deschide fără bara browserului; bara de sus are culoarea fundalului temei
- **Status:** approved
- **Date:** 2026-12-02
- **Rule:** Un fișier static `manifest.webmanifest`, linkat din `fragments/head.html`: name „Staționar — când vine autobuzul?”, short_name „Staționar” (D-041), start_url „/”, display „standalone”, iconițele de 192 și 512 px (pătratul rotunjit din `docs/design/brand/stationarIconRounded.png`). Culoarea barei de sus a telefonului e `--color-bg` al temei: #f3f8fc în light, #111a23 în dark. În `<head>` sunt două `<meta name="theme-color">` cu `media="(prefers-color-scheme: light|dark)"`, pentru tema după sistem; când tema e aleasă din buton (D-039), scriptul din `<head>` și `tema.js` pun aceeași culoare în ambele meta, ca bara să urmeze alegerea. Manifestul are `background_color` și `theme_color` = culorile din light (se folosesc doar la pornire, înainte de pagină). Fără service worker, fără mod offline, fără dependență nouă.
- **Why:** Cererea autorului: scurtătura de pe Android să arate ca o aplicație, fără bara de adrese, cu bara de sus în culoarea temei.
- **Rejected:** o singură `theme_color` în manifest (bara nu ar urma tema).
- **Evidence:** răspunsul autorului, 2026-12-02
- **Source:** user · confidence high
- **Confirmed:** 2026-12-02
