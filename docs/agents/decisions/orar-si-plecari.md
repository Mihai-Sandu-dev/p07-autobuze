# Decisions — tipuri de zi, sărbători, următoarele plecări

## D-014 · Tipuri de zi: lucrătoare, sâmbătă, duminică și sărbătoare legală
- **Status:** superseded-by D-061
- **Date:** 2026-11-19
- **Rule:** Aplicația folosește trei tipuri de zi: lucrătoare, sâmbătă, duminică sau sărbătoare legală. O sărbătoare legală se tratează ca duminică. Tipurile de zi sunt folosite în orarul complet de pe pagina liniei și în media abaterilor.
- **Why:** Răspunsul utilizatorului; fișa P07 cere „orarul complet pe tipuri de zi”.
- **Rejected:** două tipuri (lucrătoare / weekend); tipuri derivate din service_id-urile feed-ului.
- **Evidence:** interviul de scope, 2026-11-19
- **Source:** user · confidence high

## D-015 · Lista sărbătorilor legale e în DB, doar pentru eticheta zilei și media abaterilor
- **Status:** approved
- **Date:** 2026-11-19
- **Rule:** Un tabel din DB conține sărbătorile legale românești pentru 2026–2027, inclusiv Paștele și Rusaliile ortodoxe; se completează printr-o migrare Flyway. Lista dă doar eticheta tipului de zi (D-014) și intră în media abaterilor. Plecările se calculează numai din calendar.txt și calendar_dates.txt; lista nu le modifică niciodată.
- **Why:** Răspunsul utilizatorului. Feed-ul decide ce curse circulă; lista doar clasifică ziua.
- **Rejected:** sărbători deduse doar din excepțiile din calendar_dates.txt.
- **Evidence:** interviul de scope, 2026-11-19
- **Source:** user · confidence high
- **Confirmed:** 2026-11-30

## D-018 · Următoarele plecări: primele 3 pe fiecare linie și sens, completate cu ziua următoare
- **Status:** approved
- **Date:** 2026-11-19
- **Rule:** Pagina stației arată, pentru fiecare linie și sens, următoarele 3 plecări de la ora curentă. Cursele de după miezul nopții ale zilei de serviciu anterioare (ore ≥ 24:00:00) intră în calcul. Dacă azi mai sunt mai puțin de 3, lista se completează cu plecările zilei următoare, după calendarul acelei zile, marcate „mâine”.
- **Why:** Răspunsul utilizatorului; twist-ul (2) din fișa P07.
- **Rejected:** toate plecările din următoarele 60 de minute; maxim 2 ore; doar ziua curentă.
- **Evidence:** interviul de scope, 2026-11-19
- **Source:** user · confidence high
- **Confirmed:** 2026-11-30

## D-047 · Orele din feed sunt ora de pe ceas, ca pe panoul din stație
- **Status:** approved
- **Date:** 2026-11-25
- **Rule:** Completează D-043. O oră din feed (de ex. `24:40:00` în ziua de serviciu 25.11) se citește ca ora locală de pe ceas (Europe/Bucharest), adunată la miezul nopții zilei de serviciu: 26.11, 00:40. Nu se folosește referința GTFS „prânz minus 12 ore”. Plecările se compară cu ora locală de pe ceas.
- **Why:** Răspunsul utilizatorului la /plan pentru punctul 7: așa apar orele pe panourile Tursib. Diferența față de referința GTFS apare doar în cele două zile pe an în care se schimbă ora.
- **Rejected:** referința GTFS „prânz minus 12 ore” (ar muta plecările cu o oră în zilele cu schimbarea orei, față de panou).
- **Evidence:** răspunsul utilizatorului la /plan pentru punctul 7, 2026-11-25
- **Source:** user · confidence high
- **Confirmed:** 2026-11-29

## D-048 · Următoarele plecări nu arată cursele care se termină în stație
- **Status:** approved
- **Date:** 2026-11-25
- **Rule:** Completează D-018. Lista „Următoarele plecări” a unei stații nu conține o cursă în stația în care cursa se termină, adică la ultimul `stop_sequence` al cursei, chiar dacă `stop_times` îi dă o oră de plecare acolo. Regula se aplică la pagina de stație (punctul 8). `Departures` (punctul 7) rămâne neschimbat; filtrul se adaugă la punctul 8.
- **Why:** Răspunsul utilizatorului la Q-024: așa arată panoul din stație; din capăt, cursa nu mai pleacă nicăieri.
- **Rejected:** afișarea tuturor rândurilor din `stop_times`, inclusiv capătul cursei.
- **Evidence:** răspunsul utilizatorului la Q-024, 2026-11-25
- **Source:** user · confidence high
- **Confirmed:** 2026-11-30


## D-051 · Un grup din „Următoarele plecări” = linie + capăt (trip_headsign)
- **Status:** approved
- **Date:** 2026-11-25
- **Rule:** Completează D-018. Un grup din lista „Următoarele plecări” e o linie (`route_short_name`) cu un capăt (`trip_headsign`), ca pe autobuz (CONTEXT.md → Sens). O cursă scurtată, cu alt capăt pe același `direction_id`, are grupul ei, cu primele 3 plecări ale lui.
- **Why:** Răspunsul utilizatorului la /plan pentru punctul 8.
- **Rejected:** un grup pe linie și `direction_id`, cu capătul cel mai des întâlnit ca titlu.
- **Evidence:** răspunsul utilizatorului la /plan pentru punctul 8, 2026-11-25
- **Source:** user · confidence high
- **Confirmed:** 2026-11-30

## D-061 · Tipuri de zi: lucrătoare, sâmbătă, duminică sau sărbătoare legală (eticheta zilei și media abaterilor)
- **Status:** approved
- **Date:** 2026-11-26
- **Rule:** Înlocuiește D-014. Aplicația folosește trei tipuri de zi: lucrătoare, sâmbătă, duminică sau sărbătoare legală; o sărbătoare legală se tratează ca duminică. Tipurile se folosesc pentru eticheta zilei și pentru media abaterilor. Pagina liniei nu le folosește: orarul ei urmează D-060 (coloana „Duminică”, din următoarea duminică, cu nota despre sărbători).
- **Why:** Pe feed-ul real (v4.9), sărbătorile legale 30.11 și 01.12 rulează orarul lucrător (serviciul 3), nu pe cel de duminică; o coloană „duminică și sărbătoare” pe pagina liniei ar fi falsă. Răspunsul utilizatorului la /plan pentru punctul 11.
- **Rejected:** coloana „Duminică și sărbătoare” pe pagina liniei.
- **Evidence:** calendarul feed-ului local (v4.9), 2026-11-26; răspunsul utilizatorului la /plan pentru punctul 11, 2026-11-26
- **Source:** user · confidence high
- **Confirmed:** 2026-11-30

## D-070 · Plecarea trecută rămâne vizibilă 15 minute, cu întârzierea obișnuită raportată
- **Status:** superseded-by D-072
- **Date:** 2026-11-30
- **Rule:** Completează D-018. Pe pagina de stație și în lista desfăcută de pe „Acasă”, pentru fiecare grup (D-051), cea mai recentă plecare de acum 1–15 minute (minute întregi, rotunjite în jos) apare ca un rând mic, în `--color-text-muted` (contrast ≥ 4,5:1), deasupra celor 3 plecări viitoare, fără să ia locul uneia. Text: „trebuia acum X min” + „de obicei ±N min la ora asta (K rapoarte)”, media rapoartelor aceleiași linii (ambele sensuri), aceleiași ore din orar și aceluiași tip de zi (D-016, D-061), calculată la fiecare cerere, rotunjită la minut; fără rapoarte: „poate întârzia”. Pentru utilizatorul logat: linkul „A venit? Raportează”, spre formularul D-028. Un grup fără plecări viitoare, dar cu o plecare în ultimele 15 minute, apare doar cu rândul trecut. Cursele care se termină în stație nu apar (D-048). JSON-ul C-002 are aceleași date (`recent`, D-050).
- **Why:** Testul pe teren al autorului, joi 26.11.2026: autobuzul din orar la 16:41 a venit la 16:55, iar plecarea a dispărut din aplicație la 16:42.
- **Rejected:** rândul trecut în locul uneia dintre cele 3 plecări; media precalculată; estomparea cu opacitate.
- **Evidence:** cererea și răspunsurile autorului la /plan, 2026-11-30
- **Source:** user · confidence high

## D-072 · Plecările trecute stau într-o zonă separată, „Trebuiau să treacă”, deasupra tuturor cardurilor
- **Status:** superseded-by D-073
- **Date:** 2026-11-30
- **Rule:** Înlocuiește D-070 și completează D-018. Pe pagina de stație și în lista desfăcută a fiecărei favorite de pe „Acasă”, cea mai recentă plecare de acum 1–15 minute (minute întregi, rotunjite în jos) a fiecărui grup (linie + capăt, D-051) apare într-o zonă separată, deasupra tuturor cardurilor de plecări, cu titlul mic „Trebuiau să treacă”: câte un card pe grup, cea mai recentă primul. Zona e aceeași în „După oră” și „După linie” și nu depinde de ordinea cardurilor de dedesubt sau de linia care vine următoarea. Cardul: eticheta liniei (D-071) și capătul, apoi „HH:MM · trebuia acum X min · ” + „de obicei ±N min la ora asta (K rapoarte)” (media rapoartelor aceleiași linii, ambele sensuri, aceleiași ore din orar și aceluiași tip de zi, D-016, D-061, calculată la fiecare cerere, rotunjită la minut) sau „poate întârzia” fără rapoarte, la `--text-md`; pentru utilizatorul logat, linkul „A venit? Raportează” spre formularul D-028. Fundal gri neutru `--color-past`, fără bordura colorată de sus și fără opacitate; textul în `--color-text-muted` (≥ 4,5:1 pe `--color-past`). Rândul trecut nu mai apare în cardul liniei; un grup doar cu plecarea trecută apare numai în zonă. Rândul strâns de pe „Acasă” (D-062) rămâne neschimbat. Cursele care se termină în stație nu apar (D-048). JSON-ul C-002 nu se schimbă (`recent` pe grup, D-050).
- **Why:** Testul autorului pe telefon (Poliție, 30.11.2026, 10:47): rândul mic se pierdea între titlu și ora mare și cobora în pagină cu cardul liniei lui când următorul autobuz era pe altă linie (11 întârzia, dar 21 venea primul).
- **Rejected:** rândul trecut în cardul liniei (D-070); un card pentru fiecare plecare trecută, nu pe grup (ar schimba C-002); fundalul `--color-divider` (nuanță rece, link sub 4,7:1 în light); estomparea cu opacitate.
- **Evidence:** răspunsul autorului la PROPOSAL, 2026-11-30
- **Source:** user · confidence high

## D-073 · „Trebuiau să treacă” e un singur chenar compact: primele 2 plecări vizibile, restul într-un `<details>`
- **Status:** approved
- **Date:** 2026-11-30
- **Rule:** Înlocuiește D-072 și completează D-018. Pe pagina de stație și în lista desfăcută a fiecărei favorite de pe „Acasă”, cea mai recentă plecare de acum 1–15 minute (minute întregi, rotunjite în jos) a fiecărui grup (linie + capăt, D-051) apare într-o zonă deasupra tuturor cardurilor de plecări, aceeași în „După oră” și „După linie”, independentă de ordinea cardurilor și de linia care vine următoarea. Zona e mereu un singur chenar gri (`--color-past`), și pentru o singură plecare, cu titlul „Trebuiau să treacă (N)”, N = numărul de rânduri. În chenar, câte un rând compact pe grup, cea mai recentă primul: eticheta liniei (D-071) și capătul, apoi „HH:MM · trebuia acum X min · ” + „de obicei ±N min la ora asta (K rapoarte)” (media rapoartelor aceleiași linii, ambele sensuri, aceleiași ore din orar și aceluiași tip de zi, D-016, D-061, calculată la fiecare cerere, rotunjită la minut) „de obicei la timp (K rapoarte)” când media rotunjită e 0 (autor, 2026-11-30), sau „poate întârzia” fără rapoarte, la `--text-md`; pentru utilizatorul logat, linkul „A venit? Raportează” spre formularul D-028. Rândurile sunt despărțite de `--color-divider` (decorativ). Primele 2 rânduri sunt vizibile; restul stau într-un `<details>` strâns implicit, al cărui `<summary>` spune „Arată încă N” când e strâns și „Arată mai puțin” când e deschis (comutat din CSS, fără JS; nativ, din tastatură). Cu ≤ 2 plecări nu există `<details>`. Fără opacitate; textul în `--color-text-muted` (≥ 4,5:1 pe `--color-past`). Rândul trecut nu apare în cardul liniei; un grup doar cu plecarea trecută apare numai în zonă. Rândul strâns de pe „Acasă” (D-062) rămâne neschimbat. Cursele care se termină în stație nu apar (D-048). JSON-ul C-002 nu se schimbă (`recent` pe grup, D-050).
- **Why:** Testul autorului pe mobil (Casa Armatei, 30.11.2026, 19:58): cu 9 plecări trecute, cardurile separate din D-072 ocupau un ecran întreg și împingeau plecările viitoare jos.
- **Rejected:** câte un card gri pe grup (D-072); „Arată încă N” rămas și după deschidere (text fals); comutarea cu JS.
- **Evidence:** răspunsul autorului la PROPOSAL, 2026-11-30
- **Source:** user · confidence high
- **Confirmed:** 2026-11-30
