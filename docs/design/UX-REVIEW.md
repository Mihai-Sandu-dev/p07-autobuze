# UX review — Staționar (2026-12-01)

Review independent, făcut din perspectiva unei aplicații de transport public (Moovit, Citymapper, Google Maps transit,
aplicațiile operatorilor). Toate observațiile vin din capturi și măsurători pe aplicația din Docker Compose
(și, doar pentru `/admin`, de pe live). Capturile sunt în folderul de lucru al sesiunii (vezi „Metodă”); sunt numite
`<ecran>.<light|dark>.<360|1280>.png`.

## Verdict scurt

Fundația e solidă, peste media proiectelor de acest nivel: contrast corect peste tot (cel mai slab text măsurat are
4,52:1), focus vizibil pe fiecare element, etichete pentru cititoarele de ecran, stări de eroare și 404 scrise pentru
om, fără diacritice cu sedilă, temă dark gândită separat. Unde se vede că nu e încă o aplicație lansată este
**ierarhia primului ecran**. Cineva în stație vrea în 3 secunde „ce linie vine și în câte minute”, iar aici prima oră
viitoare apare la **y = 866–912 px** pe un telefon de 360 × 780 și la y = 845–879 px pe desktop 1280 × 900, adică sub
linia de plutire în toate cazurile măsurate. Antetul (121 px), harta mică (132 px) și zona „Trebuiau să treacă”
(271–327 px) ocupă primul ecran. La asta se adaugă câteva defecte concrete: numele unei favorite se rupe literă cu
literă, butoanele de zoom ale hărții au 30 × 30 px pe touch, iar textele din feed sunt cu MAJUSCULE și fără
diacritice. Ca aspect, interfața e îngrijită, dar uniformă: toate cardurile au aceeași formă, aceeași umbră și același
padding, iar fontul e cel de sistem. Seamănă cu un șablon bine executat, nu cu un produs care are personalitate.
**Nota mea: 6,5 / 10** față de o aplicație de transport lansată (accesibilitate 8, consistență vizuală 7, ierarhia
informației în stație 5, densitate și scanare 5).

## Ce e deja bine (de păstrat)

- **Contrastul.** Pe toate cele 28 de stări capturate, în light și dark, niciun text nu iese sub pragul WCAG AA. Cele
  mai slabe valori: „mâine” 4,52:1 pe cardul nuanțat (D-078), eticheta liniei 24 4,55:1 (D-071), linkul „A venit?
  Raportează” 4,99:1 pe `--color-past`. Calculul tokenilor din DESIGN.md e confirmat de măsurătoare.
- **Focus vizibil.** Inel de 2 px în `--color-accent` pe fiecare element atins cu Tab (`focus-*.png`). Ordinea Tab e
  logică, iar butonul de temă are exact 44 × 44 px.
- **Semantica.** `lang="ro"`, un singur `h1` pe pagină, `header` / `nav` / `main` / `footer` pe toate paginile, „spre”
  ascuns pentru cititoare (`.sr`), `aria-label` complet pe eticheta liniei („Linia 19, pagina liniei”) și pe
  „Raportează o abatere pentru linia…”, `aria-current` în antet și în tab-uri, regiune `aria-live` separată pe hartă.
- **Fără scroll orizontal** la 360 px pe nicio pagină (`scrollWidth` = lățimea ferestrei).
- **Microcopy.** Diacriticele sunt corecte (ș, ț cu virgulă; nicio sedilă în șabloane sau JS). Erorile spun ce să faci:
  „Alege stația de plecare.”, „Nu am acces la locația ta. Permite accesul din setările browserului sau caută stația
  după nume.” Pagina 404 („Poate stația sau linia nu mai e în orarul actual Tursib…”) are două acțiuni clare.
- **Modelul de date afișat.** „acum” sub un minut (D-052), „mâine” marcat, eticheta zilei („Marți, 1 decembrie ·
  sărbătoare legală”), „doar 2 plecări azi și mâine”, zona „Trebuiau să treacă” cu „de obicei la timp (1 raport)”.
  Acestea sunt idei de produs bune, pe care multe aplicații de operator nu le au.
- **Acasă strânsă** (D-062): o favorită strânsă arată linia și ora celei mai apropiate plecări. E exact ce trebuie.
- **Fără JS**, pagina de stație e completă (`statie-fara-js.light.360.png`). Randarea pe server (D-050) ajută și pe
  rețele lente.
- **Respectul pentru `prefers-reduced-motion`** și dark-ul cu valori proprii, nu inversate.

## Probleme

Severitate: **blocant** (împiedică sarcina), **mare** (o îngreunează vizibil), **mic**, **cosmetic**.

### P1 — Prima plecare viitoare e sub linia de plutire
- **Ecran:** stație (vizitator și logat), 360 și 1280.
- **Captură:** `ecran1-statie-trecute.light.360.png`, `ecran1-statie-gara.light.360.png`, `ecran1-statie-logat.dark.360.png`, `statie-gara.light.1280.png`.
- **Dovadă:** prima `.urmatoarea .ora` e la y = 888 (Gară, 360), 866 (Casa Armatei, 360), 912 (logat, 360) și 845–879 la
  1280 × 900. Deasupra ei sunt antetul (121 px pe mobil), harta mică (132 px; 225 px pe desktop), titlul cu data,
  îndemnul de autentificare (2 rânduri), zona „Trebuiau să treacă” (271 px; 327 px logat) și comutatorul „După oră |
  După linie”.
- **Severitate:** mare. Este sarcina numărul 1 a aplicației.
- **Soluție propusă:** ordinea pe mobil să fie titlul, apoi prima plecare viitoare. Zona „Trebuiau să treacă” să fie
  strânsă implicit la un singur rând („2 trebuiau să treacă · Arată”), iar harta mică să stea sub plecări sau să fie
  doar o miniatură în rândul titlului. Îndemnul de autentificare poate merge la sfârșitul listei.
- **Cost:** ~20 linii CSS + ~10 HTML, 3 fișiere (`statie.html`, `fragments/trecute.html`, `app.css`). **Atinge D-073**
  (zona e deasupra tuturor cardurilor, cu 2 rânduri vizibile) și mock-ul aprobat `DS-autobuze-statie`, deci intră la
  „După susținere”.

### P2 — Numele unei favorite fără plecări se rupe literă cu literă
- **Ecran:** Acasă (logat), 360.
- **Captură:** `ecran1-acasa-favorite.light.360.png`, `acasa-desfacut.light.360.png`.
- **Dovadă:** „IFM-Bilstein Sosire” apare pe 7 rânduri („IFM / - / Bils / tei / n / Sos / ire”). Cauza:
  `.fav-cap` are coloanele `minmax(0, 1fr) auto auto` (app.css:342), iar nota „Nicio plecare azi sau mâine.” stă în
  coloana `auto` și ia toată lățimea. `.fav h2` are `overflow-wrap: anywhere` (app.css:322), deci numele se poate
  rupe oriunde.
- **Severitate:** mare. Defectul e vizibil și se poate reproduce cu orice stație fără plecări.
- **Soluție propusă:** nota trece pe un rând al ei sub nume (`grid-column: 1 / -1`), iar titlul primește
  `overflow-wrap: break-word`. → **QW1**
- **Cost:** 2 linii CSS, 1 fișier.

### P3 — Butoanele de zoom ale hărții au 30 × 30 px pe telefon
- **Ecran:** hartă, linie (oriunde e harta Leaflet cu zoom).
- **Captură:** `harta-vizitator.light.360.png`, `ecran1-linie-19.dark.360.png`, `focus-linie-19-tab6.light.png`.
- **Dovadă:** măsurat 30 × 31 și 30 × 30 px. Regula de 44 px din app.css:226–230 pierde în fața lui
  `.leaflet-touch .leaflet-bar a { width: 30px }` din `leaflet.css:324` (aceeași specificitate, iar leaflet.css se
  încarcă după). Pe desktop fără touch regula ar merge, dar orice telefon primește clasa `leaflet-touch`.
- **Severitate:** mare pe mobil. Este sub ținta de 44 px din DESIGN.md (pragul minim WCAG 2.5.8, 24 px, e trecut).
- **Soluție propusă:** selectorul să includă `.leaflet-touch`. → **QW2**
- **Cost:** 1 linie CSS.

### P4 — Fără link „Sari la conținut”: 11 apăsări de Tab până la prima linie
- **Ecran:** toate. Cel mai vizibil pe stație.
- **Captură:** `focus-statie-gara-tab1.light.png` … `focus-statie-gara-tab12.light.png`.
- **Dovadă:** pe `/statie/1051` ordinea e: logo, Hartă, Planificator, Autentificare, temă, harta mică, „Vezi pe hartă”,
  „Autentifică-te”, eticheta 2, eticheta 3 (din „Trebuiau să treacă”), „Arată încă 2”, „După oră”. Prima linie
  viitoare vine după a 12-a apăsare. Nu există link de salt (WCAG 2.4.1).
- **Severitate:** mic (mare pentru cine folosește tastatura).
- **Soluție propusă:** un link „Sari la conținut” vizibil doar la focus, primul în antet, cu `id="continut"` pe
  fiecare `<main>`. → **QW3**
- **Cost:** ~14 linii, 11 fișiere (antet, app.css și câte un atribut în fiecare șablon de pagină).

### P5 — Ținte de atingere sub 44 px, regula din DESIGN.md
- **Ecran:** antet, stație, Acasă, raport.
- **Captură:** `statie-gara.light.360.png`, `acasa-desfacut.light.360.png`, `raport.light.360.png`.
- **Dovadă (măsurat):** linkurile din antet 63–114 × **36** px și „Ieșire” 62 × 36. Sumarul „Arată încă N” are
  296 × **37**. „A venit? Raportează” are 161 × **24**. Eticheta liniei (link) are 50–59 × **26**. „Înapoi la stația…”
  pe raport are 202 × **16**. Radio-urile din planificator au 24 × 24, dar eticheta lor are 44 px, deci sunt în regulă.
  Toate trec minimul WCAG 2.2 de 24 px, dar nu ținta de 44 px pe touch din DESIGN.md → „Interaction”.
- **Severitate:** mic.
- **Soluție propusă:** `min-height` de 44 px pe linkurile din antet și pe sumar; padding vertical pe „A venit?
  Raportează” și pe „Înapoi la stația”; zona de atingere a etichetei mărită cu un pseudo-element invizibil, fără să
  se schimbe aspectul (D-071 rămâne neatinsă). → **QW4, QW5, QW6**
- **Cost:** ~12 linii CSS, 1 fișier.

### P6 — Formularul de raport: eroarea nu e anunțată, o singură variantă nu e preselectată, textul de ajutor e o formulă
- **Ecran:** raport abatere.
- **Captură:** `raport.light.360.png`, `raport-eroare.light.360.png`, `raport-eroare.dark.1280.png`.
- **Dovadă:** după trimitere fără plecare, serverul întoarce „Alege o plecare din listă.” în `<p id="eroare-plecare">`
  **fără** `role="alert"` (raport.html:33; la fel `eroare-ora`, raport.html:40). Pe planificator și autentificare
  erorile au `role="alert"`. Cu o singură plecare în listă (cazul capturat: „16:51 · acum 1 min”), utilizatorul tot
  trebuie s-o bifeze, altfel primește eroare. Ajutorul e „Abaterea = ora reală − ora din orar; pozitiv înseamnă
  întârziere.”: o formulă, nu o instrucțiune.
- **Severitate:** mic (prevenirea erorilor, Nielsen #5).
- **Soluție propusă:** `role="alert"` pe cele două erori; plecarea preselectată când e singura; ajutorul „Scrie ora la
  care a venit autobuzul. Nu știi exact? Pune ora aproximativă.”. → **QW7, QW8, QW9**
- **Cost:** 4 linii HTML, 1 fișier.

### P7 — Pagina de stație e foarte lungă și greu de scanat
- **Ecran:** stație, 360 și 1280.
- **Captură:** `statie-trecute.light.360.png` (5921 px), `statie-logat.light.360.png` (7311 px), `statie-gara.light.1280.png`.
- **Dovadă:** 24 de carduri × 190–236 px (246–292 px logat, din cauza butonului „Raportează o abatere” de pe fiecare
  card). Pe desktop, conținutul cardului stă în jumătatea stângă a coloanei de 720 px, iar dreapta rămâne goală.
  Countdown-ul și la plecări îndepărtate („în 5 h 8 min”, „în 6 h 49 min”) e zgomot. Aplicațiile de referință arată
  un rând de 56–72 px pe linie: eticheta, capătul, minutele mari și apoi următoarele ore.
- **Severitate:** mare.
- **Soluție propusă:** varianta „rând” pe mobil (eticheta + sensul pe stânga, minutele mari pe dreapta, orele 2 și 3
  pe un rând sub sens), cu butonul de raport mutat într-un meniu sau în zona „Trebuiau să treacă”. Countdown doar sub
  60 de minute, ora simplă după aceea.
- **Cost:** ~40 linii CSS + ~20 HTML, 2–3 fișiere. **Atinge D-078** (structura și ierarhia cardului) și **D-028**
  (butonul pe fiecare grup) → „După susținere”.

### P8 — Harta: 512 puncte identice care se suprapun; „Aproape de mine” arată ca o acțiune secundară
- **Ecran:** hartă („/” pentru vizitator).
- **Captură:** `harta-vizitator.light.360.png`, `harta-aproape.dark.360.png`, `harta-incarcare.light.360.png`.
- **Dovadă:** la zoom 13 punctele formează pete negre în centru. Nu poți ținti o stație fără zoom. Pentru vizitatorul
  aflat într-o stație, acțiunea principală e „Aproape de mine”, dar butonul are stilul secundar (`.btn`). Lista
  „Cele mai apropiate stații” arată doar numele și distanța, fără următoarea plecare. La încărcare, harta rămâne o
  suprafață goală până vin datele; textul „Se încarcă stațiile…” e doar în panou.
- **Severitate:** mare (pentru vizitator e primul ecran).
- **Soluție propusă:** „Aproape de mine” cu stilul primar → **QW10**. Gruparea punctelor la zoom mic (plugin nou =
  dependență nouă) și următoarea plecare în lista „aproape” (API) → „După susținere”.
- **Cost:** QW10, 1 atribut. Restul: dependență + JS (~40 linii).

### P9 — Textele din feed: MAJUSCULE fără diacritice lângă nume corecte; stații duplicate „1 / 2”
- **Ecran:** stație, Acasă, planificator, admin.
- **Captură:** `ecran1-statie-gara.light.360.png` („→ PIATA CIBIN” lângă stația „Piața Cibin 1”), `acasa-desfacut.light.360.png` („GUSTERITA”, „TIGLARI - CARTIERUL TINERETULUI”), `planificator-rezultat.light.360.png`.
- **Dovadă:** `trip_headsign` din feed e în majuscule și fără diacritice, iar `stop_name` are diacritice. Pe același
  card apar „PIATA CIBIN” și „Piața Cibin 1”. Majusculele lungi se rup pe 3–4 rânduri la 360 px. În lista
  planificatorului apar perechi ca „Autogarii 2” și „Autogării 1”, sau „Alimentara Gușterița␣␣1” cu două spații.
- **Severitate:** mare pentru percepția de calitate, mic pentru funcție.
- **Soluție propusă:** capătul afișat să fie numele stației de capăt din `stops.txt`, când se potrivește; altfel un
  „title case” românesc pe server. În lista de stații din planificator, spațiile multiple să fie normalizate. E o
  regulă de date (DATA.md), deci o întrebare Q-, apoi un PROPOSAL → „După susținere”.
- **Cost:** backend, ~30 linii Java + teste.

### P10 — Planificatorul: lipsesc durata totală și inversarea A ↔ B; câmpurile dezactivate ocupă loc
- **Ecran:** planificator.
- **Captură:** `planificator-gol.light.360.png`, `planificator-rezultat.light.360.png`, `planificator-eroare.light.360.png`.
- **Dovadă:** itinerariul arată „17:11 → 17:32”, dar nu „21 min”, iar durata e primul lucru comparat în aplicațiile
  de referință. Lipsește butonul ⇅ între „De la” și „Până la”. La „Acum”, data și ora rămân vizibile, dar
  dezactivate (2 × 44 px). În Chromium cu limba sistemului engleză apar „12/01/2026” și „04:49 PM”; formatul
  câmpurilor native urmează limba sistemului, nu `lang="ro"`, deci pe un telefon românesc va fi corect.
- **Severitate:** mic.
- **Soluție propusă:** durata calculată pe server, butonul de inversare, câmpurile ascunse la „Acum”. Ultimul
  schimbă mock-ul aprobat și D-065 („data și ora dezactivate la Acum, ca în mock”) → „După susținere”.
- **Cost:** ~10 linii Java/HTML pentru durată, ~10 pentru inversare.

### P11 — Microcopy: termeni amestecați, text vag, mesaje dublate
- **Ecran:** stație, autentificare, înregistrare, „Trebuiau să treacă”.
- **Captură:** `ecran1-statie-gara.light.360.png`, `autentificare.light.360.png`, `inregistrare-eroare.light.360.png`.
- **Dovadă:**
  - Stația spune „ca să raportezi **întârzieri**” (statie.html:37), iar autentificarea și înregistrarea spun
    „raportezi **abateri**”. CONTEXT.md trece „întârziere (ca termen general)” la _Avoid_.
  - „poate întârzia” (zona trecute, fără rapoarte) nu spune nimic acționabil.
  - La înregistrare apar și ajutorul „Cel puțin 8 caractere.”, și eroarea „Parola trebuie să aibă cel puțin 8
    caractere.”, una sub alta.
  - Pe admin (live): „Fără import · niciun import de la pornirea aplicației”, deși orarul e servit. Arată ca o
    eroare, dar e doar o repornire (`admin-live.light.360.png`).
- **Severitate:** mic.
- **Soluție propusă:** text unificat → **QW11**; ajutorul ascuns când există eroare → **QW12**. „poate întârzia” și
  textul de admin vin din Java → „După susținere”.
- **Cost:** 1 linie HTML + 2 linii CSS.

### P12 — Starea „Nicio plecare azi sau mâine” nu oferă un pas următor
- **Ecran:** stație fără plecări.
- **Captură:** `statie-gol.light.360.png`.
- **Dovadă:** „După orarul Tursib, nicio linie nu mai pleacă de aici azi sau mâine.” Nu există niciun link, deși
  DESIGN.md → „States” cere ca o stare goală să ofere următoarea acțiune. Pe Acasă și pe pagina 404 regula e respectată.
- **Severitate:** mic.
- **Soluție propusă:** linkul „Vezi stațiile din jur pe hartă” spre `/harta?statie=<id>`. → **QW13**
- **Cost:** 1 linie HTML.

### P13 — Zona „Trebuiau să treacă” ocupă mult pe mobil
- **Ecran:** stație, Acasă desfăcută.
- **Captură:** `ecran1-statie-trecute.light.360.png`.
- **Dovadă:** fiecare rând are 3 rânduri de text la 16 px („16:47 · trebuia acum 6 min · de obicei la timp (1
  raport)”), deci zona are 271 px cu doar 2 rânduri vizibile.
- **Severitate:** mic (contribuie la P1).
- **Soluție propusă:** textul rândului la `--text-sm`, ca în restul notelor secundare. D-073 cere „rând compact”,
  deci regula rămâne respectată. → **QW14**
  *Corectură:* D-073 cere explicit rândurile „la `--text-md`”, deci QW14 schimbă o decizie aprobată (propunere).
  **Respins** de autor (2026-12-01): +16 px nu aduc prima plecare în primul ecran; vezi P1, după susținere.
- **Cost:** 1 linie CSS.

### P14 — Aspect „șablon”: totul are aceeași greutate vizuală
- **Ecran:** toate.
- **Captură:** `statie-gara.light.1280.png`, `admin-live.light.360.png`, `autentificare.light.1280.png`.
- **Dovadă:** fiecare bloc e `--color-surface` + `--radius-md` + `--shadow-card` + același padding: plecările, forma de
  login, blocurile de admin, starea goală, eroarea 404. Fontul e cel de sistem, iar titlurile sunt la 32 px / 700 pe
  desktop, pe toate paginile. Nimic nu spune „Sibiu” sau „stație”. Ce e uman și specific: logo-ul cu autobuzul,
  eticheta colorată a liniei, ora monospace ca pe panou. Asta merită dezvoltat.
- **Severitate:** cosmetic.
- **Soluție propusă:** după susținere, un singur element-semnătură (de exemplu antetul stației ca un panou de stație:
  fundal închis, numele în alb, ora curentă mare) și carduri fără umbră pe paginile care nu sunt de plecări
  (formulare, admin).
- **Cost:** ~30 linii CSS. Atinge D-042 (umbre pe carduri), deci intră la „După susținere”.

### P15 — Antetul pe mobil: linkurile tăiate nu arată că se poate derula
- **Ecran:** admin (logat ca admin), 360.
- **Captură:** `admin-live.light.360.png` (din „Acasă” se vede doar „să”).
- **Severitate:** cosmetic.
- **Soluție propusă:** o umbră de margine (mask) la capătul rândului. Comportamentul antetului a fost cerut de autor
  pe 2026-11-30 (registry), deci intră la „După susținere”.

## QUICK WINS

Doar CSS / HTML / text, sub ~30 de linii fiecare, fără dependențe, backend, schemă sau funcții noi. Niciunul nu
schimbă D-071 (eticheta), D-076 (care a înlocuit D-075; bara orei curente rămâne) sau D-078 (cardul), nici alte
decizii aprobate. Numerele de linie sunt de la commitul `d95170a`.

**Stare (2026-12-01):** autorul a ales QW1, QW2, QW5, QW7 și QW14. QW1, QW2, QW5 și QW7 sunt făcute (D-080,
`UxQuickWinsUiTest`). **QW14 e respins** (autor, 2026-12-01): contrazice D-073 („la `--text-md`”), iar câștigul
măsurat e de doar 16 px la 360 × 780 (866 → 850 la Casa Armatei, 888 → 872 la Gară); prima plecare rămâne oricum
sub primul ecran, deci nu merită amendarea D-073 azi. Soluția reală e reorganizarea primului ecran din stație (P1),
după susținere. Restul quick win-urilor rămân pentru după susținere.

| # | Ce | Unde | Impact | Cost | Rezolvă |
|---|---|---|---|---|---|
| QW1 | Nota „Nicio plecare azi sau mâine.” pe rândul ei sub nume: `.fav-cap .nota { grid-column: 1 / -1; }`; în `.fav h2`, `overflow-wrap: anywhere` → `break-word` | `app.css:322`, după `app.css:349` | mare | 2 linii | P2 |
| QW2 | Zoom-ul Leaflet de 44 px și pe touch: selectorului `.leaflet-container .leaflet-bar a` i se adaugă `.leaflet-container.leaflet-touch .leaflet-bar a` (clasa `leaflet-touch` e pe containerul hărții; specificitatea mai mare bate `leaflet.css:324`) | `app.css:226` | mare | 1 linie | P3 |
| QW3 | Link „Sari la conținut” primul în antet (`<a class="sari" href="#continut">`), vizibil doar la `:focus`; `id="continut"` pe `<main>` în cele 10 șabloane de pagină | `fragments/antet.html:11`, `app.css` după `:84`, câte o linie în `statie.html:16`, `acasa.html:16`, `linie.html:13`, `harta.html:14`, `planificator.html:13`, `raport.html:11`, `autentificare.html:12`, `inregistrare.html:11`, `admin.html:9`, `error.html:14` | mediu | ~14 linii | P4 |
| QW4 | Linkurile din antet și „Ieșire” la 44 px înălțime: `min-height: calc(var(--space-7) - var(--space-1)); display: inline-flex; align-items: center; box-sizing: border-box;` | `app.css:45–47`, `:57–59` | mediu | 2 linii | P5 |
| QW5 | „Arată încă N” la 44 px (`min-height` + `display: flex; align-items: center`); „A venit? Raportează” cu `display: inline-block; padding-block: var(--space-2)`; „Înapoi la stația…” (`.alt a`) cu `display: inline-block; padding-block: var(--space-3)` | `app.css:511–514`, `:509`, `:312` | mediu | 4 linii | P5 |
| QW6 | Zona de atingere a etichetei-link mărită fără schimbare vizuală: `a.eticheta { position: relative; } a.eticheta::after { content: ""; position: absolute; inset: calc(-1 * var(--space-2)) 0; }` | `app.css:360` | mic | 2 linii | P5 |
| QW7 | `role="alert"` pe `#eroare-plecare` și `#eroare-ora` | `raport.html:33`, `:40` | mediu | 2 linii | P6 |
| QW8 | Plecarea preselectată când e singura: `th:checked="${p.key == ales or #lists.size(plecari) == 1}"` | `raport.html:31` | mediu | 1 linie | P6 |
| QW9 | Ajutorul de la ora reală: „Scrie ora la care a venit autobuzul. Dacă nu știi exact, pune ora aproximativă.” în locul formulei | `raport.html:39` | mic | 1 linie | P6 |
| QW10 | „Aproape de mine” cu stilul primar (`class="btn btn-primar"`) | `harta.html:21` | mediu | 1 linie | P8 |
| QW11 | Termenul din CONTEXT.md: „…ca să salvezi stația sau să raportezi abateri.” | `statie.html:37` | mic | 1 linie | P11 |
| QW12 | Ajutorul ascuns când eroarea câmpului e vizibilă: `.ajutor:has(~ .eroare-camp:not([hidden])) { display: none; }` | după `app.css:302` | mic | 1 linie | P11 |
| QW13 | Pasul următor în starea goală a stației: `<a class="btn" th:href="@{/harta(statie=${stopId})}">Vezi stațiile din jur pe hartă</a>` | `statie.html:47` | mic | 1 linie | P12 |
| QW14 (respins) | Rândurile din „Trebuiau să treacă” la `--text-sm` (de la `--text-md`) | `app.css:506` | mediu | 1 linie | P13, P1 (parțial) |

Ordinea recomandată: QW1, QW2, QW14, QW10, QW7 + QW8, apoi restul. Pentru QW1 și QW2 merită câte o aserțiune în
`AcasaUiTest` / `HartaUiTest` (lățimea numelui favoritei ≥ 120 px; butonul de zoom ≥ 44 px la `hasTouch`). Pentru
QW3–QW6, screenshot-urile din `ScreenshotUiTest` se schimbă puțin (antetul crește cu 8 px).

## După susținere

Aici sunt propunerile care schimbă o decizie aprobată, un mock aprobat sau care cer backend sau dependențe. Fiecare
are nevoie de `/plan` și, unde e cazul, de un PROPOSAL.

1. **Primul ecran al stației** (P1): prima plecare viitoare imediat sub titlu; „Trebuiau să treacă” strânsă la un rând;
   harta mică după plecări. Schimbă D-073 și mock-ul `DS-autobuze-statie`.
2. **Cardul ca rând compact pe mobil** și countdown doar sub 60 de minute (P7). Schimbă D-078 (structura cardului) și
   D-028 (butonul de raport pe fiecare grup).
3. **Gruparea punctelor pe hartă la zoom mic** și **următoarea plecare în lista „aproape”** (P8). Prima e o dependență
   nouă (D-001 / D-053), a doua schimbă contractul API (C-003).
4. **Capătul afișat din numele stației de capăt sau în „title case” românesc**; spațiile duble normalizate (P9). E o
   regulă de date (DATA.md, D-051).
5. **Planificator:** durata totală, butonul ⇅, câmpurile de dată și oră ascunse la „Acum” (P10). Atinge D-065 și
   mock-ul.
6. **Textele din Java:** „poate întârzia” → „fără rapoarte încă”; starea importului de pe admin după o repornire →
   „Orarul activ: versiunea N (importat pe …)” (P11).
7. **Element-semnătură vizual** și carduri fără umbră pe paginile care nu sunt de plecări (P14). Atinge D-042.
8. **Indiciul de derulare** în antetul de pe mobil (P15). Atinge cerința autorului din 2026-11-30 pentru antet.
9. **Starea de încărcare a hărții**: un schelet sau un mesaj peste hartă, nu doar în panou (P8). E JS, puțin, dar
   schimbă mock-ul hărții.

## Metodă

- **Aplicația:** Docker Compose local (`http://localhost:8080`, feed-ul Tursib importat, marți 1.12.2026, 16:48–17:00,
  sărbătoare legală). `/admin` e capturat de pe live (`https://autobuze.onrender.com`), cu contul de demo din
  SUBMISSION.md, doar cu citire, pentru că instanța locală nu are cont de admin configurat.
- **Unelte:** Playwright pentru Node (instalat doar în folderul de lucru, nu în repo), Chromium headless (revizia
  1248 din `~/.cache/ms-playwright`), `deviceScaleFactor` 1, `locale` ro-RO, fusul orar Europe/Bucharest, `hasTouch`
  la 360 px.
- **Capturi:** 360 × 780 și 1280 × 900, light și dark (`colorScheme`), full page, pentru: hartă (vizitator, căutare,
  căutare fără rezultat, „aproape de mine” cu geolocația pe centrul Sibiului, popup-ul stației, încărcare cu API-ul
  întârziat 4 s, geolocație refuzată), stație (Gară, Casa Armatei cu 8–9 plecări trecute, IFM-Bilstein Sosire fără
  plecări, logat, fără JS), linie 19 (plus tab-ul Sâmbătă), planificator (gol, cu rezultat Turnișor → Piața Cibin 1,
  fără itinerariu, eroare de validare), autentificare (goală, câmpuri goale, date greșite, „Contul a fost creat”),
  înregistrare (goală, parolă prea scurtă, respinsă de server), Acasă (fără favorite, cu 3 favorite, desfăcută),
  raport (formular, eroare „Alege o plecare din listă.”, fără plecări), 404, admin. În plus, primul ecran
  (`ecran1-*.png`) și focusul de la tastatură (`focus-*-tabN.light.png`).
- **Măsurători, în pagină:** dimensiunile tuturor elementelor interactive vizibile (linkurile inline din text sunt
  excluse, ca în WCAG 2.5.8); contrastul fiecărui nod de text, cu fundalul compus din strămoși (inclusiv
  `color-mix`), după formula WCAG 2; reperele (`h1`, `main`, `nav`, link de salt, scroll orizontal); ordinea de
  focus și stilul `outline` la fiecare apăsare de Tab; poziția primei plecări viitoare față de primul ecran.
- **Date create:** un cont de unică folosință `ui-uxreview-…@example.test` cu 3 favorite în baza locală (ca în testele
  UI, care creează conturi `ui-…`). Niciun raport de abatere nu a fost salvat: singurul formular trimis a fost
  respins de validare.
- **Unde sunt capturile:** cele 28 citate în raport sunt în `docs/design/ux-review/` (PNG optimizat cu paletă,
  1,4 MB în total). Celelalte 120 de capturi, scripturile și datele brute au fost temporare (scratchpad-ul sesiunii)
  și nu mai sunt păstrate.