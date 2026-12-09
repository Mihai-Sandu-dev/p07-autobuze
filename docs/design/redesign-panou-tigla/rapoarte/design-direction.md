# Direcție vizuală propusă — „Panou și țiglă”

> Propunere de art direction pentru Staționar. **Nu e decizie.** Atinge D-027 (tokenuri, „Fără fonturi
> descărcate”, `--radius-pill`), D-042 (culorile „rece” și umbrele pe carduri), D-078 (cardul stației) și forma
> etichetei din D-071 (nu și calculul culorii). Fiecare se aprobă prin PROPOSAL (AGENTS.md → The gate), după susținere,
> ca soluție la P14 din `UX-REVIEW.md`.
>
> Contrastul de mai jos e calculat cu formula WCAG 2 (scriptul `contrast.py` din același folder).

---

## 1. Conceptul

Staționar ar trebui să arate ca **panoul de plecări dintr-o stație, pus într-un oraș cu acoperișuri de țiglă**.
Două referințe reale, folosite cu măsură. **Panoul de plecări** (fundal închis, cifre de culoarea chihlimbarului,
destinații cu majuscule înguste, aliniere strictă pe coloane) apare o singură dată pe ecran: în antetul stației. Este
elementul-semnătură. **Centrul vechi al Sibiului**, cu acoperișurile de țiglă roșie și fațadele văruite cald din Piața
Mare, dă paleta de bază: fundal de var cald în loc de alb-albăstrui, cerneală aproape neagră și caldă, iar
cărămiziul de țiglă apare doar ca linie fină de accent. Galbenul din logo (autobuzul) devine culoarea „acum”. Restul
interfeței e plat și tipografic, ca un orar tipărit: ierarhia vine din mărimea și greutatea textului și din linii
despărțitoare, nu din carduri cu umbre.

Ce **nu** pretinde: nu copiază semnalistica Tursib și nici vreun panou anume din Sibiu. Nu le-am verificat, deci
panoul e o referință generică la panourile de plecări, nu una locală.

---

## 2. Tokenuri

### 2.1 Culori

| Token | Light | Dark | Folosire |
|---|---|---|---|
| `--color-bg` | `#f5f1ea` (var cald) | `#14120f` | fundalul paginii |
| `--color-surface` | `#ebe4d8` | `#1e1b17` | grupuri, câmpuri, rânduri la hover |
| `--color-sunk` | `#e2dacb` | `#272320` | zone „adâncite”: segmented control, cod, rândul selectat |
| `--color-past` | `#e4e1dc` | `#25231f` | „Trebuiau să treacă” (neutru, ca acum, D-072/D-073) |
| `--color-text` | `#1c1915` (cerneală) | `#eee8dd` | text |
| `--color-text-muted` | `#585148` | `#b2a897` | text secundar |
| `--color-border` | `#857a6c` | `#7d7366` | borduri de câmpuri, contururi de controale (≥ 3:1) |
| `--color-divider` | `#d9cfbf` | `#2e2a25` | linii despărțitoare decorative |
| `--color-accent` | `#1b4f7a` (albastru de indicator) | `#8fbbe6` | linkuri, butonul primar, inelul de focus |
| `--color-on-accent` | `#ffffff` | `#0e2236` | text pe accent |
| `--color-tile` | `#a4441e` (țiglă) | `#e0805a` | **doar** linia-semnătură, tab-ul activ, marcajul secțiunii curente; niciodată sens singur |
| `--color-danger` | `#b3261e` | `#ff8a7a` | erori (mereu cu icon + text) |
| `--color-success` | `#2a6b3a` | `#7fcf93` | confirmări |
| `--color-warning` | `#875600` | `#f0c062` | „mâine”, abateri mari |
| `--color-board` | `#1c1915` | `#0b0a08` | fundalul panoului (antetul stației), aproape la fel în ambele teme |
| `--color-board-text` | `#f7f2e8` | `#f7f2e8` | numele stației pe panou |
| `--color-board-muted` | `#c2b8a8` | `#b9af9f` | data, sărbătoarea pe panou |
| `--color-amber` | `#f2b705` (galbenul din logo) | `#f2b705` | ora pe panou, pastila „acum” |
| `--color-on-amber` | `#1c1915` | `#1c1915` | text pe galben |

De ce cald și nu „rece”: D-042 a mers pe albastru-gri, care e și paleta implicită a jumătate din aplicațiile generate.
Varul cald, cu cerneala caldă, se citește ca hârtie tipărită și se potrivește cu logo-ul galben. Albastrul rămâne,
dar doar pentru ce se poate apăsa, la fel ca pe indicatoare: albastrul înseamnă „direcție”.

### 2.2 Contrast calculat (WCAG 2)

**Light**

| Text / element | Pe | Raport | Cerință |
|---|---|---|---|
| text `#1c1915` | bg / surface / sunk / past | 15,55 / 13,86 / 12,61 / 13,43 | 4,5 ✔ |
| muted `#585148` | bg / surface / sunk / past | 6,95 / 6,19 / 5,63 / 6,00 | 4,5 ✔ |
| border `#857a6c` | bg / surface | 3,73 / 3,33 | 3 ✔ |
| accent `#1b4f7a` | bg / surface / past | 7,63 / 6,80 / 6,58 | 4,5 ✔ |
| on-accent `#ffffff` | accent | 8,59 | 4,5 ✔ |
| tile `#a4441e` | bg / surface | 5,45 / 4,85 | 4,5 ✔ (merge și ca text) |
| danger `#b3261e` | bg / surface | 5,81 / 5,17 | 4,5 ✔ |
| success `#2a6b3a` | bg / surface | 5,72 / 5,09 | 4,5 ✔ |
| warning `#875600` | bg / surface | 5,55 / 4,94 | 4,5 ✔ |
| board-text `#f7f2e8` | board `#1c1915` | 15,69 | 4,5 ✔ |
| board-muted `#c2b8a8` | board | 8,94 | 4,5 ✔ |
| amber `#f2b705` | board | 9,63 | 4,5 ✔ |
| on-amber `#1c1915` | amber | 9,63 | 4,5 ✔ |
| **accent `#1b4f7a`** | **board** | **2,04** | **✘: pe panou, linkurile și focusul folosesc `--color-amber` (9,63) sau `--color-board-text` subliniat** |

**Dark**

| Text / element | Pe | Raport | Cerință |
|---|---|---|---|
| text `#eee8dd` | bg / surface / sunk / past | 15,33 / 14,07 / 12,78 / 12,86 | 4,5 ✔ |
| muted `#b2a897` | bg / surface / sunk / past | 7,96 / 7,30 / 6,64 / 6,68 | 4,5 ✔ |
| border `#7d7366` | bg / surface | 4,02 / 3,69 | 3 ✔ |
| accent `#8fbbe6` | bg / surface / past / board | 9,28 / 8,51 / 7,78 / 9,82 | 4,5 ✔ |
| on-accent `#0e2236` | accent | 8,01 | 4,5 ✔ |
| tile `#e0805a` | bg / surface | 6,59 / 6,05 | 4,5 ✔ |
| danger `#ff8a7a` | bg / surface | 8,16 / 7,49 | 4,5 ✔ |
| success `#7fcf93` | bg / surface | 10,02 / 9,19 | 4,5 ✔ |
| warning `#f0c062` | bg / surface | 11,06 / 10,15 | 4,5 ✔ |
| board-text `#f7f2e8` | board `#0b0a08` | 17,74 | 4,5 ✔ |
| board-muted `#b9af9f` | board | 9,14 | 4,5 ✔ |
| amber `#f2b705` | board | 10,89 | 4,5 ✔ |
| on-amber `#1c1915` | amber | 9,63 | 4,5 ✔ |

**Atenție:** galbenul `--color-amber` pe fundalul light are ~1,7:1. Nu se folosește niciodată ca text sau ca margine
cu sens pe `--color-bg`: doar ca fundal (cu `--color-on-amber`) sau pe panou.

**Eticheta liniei:** calculul din D-071 rămâne neschimbat (light: alb dacă are ≥ 4,5:1, altfel negru; dark:
amestec 40% cu surface). Trebuie doar refăcut amestecul dark cu noul surface `#1e1b17`, în `LineColors`. Verificare
pe câteva culori din feed (light): `#7b1fe8` → alb 6,56; `#1e40ff` → alb 6,50; `#b03a3a` → alb 5,98;
`#16a34a` → negru 6,37; `#00ff00` → negru 15,30; `#ff66cc` → negru 8,02; `#8c8cc8` → negru 6,70.

### 2.3 Tipografie

**Varianta A (recomandată): un singur font descărcat, doar pentru semnalistică.**
- **Barlow Semi Condensed**, de Jeremy Tribby, licență **SIL Open Font License 1.1**. Autorul spune că fontul
  pornește de la semnalistica publică din California (indicatoare de autostradă, plăcuțe de înmatriculare, tranzit),
  deci e un font de semnalistică. Nu e unul românesc, și asta nu se ascunde. Are diacriticele românești cu virgulă
  dedesubt (ș, ț); se verifică pe subsetul ales înainte de aprobare.
- Fișiere, găzduite în proiect (`static/fonts/`), `woff2`, subset `latin` + `latin-ext`:
  `BarlowSemiCondensed-SemiBold.woff2` (600) și `BarlowSemiCondensed-Bold.woff2` (700). Cam 2 × 20–25 KB.
  `font-display: swap`, cu `<link rel="preload">` doar pentru 600. Licența OFL merge lângă fișiere (`OFL.txt`).
- Se folosește **doar** pentru: numele stației pe panou, destinațiile („→ PIAȚA CIBIN”), titlurile de pagină și
  tab-urile. Textul de bază rămâne cel de sistem, iar orele rămân pe monospace-ul de sistem.

**Varianta B (fără fonturi descărcate, regula de azi):** `--font-sign: system-ui, …` la 700, majuscule,
`letter-spacing: 0.02em`. Încearcă întâi fonturile condensate care pot fi instalate
(`"Barlow Semi Condensed", "Roboto Condensed", "Arial Narrow", system-ui`), fără descărcare. Se pierde din caracter,
dar panoul și ierarhia funcționează la fel.

| Token | Familie | Mărime / rând | Greutate | Folosire |
|---|---|---|---|---|
| `--font-text` | system-ui (neschimbat) | — | — | textul de bază |
| `--font-sign` | Barlow Semi Condensed → fallback de mai sus | — | — | semnalistică (vezi lista) |
| `--font-mono` | ui-monospace (neschimbat) + `tabular-nums`, `font-feature-settings: "zero" 0` | — | — | orele |
| `--text-xs` | text | 12 / 16 | 400 | atribuiri |
| `--text-sm` | text | 14 / 20 | 400 | secundar |
| `--text-md` | text | 16 / 24 | 400 | bază |
| `--text-dest` | sign | 17 / 22, majuscule, +0,02em | 600 | destinația pe rând |
| `--text-lg` | sign | 20 / 26 | 700 | titlu de secțiune |
| `--text-xl` | sign | 28 / 32 | 700 | titlul paginii (o dată pe ecran) |
| `--text-board` | sign | 30 / 34, majuscule | 700 | numele stației pe panou |
| `--text-time` | mono | 28 / 32 | 700 | prima plecare |
| `--text-time-sm` | mono | 16 / 24 | 400 | plecările următoare (ca în D-078) |
| `--text-clock` | mono | 22 / 28 | 700 | ceasul de pe panou, `--color-amber` |

Titlurile nu mai sunt la 32 px / 700 peste tot (P14): ierarhia vine din schimbarea familiei (font de semnalistică
față de textul de sistem), nu doar din mărime.

### 2.4 Raze

| Token | Valoare | Folosire |
|---|---|---|
| `--radius-0` | 0 | rândurile de plecări, panoul pe mobil (de la margine la margine) |
| `--radius-sm` | 3 px | eticheta liniei (plăcuță, nu pastilă), câmpuri, butoane |
| `--radius-md` | 6 px | panoul pe desktop, popup-ul de pe hartă, foaia de jos |
| `--radius-pill` | 999 px | **doar** pastila „acum” și chip-ul „mâine” (sunt stări, nu obiecte) |

Logica: obiectele „fizice” (plăcuța liniei, panoul) au colțuri aproape drepte, ca tabla tăiată. Doar stările
efemere sunt rotunjite. Așa se evită aspectul de „totul la 8–12 px”.

### 2.5 Umbre și borduri: trei niveluri, nu unul

| Nivel | Ce e | Cum arată | Unde |
|---|---|---|---|
| 0 — plat | conținut pe pagină | nimic, separat doar prin `--color-divider` de 1 px | lista de plecări, formulare, admin, tabelul orar, 404 |
| 1 — grupat | un grup logic | fundal `--color-surface`, fără umbră, fără bordură | „Trebuiau să treacă”, blocul unui sens pe pagina liniei |
| 2 — plutitor | deasupra hărții sau a paginii | `--shadow-float` | popup-ul hărții, foaia de jos, meniul |

```
--shadow-float (light): 0 1px 0 rgb(28 25 21 / 0.06), 0 8px 24px -6px rgb(28 25 21 / 0.22)
--shadow-float (dark):  0 0 0 1px #2e2a25, 0 12px 28px -8px rgb(0 0 0 / 0.6)
```

Nicio altă umbră. Butoanele nu au umbră și nu se ridică la hover: se schimbă fundalul. Panoul stației nu are umbră,
pentru că se distinge prin culoare. Asta înlocuiește `--shadow-card`, `--shadow-card-hover`, `--shadow-button` și
`--shadow-button-hover` (D-042).

### 2.6 Spațiere și mărimi
Scara de spațiere rămâne (4, 8, 12, 16, 24, 32, 48). Se adaugă:
- `--size-row`: 56 px, înălțimea minimă a unui rând de plecare (zona de atingere e tot rândul, ≥ 44).
- `--size-touch`: 44 px, minimul pentru orice control.
- Ritm: între rânduri 0 (despărțitoare), între grupuri `--space-6`, între titlu și conținut `--space-3`. Distanțele
  inegale fac ierarhia vizibilă.

---

## 3. Elemente-semnătură

### S1. Panoul stației (antetul paginii de stație)
Un bloc `--color-board`, de la margine la margine pe mobil (`--radius-0`) și `--radius-md` pe desktop:
```
┌────────────────────────────────────────────┐  ← linie de 3 px --color-tile, sus
│ GARĂ                               17:04   │  ← --text-board alb · --text-clock chihlimbar
│ Marți, 1 decembrie · sărbătoare legală     │  ← --color-board-muted, --text-sm
│ [☆ Salvează]  [Hartă]                      │  ← butoane fantomă: bordură board-muted, text board-text
└────────────────────────────────────────────┘
```
- Ceasul e ora curentă (exista deja ca „acum 17:04”). Se mută în dreapta, mare și chihlimbariu, ca pe un panou de
  stație.
- Focusul pe panou: `outline: 2px solid var(--color-amber)` (9,63 / 10,89).
- E **singurul** bloc închis din aplicație. Nu se repetă pe alte pagini. Pe pagina liniei, echivalentul e doar
  plăcuța mare a liniei lângă titlu.
- Rezolvă și P1, parțial: panoul ia ~120 px pe mobil, iar mini-harta se poate muta sub prima plecare (decizie
  separată).

### S2. Rândul de plecare ca rând de panou
Plecările nu mai sunt carduri colorate (azi: fundal tentat cu `route_color`, rază, umbră). Sunt rânduri pe fundalul
paginii, separate de linii, cu alinierea strictă a unui panou:
```
[ 18 ]  → TIGLARI - CARTIERUL TINERETULUI           17:05
        în 1 min  ·  apoi 17:42, 18:10              (acum)
```
- Coloane fixe: plăcuța (48 px) | destinația (1fr) | ora (aliniată la dreapta, tabular).
- Culoarea liniei apare **doar** pe plăcuță, plus o linie verticală de 3 px în stânga rândului, în `--linie`
  (decorativă; sensul îl dau numărul liniei și textul).
- Prima oră: `--text-time`; următoarele: `--text-time-sm`, muted, pe un singur rând.

### S3. Linia de țiglă
O singură linie orizontală, de 3 px, `--color-tile`, folosită ca semn de „aici”: sus pe panoul stației, sub tab-ul
activ, sub linkul secțiunii curente din antet. Nu se pune pe carduri și nu apare ca bandă colorată pe margine
(respectă D-078).

*(Opțional, o singură dată: în starea goală și pe 404, un desen cu o linie a unui acoperiș cu lucarnă, „ochii
Sibiului” din centrul vechi, în `--color-divider`. Doar dacă e desenat de mână sau trasat dintr-o fotografie a
autorului, nu generat.)*

---

## 4. Mișcare

| Token | Valoare | Folosire |
|---|---|---|
| `--ease-out` | `cubic-bezier(0.22, 1, 0.36, 1)` | apariții, hover |
| `--ease-in-out` | `cubic-bezier(0.65, 0, 0.35, 1)` | treceri între stări (tab-uri) |
| `--ease-spring` | `linear(0, 0.38 7%, 0.82 16%, 1.04 25%, 1.07 31%, 1.02 42%, 0.99 55%, 1)` | foaia de jos, popup-ul |
| `--motion-fast` | 120 ms | hover, apăsare, focus |
| `--motion-base` | 200 ms | tab-uri, `<details>`, bifa de la favorite |
| `--motion-slow` | 320 ms | foaia de jos, trecerea între pagini |

Ce se mișcă și cum:
- **Treceri între pagini:** `@view-transition { navigation: auto; }` (navigare între documente, ca îmbunătățire
  progresivă; browserele fără suport sar peste ea). Fade de 200 ms pe `root`. Plăcuța liniei are
  `view-transition-name: linie-<id>` pe pagina stației și în titlul paginii liniei, deci „zboară” în titlu.
  Panoul stației: `view-transition-name: panou`.
- **Intrarea listei de plecări:** doar la prima încărcare, primele 6 rânduri, `opacity 0 → 1` și
  `translateY(4px) → 0`, cu 30 ms între rânduri (maximum 150 ms în total). Nu se repetă la reîmprospătare.
- **Bătaia minutului:** când „în 5 min” devine „în 4 min”, cifra face un „flap” de panou: cea veche iese în sus
  (`translateY(-40%)`, opacitatea scade), cea nouă intră de jos, în 200 ms cu `--ease-out`. Fără bounce. Când
  prima plecare trece, rândul se strânge (`grid-template-rows: 1fr → 0fr`, 200 ms).
- **Foaia / popup-ul de pe hartă:** de jos în sus (`translateY(100%) → 0`), 320 ms cu `--ease-spring`. Se închide
  în 200 ms cu `--ease-in-out`, fără spring.
- **`<details>`:** `interpolate-size: allow-keywords` și tranziție pe `height` în 200 ms acolo unde e suportat;
  altfel se deschide instant. Chevronul se rotește 180°.
- **Hover și apăsare:** doar schimbarea culorii de fundal (120 ms). La apăsare, `scale(0.98)` pe butoane. Nimic nu
  se ridică.

**`prefers-reduced-motion: reduce`:** totul devine instant (`transition-duration: 0.01ms`). View Transitions
se dezactivează (`@view-transition { navigation: none; }` în media query). Flap-ul de minut devine o schimbare de
text fără animație. Lista apare direct. Singura excepție: fade-ul de 120 ms la foaia de jos, care ajută
orientarea și nu deplasează nimic.

---

## 5. Componente

**Antet / navigare.**
- *Mobil:* bară de 56 px, `--color-bg`, linie `--color-divider` jos. Logo 32 px + „Staționar” în `--font-sign` 700.
  Dedesubt, un rând de tab-uri derulabil (Hartă · Planificator · Acasă · …), fiecare de 44 px înălțime, cu
  `mask-image` de estompare la capăt (rezolvă P15). Secțiunea curentă: text 600 și linia de țiglă de 3 px dedesubt,
  în locul pastilei cu bordură.
- *Desktop:* un singur rând, linkurile în dreapta, aceeași linie de țiglă. Butonul de temă e un icon de 44 × 44
  cu `aria-label`.

**Rândul de plecare.** Vezi S2. Tot rândul e un link (la cursă / raport), `min-height: --size-row`. Hover:
fundal `--color-surface`. Focus: inel `--color-accent` 2 px, `outline-offset: -2px`. „Mâine”: chip
`--color-warning` pe `--color-surface`, cu cuvântul scris. Plecările trecute rămân în grupul
`--color-past` (D-072).

**Eticheta liniei (plăcuța).** Dreptunghi de minim 40 × 28 px, `--radius-sm` (3 px), `--font-sign` 700 la 16 px,
cu culorile din D-071. Linia fără culoare: fundal `--color-bg`, bordură 1,5 px `--color-border`. Pe pagina liniei,
varianta mare de 56 × 40 px.

**Butoane.**
- *Primar:* `--color-accent` / `--color-on-accent`, 44 px, `--radius-sm`, fără umbră; hover: accentul amestecat
  12% cu negru (light) sau cu alb (dark), apoi se verifică din nou contrastul.
- *Secundar:* fundal transparent, bordură 1 px `--color-border`, text `--color-text`; hover: `--color-surface`.
- *Fantomă pe panou:* bordură `--color-board-muted`, text `--color-board-text`, focus chihlimbariu.
- *Dezactivat:* text `--color-text-muted`, bordură `--color-divider`, `cursor: not-allowed`; nu se folosește
  opacitatea.

**Câmpuri.** 44 px, fundal `--color-surface`, bordură jos de 2 px `--color-border` și 1 px în rest (ca un
formular tipărit). Focus: bordura de jos devine `--color-accent`, plus inelul. Eroare: bordură `--color-danger`,
icon și mesaj sub câmp.

**Tab-uri / segmented control** („După oră / După linie”, „Lucrătoare / Sâmbătă / Duminică”). Container
`--color-sunk`, `--radius-sm`, segmente de 44 px. Segmentul activ: fundal `--color-bg`, text 600 și linia de țiglă de
2 px jos. Fără pastile și fără umbre.

**`<details>` (sensurile liniei).** Nivelul 0: fără card. Rândul de sumar e un antet cu o linie `--color-divider`
deasupra, cu destinația în `--text-dest` și „21 stații · din Gară” muted. Chevron în dreapta, 44 px. Conținutul
deschis e la nivelul 1 (`--color-surface`).

**Markere pe hartă.** Azi, sute de cercuri albe mari acoperă harta (vezi `harta.dark.1280`). Propunerea: cercuri de
8 px (zona de atingere rămâne 44 px prin `.marker-tinta`), umplere `--color-text`, contur de 2 px `--color-bg`. La
zoom < 14, 6 px fără etichetă. Stația aleasă: plăcuța pătrată 20 × 20, `--color-board` cu un punct
`--color-amber`, la fel ca panoul. „Eu”: inel `--color-accent`.

**Stări goale / de eroare.** Nivelul 0, fără card. Un titlu în `--text-lg` sign, o propoziție muted și un buton.
Pentru eroare, icon `--color-danger` + text (nu doar culoare). Opțional, desenul cu acoperișul (S3). 404: „Stația
asta nu există. Caută alta pe hartă.” + buton.

---

## 6. Ce facem și ce evităm (anti-„AI slop”)

**Facem**
- Un singur element puternic pe ecran (panoul). Restul tace.
- Ierarhie prin tipografie, aliniere și spațiere inegală, nu prin cutii.
- Culoare cu sens: albastru = acțiune, chihlimbar = acum, culoarea liniei = linia, țiglă = „aici”.
- Colțuri mici și diferite după rol (plăcuță ≠ pastilă de stare).
- Aliniere tabulară reală: orele pe aceeași coloană, cifre de aceeași lățime.
- Texte scurte, cu termenii din `CONTEXT.md`. Destinațiile se scriu exact ca în feed.
- Referințe verificabile; ce nu e verificat se spune.

**Evităm**
- Gradiente mov/indigo, fundaluri „aurora”, glassmorphism și `backdrop-filter` peste tot.
- Același card (fundal + rază de 8–16 px + umbră moale) pentru fiecare bloc. Asta e exact P14.
- Butoane care se ridică la hover și umbre pe butoane.
- Emoji ca icoane și ilustrații 3D „friendly” generate.
- Un hero centrat cu titlu mare, subtitlu gri și două butoane.
- Benzi colorate decorative pe marginea cardurilor (deja interzise de D-078).
- Pastile rotunjite pentru orice (etichete, tab-uri, navigare).
- Text gri-deschis „elegant” sub 4,5:1. Galben pe fundal deschis.
- Animații de decor (parallax, shimmer pe orice, bounce). Mișcarea doar explică o schimbare.
- Motive folclorice „transilvănene” lipite (ii, motive populare). Nu au legătură cu transportul și ar fi kitsch.

---

## 7. Alternativă (una): „Orarul de pe stâlp”

Mai liniștită, fără panou închis: totul ca o foaie de orar tipărită. Fundal `#faf7f0`, cerneală `#1c1915`, o singură
culoare de accent (albastrul `#1b4f7a`) și liniile ca structură. Antetul stației e un titlu mare în `--font-sign`,
subliniat cu o linie groasă de cerneală (4 px), cu ora alături. Pagina liniei arată tabelul orar ca un afiș: ore
mari în coloana din stânga, minutele în rând. E mai ieftină (aproape doar tipografie și eliminarea umbrelor) și
merge și fără fontul descărcat. Dezavantajul: îi lipsește un element pe care să-l recunoști dintr-o privire, deci
P14 se rezolvă pe jumătate.

---

## 8. Ce ar trebui aprobat (pentru /plan, după susținere)
1. PROPOSAL `supersede` D-042 → paleta caldă + cele trei niveluri de umbră (secțiunile 2.1, 2.5).
2. PROPOSAL `change` D-027 → `--font-sign` (varianta A cu fontul descărcat sau B fără), noua scară de raze, tokenurile
   de mișcare.
3. PROPOSAL `change` D-078 → rândul de plecare în loc de card (S2); D-071 doar ca formă (plăcuță în loc de pastilă)
   și recalcularea amestecului dark pe noul surface.
4. Mock `draft` pentru stație (light/dark, 360/1280), confirmat în browser înainte de build.
