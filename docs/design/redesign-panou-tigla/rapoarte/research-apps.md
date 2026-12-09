# Cum își desenează interfața aplicațiile de transport public: cercetare pentru p07-autobuze

Data cercetării: 2026-12-10. Metodă: WebSearch + WebFetch. Fiecare afirmație are o sursă deschisă efectiv.
Ce nu am putut deschide e marcat explicit. Ce vine doar din rezumatul unei căutări (pagina nu a fost
deschisă) e marcat **[doar rezumat căutare]**. Ce știu fără sursă e marcat **[din memorie, neverificat]**.

## 0. Limitele cercetării (citește întâi)

Pagini care NU au putut fi citite:
- `help.transitapp.com/article/546-transit-6-0-quick-start-guide`: 404.
- `blog.tfl.gov.uk/2020/08/04/...` și `blog.tfl.gov.uk/2021/09/07/pinch-swipe-tap/`: blocate de Cloudflare Access (cer login).
- `bima.co.uk/.../TfL-Go.pdf`: 404.
- `futurezone.at/...wiener-linien-app...` (articolul despre redesignul WienMobil): 403.
- `econsultancy.com/six-features-to-appreciate-about-citymappers-ux/`: redirecționează spre o pagină generică.
- `anthonyhobday.com/.../citymapper.html`: 404.
- `maps.googleblog.com/2010/04/new-look-for-google-transit-maps.html`: s-a încărcat doar titlul, fără conținut.
- `aarsrapport2021.ruter.no`: domeniul nu se rezolvă (DNS).
- Pentru HSL și DB Navigator nu am găsit nicio sursă despre design; nu sunt incluse.

Limita principală: **nu am putut vedea capturi de ecran**. Pentru Google Maps, Apple Maps și Moovit, sursele
oficiale (paginile de ajutor, App Store) descriu funcțiile, nu aspectul (forma insignelor, fonturi, spațiere).
Acolo raportul spune „nedescris în sursă” în loc să ghicească.

---

## 1. Transit (transitapp.com)

**Plecări: oră vs. numărătoare, ierarhie.**
- În Nearby, timpul din dreapta celulei vine din `departure_time` la stația din celulă. Nearby arată liniile cu
  plecări în următoarele 90 de minute. Ultima plecare a zilei de serviciu e etichetată **LAST**. Liniile fără curse
  în 90 de minute, dar cu curse în următoarele 7 zile, apar la **„Inactive Lines”**.
  Sursă: https://resources.transitapp.com/article/456-how-transit-displays-gtfs-data
- Timpii în timp real au două „unde” animate (pulsating waves) lângă numărătoare și sunt bold; **timpii din orar
  sunt gri**. Sursă: https://help.transitapp.com/article/151-check-a-schedule și
  https://help.transitapp.com/article/445-how-to-track-departures-on-your-transit-line ; FAQ: „If you don't see the
  waves, it means the arrivals are based on schedules” — https://transitapp.com/faqs-en
- FAQ-ul spune că plecările zilnice apar „in big text and bright colors”, fără tap. https://transitapp.com/faqs-en
- Transit 6.0 (august 2025): cardurile ETA au mărit timpul de la 18 pt la 60 pt („dialing up our squinty ol'
  18-point font to its now generous 60”). Sub ora mare se grupează detaliile (alerte, aglomerare, accesibilitate),
  ca ora să fie primul lucru văzut. Sursă: https://www.its-uk.org/?p=21219 (republicarea postării Transit).
- Cardurile ETA sunt „at the center of the user experience”, apar pe ecranul principal și rămân vizibile la
  explorarea unei rute. https://alternativeto.net/news/2025/8/transit-6-0-launches-with-new-typeface-refreshed-design-neon-dark-mode-and-new-eta-cards
- Statusuri: anulat / sare stația = tăiat cu text („Cancelled”, „Skips this stop”). https://help.transitapp.com/article/445-how-to-track-departures-on-your-transit-line

**Insigna liniei / culoare.**
- `route_color` e fundalul celulei rutei în Nearby, Search și Route Details; `route_text_color` colorează textul.
  Transit poate schimba culorile cu contrast insuficient. `route_short_name` e indicatorul principal; dacă lipsește,
  se folosește `route_long_name`. https://resources.transitapp.com/article/456-how-transit-displays-gtfs-data
- Recenzia MacStories: celulele folosesc „the real lines colors and numbers”, cu „big, readable typography”.
  https://www.macstories.net/reviews/transit-beautifully-displays-public-transport-routes-around-you/ (data nu apare în pagină)

**Direcție / destinație.**
- Eticheta de direcție: `stop_headsign`, apoi `trip_headsign`, altfel ultima stație a cursei. Majoritatea celulelor
  se pot glisa (swipe) pentru cealaltă direcție (`direction_id`); buclele nu.
  https://resources.transitapp.com/article/456-how-transit-displays-gtfs-data
- Pe ecranul de orar, direcția se schimbă din punctele de deasupra numelui direcției (tap sau swipe).
  https://help.transitapp.com/article/151-check-a-schedule

**Pagina liniei.** Lista de stații arată, sub fiecare stație, liniile de transfer aflate la sub 100 m, grupate pe
mod. https://resources.transitapp.com/article/456-how-transit-displays-gtfs-data .
Orarul complet se deschide din „More departures”. https://help.transitapp.com/article/151-check-a-schedule

**Hartă.** Transit 5.0: bara de căutare stă lângă panoul cu rutele din apropiere; e verde, devine mov când alegi o
destinație pe hartă; harta are un „tilt shift blur at the edges”. Tap pe o rută deschide o fereastră „one-stop-shop”
cu traseu, stații, vehicule și următoarele curse. https://www.theurbanist.org/transit-app-upgrades-to-5-0.md

**Tipografie / personalitate.** Interstate (folosit peste 10 ani, „not very fun, not very magical”, asociat cu
cultura mașinii) a fost înlocuit cu o versiune custom a lui **Puffin** (Bold Monday), un sans-serif umanist, „a
sans-serif that can hula hoop”, cu cifrele 3 și 4 înlocuite cu glife mai liniștite. Ecranele își păstrează
structura, cu mai mult spațiu alb și fonturi mai mari, ca să „avoid making you relearn Transit”.
https://www.its-uk.org/?p=21219

**Dark mode.** „Neon Dark Mode”: paletă monocromă „midnight” în loc de negru/gri; un generator de culori folosește
culorile rutelor agenției ca referință. Peste 50% dintre utilizatori folosesc dark mode, ~75% după apus.
https://www.its-uk.org/?p=21219 ; „more vivid colors and higher contrast” — alternativeto (link mai sus).

**Mișcare.** Singura animație documentată: undele pulsante pentru timp real. Altceva despre motion nu am găsit.

---

## 2. Citymapper

- **Rezultatele planificatorului:** mai multe variante cu timp, mod, efort și cost; segmentele de mers pe jos,
  așteptare și călătorie sunt **colorate diferit**; durata apare doar în minute (criticat).
  https://ixd.prattsi.org/2017/09/design-critique-citymapper-transit-navigation/
- **Filtre:** Classic, Walk Less, Turbo, Price și „Step-Free” ca opțiune principală, nu ascunsă în setări.
  Navigarea live: numărători, stații rămase, „Get off now” (realtime). Butonul „Leave: Now” e mic și alb pe harta
  albă (contrast slab). https://ixd.prattsi.org/2026/02/design-critique-citymapper-ios-app/
- **Acasă:** butoane cu sigle de mod; „Get Me To Work” / „Get Me Home”; ilustrații și culori legate de orașul
  curent; totaluri pozitive (calorii, copaci, bani economisiți).
  https://ixd.prattsi.org/2019/02/design-critique-citymapper-iphone-app/
- **Brand:** verde aprins, text și grafică albă, ilustrații cu linie albă; copy scurt, prietenos („Get me home.”).
  Designerul descrie aplicația ca un însoțitor liniștitor. https://www.itsnicethat.com/articles/citymapper-gilbert-wedam-1
- Pagina oficială nu dă detalii vizuale. https://citymapper.com/apps
- Pagina stației, insigne, dark mode: **nedescrise în sursele deschise**.

## 3. Moovit

- Moovit 5.0 (2016): tab-uri Directions / Stations / Lines. Stations = hartă + listă de stații apropiate cu linii
  active; tap pe stație = toate liniile, active și inactive. Directions începe cu vremea și fotografii locale, apoi
  locațiile favorite (un tap) și călătoriile recente. https://moovit.com/blog/moovit-5-0-new-version-app/
- Stația: tap pe pictograma de pe hartă sau pe numele de sub hartă; lista rutelor active cu următoarea sosire;
  meniu cu trei puncte lângă linie pentru favorite; meniu „Station” pentru a raporta o stație mutată sau un orar
  greșit. https://updates.moovit.com/station-view-usa3
- App Store: „the last departures from any stop”, hărți offline; dark mode nemenționat.
  https://apps.apple.com/us/app/moovit-local-transit-app/id498477945
- Felul în care distinge orarul de timpul real și culorile: **nedescrise în sursă**.

## 4. Google Maps (transport)

- Plecări dintr-o stație: căutare sau tap pe hartă; unele stații au timp real, altele orar. În detaliile unei rute
  apar următoarele două ore („Also at 1:30 PM & 2:15 PM”) și „More departures”.
- Culorile statusului: verde = la timp, real-time; portocaliu = mai devreme; roșu = întârziat; **negru = nu se
  actualizează în timp real** (deci orar). https://support.google.com/maps/answer/6142130?hl=en
- Directions: cea mai bună rută e albastră, celelalte gri; fiecare rută are timpul estimat pe hartă; „Leave now” →
  „Depart at” / „Arrive by”; ordonare după preferința de mod și durată. https://support.google.com/maps/answer/144339?hl=en
- 2010: harta de bază a fost refăcută ca liniile de transport să fie în prim-plan, iar drumurile atenuate.
  **[doar rezumat căutare]**; articolul (maps.googleblog.com, 2010) s-a încărcat fără conținut.
- Insigne, tipografie, dark mode pentru transport: **nedescrise în sursele deschise**.

## 5. Apple Maps (transport)

- Nearby Transit: un tap pentru plecările din stațiile apropiate; tap pe o stație = orar și întârzieri; **touch and
  hold → Pin** mută linia în capul listei. Leave at / Arrive by, filtre pe tipuri de transport, tarife.
  https://support.apple.com/guide/iphone/get-transit-directions-ipha44f57caa/ios
- Stațiile apropiate stau sus pe ecran; liniile preferate se fixează; notificare la coborâre (iOS 15, 2021).
  https://www.apple.com/newsroom/2021/09/apple-maps-introduces-new-ways-to-explore-major-cities-in-3d/
- Swipe pe linie → butonul galben „Pin”; tap pe linie = stațiile parcurse și cele rămase.
  https://www.macrumors.com/how-to/see-nearby-transit-options-maps-ios/
- Aspectul cardurilor (insigne, ore): **nedescris în sursă**.

## 6. TfL Go (Londra)

- Design language „clear, calm and reassuring, taking neurodiversity and anxiety into account”; merge cu text
  mare și în landscape; harta Tube trece în modul step-free.
  https://www.dandad.org/awards/professional/2021/digital-design/234458/tfl-go/
- App Store: VoiceOver și Dynamic Type; listing-ul declară „Differentiate Without Colour Alone” și „Sufficient
  Contrast”; dark mode din versiunea 3.15.0 („lower-glare experience”), după setarea telefonului sau din aplicație.
  https://apps.apple.com/gb/app/tfl-go/id1419541638
- Declarația proprie de accesibilitate recunoaște probleme de contrast la unele texte.
  https://tfl.gov.uk/corporate/website-accessibility/tfl-go-accessibility-statement
- Harta generată din cod, fidelă lui Harry Beck, cu același limbaj vizual în diagramele de călătorie și de linie.
  **[doar rezumat căutare]**; blogul TfL e blocat.

## 7. Ruter (Oslo)

- Font custom, roșul Ruter ca ancoră plus culori complementare, ilustrații pentru „a playful edge”; „Motion design
  and iconography form the heart of the app”; juriul: „friendly and warm product”. https://bakkenbaeck.com/case/ruter
- Aur la European Design Awards 2022; serviciul vrea să fie „personal, contextual and smart”; credite pentru UX
  writer și copywriter. https://awards.europeandesign.org/winner/256116
- Felul în care afișează plecările: **nedescris în sursă**.

## 8. WienMobil (Viena)

- Release notes: ecranul de detalii al plecărilor a fost refăcut complet; trecerea de la azi la mâine se face prin
  scroll; cititorul de ecran anunță corect plecările sub un minut; statusul de deranjament apare pentru toate liniile,
  chiar și fără plecări; din pagina liniei duc linkuri directe spre hartă, orar și rutare; „Dark Interface” e listat.
  https://apps.apple.com/us/app/wienmobil/id1107918142
- Articolul futurezone despre redesign: 403.

## 9. SBB (Elveția), design system Lyne

- `sbb-pearl-chain`: călătoria ca puncte (stații) legate de linii; poate arăta segmente pe jos, perturbări și
  secțiuni nesigure; nodurile se pot poziționa proporțional cu durata (`calculateNodeWeights()`); „The chain itself
  cannot be read by screen readers” → aceeași informație trebuie dată și ca text.
  http://digital.sbb.ch/en/design-system/lyne/components/pearl-chain/
- Semnătura SBB apare o singură dată pe pagină, mereu în header, cu variante light/dark.
  http://digital.sbb.ch/en/design-system/mobile/basics/brand/

## 10. Aplicații românești

- **Tursib:** pagina oficială descrie doar 24Pay (bilete) și numește „Aplicația mobilă SibiuBus” fără detalii.
  https://tursib.ro/page/24pay-mobile-app
- **Info Transport București (STB):** în stație apar liniile cu **următoarele trei sosiri** și orarul complet al
  fiecărei linii; linii favorite cu alerte. https://apps.apple.com/ro/app/info-transport-bucharest/id1454773234
- **Tranzy (Cluj, neoficial):** v1.0.22 a înlocuit „T” cu **„ora exactă de plecare + ETA”**; în Cluj arată orarul
  când lipsește timpul real; alertele stau într-un card pe ecranul stației.
  https://apps.apple.com/ro/app/tranzy/id1492365417

---

## 11. Sinteză: modele potrivite pentru o aplicație cu ORAR STATIC

Notă: următoarele sunt **doar realtime** și NU se potrivesc: undele pulsante, vehiculele pe hartă, culorile
verde/roșu pentru întârzieri, aglomerarea, „Get off now”, GO/navigarea live, notificarea de coborâre. Și varianta
statică trebuie să spună cinstit „după orar”.

1. **Ora plecării e cel mai mare element din rând, detaliile stau dedesubt.** Transit 6.0: 18 → 60 pt, cu
   detaliile sub oră. https://www.its-uk.org/?p=21219
2. **Ora exactă + „în N min”, etichetate ca orar.** Tranzy afișează „exact departure time + the ETA”; Google
   colorează în negru ce nu e realtime; Transit pune orarul în gri. Pentru noi: „14:32 · în 7 min”, cu eticheta
   „după orar”, fără iconițe de realtime.
   https://apps.apple.com/ro/app/tranzy/id1492365417 · https://support.google.com/maps/answer/6142130?hl=en ·
   https://help.transitapp.com/article/151-check-a-schedule
3. **Insigna liniei în culorile din GTFS (`route_color`/`route_text_color`), cu corecție de contrast.** Transit
   ajustează culorile cu contrast slab. https://resources.transitapp.com/article/456-how-transit-displays-gtfs-data
4. **Un rând pe linie + direcție, cu destinația din headsign (sau ultima stație), și comutare de direcție.**
   Transit: swipe pe celulă și „headsign → ultima stație”. https://resources.transitapp.com/article/456-how-transit-displays-gtfs-data
5. **Fereastră de timp + „Ultima cursă” + linii inactive separat.** Transit: 90 de minute, eticheta LAST, „Inactive
   Lines”. Potrivit pentru seri și duminici în orarul static. https://resources.transitapp.com/article/456-how-transit-displays-gtfs-data
6. **Următoarele 2–3 plecări în rând, apoi „Toate plecările”.** Google („Also at … & …”, „More departures”), Info STB
   (următoarele trei + orarul), Transit („More departures”).
   https://support.google.com/maps/answer/6142130?hl=en · https://apps.apple.com/ro/app/info-transport-bucharest/id1454773234
7. **Fixarea liniei sau stației preferate în capul listei.** Apple Maps (Pin, touch-and-hold sau swipe), Moovit
   (meniul cu trei puncte), Info STB (linii favorite).
   https://support.apple.com/guide/iphone/get-transit-directions-ipha44f57caa/ios · https://updates.moovit.com/station-view-usa3
8. **Orarul liniei pornește din ziua de azi, cu trecere simplă spre mâine sau alt tip de zi.** WienMobil: scroll
   azi → mâine; Community Transit: vederea implicită e ziua curentă, cu stații-cheie condensate.
   https://apps.apple.com/us/app/wienmobil/id1107918142 ·
   https://communitytransit.org/news-and-events/article-detail/2023/09/02/new--user-friendly-online-schedules--your-schedule--your-way
9. **Transferurile lângă fiecare stație, pe pagina liniei.** Transit arată liniile aflate la sub 100 m sub fiecare
   stație. https://resources.transitapp.com/article/456-how-transit-displays-gtfs-data
10. **Rezultatele planificatorului ca o bandă segmentată (pe jos / așteptare / linie), proporțională cu durata, plus
    text pentru cititoarele de ecran.** Citymapper colorează segmentele; SBB pearl-chain e proporțional și cere text
    alternativ; Google evidențiază varianta cea mai bună (albastru vs. gri).
    https://ixd.prattsi.org/2017/09/design-critique-citymapper-transit-navigation/ ·
    http://digital.sbb.ch/en/design-system/lyne/components/pearl-chain/ · https://support.google.com/maps/answer/144339?hl=en
11. **Un card de abateri pe ecranul stației și un raport la îndemână** (se leagă de rapoartele utilizatorilor,
    D-009). Tranzy: alertele într-un card pe stație; Moovit: raportare din meniul „Station”; WienMobil: statusul
    apare și la liniile fără plecări. https://apps.apple.com/ro/app/tranzy/id1492365417 ·
    https://updates.moovit.com/station-view-usa3 · https://apps.apple.com/us/app/wienmobil/id1107918142
12. **Dark mode cu paletă proprie, nu doar inversată, cu culorile liniilor reajustate.** Transit Neon (tonuri
    generate din culorile rutelor); TfL Go (lower-glare, după sistem sau din aplicație).
    https://www.its-uk.org/?p=21219 · https://apps.apple.com/gb/app/tfl-go/id1419541638
13. **Personalitate din tipografie umanistă, copy calm și scurt, eventual ilustrații.** Transit Puffin; TfL Go
    „clear, calm and reassuring”; Citymapper „Get me home”; Ruter cu ilustrații și „friendly and warm”.
    https://www.its-uk.org/?p=21219 · https://www.dandad.org/awards/professional/2021/digital-design/234458/tfl-go/ ·
    https://www.itsnicethat.com/articles/citymapper-gilbert-wedam-1 · https://bakkenbaeck.com/case/ruter
14. **Rezistă la text mare și nu se bazează doar pe culoare.** TfL Go (Dynamic Type, „Differentiate Without
    Colour Alone”); WienMobil (cititorul de ecran anunță plecările sub un minut); SBB (text pentru pearl-chain).
    https://apps.apple.com/gb/app/tfl-go/id1419541638 · https://apps.apple.com/us/app/wienmobil/id1107918142
15. **Hartă cu liniile în prim-plan și stațiile apropiate sus.** Apple: stațiile apropiate sus pe ecran (verificat).
    Google 2010: drumurile atenuate **[doar rezumat căutare]**.
    https://www.apple.com/newsroom/2021/09/apple-maps-introduces-new-ways-to-explore-major-cities-in-3d/

Nedocumentat de surse (deci nerecomandat ca „ce fac ei”): bottom sheet-ul glisant din Google/Apple/Citymapper și
gruparea (clustering) markerelor — **[din memorie, neverificat]**; dacă le vrem, se decid separat, pe merit.
