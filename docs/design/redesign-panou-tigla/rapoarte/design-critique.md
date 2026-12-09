# Critică de design vizual și de interacțiune — Staționar (2026-12-09)

Cine o face: un designer UI/UX, citind doar materialele din repo. Nu am schimbat niciun fișier din repo.
Ce am citit: toate cele 40 de capturi din `docs/design/screens/` (10 ecrane × light/dark × 360/1280), o parte din
`docs/design/ux-review/*.png`, `DESIGN.md`, `UX-REVIEW.md`, `registry.yaml`, `app.css`, `docs/design/brand/*`
și deciziile citate (am căutat textul fiecăreia în `docs/agents/decisions/*.md`).

Raportul pornește de la `UX-REVIEW.md` și nu repetă problemele P1–P15. Le citez doar când o mutare propusă aici
le rezolvă sau le schimbă soluția. Accentul cade pe **forma vizuală**: ierarhie, ritm, tipografie, culoare, densitate și mișcare.

---

## 0. Diagnostic de ansamblu

### Ce e uman și specific (de păstrat și de dezvoltat)
1. **Ora monospace, cu cifre tabulare** (`--text-time`, 28 px / 700). E singurul element care seamănă cu un panou de
   stație. Se vede cel mai bine la 1280 (`DS-autobuze-statie.light.1280.png`), unde `17:05`, `17:10`… se citesc ca o coloană.
   Pe planificator (`DS-autobuze-planificator.light.360.png`), perechea `05:30 → 05:44` este cel mai reușit titlu din aplicație.
2. **Eticheta colorată a liniei** (D-071). Varianta din dark, amestecată cu suprafața (`DS-autobuze-statie.dark.360.png`),
   e mai reușită decât cea din light. În light, culorile din feed ies saturate, aproape fluorescente: verdele `2` și albastrul
   `5` din „Trebuiau să treacă” (`DS-autobuze-statie.light.360.png`).
3. **Logo-ul cu autobuzul galben** (`brand/logoStationarHero.png`). Are căldură și o față. E însă și **singurul
   lucru cald din toată interfața**: paleta D-042 e „rece” peste tot. Logo-ul arată ca o iconiță adusă din altă parte, nu ca punctul de plecare al paletei.
4. **Microcopy-ul cu context**: „Marți, 1 decembrie · sărbătoare legală · acum 17:04”, „doar 2 plecări azi și mâine”,
   „de obicei la timp (1 raport)”. Asta e vocea produsului și merită o tipografie pe măsură. Acum stă la 14 px muted, ca un subtitlu oarecare.
5. **Linia stațiilor cu puncte** pe pagina liniei (`DS-autobuze-linie.dark.1280.png`). Este singurul element de „hartă
   schematică” din aplicație și poate fi refolosit în altă parte (vezi planificatorul).

### Ce arată a șablon
- **Un singur tip de container pentru tot.** Toate blocurile folosesc aceeași rețetă: `--color-surface` + `--radius-md` + `--shadow-card` +
  același padding. O găsești la formular de login, card de plecare, eroare 404, bloc de admin, itinerariu și favorită
  (`DS-autobuze-login.light.360.png`, `DS-autobuze-eroare.light.360.png`, `DS-autobuze-admin.light.1280.png`). P14 a
  spus asta. Ce adaug eu: problema nu e umbra, ci faptul că **nu există un al doilea nivel**. Nu există nici „rând
  într-o listă”, nici „suprafață plată”. Totul e „cutie”.
- **Pagina de stație e un teanc de 15–24 de cutii la fel de înalte**, despărțite de 8 px
  (`DS-autobuze-statie.light.360.png`, 4102 px înălțime). Ritmul e constant, deci nimic nu iese în evidență: linia
  care vine „acum” are aceeași greutate ca linia de mâine la 12:14.
- **Nuanța de 5 % a liniei pe card (D-078)** se vede foarte slab în light. Rezultatul e o succesiune de lila, mentă și gri-albastru
  pal, care nu poartă informație: ochiul nu leagă nuanța de eticheta din colț. În dark (4 %) e și mai greu de distins
  (`DS-autobuze-statie.dark.1280.png`). Are rol de decor, nu de ghid.
- **Titlurile au aceeași greutate peste tot.** La 1280, „Admin”, „Autentificare” și „Planificator” au același h1 de 32 / 700
  (`app.css:613`), deși un formular de login nu are nevoie de titlu-afiș.
- **Fontul de sistem** (DejaVu Sans în capturile din Linux) se poate accepta (DESIGN.md: „Fără fonturi descărcate”), dar
  îngroșat 700 la 32 px pare greu. Un 600 cu `letter-spacing: -0.01em` ar arăta mai îngrijit fără font nou.

### Densitate
Mobilul e prea aerisit în locurile greșite și prea înghesuit în altele. Pe stație (360), un card are ~190 px pentru
3 ore. Pe Acasă desfăcută (`ux-review/acasa-desfacut.light.360.png`), aceeași informație (linie, capăt, oră, minute)
ocupă **~64 px pe rând** și se scanează de 3 ori mai repede. **Rândul compact pe care P7 îl cere există deja în
cod**, în lista desfăcută a favoritei de pe Acasă. E cea mai importantă constatare din raportul acesta: soluția pentru P1 și P7
nu cere un component nou, ci reutilizarea rândului de pe Acasă (DESIGN.md → „Reuse first”).

### Mișcare: ce s-a promis și ce există
D-042 spune: „butoanele și cardurile au focus animat; […] **cardurile apar cu un fade scurt, iar tema se comută
lin**”. În `app.css` nu există niciun `@keyframes` și nicio tranziție pe `background-color` la `body`. Registry-ul
recunoaște lipsa („fără --color-time, umbre, mișcare”). Partea de ridicare la hover e făcută (`.btn`,
`.harta-mini`). Fade-ul cardurilor și comutarea lină a temei lipsesc. Tot D-042 spune: „Orele de plecare […] **nu au
nicio animație**”. Regula e bună și o respect mai jos. `--color-time` din D-042 nu există în tokens, iar DESIGN.md nu-l mai listează.
E o neconcordanță document ↔ cod, de semnalat autorului.

### Neconcordanțe de semnalat (nu sunt critici de design)
- `DS-autobuze-admin.*.png` sunt din **2026-11-30 00:04** (git log), înainte de antetul cu pastilă: „Admin” apare
  subliniat, nu ca pastilă (`DS-autobuze-admin.light.1280.png`). Celelalte ecrane sunt din 2026-12-01. Capturile de admin trebuie refăcute.
- `DS-autobuze-linie.light.360.png`: tabelul „Abateri raportate” pare tăiat la dreapta („Dumini / și sărbăt”, „0,0 (1”),
  iar subsolul și subtitlul „… · 6 sensuri” par să atingă marginea. Seamănă cu un overflow orizontal pe care UX-REVIEW nu l-a prins,
  pentru că la data aceea pagina linie nu avea încă rapoarte. Trebuie verificat cu `scrollWidth`.
- QW10 („Aproape de mine” primar) nu e făcut: butonul e încă `.btn` (`harta.html:21`, `DS-autobuze-harta.light.360.png`).
  Nu era printre QW-urile alese (D-080), deci e corect, doar de reținut.

---

## 1. Stație — `DS-autobuze-statie` (ecranul cel mai important)

**Ce văd.** `DS-autobuze-statie.light.360.png`: harta mică (~130 px), apoi „Gară” cu iconiță, data pe 2 rânduri,
îndemnul de autentificare, chenarul gri „Trebuiau să treacă (5)” (~270 px), comutatorul, apoi 15 carduri.
Primul card apare abia la ~y 830. Fiecare card are aceeași structură: etichetă + capăt în majuscule bold, ora mare,
„în X min” cu ceas, apoi două coloane cu ora 2 și 3. Coloana a doua începe la ~50 % din lățime, deci la 1280 jumătatea
dreaptă a cardului e goală (`DS-autobuze-statie.light.1280.png`, ~320 px de aer pe fiecare card). Capătul în
MAJUSCULE bold („CARTIER MAGNOLIA - MARQUARDT - OCNA SIBIULUI”) e cel mai „zgomotos” text de pe card, mai zgomotos decât ora.

**Mutări:**

1. **Cardul devine rând: o singură linie vizuală cu ora la dreapta.** Eticheta și capătul stau în stânga, iar
   minutele mari („5 min”, „acum”) și ora mică sub ele în dreapta, ca în lista de pe Acasă
   (`ux-review/acasa-desfacut.light.360.png`). Orele 2 și 3 coboară pe un singur rând muted sub capăt: „apoi 17:17 · 17:31”.
   De ce: scanare pe verticală, 64–72 px în loc de 190 px, iar prima plecare urcă în primul ecran fără să ascundem nimic.
   Pe 1280, coloana de dreapta umple golul de acum. *Atinge D-078* (structura cardului, ierarhia 28 / 16 px,
   „orele și «în X min» pe un singur rând la 360”) și *D-018* doar ca afișare (cele 3 plecări rămân). Mock-ul `DS-autobuze-statie` se schimbă.
2. **Ierarhie inversată: minutele mari, ora mică, până la 60 min; după, doar ora.** Acum „17:10” e mare și „în 5 min”
   e mic. Omul din stație întreabă „în cât timp”, nu „la ce oră”. Propun minutele la `--text-time` mono, cu ora sub
   ele la `--text-sm` mono, iar peste 60 min ora devine mare, fără countdown („21:35”, fără „în 4 h 30 min”, care e
   zgomot: `DS-autobuze-statie.light.360.png`, cardurile 19 de jos). Extinde soluția din P7. *Atinge D-078*
   (ora principală 28 px / 700 și „în X min” 600) și *D-052* doar ca formă („acum” rămâne).
3. **Capătul în greutate normală, nu bold.** Textul vine din feed în majuscule (P9 rămâne o problemă de date). Până la
   corectură, se poate măcar reduce greutatea: 600 → 500 și `--text-sm` pe mobil, iar ora devine singurul lucru bold de pe rând.
   Majusculele fără diacritice ar strica mai puțin dacă n-ar fi și cel mai gros text. *Nu atinge nicio decizie* (D-078
   nu fixează greutatea capătului). Tokenul există.
4. **Antetul stației ca element-semnătură, mai mic, nu mai mare.** P14 propune un „panou de stație” închis. Sunt de
   acord cu ideea, dar nu cu încă 100 px deasupra plecărilor. Propun un **singur rând compact**: „Gară” la `--text-xl`,
   iar ceasul curent „17:04” mono în dreapta, în aceeași linie de bază, ca pe panourile reale. Data și „sărbătoare legală” stau sub, la `--text-xs`.
   Harta mică devine o miniatură de 64 × 64 în dreapta titlului, sau coboară sub listă (P1). Iconița de autobuz de lângă
   „Gară” dispare: dublează logo-ul și nu spune nimic. *Atinge D-042* („stilul de panou de stație doar la plecări și
   linii”: antetul stației e o extensie care trebuie aprobată) și mock-ul.
5. **„Trebuiau să treacă” ca bandă, nu ca bloc.** Fără să schimb D-073 (2 rânduri vizibile, `--text-md`, deja apărat
   de autor, vezi REJECTED.md), câștigul vine din aranjare. Rândul „17:00 · trebuia acum 4 min · poate întârzia” se rupe
   acum pe 2 rânduri la 360. Dacă eticheta, capătul și „17:00” stau pe primul rând (ora aliniată la dreapta,
   mono), iar „trebuia acum 4 min · poate întârzia” pe al doilea, cititul e mai rapid la aceeași înălțime. Mai e o problemă de culoare:
   gri neutru `--color-past` pe fundal albastru-rece arată ca un element dezactivat. *Atinge D-073* doar dacă se schimbă
   ordinea textului din rând. Altfel e doar CSS.
6. **Comutatorul „După oră | După linie” ca segmented control.** Acum sunt două pastile separate
   (`DS-autobuze-statie.light.360.png`, y≈490), care arată ca două filtre independente. Un singur container cu
   fundal `--color-surface` și opțiunea activă „ridicată” comunică „una sau alta”. *Nu atinge decizii* (cerut de autor
   2026-11-30, forma nu e fixată).

**Mișcare pe stație:**
- *Ajută:* la trecerea minutului, rândul a cărui plecare a trecut alunecă în „Trebuiau să treacă” (150 ms, `--ease-out`),
  în loc să dispară brusc la reîncărcare. Asta doar dacă pagina se actualizează deja în browser. Dacă nu, nu se inventează.
  Fade-ul scurt la apariția cardurilor e promis de D-042 și lipsește.
- *Zgomot:* orice puls pe „acum”, orice ticăit de secunde, orice countdown animat. D-042 interzice explicit animația pe ore și are dreptate.

---

## 2. Hartă — `DS-autobuze-harta` („/” pentru vizitator)

**Ce văd.** `DS-autobuze-harta.light.360.png`: titlul „Stații”, câmpul, butonul „Aproape de mine” secundar, un text
de ajutor, apoi harta cu ~500 de cercuri negre cu contur alb, care formează o pată în centru. În dark
(`DS-autobuze-harta.dark.1280.png`), cercurile sunt albe pe tile-uri inversate (D-059) și pata devine o
„constelație” orbitoare. Panoul de 336 px de la 1280 are ~400 px de spațiu gol sub text.

**Mutări:**

1. **Markere mai mici și ierarhizate după zoom.** La zoom de oraș, puncte de 6 px fără contur în `--color-text`
   cu 60 % opacitate. La zoom de stradă, cercul actual. Fără plugin de clustering (P8 l-a amânat ca dependență), doar
   `setRadius` pe `zoomend`. Pata din centru devine o textură care arată rețeaua, nu o eroare de randare. *Atinge
   mock-ul hărții*, nu o decizie (D-053 rămâne, Leaflet existent).
2. **Panoul ca loc de întâmpinare, nu ca formular.** Pe desktop, panoul gol de sub „Scrie numele unei stații…”
   (`DS-autobuze-harta.light.1280.png`) poate primi „Cele mai apropiate stații” imediat după geolocație. Fără
   geolocație, rămâne gol, fără conținut inventat. Butonul „Aproape de mine” ar trebui să fie acțiunea principală (QW10, încă nefăcut):
   pe telefon, în stație, e prima întrebare. *QW10 nu atinge decizii*.
3. **Câmpul de căutare ca suprapunere pe hartă, pe mobil.** La 360, formularul ia 250 px deasupra hărții. O bară
   de căutare plutitoare peste hartă (cu `--shadow-1`, deja tokenizat pentru „carduri peste hartă”) și
   „Aproape de mine” ca buton rotund în colțul hărții (ca butonul de locație din orice hartă) dau hărții tot ecranul.
   *Atinge mock-ul și D-022 / D-030 doar ca formă* (harta + căutarea rămân). `--size-panel` există deja pentru cardurile peste hartă.
4. **Titlul „Stații” e redundant cu „Hartă” din antet.** Se poate scoate vizual (păstrat `.sr` pentru h1). Câștigi 50 px
   și dispare senzația de „pagină de formular”.
5. **Markerul stației alese: inel în `--color-accent`, nu doar cerc mai mare.** În `ux-review/harta-aproape.dark.360.png`,
   stația aleasă e un cerc alb cu inel gri, abia distinct. Iar listele „Zidul Cetății 90 m” au iconița de țintă repetată la fiecare rând. Iconița
   ar trebui să fie un număr (1, 2, 3) care corespunde unui număr pe marker. *Nu atinge decizii* (D-034 fixează doar „3 stații, 1 km”).

**Mișcare:** `flyTo` scurt (≤ 250 ms, `--motion-base`) la alegerea unei stații din căutare, ca utilizatorul să vadă
*unde* a sărit harta. Popup-ul să apară fără animație. Respectă `prefers-reduced-motion` (Leaflet are `animate: false`).

---

## 3. Acasă — `DS-autobuze-acasa` („/” pentru utilizatorul logat)

**Ce văd.** `DS-autobuze-acasa.light.360.png`: „Acasă” h1, data, un singur rând de favorită (stea maro, „Gară”
subliniat, eticheta 18, „17:05 / acum”, săgeată), apoi „Favoritele pe hartă” și harta. Sub hartă rămân ~200 px de
fundal gol. La 1280 (`DS-autobuze-acasa.dark.1280.png`), rândul favoritei are 670 px lățime și conținut doar la
margini: steaua cu numele la stânga, eticheta cu ora la dreapta, între ele 400 px de nimic.

**Mutări:**

1. **Rândul favoritei arată ce urmează, nu doar o plecare.** La 1280 golul din mijloc poate ține
   „apoi 17:10 · 21 → Aeroport · 17:10 · 2 → Piața Cibin” (următoarele 2–3 plecări ale stației, aceleași date). Pe
   mobil rămâne doar prima. *Atinge D-062* („rândul strâns arată […] cea mai apropiată plecare”) și mock-ul.
2. **Numele favoritei fără sublinierea groasă.** „Gară” are text 20 px bold + subliniere + stea. Pare un link de
   formular. Sublinierea apare doar la hover/focus, iar rândul întreg are hover (ca un card-link, D-042). Atenție: D-062
   cere ca linkul să stea *lângă* `<summary>`, deci zona clicabilă trebuie desenată cu grijă. *Atinge D-042 numai dacă
   rândul plutește la hover*. Altfel e CSS.
3. **Steaua în galbenul logo-ului.** Steaua maro (`DS-autobuze-acasa.light.360.png`) e cea mai tristă culoare din
   aplicație. Galbenul din `brand/logoStationarHero.png`, folosit **doar** pentru stea și pentru iconița aplicației, ar lega logo-ul
   de interfață. Contrast: galbenul pe `--color-surface` nu trece 3:1 la icon, deci are nevoie de un contur `--color-text`
   sau de un galben închis în light (#8a5a00 = `--color-warning` deja trece 5,0:1 pe surface). *Atinge D-042* („un singur accent”) și
   tokenii. E un PROPOSAL.
4. **Harta favoritelor mai înaltă la 1280 și cu etichete.** Pe hartă stă o singură bulină albă, fără nume. Cu mai multe favorite
   (`ux-review/acasa-desfacut.light.360.png`), bulinele sunt identice și nu știi care e care. Un tooltip permanent cu numele scurt,
   sau numerotare corelată cu lista, face harta utilă. *Atinge mock-ul Acasă*.
5. **Starea „o singură favorită” sugerează pasul următor.** Cu o favorită, pagina se termină la mijloc. O linie
   discretă „Adaugă alte stații din pagina lor (★)” umple golul cu ceva util. *Nu atinge decizii* (DESIGN.md → States).

**Mișcare:** chevronul care se rotește la desfacere există deja (`app.css:355`). Ar ajuta ca lista desfăcută să crească
în înălțime în `--motion-base`, nu să sară. Cu `<details>` se poate face doar cu `interpolate-size` sau
`::details-content`, cu suport parțial, deci ca îmbunătățire progresivă. Altfel nu se face.

---

## 4. Linie — `DS-autobuze-linie`

**Ce văd.** `DS-autobuze-linie.dark.1280.png`: harta cu traseul albastru intens și puncte albe, „19 Linia 19”,
primul sens desfăcut cu stațiile în stânga (puncte pe o linie verticală) și orarul pe 3 coloane în dreapta, cu fâșii
alternate. Urmează 5 sensuri strânse, apoi tabelul „Abateri raportate” și „Ultimele rapoarte”. La 360
(`DS-autobuze-linie.light.360.png`, 3675 px), stațiile ocupă ~620 px înaintea orarului.

**Mutări:**

1. **Eticheta duplicată din titlu.** „19 Linia 19”: pastila spune deja numărul. Titlul poate fi capătul („Gară ↔
   Marquardt”), cu pastila mare în stânga. Primești numele traseului ca h1 și scapi de repetiție. *Atinge D-071*
   doar ca mărime (D-071 a respins „eticheta mărită la `--text-lg`” pentru etichetele din liste, iar pe linie e deja
   `--text-lg`, `app.css:368`). Nu cere o regulă nouă.
2. **Linia stațiilor colorată cu culoarea liniei, nu cu accentul.** Linia verticală și punctele din „Stațiile, în ordine”
   sunt albastru-accent, iar traseul de pe hartă e în culoarea liniei. Dacă ar fi aceeași culoare, lista ar fi
   „harta desfăcută”. Pe linia 19 coincide aproape, pe linia 2 (verde) nu. *Atinge D-042* („un singur accent, folosit
   doar pentru acțiuni”: azi accentul e folosit decorativ aici, deci mutarea **îndreaptă** o abatere) și D-078 (nuanța liniei pe card).
3. **Orarul: minutele grupate, nu înghesuite.** „00 30” și „00 45” sunt separate de un spațiu și se citesc ca „0030”.
   Un `gap` de `--space-4` între minute sau un punct median muted ajută. Fâșiile alternate plus fundalul nuanțat
   plus coloana „azi” sunt 3 niveluri de fundal pe aceeași suprafață (`DS-autobuze-linie.dark.1280.png`). Aș renunța la
   fâșii și aș păstra doar separatoare `--color-divider`. *Nu atinge D-076* (care fixează minutele la `--text-md`,
   tab-urile și rândul orei curente).
4. **Pe mobil, stațiile strânse sub un rezumat.** „21 de stații · Gară → Marquardt · Arată toate”. Pe 360 omul a venit pentru
   orar, iar lista de 21 de linkuri îl împinge cu 620 px în jos. *Atinge D-060 / D-076* doar ca ordine (stațiile rămân).
5. **Sensurile strânse: capătul nu trebuie să fie singurul conținut.** Cele 5 carduri strânse
   („CARTIER MAGNOLIA - MARQUARDT - OCNA SIBIULUI / 21 stații · din Gară”) sunt identice ca formă. Prima oră de azi
   de pe fiecare sens („următoarea: 17:20”) le-ar diferenția și ar da un motiv să deschizi. Datele sunt aceleași. *Atinge mock-ul liniei*.
6. **Tabelul de abateri: semnul ca culoare + text.** „+6,0 (2)” e mono neutru. Un `+` în `--color-warning` și 0 în
   `--color-success`, cu textul neschimbat (culoarea nu poartă singură sensul), fac tabelul scanabil. Pe 360, tabelul are
   nevoie de un layout pe rânduri (verificați overflow-ul semnalat mai sus). *Atinge D-016* doar ca afișare.

**Mișcare:** comutarea tab-urilor orarului e instantă (D-076, „fără să se miște pagina”). Așa trebuie să rămână. Un fade de
100 ms pe coloana schimbată ar fi acceptabil, dar nu e necesar. Harta: traseul se poate desena progresiv o singură dată
la încărcare (`stroke-dashoffset`, ≤ 600 ms). Este singurul loc în care o animație „frumoasă” are și sens, pentru că arată direcția.
Dar e decor: prioritate mică, oprit la reduced-motion.

---

## 5. Planificator — `DS-autobuze-planificator`

**Ce văd.** `DS-autobuze-planificator.light.360.png`: formularul într-un card, radio-uri „Acum / La data și ora”,
câmpurile de dată/oră dezactivate, butonul „Caută itinerarii”. Urmează „Casa Armatei → Turnișor”, subtitlul lung și 3 itinerarii.
Fiecare itinerariu are titlul `05:30 → 05:44` mono mare cu „mâine”, „1 transfer” aliniat la dreapta pe rândul următor (la 360) și
două segmente cu etichetă, capăt, ore și text. În dark (`DS-autobuze-planificator.dark.1280.png`), **radio-ul
nebifat e un disc alb plin**, cel mai luminos obiect de pe ecran. La fel pe raport.

**Mutări:**

1. **Radio-urile și câmpurile native stilizate cu `accent-color` și `color-scheme`.** Discul alb din dark
   (`DS-autobuze-planificator.dark.1280.png`, `DS-autobuze-raport-abatere.dark.1280.png`) e un defect vizual, nu o
   opțiune. `:root { color-scheme: light dark; }` plus `accent-color: var(--color-accent)` îl rezolvă și pune iconița
   ceasului din `<input type=time>` în tema corectă. 2 linii CSS. *Nu atinge decizii*.
2. **Itinerariul ca bandă orizontală (timeline).** Segmentul 1, transferul, segmentul 2 stau acum pe verticală, în text
   („05:30 — 05:32 · urci la Casa Armatei, cobori la A. Șaguna”). O bară subțire proporțională cu timpul
   (culoarea liniei 7 · gol de așteptare · culoarea liniei 19), sub titlul `05:30 → 05:44`, arată dintr-o privire
   unde se pierde timpul. Același vocabular ca linia cu puncte de pe pagina liniei. *Atinge mock-ul planificatorului*.
   Nu atinge D-065 (care fixează formularul și textele).
3. **Durata în titlu.** `05:30 → 05:44 · 14 min` (P10 a propus-o deja). Vizual, durata ar trebui să fie al doilea element
   ca greutate, în dreapta, în locul pastilei „1 transfer”. „1 transfer” coboară lângă bara de la mutarea 2.
4. **„mâine” nu mai repetă pe fiecare itinerariu.** Toate 3 sunt mâine (`DS-autobuze-planificator.light.360.png`).
   Informația ține de subtitlu („Mâine, marți…”), iar pastila apare doar când itinerariile trec peste miezul nopții. *Nu atinge decizii*.
5. **Formularul mai plat.** Card cu umbră + câmpuri cu bordură + buton cu umbră înseamnă 3 niveluri de relief. Fără umbră pe
   cardul formularului (P14 a propus asta pentru formulare) sau, mai bine, formularul direct pe `--color-bg`. Pe 360,
   când „Acum” e bifat, data și ora dezactivate ocupă un rând întreg. P10 a cerut ascunderea lor, iar asta *atinge D-065*.

**Mișcare:** când „La data și ora” se bifează, câmpurile se activează. Dacă vreodată se ascund/arată (P10), să crească în
`--motion-base`. Itinerariile pot apărea cu fade-ul D-042, pentru că planificatorul e locul unde „s-a calculat ceva” și un mic
semn de sosire are sens. Fără spinner: formularul e GET pe server (D-065).

---

## 6. Raport abatere — `DS-autobuze-raport-abatere`

**Ce văd.** `DS-autobuze-raport-abatere.light.360.png`: h1 „Raportează o abatere” (pe 2 rânduri la 360), sub el
„21 → AEROPORT · stația Gară”, cardul cu o singură plecare „16:15 acum 50 min” ca radio, câmpul de oră nativ „--:--”,
formula „Abaterea = ora reală − ora din orar”, butonul și linkul de întoarcere. Pe 1280, totul stă centrat la 440 px.

**Mutări:**

1. **Contextul ca bilet, nu ca subtitlu.** Linia, capătul și stația sunt cele mai importante date ale formularului:
   *ce* raportezi. Acum stau la 14 px muted sub un titlu de 32 px. Propun un rând-antet în stilul plecărilor
   (eticheta, capătul, stația), deasupra formularului, cu titlul mai mic. Vocabularul vizual al plecării continuă
   din pagina stației în formular. *Atinge mock-ul raportului*. D-028 nu fixează aspectul.
2. **Plecarea din orar ca element „chip”, mare, selectat implicit când e singura** (QW8 vizual). Acum un radio gol
   lângă o oră mare arată ca o întrebare fără variante. *Nu atinge D-069* (validarea rămâne).
3. **Ora reală: două butoane rapide „la timp” / „+5 min”?** Nu. E o funcție nouă și nimeni n-a cerut-o. Notez doar ca
   *sugestie*. În schimb, **diferența calculată live** sub câmp („+6 min față de orar”), cu `--color-warning` și text,
   arată că formularul a înțeles. Formula din P6 dispare. Cere ~10 linii JS. *Atinge mock-ul*. D-069 rămâne.
4. **Radio-ul alb din dark** (`DS-autobuze-raport-abatere.dark.1280.png`): aceeași corectură ca la planificator.

**Mișcare:** după trimitere, confirmarea („Mulțumim, raportul a intrat în medie”) poate apărea cu un fade de 150 ms. Asta
dacă există un ecran de succes. Nu l-am văzut în capturi și nu presupun cum arată.

---

## 7. Autentificare și cont nou — `DS-autobuze-login`, `DS-autobuze-inregistrare`

**Ce văd.** `DS-autobuze-login.light.360.png` / `.dark.1280.png`: h1, o frază, cardul cu 2 câmpuri și butonul
plin, linkul „Creează unul” sub card. Corect, curat și complet impersonal. La 1280, 440 px de formular pe 1280 px de
fundal gol. `DS-autobuze-inregistrare.light.360.png`: identic, cu încă un câmp.

**Mutări:**

1. **Logo-ul hero deasupra formularului.** `brand/logoStationarHero.png` (autobuzul cu fața) există și nu e folosit
   nicăieri în afară de favicon. 72–96 px, centrat deasupra h1, pe paginile de cont. Este singurul loc unde
   personalitatea nu concurează cu informația. *Nu atinge decizii* (D-042 interzice doar logo-ul *Tursib*).
2. **Fraza de motivație ca listă de beneficii vizuale.** „Cu un cont salvezi stații la favorite și raportezi abateri” ar
   putea deveni 2 rânduri cu iconiță (★ favorite, ⏱ abateri) și aceleași cuvinte. Utilizatorul înțelege *de ce* își face cont.
   *Nu atinge decizii*. Textul e același.
3. **Formularul fără card.** Câmpurile pe `--color-bg`, fără umbră (P14). Pe o pagină cu un singur formular, cardul nu
   separă nimic de nimic. *Atinge D-042* (umbre pe carduri), deci e un PROPOSAL.
4. **Ajutorul „Cel puțin 8 caractere.” ca indicator care se bifează** pe măsură ce scrii (un ✓ în `--color-success` +
   text). Feedback imediat, fără eroare la trimitere. E JS mic. *Nu atinge D-056*.

**Mișcare:** niciuna în plus. Ridicarea de 1 px a butonului e deja suficientă.

---

## 8. Admin — `DS-autobuze-admin`

**Ce văd** (capturi vechi, vezi §0). `DS-autobuze-admin.light.1280.png`: „Importul orarului” cu un tabel
cheie-valoare plin de „—”, butonul, „Diferențe…” gol, apoi 24 de rapoarte. Fiecare raport are 80 px: abaterea mono
în stânga, textul pe un rând, iar pe rândul următor pastila „teren”/„utilizator” și „Șterge” roșu la dreapta.
`DS-autobuze-admin.dark.360.png`: același lucru, 3665 px; antetul tăiat în stânga („să” din „Acasă”, P15).

**Mutări:**

1. **Rapoartele ca tabel dens la 1280.** Coloane: abatere | data | linie (eticheta colorată, nu „linia 11” text) | sens |
   stație | orar → real | sursa | acțiune. Un rând de 40 px în loc de 80. Adminul scanează, nu citește. *Atinge cerința
   autorului din 2026-11-30* („lista de rapoarte cu același aranjament la orice lățime”, registry). Trebuie întrebat.
2. **Abaterea colorată + semn**, ca pe pagina liniei: `+10` warning, `0` success, `−1` accent, cu semnul în text.
   *Nu atinge decizii*.
3. **„Șterge” roșu pe fiecare rând = 24 de semnale de pericol.** Ar trebui muted până la hover sau focus pe rând, apoi
   danger. Confirmarea există (D-045 + DESIGN.md → „Destructive actions”). *Atinge cerința „Șterge secundar”* doar
   prin întărirea ei.
4. **Starea importului ca un singur rând de status**, nu tabel de „—”: un punct colorat + „Orarul activ: versiunea N”.
   P11 a cerut textul. Vizual, 6 rânduri cu liniuță spun „stricat” mai tare decât orice cuvânt.

**Mișcare:** la ștergere, rândul se strânge (`--motion-base`) în loc să dispară la reîncărcare. Doar dacă ștergerea
e deja fără reîncărcare. Altfel, nimic.

---

## 9. Eroare — `DS-autobuze-eroare`

**Ce văd.** `DS-autobuze-eroare.light.360.png`: card cu „Nu găsim pagina”, text, buton plin „Caută o stație pe
hartă” și sub el „Planificator” cu bordură. Pe mobil butoanele au lățimi diferite și stau unul sub altul, cu spații
inegale (~24 px față de ~12 px). La 1280 (`.dark.1280.png`), cardul are ~690 px, puțin mai lat decât coloana de 672 px
a celorlalte pagini, iar sub el rămân 450 px goi.

**Mutări:**

1. **Fără card.** O pagină de eroare e un singur mesaj. Cardul îl face să arate ca o notificare într-o pagină care
   lipsește. Textul direct pe fundal, aliniat cu coloana paginii. *Atinge D-042* (umbre), PROPOSAL comun cu §7.3.
2. **Ilustrația: logo-ul hero „fără stație”.** Autobuzul din `brand/` la 96 px, muted. E singurul loc unde o glumă
   vizuală e binevenită (P14: „nimic nu spune stație”). Fără ilustrații noi generate, doar logo-ul existent.
3. **Butoanele pe mobil la lățime egală (100 %) sau pe un rând**, cu gap din scală. *Nu atinge decizii*.

**Mișcare:** niciuna.

---

## 10. Componente comune

### Antet — `DS-autobuze-antet`
- La 360 antetul are 2 rânduri și ~120 px (`DS-autobuze-statie.light.360.png`). Logo + „Staționar” + temă pe primul
  rând, iar pe al doilea linkurile. Primul rând are 80 % aer. **Mutare:** pe mobil, linkurile urcă pe primul rând ca iconițe
  cu etichete scurte, sau devin o bară de jos (tab bar) pentru Hartă / Planificator / Acasă. Tab bar-ul e tiparul nativ
  al aplicațiilor de transport și eliberează 60 px sus. *Atinge cerința autorului din 2026-11-30* (două rânduri fixe)
  și *D-081* (în mod standalone, fără bara browserului, un tab bar jos se simte nativ). E un PROPOSAL.
- „Ieșire” în roșu, permanent în navigare (`DS-autobuze-acasa.light.360.png`), e cel mai colorat text din antet.
  Atrage privirea spre acțiunea pe care o vrei cel mai rar. Aprobat explicit de autor (2026-11-29), deci doar notez.

### Eticheta liniei — `DS-autobuze-eticheta-linie`
- În light, culorile pure din feed (#00ff00-ish pe linia 2, #0000ff pe 5) sunt stridente lângă paleta pastel
  (`DS-autobuze-statie.light.360.png`). Varianta din dark, amestecată, arată mai bine. **Mutare:** și în light, o
  amestecare ușoară (de ex. 85 % culoare + 15 % `--color-text`), cu aceeași regulă de contrast. *Atinge D-071*
  (light = `route_color` pur). E un PROPOSAL. Dovada: compararea celor două capturi ale aceleiași pagini.
- Pastila are 50–59 × 26 px și numărul la 16 px bold. Lățimea fixă face ca „2” și „E4” să aibă aceeași pastilă.
  Bine pentru aliniere, de păstrat.

### Subsolul — `DS-autobuze-subsol`
- Corect și discret. Pe 1280 stă la 100+ px sub conținut pe paginile scurte (login, eroare), fără să deranjeze. Nu propun nimic.

---

## 11. Mișcare — rezumat

| Unde | Ce | Durată | Stare | Decizie |
|---|---|---|---|---|
| Carduri / rânduri la încărcare | fade 0 → 1, fără translație | `--motion-fast` | promis de D-042, lipsește | D-042 |
| Comutarea temei | tranziție pe `background-color` / `color` la `body` și pe suprafețe | `--motion-base` | promis de D-042, lipsește | D-042 |
| `<details>` (favorite, sensuri, „Arată încă N”) | creștere în înălțime, progresiv (`::details-content`) | `--motion-base` | lipsește | — |
| Hartă: alegerea unei stații | `flyTo` | `--motion-base` | de verificat în `harta.js` | — |
| Traseul liniei | desenare o singură dată | ≤ 600 ms | lipsește, opțional | — |
| Ore, „acum”, countdown | **nimic** | — | corect azi | D-042 („orele nu au nicio animație”) |
| Butoane, carduri-link | ridicare 1 px | `--motion-fast` | există | D-042 |

Toate se opresc la `prefers-reduced-motion` (regula globală din `app.css:3–5` le prinde deja).

---

## 12. Ordinea recomandată (după susținere)

1. **Stație §1.1 + §1.2**: rândul compact din Acasă refolosit pe stație. Rezolvă P1, P7 și golul de la 1280.
   PROPOSAL pe D-078, apoi mock.
2. **§5.1 `color-scheme` + `accent-color`**: defect vizual în dark, 2 linii CSS, fără decizie.
3. **Fade-ul cardurilor și tema lină (D-042)**: e deja aprobat, deci e cod care urmează o decizie, nu un PROPOSAL.
4. **Hartă §2.1**: markere după zoom. Pata din centru e prima impresie a vizitatorului.
5. **Galbenul logo-ului ca al doilea ton (§3.3)** și **amestecarea etichetei în light (§10)**: un singur PROPOSAL de
   paletă pe D-042 / D-071, cu contrastul calculat ca la D-078.
6. **Formulare și eroare fără card (§7.3, §9.1)**: PROPOSAL pe D-042, împreună cu P14.
7. Refacerea capturilor `DS-autobuze-admin.*` și verificarea overflow-ului de pe `DS-autobuze-linie.light.360.png`.
