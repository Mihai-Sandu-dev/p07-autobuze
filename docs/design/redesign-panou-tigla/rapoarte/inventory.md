# Staționar: inventarul ecranelor și stărilor UI (starea la commit fa02a2e)

Surse citite: `src/main/resources/templates/*.html` + `fragments/*`, `static/js/*.js`, `static/css/app.css` + `tokens.css`,
controllerele din `src/main/java/ro/autobuze/web/`, textele din `schedule/*` și `security/AppUsers.java`, `SecurityConfig.java`,
`docs/design/registry.yaml`, `DESIGN.md`, `CONTEXT.md`, capturile din `docs/design/screens/` și `docs/design/ux-review/`,
`docs/design/brand/*.png`, plus `routes.txt` din feed-ul public Tursib (descărcat 2026-12-09, pentru culorile liniilor).

Convenții: textul dintre „…” sau din blocurile de cod e **verbatim** (cu diacritice). `{x}` = valoare venită de pe server.
`[NESIGUR]` = nu am putut confirma 100% din cod sau din capturi.

Codul are prioritate față de mock-uri: mock-urile din `docs/design/mocks/` au și stări care nu au fost construite (de ex.
„Se caută” / „Eroare” din mock-ul planificatorului, eliminate prin D-065). Inventarul de mai jos descrie doar ce există în cod.

---

## 0. Fundația vizuală de azi (ca reper, nu ca țintă)

### Tokens (`tokens.css`, copia DESIGN.md → Tokens)
| Token | Light | Dark |
|---|---|---|
| `--color-bg` | #f3f8fc | #111a23 |
| `--color-surface` | #e4eef6 | #1a2734 |
| `--color-text` | #13212d | #e6eef5 |
| `--color-text-muted` | #4c5d6c | #a6b6c4 |
| `--color-border` | #748797 | #5f7385 |
| `--color-divider` | #d2e0eb | #263646 |
| `--color-past` | #e3e5e8 | #24282d |
| `--color-accent` | #0f62a8 | #7cbcf5 |
| `--color-on-accent` | #ffffff | #06213a |
| `--color-danger` | #b42318 | #ff8a80 |
| `--color-success` | #1a7340 | #6fd49a |
| `--color-warning` | #8a5a00 | #f0c062 |
| `--filter-tiles` | none | `invert(1) hue-rotate(180deg) brightness(0.9) contrast(0.9)` (tile-urile OSM devin întunecate) |

Fonturi: doar ale sistemului (`system-ui…` și `ui-monospace…`, cu `tabular-nums`). Fără fonturi descărcate.
Tipografie: xs 12/16, sm 14/20, md 16/24, lg 20/28, xl 24/32, 2xl 32/40, time 28/32 (mono 700), time-sm 20/28 (mono 700).
Spațieri 4/8/12/16/24/32/48. Raze 4 / 8 / 999 (pastilă). Lățimi: pagina max 720 px, formularul max 440 px, panoul hărții 336 px.
Breakpoint-uri folosite în CSS: 600 px (mobil → tabletă/desktop) și 700 px (antet pe două rânduri; tab-urile orarului).
Umbre: card / card-hover / buton / buton-hover (valori în DESIGN.md); butoanele și cardurile-link urcă 1 px la hover.
`h1`: 24/32 600 pe mobil, 32/40 700 de la 600 px.

### Iconițe (sprite SVG inline, contur 2 px, `stroke-linecap: round`; fiecare pagină își declară doar ce folosește)
| ID | Ce desenează | Unde |
|---|---|---|
| `i-bus` | autobuz din față (dreptunghi rotunjit, fereastră, roți) | antet (declarat), titlul paginii de stație |
| `i-luna` | lună | butonul de temă (în light) |
| `i-soare` | soare cu raze | butonul de temă (în dark) |
| `i-ceas` | ceas | rândul de dată „acum HH:MM”, „în X min” la plecarea principală |
| `i-sageata` | săgeată → | înaintea capătului / sensului |
| `i-stea` | stea | favorite (Acasă, butonul de pe stație) |
| `i-ok` | cerc cu bifă | mesaje de succes |
| `i-alerta` | cerc cu „!” | alerte de eroare în formulare |
| `i-harta` | hartă împăturită | butonul „Vezi pe hartă” |
| `i-jos` | chevron ˅ | desfacerea favoritei / sensului (se rotește 180° când e deschis) |
| `i-locatie` | țintă (cerc + cruce) | „Aproape de mine”, rândurile din lista „Cele mai apropiate stații” |
| `i-pin` | pin de hartă | rândurile din rezultatele căutării, titlul cardului stației alese |
| `i-x` | X | închide cardul stației alese pe hartă |
| `i-transfer` | două săgeți opuse ↓↑ | rândul de transfer din planificator |

---

## 1. Brand și logo

| Fișier | Ce arată |
|---|---|
| `docs/design/brand/logoStationar.png` | Logo orizontal: pătrat galben-auriu cu colțuri foarte rotunjite (stil iconiță de aplicație, cu reflex lucios sus-stânga) cu un autobuz galben văzut din față (parbriz albastru-deschis, bară neagră de destinație deasupra, faruri albe, oglinzi negre, umbră portocalie sub roți); în dreapta, cuvântul „Staționar” într-un sans-serif geometric foarte gros, negru (#13…-ish), cu virgula de la „ț”. Fundal alb. |
| `docs/design/brand/logoStationarHero.png` | Doar pătratul galben cu autobuzul, decupat strâns, fără text. |
| `docs/design/brand/stationarIconRounded.png` | Același pătrat cu autobuzul, mai mic, centrat pe o pânză pătrată transparentă/albă cu margine largă (sursa favicon-ului și a iconițelor PWA, D-081). |

În aplicație: `static/img/logo-64.png` (afișat 32×32 în antet), `favicon.ico`, `img/favicon-32.png`, `img/apple-touch-icon.png`,
`img/icon-192.png`, `img/icon-512.png`. `manifest.webmanifest`: name „Staționar — când vine autobuzul?”, short_name „Staționar”,
`display: standalone`, `background_color` și `theme_color` #f3f8fc. `<meta name="theme-color">`: #f3f8fc (light) / #111a23 (dark),
suprascris de butonul de temă.

Titlul tab-ului (`<title>`): implicit „Staționar — când vine autobuzul?”; celelalte pagini: „{Pagina} · Staționar — când vine autobuzul?”
(vezi fiecare ecran).

---

## 2. Componente comune

### 2.1 Antetul (`fragments/antet.html`, DS-autobuze-antet)
Structura, stânga → dreapta:
1. Link spre `/` (clasa `brand`): logo 32×32 + textul **„Staționar”** (700, culoarea textului).
2. `<nav aria-label="Navigare principală">` cu linkurile de mai jos.
3. Butonul de temă (vezi 2.3), la dreapta.

Linkuri pe rol (ordinea exactă din HTML):
| Rol | Linkuri |
|---|---|
| Vizitator | „Hartă” · „Planificator” · „Autentificare” (→ `/autentificare?inapoi={pagina curentă}`) |
| Utilizator logat (USER) | „Acasă” · „Hartă” · „Planificator” · „Ieșire” |
| ADMIN (logat) | „Acasă” · „Hartă” · „Planificator” · „Admin” · „Ieșire” |

- „Ieșire” e un buton într-un formular POST `/iesire` (apoi redirect la `/`), arătat ca un link, cu **textul în `--color-danger`** (roșu).
- Secțiunea curentă = **pastilă**: fundal `--color-surface`, contur 1 px `--color-border`, text 600, colțuri 999.
  `aria-current="page"` pe pagina exactă; `"true"` pe secțiunea părinte:
  - stație, linie, raport → „Hartă” marcat;
  - înregistrare → „Autentificare” marcat;
  - acasa → „Acasă”; harta → „Hartă”; planificator → „Planificator”; admin → „Admin”; autentificare → „Autentificare”.
  - Pagina de eroare: niciun link marcat; linkul „Autentificare” nu are `inapoi`.
- **Mobil (< 700 px):** două rânduri: rândul 1 = logo + nume (stânga) și butonul de temă (dreapta); rândul 2 = toate linkurile
  pe un singur rând care se derulează orizontal dacă nu încape (vezi captura admin la 360 px, unde „Acasă” e tăiat la stânga
  ca „…să”), cu linkul curent derulat în vedere. **Desktop:** un singur rând, nav-ul aliniat la dreapta lângă butonul de temă.
- Linie despărțitoare jos (`--color-divider`).
- [NESIGUR] În captura `DS-autobuze-admin.light.360.png`, „Admin” apare subliniat, nu ca pastilă; probabil o captură mai veche
  decât pastila (2026-11-30). Codul de azi pune pastila.

### 2.2 Subsolul (`fragments/subsol.html`, DS-autobuze-subsol)
Un singur rând centrat, text 12 px `--color-text-muted`, linie deasupra:
```
Date de transport: Tursib S.A. · Aplicație neoficială. Nu este afiliată cu Tursib S.A.
```
Pe 360 px se rupe pe două rânduri. Apare pe toate paginile.

### 2.3 Butonul de temă (`tema.js`, D-039)
- Buton 44×44, doar iconiță, `aria-label="Temă întunecată"`, `title="Temă întunecată"`, `aria-pressed`.
- În light arată **luna**; în dark (`aria-pressed="true"`) arată **soarele**.
- Implicit tema urmează sistemul (`prefers-color-scheme`). Un click comută light ↔ dark, salvează alegerea în `localStorage["tema"]`
  și schimbă `meta theme-color` (#111a23 / #f3f8fc). Alegerea salvată se aplică din `<head>`, fără clipire.
- Hover: fundal `--color-surface`.

### 2.4 Eticheta liniei („eticheta”, DS-autobuze-eticheta-linie, D-071)
- Pastilă (raza 999), text 700 16 px, padding orizontal 12 px, lățime minimă 24 px, centrat. Pe pagina de linie, în titlu, e la 20 px.
- **Light:** fundal = `route_color` din feed; text alb dacă albul are contrast ≥ 4,5:1 pe fundal, altfel negru (`route_text_color` din feed e ignorat).
- **Dark:** fundal = `route_color` amestecat 40% cu #1a2734 (scade cu câte 5 puncte până când albul are ≥ 4,5:1); text mereu alb.
- Linie fără culoare (#FFFFFF): fundal alb + contur `--color-border` (clasa `fara-culoare`).
- E **link** spre `/linie/{nr}` (`aria-label="Linia {nr}, pagina liniei"`) pe stație, în „Trebuiau să treacă” și în planificator;
  e doar `<span>` (nu link) pe Acasă (rândul strâns și lista desfăcută), în titlul paginii de linie și în capul raportului.

**Culorile liniilor** (din `routes.txt` al feed-ului Tursib public, descărcat 2026-12-09; textul light și fundalul dark sunt calculate
cu regula din `LineColors.java`; se potrivesc cu capturile, de ex. linia 2 verde aprins cu text negru, 5 albastru cu text alb):

| Linie | `route_long_name` | route_color | Text light (calculat) | Fundal dark (calculat) |
|---|---|---|---|---|
| 1 | Calea Dumbrăvii - Hornbach | #FF2E2E | #000000 | #762A32 |
| 2 | Zona Industrială Est - Piața Cibin | #00FF40 | #000000 | #107D39 |
| 3 | Linia Verde | #00B700 | #000000 | #10611F |
| 5 | Valea Aurie - Gară | #0000FF | #FFFFFF | #101785 |
| 7 | Viile Sibiului – A. Șaguna | #8080FF | #000000 | #434B85 |
| 8 | Zăvoi - Sembraz | #5B865C | #000000 | #344D44 |
| 9 | Ceferiștilor – Piața Cibin | #FF0080 | #000000 | #761752 |
| 10 | Turnișor - Gușterița | #88FF11 | #000000 | #467D26 |
| 11 | Cartierul Primaverii - AUMOVIO | #BA71CC | #000000 | #5A4571 |
| 12 | Dedeman - Sembraz | #FB5200 | #000000 | #74381F |
| 13 | Gară - Muzeul Astra | #FF97FF | #000000 | #765485 |
| 14 | Valea Aurie - Cartier Reșița | #EBC630 | #000000 | #6E6732 |
| 15 | Valea Aurie - Shopping City - Gară | #9C4E4E | #FFFFFF | #4E373E |
| 16 | Valea Aurie - Cartierul Tineretului | #5BA6E3 | #000000 | #345A7A |
| 17 | Ștrand II - Cartier Reșița | #188363 | #FFFFFF | #194C47 |
| 18 | Gară - Țiglari - Cartierul Tineretului | #8000FF | #FFFFFF | #431785 |
| 19 | Gară - Cartier Magnolia - Marquardt | #3E3EFF | #FFFFFF | #283085 |
| 20 | Tractorului - Shopping City | #FF8040 | #000000 | #764B39 |
| 21 | Aeroport - Gară | #008000 | #FFFFFF | #104B1F |
| 22 | Sibiu - Păltiniș | #008040 | #FFFFFF | #104B39 |
| 24 | Marquardt – A. Șaguna | #408080 | #FFFFFF | #294B52 |
| E1 | Magnolia - Șc. Regina Maria - Col. O. Goga | #FFF586 | #000000 | #767955 |
| E2 | … | #9FDBFF | #000000 | #4F6F85 |
| E3 | … | #EF0073 | #000000 | #6F174D |
| E4 | Gușterița - Col. O. Goga - Șc. Regina Maria | #8D85B7 | #000000 | #484D68 |
| E5 | … | #B1CCB9 | #000000 | #566969 |
| E6 | … | #B1CC00 | #000000 | #56691F |
| E7 | … | #008BE3 | #000000 | #104F7A |
| E8 | … | #128343 | #FFFFFF | #174C3A |
| 111, 113, 115, 117, 213, 215 | (linii de noapte/metropolitane) | #808080 | #000000 | #434B52 |
| 112, 114, 116, 118, 217, 500 | … | #000000 | #FFFFFF | #10171F |
| 211, 214, 561 | … | #C0C0C0 | #000000 | #5C646C |
| (fără culoare) | | #FFFFFF + contur | #000000 | #6A737B |

Feed-ul are și liniile metropolitane 510–582 (alte culori; lista completă în `routes.txt`). [NESIGUR] Feed-ul din momentul capturilor
poate diferi puțin de cel descărcat azi; nicio diferență vizibilă în capturile pe care le-am văzut.

### 2.5 Cardul de plecări al unei linii + capăt („grup”, DS-autobuze-rand-plecare; pe pagina de stație)
`<section class="grup" aria-label="Linia {nr} spre {capăt}">`, fundal plat = 5% culoarea liniei peste `--color-surface` (4% în dark),
raza 8, umbra card, **fără bandă colorată** (D-078). De sus în jos:
1. **Capul**: eticheta liniei (link) + `→` + **capătul** (600, majuscule așa cum vin din feed, de ex. „TIGLARI - CARTIERUL TINERETULUI”).
   Pentru cititoare: „spre ”. Sub capăt, mic și estompat, doar dacă grupul are 1–2 plecări:
   - „doar o plecare azi și mâine”
   - „doar {n} plecări azi și mâine” (n = 2)
2. **Plecarea principală** (`.urmatoarea`): ora mare, mono 28/32 700 (de ex. „17:05”); dedesubt, cu iconița ceas, 600 în culoarea textului:
   - „acum” (sub un minut), „în {m} min”, „în {h} h”, „în {h} h {m} min”;
   - **sau**, dacă e mâine: în loc de ceas + text, **chip-ul „mâine”** (pastilă cu contur, text 600 12 px în `--color-warning`).
3. **Plecările 2 și 3** (`<ul aria-label="Plecările următoare">`), pe 2 coloane egale: ora mono 16 px 400 estompată + sub ea
   „în X min” estompat sau chip-ul „mâine”. Lipsesc dacă grupul are o singură plecare.
4. Doar pentru utilizatorul logat: buton secundar **„Raportează o abatere”** (aria-label „Raportează o abatere pentru linia {nr} spre {capăt}”),
   link spre `/raport?statie=…&linie=…&capat=…`.

Pe server se calculează max 3 plecări pe grup (azi și mâine).

### 2.6 „Trebuiau să treacă” (`fragments/trecute.html`, DS-autobuze-trecute, D-073)
Apare doar dacă există cel puțin o plecare de acum 1–15 minute. Un singur chenar gri (`--color-past`), raza 8, fără umbră, text estompat.
- Titlu: **„Trebuiau să treacă ({N})”** (N = numărul de grupuri linie + capăt).
- Rânduri (cel mai recent primul), separate de linii `--color-divider`. Fiecare rând:
  - eticheta liniei (link) + `→` + capătul (600);
  - dedesubt: „{HH:MM} · trebuia acum {m} min · {text obișnuit}”, unde textul obișnuit e unul din:
    - „poate întârzia” (fără rapoarte)
    - „de obicei la timp ({n} raport/rapoarte)”
    - „de obicei +{m} min la ora asta ({n} rapoarte)” (sau „−{m}”)
    - pluralul: „1 raport”, „4 rapoarte”, „20 de rapoarte”, „101 rapoarte”;
  - doar logat: link **„A venit? Raportează”** (în accent), spre formularul de raport.
- Primele 2 rânduri vizibile; restul într-un `<details>` strâns. Summary (accent, 600, 14 px): **„Arată încă {N−2}”**; deschis:
  **„Arată mai puțin”** (textul se schimbă din CSS, fără JS).
- Se folosește pe pagina de stație (deasupra comutatorului de ordine) și în lista desfăcută a unei favorite de pe Acasă.

Exemple reale din capturi: „Trebuiau să treacă (5)” la Gară: „2 → PIATA CIBIN / 17:00 · trebuia acum 4 min · poate întârzia”,
„5 → VALEA AURIE / 17:00 · trebuia acum 4 min · poate întârzia”, „Arată încă 3”. La Casa Armatei: „(8)”, „111 → CALEA DUMBRAVII /
16:51 · trebuia acum 2 min · poate întârzia”, „10 → GUSTERITA / 16:49 · trebuia acum 4 min · poate întârzia”, „Arată încă 6”.
Pe Acasă: „2 → PIATA CIBIN / 16:47 · trebuia acum 4 min · de obicei la timp (1 raport) / A venit? Raportează”.

### 2.7 Harta (Leaflet 1.x din `static/vendor/leaflet`, tile-uri OSM)
Atribuire în colțul dreapta-jos: „© OpenStreetMap contributors” (pe harta mare „OpenStreetMap” e link; pe hărțile mici e text simplu),
pe fundal `--color-bg`. În dark, tile-urile sunt inversate prin filtru (markerele nu). Butoanele de zoom „+” / „−” au 44×44.
Variante:
| Variantă | Unde | Comportament |
|---|---|---|
| Harta mare | `/harta`, `/` vizitator | zoom (butoane, rotiță, touch), tragere; toate stațiile ca puncte |
| Harta mică a stației | sus pe pagina de stație | fixă (fără zoom/tragere), un singur punct mare (raza 12) centrat, zoom 16; toată harta e **link** „Deschide harta mare, centrată pe stația {nume}” → `/harta?statie={id}`; raport 5:2 pe mobil, 3:1 de la 600 px |
| Harta favoritelor | jos pe Acasă | fixă, câte un punct (raza 8) pe favorită, încadrate; link „Deschide harta mare” → `/harta` |
| Harta liniei | sus pe pagina de linie | interactivă (butoane zoom, tragere, touch; **fără rotiță**); `role="region" aria-label="Harta liniei"`; nu e link; 1:1 pe mobil, 2:1 de la 600 px |

Markere: punct stație = cerc umplut cu culoarea textului, contur 2 px în culoarea fundalului (negru pe light, alb pe dark); ținta de click
transparentă 44 px; stația aleasă: raza 12, contur 3; „eu” (locația): cerc gol cu contur gros (4 px) în culoarea textului; pe linie:
traseul în culoarea liniei (5 px) peste un contur în culoarea textului (9 px), al doilea sens punctat (`2 8`); stațiile liniei = cercuri
goale (fundal) cu contur 2,5 px.

---

## 3. Ecranele

### 3.1 Harta: `/harta` (toți) și `/` (vizitator) — DS-autobuze-harta
Titlu tab: „Staționar — când vine autobuzul?”. Antet: „Hartă” marcat.

**Structură.** Mobil: panoul de căutare sus, harta dedesubt (min. 384 px). De la 600 px: panou fix de 336 px în stânga, harta pe tot
restul ecranului (min. 576 px înălțime), fără lățime maximă de pagină.

Panoul (`<section aria-label="Căutare stații">`):
- `h1` **„Stații”**
- Etichetă **„Caută o stație după nume”** + câmp `type=search`, placeholder **„ex. Turnișor”**
- Buton secundar cu iconița țintă: **„Aproape de mine”**
- Zona de rezultate (mesaj sau listă); o regiune `aria-live` ascunsă repetă doar titlul/mesajul.

Harta: `<section aria-label="Harta stațiilor">` + locul cardului stației alese.

**Stări (toate din `harta.js`):**
| Stare | Ce se vede |
|---|---|
| Se încarcă | mesaj gri: „Se încarcă stațiile…” (și fără JS rămâne acest text) |
| Gata, câmp gol | „Scrie numele unei stații sau atinge o stație pe hartă.”; toate stațiile ca puncte, harta încadrată pe ele |
| Căutare cu rezultate | titlu mic estompat „O stație” sau „{n} stații”, apoi listă de rânduri-buton (44 px, despărțite de linii): iconița pin + numele stației; stația aleasă e 600. Max 20 de rânduri; peste: „Scrie mai mult ca să restrângi lista ({n} stații).” |
| Căutare fără rezultat | „Nicio stație nu se potrivește cu „{text}”. Verifică numele sau caut-o pe hartă.” |
| Căutarea ignoră diacriticele și majusculele, „conține” | |
| „Aproape de mine” apăsat | butonul devine dezactivat cu textul „Se caută locația…”; mesaj „Te localizăm…” |
| Aproape — rezultat | titlu „Cele mai apropiate stații”, max 3 rânduri: iconița țintă + nume + distanța la dreapta, mono, rotunjită la 10 m („90 m”, „230 m”, „240 m”); markerul „eu” pe hartă; harta se încadrează pe tine + stații. Exemplu din captură (dark): Zidul Cetății 90 m, Teatru 230 m, Parcul Astra 240 m |
| Aproape — nimic pe 1 km | „Nicio stație pe o rază de 1 km de tine. Caută stația după nume sau mută harta.” |
| Eroare locație: refuzată / fără geolocație (roșu, `role=alert`) | „Nu am acces la locația ta. Permite accesul din setările browserului sau caută stația după nume.” |
| Eroare locație: alta (roșu) | „Nu am putut afla locația ta. Încearcă din nou sau caută stația după nume.” |
| Eroare API „aproape” (roșu) | „Nu am putut încărca stațiile. Verifică conexiunea și încearcă din nou.” |
| Scrisul în câmp | iese din modul „aproape” și revine la căutarea după nume |
| Stație aleasă (click pe punct sau pe rând) | punctul crește; etichetă permanentă cu numele sub punct (fundal bg, 600 12 px); card peste hartă jos (max 336 px, centrat, `role=dialog`, `aria-label="Stația {nume}"`): titlu cu pin + **{numele stației}** (20 px 600), butonul X „Închide” (44 px), buton primar pe toată lățimea **„Vezi plecările”** → `/statie/{id}`. Din listă harta se și centrează pe stație |
| `?statie={stop_id}` | harta pornește la zoom 17 pe stația aceea, deja aleasă (cu card) |
| Orar neimportat (card centrat peste hartă, fundal bg) | h2 „Orarul nu e încă importat” + „Plecările apar după primul import al orarului Tursib. Revino peste câteva minute.”; zona de rezultate se golește |
| Eroare la încărcare (card centrat, titlu roșu, `role=alert`) | h2 „Nu am putut încărca stațiile” + „Verifică conexiunea și încearcă din nou. Dacă nu merge, revino peste câteva minute.” + buton primar „Reîncearcă” |

Capturi: `harta-vizitator.light.360`, `harta-incarcare.light.360`, `harta-aproape.dark.360`, `DS-autobuze-harta.*`. Nu am găsit
nicio captură cu cardul stației alese sau cu lista de căutare după nume [NESIGUR pentru aspectul exact; descris din cod].

### 3.2 Stația: `/statie/{stopId}` (toți) — DS-autobuze-statie
Titlu tab: „Stația {nume} · Staționar — când vine autobuzul?”. Antet: „Hartă” marcat (`true`). 404 → pagina de eroare dacă `stop_id` nu e în feed.
Parametri: `?ordine=linie`, `?limita` (după a 11-a favorită), `?raport=trimis` (după un raport).

De sus în jos:
1. **Harta mică** (link, vezi 2.7).
2. **Capul** (`statie-cap`):
   - `h1`: iconița autobuz (estompată) + **{numele stației}** (fără feed / fără stație: „Stație”). Ex.: „Gară”, „Casa Armatei”, „IFM-Bilstein Sosire”, „Turnișor”.
   - rândul de dată, 14 px, cu iconița ceas: „{Ziua}, {d lună} · {tip de zi} · acum {HH:MM}”, de ex.
     „Marți, 1 decembrie · sărbătoare legală · acum 17:04”. Tipul de zi: „zi lucrătoare”, „sâmbătă”, „duminică” sau „sărbătoare legală”.
   - Rândul de acțiuni:
     - logat, stația nu e favorită: buton „☆ Adaugă la favorite” (`aria-pressed="false"`, POST `/favorite/{id}`);
     - logat, e favorită: buton „★ În favorite” (`aria-pressed="true"`, contur și text în accent, steaua plină; POST `/favorite/{id}/sterge`);
     - toți: buton „Vezi pe hartă” cu iconița hartă → `/harta?statie={id}`; **ascuns sub 600 px** (acolo harta mică e linkul);
     - după `?limita` (logat): casetă cu contur `--color-warning`, `role=alert`: „Ai deja 10 stații favorite. Șterge una ca să adaugi alta.”
   - După `?raport=trimis` (logat): casetă de succes (contur verde, iconița ok): „Raportul a fost trimis.”
   - Vizitator: rând scurt gri: „**Autentifică-te** ca să raportezi întârzieri sau să salvezi stația.” („Autentifică-te” e link spre
     `/autentificare?inapoi=/statie/{id}`).
3. Stări de conținut (card `stare`, fundal surface):
   - Orar neimportat: h2 „Orarul nu e încă importat” + „Plecările apar după primul import al orarului Tursib. Revino peste câteva minute.”
   - Nicio plecare: h2 „Nicio plecare azi sau mâine” + „După orarul Tursib, nicio linie nu mai pleacă de aici azi sau mâine.”
     (captura `statie-gol.light.360`, stația „IFM-Bilstein Sosire”).
4. **„Trebuiau să treacă (N)”** (2.6), dacă există.
5. **Comutatorul de ordine** (`<nav aria-label="Ordinea liniilor">`, două linkuri-pastilă 44 px; cel activ: fundal surface, contur text, 600):
   **„După oră”** (implicit, `/statie/{id}`) | **„După linie”** (`?ordine=linie`, grupurile ordonate după numărul liniei). Fără JS, reîncarcă pagina.
   Lipsește dacă nu e nicio plecare viitoare.
6. **Lista de carduri** (2.5), câte unul pe linie + capăt, gap 12 px. „După oră” = după prima plecare; grupurile cu plecări doar mâine sunt la final.

Mostră reală (Gară, Marți 1 decembrie, sărbătoare legală, acum 17:04; captura `DS-autobuze-statie.light.360`):
| Linie | Capăt | Principală | 2 | 3 |
|---|---|---|---|---|
| 18 | TIGLARI - CARTIERUL TINERETULUI | 17:05 acum | 17:42 în 37 min | 18:10 în 1 h 5 min |
| 21 | AEROPORT | 17:10 în 5 min | 18:50 în 1 h 45 min | 19:50 în 2 h 45 min |
| 2 | PIATA CIBIN | 17:10 în 5 min | 17:17 în 12 min | 17:31 în 26 min |
| 5 | VALEA AURIE | 17:10 în 5 min | 17:20 în 15 min | 17:40 în 35 min |
| 13 | MUZEUL ASTRA - CISNADIE | 17:15 în 10 min | 18:15 în 1 h 10 min | 19:25 în 2 h 20 min |
| 3 | SALA TRANSILVANIA | 17:15 în 10 min | 17:30 în 25 min | 17:45 în 40 min |
| 19 | CARTIER MAGNOLIA - MARQUARDT - OCNA SIBIULUI | 17:20 în 15 min | 19:30 în 2 h 25 min | 21:00 în 3 h 55 min |
| 15 | SHOPPING CITY - VALEA AURIE | 17:25 în 20 min | 17:55 în 50 min | 18:25 în 1 h 20 min |
| 13 | MUZEUL ASTRA | 17:40 în 35 min | 18:00 în 55 min | 18:40 în 1 h 35 min |
| 19 | CARTIER MAGNOLIA - MARQUARDT | 18:00 în 55 min | 18:30 în 1 h 25 min | 19:00 în 1 h 55 min |
| 19 | LYON - MONACO - MARQUARDT | 21:35 în 4 h 30 min | 14:00 mâine | 21:35 mâine |
| 19 | LYON - MONACO - MARQUARDT - OCNA SIBIULUI | 22:00 în 4 h 55 min | 05:30 mâine | 06:00 mâine |
| 22 | PALTINIS | 07:00 mâine | 11:00 mâine | 16:00 mâine |
| E4 | COL. O. GOGA - SC. REGINA MARIA („doar 2 plecări azi și mâine”) | 07:25 mâine | 11:25 mâine | — |
| E4 | GUSTERITA („doar o plecare azi și mâine”) | 12:14 mâine | — | — |

Alte nume de stații reale văzute: Casa Armatei, Turnișor, Piața Cibin 3, Metro, Teatru, Zidul Cetății, Parcul Astra, A. Șaguna, Ambient 1,
Poliție, IFM-Bilstein Sosire. Capete reale: CALEA DUMBRAVII, GUSTERITA, CARTIER RESITA, GARA, CARTIERUL PRIMAVERII, AUMOVIO, AEROPORT,
SHOPPING CITY, IRMES, COMPA - CARTIER RESITA, LYON-MONACO-CARTIER MAGNOLIA-GARA, CISNADIE - SELIMBAR - A. SAGUNA - KAUFLAND ARHITECTILOR.

Logat (captura `statie-logat.light.360`, Casa Armatei): butonul „În favorite”, linkuri „A venit? Raportează” în „Trebuiau să treacă”,
butonul „Raportează o abatere” în fiecare card; „Vezi pe hartă” ascuns la 360 px.

Fără JS: totul e randat pe server; doar harta mică nu se desenează (rămâne un dreptunghi surface, link). Există captura
`statie-fara-js.light.360.png` [neprivită în detaliu].

### 3.3 Acasă: `/` (doar utilizator logat) — DS-autobuze-acasa
Titlu tab: „Acasă · Staționar — când vine autobuzul?”. Antet: „Acasă” marcat.

1. `h1` **„Acasă”** + rândul de dată cu ceas: „{Ziua}, {d lună} · {tip de zi} · acum {HH:MM}”.
2. Stări:
   - orar neimportat: card „Orarul nu e încă importat” / „Plecările apar după primul import al orarului Tursib. Revino peste câteva minute.”
   - nicio favorită: card h2 **„Nu ai încă stații favorite”** + „Deschide o stație și apasă „Adaugă la favorite”: plecările ei apar aici. Poți salva până la 10 stații.”
     + buton primar **„Caută o stație pe hartă”** → `/harta`.
3. **Lista favoritelor** (max 10, ordonate alfabetic, carduri surface cu umbră; `<section aria-label="{nume}">`):
   - **Rândul strâns** (o grilă: nume | prima plecare | chevron):
     - `h2`: steaua plină (în `--color-warning`) + **numele stației** (link subliniat spre `/statie/{id}`, 20 px 600);
     - prima plecare (cea mai apropiată dintre toate grupurile): eticheta liniei (span) + ora mono 20 px 700 + dedesubt „în X min” / „acum” / chip „mâine”;
     - chevron ˅ (se rotește la deschidere).
     - Fără nicio plecare viitoare: sub nume, „Nicio plecare azi sau mâine.” (fără chevron, nu se poate desface).
   - **Desfăcut** (`<details>`, fără JS; tot rândul e zona de click, mai puțin linkul numelui): mai întâi „Trebuiau să treacă (N)” (2.6, cu linkurile de raport),
     apoi o listă de rânduri (despărțite de linii): eticheta + `→` + capătul (600 14 px) + la dreapta ora mono 20 px 700 și „în X min” / chip „mâine”.
     Doar **prima** plecare pe grup (nu 3).
   - **Favorită dispărută din orar**: h2 cu stea + numele (fără link), „Stația nu mai e în orarul actual Tursib.”, buton „Șterge din favorite” (POST).
4. Dacă există cel puțin o favorită cu coordonate: h2 **„Favoritele pe hartă”** + harta favoritelor (link spre `/harta`).

Mostră (capturi `DS-autobuze-acasa.light.360` și `acasa-desfacut.light.360`): „Gară” cu „18 · 17:05 · acum”; desfăcut: „Casa Armatei 17 · 16:53 · în 1 min”,
„Gară 15 · 16:55 · în 3 min” deschis (Trebuiau să treacă (4); rânduri 15 SHOPPING CITY - VALEA AURIE 16:55 în 3 min, 19 CARTIER MAGNOLIA - MARQUARDT 17:00 în 8 min, …,
22 PALTINIS 07:00 mâine, E4 GUSTERITA 12:14 mâine), „IFM - Bilstein Sosire” cu „Nicio plecare azi sau mâine.”. În captura din urmă numele lung se rupe pe litere
(„IFM / - / Bils / tei / n …”) — o problemă știută (UX-REVIEW QW1), parțial reparată prin mutarea notei pe rând propriu.

### 3.4 Linia: `/linie/{nr}` (toți) — DS-autobuze-linie
Titlu tab: „Linia {nr} · Staționar — când vine autobuzul?”. Antet: „Hartă” marcat (`true`). 404 dacă linia nu e în feed.
Parametri: `?zi=lucratoare|sambata|duminica`, `?sens={index}` (sensul deschis, pentru tab-urile fără JS), ancora `#orar-{i}`.

Orar neimportat: card „Orarul nu e încă importat” / „Liniile apar după primul import al orarului Tursib. Revino peste câteva minute.” (fără nimic altceva).

Altfel, de sus în jos:
1. **Harta liniei** (2.7) cu traseele tuturor sensurilor și stațiile lor.
2. **Capul**: `h1` = eticheta liniei (20 px) + **„Linia {nr}”**; dedesubt, estompat: „{route_long_name} · {n} sensuri” (sau „un sens”),
   de ex. „Gară - Cartier Magnolia - Marquardt · 6 sensuri”.
3. **Sensurile**: câte un card `<details>` pe linie + capăt (primul deschis implicit; fundal 5%/4% culoarea liniei, umbra card).
   - Summary: `→` + **capătul** (600 16 px, de ex. „CARTIER MAGNOLIA - MARQUARDT”) + dedesubt mic „{n} stații · din {prima stație}” (de ex. „21 stații · din Gară”) + chevron.
   - Corpul (mobil: o coloană; de la 600 px: două coloane 2:3, stațiile stânga, orarul dreapta):
     - h3 **„Stațiile, în ordine”**: listă ordonată verticală cu o linie de 2 px în culoarea liniei care unește bulinele (cercuri goale, contur text);
       fiecare stație e un link subliniat spre pagina ei; prima și ultima sunt 600.
       Ex. linia 19: Gară, Parcul Tineretului, Sala Thalia, Zidul Cetății, A. Șaguna, Mol, Kaufland 1, Lidl Șos. Alba Iulia 2, Turnișor, Frunzei 2,
       Transcom 2, Frigoriferului 2, Frigoriferului 4, West Side, Magnolia 2, Bruxelles 2, Odu 2, Brandl 2, Ambient 3, Turda 2, Marquardt.
     - h3 **„Orarul din {prima stație}”** (de ex. „Orarul din Gară”):
       - **Tab-urile zilelor** (doar sub 700 px): trei linkuri-pastilă „Lucrătoare” | „Sâmbătă” | „Duminică” (`<nav aria-label="Ziua din orar">`),
         activul: fundal surface, contur text, 600. Cu JS (`orar.js`) schimbă coloana pe loc în toate sensurile și actualizează `?zi=` fără reîncărcare;
         fără JS reîncarcă la `?zi=…&sens=…#orar-…`. Implicit: coloana zilei de azi.
       - **Tabelul orarului**: coloana orei (mono 700, „05” … „23”, apoi „00”), apoi câte o coloană pe zi (pe mobil se vede doar cea aleasă).
         Antetul coloanei: „Lucrătoare” + data cu ziua („miercuri, 2 decembrie”), „Sâmbătă” + „5 decembrie”, „Duminică” + „6 decembrie”.
         Celulele: minutele (mono 600 16 px, spațiate), de ex. „00 30”. Rândurile pare au fundal bg (zebră).
         - o zi fără curse: rând sus cu „Nu circulă” (gri) în coloana respectivă;
         - minut pe alt traseu: subliniat punctat + „◦” după el, `title="Traseu diferit"`;
         - în coloana de azi: rândul orei curente (bară verticală accent la stânga orei, ora în accent, celula pe surface) și
           următoarea plecare încercuită (pastilă cu contur 2 px accent) + eticheta „următoarea” (12 px 600 accent).
       - Note (12 px estompat): dacă există curse pe alt traseu: „◦ Traseu diferit: cursa nu trece prin toate stațiile de mai sus. Vezi pagina stației.”;
         mereu: „Duminică: de sărbători, Tursib poate circula după alt orar: vezi pagina stației pentru ziua aceea.”
   Ex. sensurile liniei 19: CARTIER MAGNOLIA - MARQUARDT (21 stații · din Gară), CARTIER MAGNOLIA - MARQUARDT - OCNA SIBIULUI (21 · din Gară),
   LYON - MONACO - MARQUARDT (28 · din Gară), LYON - MONACO - MARQUARDT - OCNA SIBIULUI (28 · din Gară), CARTIER MAGNOLIA-GARA (23 · din Marquardt),
   LYON-MONACO-CARTIER MAGNOLIA-GARA (28 · din Marquardt).
4. **„Abateri raportate”** (h2):
   - fără rapoarte: „Încă nu sunt rapoarte de abatere pentru linia {nr}.”
   - cu rapoarte: „Media, în minute, pe ora din orar; în paranteză, numărul de rapoarte. Pozitiv = întârziere.”, apoi tabelul
     coloane „Ora” | „Lucrătoare” | „Sâmbătă” | „Duminică și sărbători”; rânduri „16:00–16:59”; celule „+6,0 (2)”, „0,0 (1)” sau „—”.
   - h3 **„Ultimele rapoarte”** (max 20): pe fiecare rând abaterea mono 700 („0”, „+8”, „+4”, „−1”), textul „{dd.MM} · {stația} · {ora din orar} → {ora reală}”
     (de ex. „17.11 · Turnișor · 16:44 → 16:52”) și o pastilă cu sursa: „utilizator” sau „teren”.

### 3.5 Planificatorul: `/planificator` (toți) — DS-autobuze-planificator
Titlu tab: „Planificator · Staționar — când vine autobuzul?”. Antet: „Planificator” marcat. Formular GET, randat pe server.

1. `h1` **„Planificator”**
2. Formularul (card surface, fără umbră; de la 600 px câmpurile de stații pe două coloane):
   - „De la stația” — câmp text, placeholder „ex. Turnișor”, cu `datalist` al tuturor stațiilor (sugestiile native ale browserului).
   - „Până la stația” — placeholder „ex. Piața Cibin 3”.
   - `fieldset` cu legenda **„Când pleci”**: radio „Acum” (implicit) | radio „La data și ora”; câmp dată (etichetă ascunsă „Data plecării”,
     min/max = perioada de valabilitate a feed-ului) și câmp oră (etichetă ascunsă „Ora plecării”); implicit azi și ora curentă.
     Cu JS: la „Acum” data și ora sunt dezactivate (opacitate 0,6); fără JS rămân active și se ignoră.
   - Buton primar **„Caută itinerarii”**.
3. Erori (text roșu 14 px sub câmpul lui, câmpul cu contur roșu, `role=alert`):
   - „Alege stația de plecare.” (de la gol) / „Alege stația de sosire.” (până la gol)
   - „Nu găsim stația „{text}”. Alege una din listă.”
   - „Alege două stații diferite.” (stă sub câmpul „Până la stația”) [NESIGUR: codul îl leagă de câmpul `la`]
   - „Alege o dată între {d lună aaaa} și {d lună aaaa}.” (sub dată/oră)
   - „Scrie ora în formatul HH:MM.”
4. Stări:
   - formular gol (fără căutare): doar formularul (captura `planificator-gol.light.360`);
   - orar neimportat: card „Orarul nu e încă importat” / „Itinerariile apar după primul import al orarului Tursib. Revino peste câteva minute.”;
   - niciun rezultat: card h2 **„Niciun itinerariu cu cel mult un transfer”** + „Între aceste stații nu circulă azi nicio linie directă și nici o legătură cu un singur transfer. Încearcă altă oră sau o stație apropiată.” + buton secundar „Caută o stație pe hartă”.
5. **Rezultate** (max 3):
   - h2 „{De la} → {Până la}” (de ex. „Casa Armatei → Turnișor”);
   - sub: „{Ziua}, {d lună} · {tip de zi} · acum, după {HH:MM} · primele 3, după ora sosirii” (sau „plecare după {HH:MM}” la „La data și ora”);
   - fiecare itinerariu = card (`aria-label="Itinerariul {n}: plecare {HH:MM}, sosire {HH:MM}"`):
     - rândul orelor: plecarea mono 28 px 700 `→` sosirea mono 28 px 700, chip „mâine” dacă e cazul, la dreapta pastila „direct” sau „1 transfer”;
     - pașii: pentru fiecare cursă, eticheta liniei (link) + `→` + capătul, dedesubt estompat „{HH:MM} – {HH:MM} · urci la {stație}, cobori la {stație}”;
     - între cele două curse, rândul de transfer (iconița ↓↑, 14 px estompat): „Transfer la {stație}: aștepți {m} min” sau
       „Transfer: mergi {m} m pe jos până la {stație} ({min} min), apoi aștepți {m} min”.
   Mostră (captura, Luni 30 noiembrie, acum 23:53): „05:30 → 05:44 mâine · 1 transfer”: „7 → A. SAGUNA / 05:30 – 05:32 · urci la Casa Armatei, cobori la A. Șaguna”,
   „Transfer la A. Șaguna: aștepți 6 min”, „19 → LYON - MONACO - MARQUARDT - OCNA SIBIULUI / 05:38 – 05:44 · urci la A. Șaguna, cobori la Turnișor”;
   apoi 05:50 → 06:06 (7 + 11 AUMOVIO), 06:01 → 06:12 (24 A. SAGUNA + 24 MARQUARDT).

### 3.6 Raportul de abatere: `/raport?statie=…&linie=…&capat=…` (doar logat) — DS-autobuze-raport-abatere
Titlu tab: „Raportează o abatere · Staționar — când vine autobuzul?”. Antet: „Hartă” marcat (`true`). Vizitatorul e trimis la autentificare. 404 pentru stație necunoscută.

1. `h1` **„Raportează o abatere”**
2. Intro: eticheta liniei (span) + `→` + „{capăt} · stația {nume}” (de ex. „21 → AEROPORT · stația Gară”, „111 → CALEA DUMBRAVII · stația Casa Armatei”).
3. Fără plecări în ultimele 60 de minute: card h2 „Nicio plecare în ultimele 60 de minute” + „Se pot raporta doar plecările din ultima oră, după orar.” (fără formular).
4. Formularul (card surface, max 440 px):
   - `fieldset`, legenda **„Plecarea din orar (ultimele 60 de minute)”**: câte o opțiune-radio pe plecare, ca un rând cu contur 44 px:
     radio + ora mono 20 px 700 („16:51”) + „acum {m} min” estompat; cea mai nouă prima.
   - „Ora reală de sosire”: câmp `type=time`; ajutor: „Abaterea = ora reală − ora din orar; pozitiv înseamnă întârziere.”
   - Buton primar pe toată lățimea **„Trimite raportul”**; la trimitere devine dezactivat cu textul „Se trimite…” (`formular.js`).
   - Erori (roșu, `role=alert`): sub plecări „Alege o plecare din listă.” (și conturul opțiunilor devine roșu); sub oră „Scrie ora în formatul HH:MM.” sau
     „Ora reală trebuie să fie între 30 de minute înainte și 2 ore după ora din orar.”
5. Link centrat „Înapoi la stația {nume}”.
Succes: redirect la stație cu caseta „Raportul a fost trimis.”

### 3.7 Autentificarea: `/autentificare` (vizitator) — DS-autobuze-login
Titlu tab: „Autentificare · Staționar — când vine autobuzul?”. Antet: „Autentificare” marcat.
1. `h1` **„Autentificare”**; intro gri: „Cu un cont salvezi stații la favorite și raportezi abateri.”
2. Card formular (max 440 px):
   - după înregistrare (`?creat`): casetă de succes verde cu bifă: „Contul a fost creat. Autentifică-te.”
   - după eșec (`?eroare`): alertă cu contur roșu și iconița „!”: **„Emailul sau parola nu sunt corecte.”** (roșu, bold) + „Verifică-le și încearcă din nou.”; ambele câmpuri cu contur roșu.
   - „Email” (câmp email), „Parolă” (câmp parolă).
   - Buton primar pe toată lățimea **„Autentifică-te”**; la trimitere: dezactivat, „Se verifică…”.
   - Câmp gol (JS, fără trimitere): sub câmp, roșu: „Scrie adresa de email.” / „Scrie parola.”
3. Sub card: „Nu ai cont? **Creează unul**” (link spre `/inregistrare`, cu `inapoi` păstrat).
După succes: întoarcere la pagina din `inapoi` (de ex. stația de unde a venit).

### 3.8 Înregistrarea: `/inregistrare` (vizitator) — DS-autobuze-inregistrare
Titlu tab: „Cont nou · Staționar — când vine autobuzul?”. Antet: „Autentificare” marcat (`true`).
1. `h1` **„Cont nou”**; intro: „Cu un cont salvezi stații la favorite și raportezi abateri.”
2. Card formular:
   - email existent: alertă roșie „**Există deja un cont cu acest email.** **Autentifică-te** cu el.” (link).
   - „Email” (păstrează valoarea după eroare); „Parolă” cu ajutorul permanent „Cel puțin 8 caractere.”; „Repetă parola”.
   - Erori sub câmp (roșu): email — „Scrie adresa de email.”, „Scrie o adresă de email validă, de forma nume@exemplu.ro.”;
     parolă — „Scrie parola.”, „Parola trebuie să aibă cel puțin 8 caractere.”, „Parola e prea lungă. Folosește mai puține caractere (diacriticele ocupă mai mult).”;
     repetă — „Scrie parola încă o dată.”, „Parolele nu sunt la fel.”
   - Buton primar pe toată lățimea **„Creează contul”**; la trimitere „Se creează contul…”.
3. Sub card: „Ai deja cont? **Autentifică-te**”.
Succes: redirect la `/autentificare?creat` (cu `inapoi`).

### 3.9 Admin: `/admin` (doar ADMIN) — DS-autobuze-admin
Titlu tab: „Admin · Staționar — când vine autobuzul?”. Antet: „Admin” marcat. Un USER logat primește pagina 403; vizitatorul e trimis la autentificare [NESIGUR: comportamentul implicit Spring Security cu `loginPage`].

1. `h1` **„Admin”**
2. Bloc (card surface) h2 **„Importul orarului”**: listă termen/valoare (etichete estompate):
   „Stare” → chip + detaliu; „Pornit” (mono, „29.11.2026 01:31”); „Durată” („48 s”); „Versiune” („3”); „Checksum” (mono, „cb0ddad96bbb…9f91”); „Rânduri” („183.886”). Lipsă = „—”.
   Stările chip-ului (pastilă cu contur în culoarea textului):
   | Chip | Culoare | Detaliu |
   |---|---|---|
   | „Fără import” | neutru | „niciun import de la pornirea aplicației” |
   | „Rulează” | warning | „reîncarcă pagina pentru stare” |
   | „Gata” | success | „versiune nouă activă” |
   | „Neschimbat” | success | „același checksum ca versiunea activă” |
   | „Eșuat” | danger | „{mesaj}; versiunea activă rămâne” |
   Buton primar **„Pornește importul”** (POST); în timpul rulării dezactivat cu textul „Importul rulează…”.
   Notă: „Același import ca jobul zilnic: versiune nouă doar dacă feed-ul s-a schimbat.”
3. Bloc h2 **„Diferențe față de versiunea anterioară”**:
   - „Nu există o versiune anterioară.” sau
   - „Versiunea {a} față de versiunea {b}.” + „Nicio diferență.” sau trei coloane (de la 600 px; una sub alta pe mobil):
     h3 „Stații noi ({n})”, „Stații dispărute ({n})”, „Trasee schimbate ({n})”, fiecare cu listă cu buline
     (de ex. „Cartier Arhitecților 1”, „Fabrica de Bere”, „Linia 5 spre Valea Aurie: traseu schimbat”; tipurile: „nou”, „dispărut”, „traseu schimbat”).
4. Bloc h2 **„Rapoarte de abatere”**: „Cele mai noi primele. Ștergerea e definitivă și scoate raportul din medii.”
   - după ștergere: casetă de succes „Raportul a fost șters.”
   - gol: „Niciun raport de abatere.”
   - fiecare rând (grilă, la orice lățime): abaterea mono 700 („+4”, „0”, „−1”, „+10”) | textul „{dd.MM} · linia {nr} spre {capăt} · {stația} · {orar} → {real}”
     (de ex. „18.11 · linia 11 spre CARTIERUL PRIMAVERII · Casa Armatei · 14:08 → 14:12”); dedesubt pastila sursei („utilizator” / „teren”) și,
     la dreapta, butonul text roșu mic **„Șterge”** (aria-label „Șterge raportul din {dd.MM}, linia {nr}, {HH:MM}”). Ștergerea nu cere confirmare.

### 3.10 Pagina de eroare (`error.html`, 403 / 404 / 500) — DS-autobuze-eroare
Titlu tab: „{titlu} · Staționar — când vine autobuzul?”, `noindex`. Antetul fără link marcat.
Un card `stare` cu:
| Cod | h1 | Text |
|---|---|---|
| 404 | „Nu găsim pagina” | „Poate stația sau linia nu mai e în orarul actual Tursib, sau adresa e greșită.” |
| 403 | „Nu ai acces la pagina asta” | „Pagina e doar pentru administrator.” |
| altele (500) | „A apărut o eroare” | „Nu e vina ta. Încearcă din nou peste câteva minute.” |
Apoi două butoane: primar **„Caută o stație pe hartă”** (→ `/harta`) și secundar **„Planificator”** (pe 360 px unul sub altul).

---

## 4. Comportamente transversale
- **Butoane:** secundar = fundal bg, contur `--color-border`, 14 px, min 44 px înălțime, raza 4, umbră; primar = fundal accent, text on-accent 600.
  Hover: urcă 1 px + umbra de hover; dezactivat: opacitate 0,7, cursor „progress”.
- **Focus:** contur 2 px accent, offset 2 px, pe tot.
- **Cardurile** (`stare`, `fav`, `itin`, `card`, `grup`, `sens-bloc`): surface, raza 8, `--shadow-card`. Blocurile admin și formularul planificatorului: surface fără umbră.
- **Fără JS:** totul în afară de harta mare funcționează (pagini randate pe server, `<details>` pentru desfaceri, linkuri pentru comutatoare și tab-uri);
  harta mare rămâne la „Se încarcă stațiile…”.
- **prefers-reduced-motion:** toate tranzițiile oprite.
- **Rolurile:** vizitator (hartă, stație, linie, planificator, autentificare/înregistrare); USER (+ Acasă, favorite, raport, Ieșire); ADMIN (+ Admin).
- Rute POST fără pagină proprie: `/favorite/{id}`, `/favorite/{id}/sterge`, `/raport`, `/iesire`, `/admin/importa`, `/admin/rapoarte/{id}/sterge`.

## 5. Ce NU există (ca designerul să nu inventeze)
- Nicio pagină „Despre”, profil, setări de cont, resetare de parolă sau listă separată de favorite.
- Niciun timp real / GPS al autobuzelor; doar orar static.
- Nicio animație de încărcare (skeleton/spinner); încărcarea e doar textul „Se încarcă stațiile…” și butoanele cu „Se …”.
- Nicio confirmare la ștergere (favorite sau rapoarte).
- Componenta `DS-autobuze-abatere-medie` din registru nu are mock (tabelul de pe pagina de linie e implementarea ei).
