# Cercetare: ce vor călătorii, trenduri UI 2025–2026, cum evităm „AI slop”

Data: 2026-12-10. Context: redesign UI pentru aplicația de transport Sibiu (orar static, hartă stații, plecări, linie, planificator, favorite, rapoarte de abateri).

**Convenția surselor**
- Fără marcaj = afirmație verificată pe pagina deschisă (URL-ul e alături).
- **[doar din căutare]** = cifra sau afirmația apare în rezumatul motorului de căutare, dar pagina n-a putut fi deschisă (403/PDF necitibil). Se tratează ca indiciu, nu ca fapt.
- **[din memorie, neverificat]** = cunoștințe generale, fără sursă deschisă.

---

## A. Ce vor de fapt călătorii

### A1. Ce contează cel mai mult: punctualitatea și certitudinea orei
- **Transport Focus (UK), nov. 2024, >35.000 de călătorii evaluate:** punctualitatea explică 51% din diferența dintre o călătorie „bună” și una „excelentă”. Urmează șoferul amabil (16%) și vehiculul curat (13%). Recomandarea lor e să anunți întârzierile și perturbările, atât în stație, cât și la bord. — https://www.transportfocus.org.uk/?p=35425
- **Transport Focus, sept. 2020, 5.000 de utilizatori de autobuz:** primele priorități sunt „autobuze mai dese”, „autobuze spre mai multe locuri” și „mai multe autobuze la timp în stație”. Grupa 20–34 de ani pune pe primul loc sosirea la timp în stația lor. — https://www.transportfocus.org.uk/?p=18499
- **Transit app, Rider Happiness Benchmarking 2021:** primele două cereri sunt servicii mai dese și informații în timp real mai fiabile. **[doar din căutare]** Ediția canadiană: „80% ar circula mai mult dacă informația ar fi mai exactă”. **[doar din căutare]** Rapoartele au fost găsite, dar PDF-urile nu s-au putut citi.

**Implicație:** ecranul de stație trebuie să răspundă instant la întrebarea „când vine următorul și pot să mă bazez pe el?”. Restul e secundar.

### A2. Încrederea în orar: ce e relevant pentru o aplicație cu orar static
- **Ohio State, Transportation Research Part A, 2020** (un an de date pe o linie COTA din Columbus): cine își potrivea sosirea în stație exact pe ora prezisă de aplicația real-time a pierdut autobuzul în aproximativ 3/4 din cazuri. Așteptarea medie a fost de ~12,5 min. Cine a urmat **orarul oficial** a avut cea mai scurtă așteptare medie (4 min 12 s) și 6% risc de a pierde autobuzul. Cine a folosit aplicația plus o marjă a avut 4 min 42 s și 10% risc. — https://news.osu.edu/want-to-wait-less-at-the-bus-stop-beware-real-time-updates/
  - Este un argument bun pentru o aplicație doar cu orar: orarul nu e „inferior”, dar trebuie prezentat cinstit (ora oficială, nu o promisiune de precizie).
- **SEPTA, dec. 2024:** noua aplicație afișa plecările doar ca numărătoare inversă („în 28 de minute”). Călătorii s-au plâns că nu-și mai recunosc trenul și unii l-au pierdut. SEPTA a revenit la **ora din ceas** pentru tren. Tot acolo, utilizatorii au fost supărați că și-au pierdut **favoritele**, iar o funcție ascunsă a fost resimțită ca „și mai greu de navigat”, deși aplicația arăta mai bine. — https://billypenn.com/2024/12/18/septa-new-app-iphone-android/
  - **Implicație:** afișăm ora din ceas (14:32) ca informație principală. Countdown-ul („în 6 min”) e doar ajutor, mai ales pentru curse rare. Favoritele nu se pierd niciodată.
- **Inexactitatea e plângerea nr. 1 în recenzii:** Kimola, la aplicația STB București: „ore de sosire greșite”, „vehicule înghețate”, stații greu de găsit. **[doar din căutare; pagina dă 410]**. Unstar 2026: „Arrival Times Are Wrong (26%)” la cinci aplicații mari. **[doar din căutare; metodologie neverificată, blog comercial]**
- **Studiu academic pe recenzii:** Lu, Zhang, Gullino, Hincapié Triviño (2026) au analizat 4.275 de recenzii ale aplicațiilor de transport din Birmingham și le-au grupat pe trei teme: performanța aplicației, utilizabilitate, satisfacția față de serviciu, legate de „digital divide”. **[doar din căutare; PDF-ul nu s-a putut extrage]**. Fișa: https://www.open-access.bcu.ac.uk/17195/
- **Ce înseamnă pentru noi:** orarul static plus rapoartele de abatere (D-009) trebuie să arate clar **sursa și vârsta** fiecărei informații („orar Tursib”, „raportat acum 4 min de un utilizator”). Nu mascăm orarul ca timp real. **[recomandare proprie, derivată din sursele de mai sus]**

### A3. Ce verifică întâi: glanceability și lizibilitate
- **Transit app (Metro Magazine):** aplicația e construită pentru cei care își știu deja linia și răspunde la „când vine autobuzul meu?”. Cardurile de sosire sunt mari, cu cifre mari și clare. Fontul propriu, Puffin Transit, e rotund și lizibil pe ecran mic. Culorile liniilor sunt ajustate algoritmic ca să rămână lizibile pe fundal închis. Aproximativ jumătate dintre utilizatori folosesc dark mode ziua și ~3/4 noaptea. **Aproximativ 1 din 4 utilizatori are o nevoie de accesibilitate.** — https://www.metro-magazine.com/articles/how-the-transit-app-is-redefining-what-it-means-to-move-without-a-car
- **Transit 6.0:** motivul redesignului a fost că plecările erau mici și greu de citit. **[doar din căutare; pagina de help dă 404 acum]**
- **Critica Pratt (feb. 2026) a aplicației Transit:**
  - Funcționează: culoarea reală a liniei pe card, ecranul de rută „citibil dintr-o privire”, iconițe care se potrivesc cu semnalistica din teren.
  - Derutează: ordinea cardurilor nu e explicată (lipsește „cele mai apropiate”); „X min” e ambiguu (sosire sau mers pe jos?); tap pe hartă arată „transport lângă” în loc de „rute până aici”.
  - Sursa: https://ixd.prattsi.org/2026/02/design-critique-transit/
  - **Implicație:** fiecare număr are o etichetă („pleacă 14:32”, „5 min pe jos”), iar sortarea e spusă explicit.

### A4. Accesibilitate: vârstnici, vedere slabă, soare, o mână
- **Ținte de atingere, NN/g (Harley, 2019):** minimum 1 × 1 cm. Daumul are o zonă de impact de ~2,5 cm. Țintele trebuie mai mari pentru acțiunea principală, când utilizatorul **e în mers** și pentru **vârstnici**. Se recomandă ~2 mm între ținte. — https://www.nngroup.com/articles/touch-target-size/
- **Lumina soarelui:** Tigwell, Flatla, Menzies (NordiCHI 2018) arată că dificultatea de citire la soare („situational visual impairment”) are mai mulți factori, nu doar lumina (chestionar cu 174 de participanți plus EMA de două săptămâni cu 24). **[doar din căutare; pagina Dundee dă 403]**. Contrast ridicat și text nu prea subțire. **[din memorie, neverificat]**
- **Vârstnici:** există o recenzie de tip scoping (JMIR Human Factors 2025) și un studiu de principii „age-friendly” pentru e-tool-uri de transport (JMIR Aging 2026). Ambele semnalează alfabetizarea digitală și barierele de utilizabilitate. **[doar din căutare; paginile n-au returnat text]**. URL-uri: https://humanfactors.jmir.org/2025/1/e63273 și https://aging.jmir.org/2026/1/e83668
- **Mișcare:** fără flash peste 3/s; control pentru orice mișcare automată de peste 5 s (WCAG); respectarea `prefers-reduced-motion`; animațiile care nu ajută la înțelegere se scot. — https://web.dev/learn/accessibility/motion
- **Durate, NN/g (Laubheimer, 2020):**
  - ~100 ms pentru feedback simplu, 200–300 ms pentru schimbări mari de ecran;
  - peste 500 ms „se simte ca o frână”;
  - ease-out la intrare; ieșirea puțin mai scurtă decât intrarea;
  - cu cât o animație apare mai des, cu atât trebuie să fie mai scurtă și mai discretă.
  - Sursa: https://www.nngroup.com/articles/animation-duration/

---

## B. Trenduri UI 2025–2026: ce ni se potrivește și ce nu

### B1. Ce spun sursele
- **Material 3 Expressive (Google, I/O 2025):** 46 de studii, >18.000 de participanți. Elementele cheie au fost găsite de până la 4× mai repede (butonul Send mărit). Utilizatorii de 45+ au găsit elementele la fel de repede ca cei tineri. Pârghiile sunt culoarea, forma, mărimea, mișcarea și gruparea în containere.
  - **Limitele, spuse chiar de Google:**
    - nu e „one-size-fits-all” (exemplul lor e banking-ul, care cere pattern-uri consacrate);
    - o listă înlocuită cu copertă „împrăștiată” a părut modernă, dar a scăzut la utilizabilitate;
    - eliminarea etichetelor text a scăzut utilizabilitatea;
    - o minoritate puternică preferă design mai calm.
  - Surse: https://design.google/library/expressive-material-design-google-research și https://9to5google.com/2025/05/05/material-3-expressive-leak/. Cifrele vin de la Google, nu dintr-o evaluare independentă.
- **Apple Liquid Glass (iunie 2025):** material translucid care reflectă și refractă conținutul. Controalele „plutesc” ca strat separat, iar tab bar-ul se micșorează la scroll. — https://www.apple.com/newsroom/2025/06/apple-introduces-a-delightful-and-elegant-new-software-design/
  - **NN/g, Budiu, oct. 2025, „Liquid Glass Is Cracked”:**
    - text greu de citit peste imagini sau peste alt text;
    - animație constantă fără rost („Motion for motion's sake is not usability”);
    - ținte mai mici și înghesuite;
    - controale care apar și dispar, căutare palidă greu de observat.
    - Sursa: https://www.nngroup.com/articles/liquid-glass/
  - **Infinum (iunie 2025):** unele ecrane beta aveau contrast 1,5:1 (minimul WCAG e 4,5:1). Recomandarea lor: nimic critic pe blur, plus alternative cu contrast ridicat. — https://infinum.com/blog/apples-ios-26-liquid-glass-sleek-shiny-and-questionably-accessible/
- **NN/g, State of UX 2026:**
  - UI-ul „de suprafață” nu mai diferențiază, pentru că oricine poate face un UI „decent, cel puțin de la distanță”;
  - „AI slop” și funcțiile AI „leneșe” alimentează oboseala utilizatorilor;
  - **detaliile autentice, umane** devin diferențiatorul.
  - Sursa: https://www.nngroup.com/articles/state-of-ux-2026/
- **Lyssna, sondaj cu 100 de designeri, nov. 2026:** interesul pentru „micro-interactions & motion” ca trend a scăzut de la 23% la 8%. Atenția s-a mutat spre agenți AI (74%) și design direct în cod (47%). Doar 46% testează mereu sau de obicei cu utilizatori reali munca generată de AI. — https://www.lyssna.com/blog/ux-design-trends/

### B2. Ce păstrăm și ce evităm
| Trend | Pentru o aplicație de transport | De ce |
|---|---|---|
| Ierarhie „expressive”: element cheie mare, contrast de mărime | **Da** | Google: găsit de 4× mai repede, fără efect de vârstă. Ora următoarei plecări e „butonul Send” al nostru. |
| Forme și culoare care **grupează** (containere cu rol) | **Da, cu măsură** | Ajută la scanare. Culoarea liniei e informație, nu decor. |
| Mișcare fizică scurtă (100–300 ms, ease-out) pentru continuitate (listă → detaliu, foaie de jos care urcă) | **Da** | NN/g, web.dev: doar dacă explică ce s-a schimbat. |
| Dark mode lucrat separat | **Da** | Transit: ~3/4 îl folosesc noaptea. |
| Etichete text la acțiuni | **Da** | Google: fără etichete, utilizabilitatea scade. |
| Glassmorphism / Liquid Glass peste hartă sau peste orar | **Nu** (cel mult o bară opacă cu blur discret, cu contrast verificat) | NN/g, Infinum: contrast 1,5:1, text peste conținut. Telefonul e folosit la soare, în stație. |
| Controale care apar și dispar la scroll | **Nu** pentru navigație | NN/g: imprevizibil. |
| Animație continuă (shimmer, pulsuri, blob-uri) | **Nu** | NN/g: distrage. web.dev: risc vestibular. |
| Layout „creativ” care sparge lista de plecări | **Nu** | Google: lista împrăștiată pică la utilizabilitate. Orarul e o listă/tabel, așa să rămână. |
| Countdown ca singură formă de timp | **Nu** | SEPTA a revenit la ora din ceas. |

---

## C. Cum arată „AI slop” și cum facem ceva uman

### C1. Semnele, cum le descriu sursele
- **925 Studios (2026):**
  - Inter peste tot („cel mai sigur răspuns” = nicio decizie de tipografie);
  - gradient indigo→violet, venit din default-ul Tailwind indigo-500 („cel mai zgomotos semn în 2026”);
  - hero întunecat plus buton „Get Started” cu gradient;
  - trei carduri rotunjite egale, cu umbră moale și iconițe line-art interschimbabile;
  - copy fără greutate („Build faster. Ship smarter.”).
  - Sursa: https://www.925studios.co/blog/ai-slop-design-tells
- **Kosta Canatselis, „Spot the Slop” (iulie 2026):**
  - tipografie fără opinie;
  - gradient decorativ;
  - titluri generice;
  - „totul uniform” (același padding, radius și înălțime de card, care turtesc ierarhia);
  - stări lipsă (gol / încărcare / eroare);
  - mișcare absentă sau identică peste tot (totul face fade-in la fel);
  - totul vizibil deodată;
  - linie colorată pe marginea stângă a panourilor.
  - Sursa: https://world.hey.com/kostac/spot-the-slop-a-ui-designer-s-guide-to-fixing-ai-defaults-4c448c9c
- **Wiki „How to detect AI slop” (Laith0003/ux-skill)**, cea mai detaliată listă:
  - Inter / Plus Jakarta / Geist ca font de display;
  - scara 12/14/16/18/24;
  - corp de text în semibold;
  - gradient violet→albastru;
  - verde emerald-500 #10B981 pentru succes;
  - card cu umbră, chenar și fundal colorat în același timp;
  - dark mode obținut prin inversare;
  - hero centrat, 3 carduri egale, totul centrat;
  - `rounded-2xl` peste tot;
  - iconiță în cerc colorat pe fiecare card;
  - săgeată pe fiecare CTA;
  - emoji decorative (✨🚀);
  - nume placeholder („John Doe”), statistici rotunde inventate;
  - verbe-umplutură („streamline”, „unlock”);
  - mișcare fără mesaj;
  - același hover peste tot;
  - `outline: none`.
  - Sursa: https://github.com/Laith0003/ux-skill/wiki/How-to-detect-AI-slop-in-your-design
- **Alan West, DEV:** paleta Tailwind implicită; secvența hero → features → social proof → pricing → FAQ; rotunjiri și umbre reflexe. Fix propus: înlocuiești tema (nu o extinzi), un singur vocabular de radius, chenare în loc de umbre, lint care interzice clasele implicite. — https://dev.to/alanwest/how-to-fix-the-ai-generated-look-in-your-frontend-1ahh
- **Built In (Tanya Donska, nov. 2026):** slop-ul e „corect tehnic, dar generic”, „arată ca orice, aproximativ”. Mesajele de eroare sunt politicoase, dar nu spun ce s-a întâmplat. Munca care îmbătrânește bine are un punct de vedere. — https://builtin.com/articles/ai-design-slop-era
- **De ce apare:** modelele aleg pattern-ul cel mai frecvent din datele de antrenare, adică „mediana”. Sursele de mai sus spun asta explicit (925 Studios, Built In).

**Notă de sinceritate:** sursele din C1 sunt bloguri, wiki-uri și README-uri de unelte. Sunt euristici ale autorilor, nu studii. Cu toate acestea, converg puternic.

### C2. Ce recomandă pentru un rezultat „uman”
- O alegere tipografică deliberată: un font de display cu personalitate plus un font de text lizibil (925 Studios, Canatselis, wiki).
- **Culoare semantică:** numești culorile după rol (acțiune, avertizare), nu după aspect (Canatselis). Paleta derivă din ceva adevărat despre produs (925 Studios).
- **Variație intenționată:** primarul mai mare, mai apropiat, mai greu; secundarul se retrage (Canatselis). Radius după rol (wiki).
- **Stările nefericite** sunt proiectate, cu limbaj omenesc (Canatselis, wiki).
- **Copy specific:** spune exact pentru cine e și ce face (925 Studios).
- **Detalii autentice, umane** (NN/g State of UX 2026).
- Testare cu oameni reali înainte de lansare (Canatselis, Lyssna: doar 46% o fac).

### C3. Inspirație locală și de semnalistică (doar ce e sursat)
- **„Ochii Sibiului”**: lucarnele „sprâncenate” de pe acoperișuri, majoritatea trapezoidale, unele rotunjite sau alungite. Orașul e poreclit „orașul unde casele nu dorm”, iar funcția reală a lucarnelor era ventilarea podului. — https://en.wikipedia.org/wiki/Eyes_of_Sibiu
  - Viceprimarul și istoricul Răzvan Pop îi numește „un trademark al Sibiului”. Sunt folosiți în marketingul turistic și ca logo de protest („vă vedem”). — https://www.digi24.ro/stiri/actualitate/social/care-este-explicatia-ochilor-la-casele-din-sibiu-857522
  - Cum se poate folosi: un motiv discret, de exemplu forma de „pleoapă” pentru un marker de stație sau pentru iconița aplicației. Doar ca accent, nu ca decor peste tot. **[idee proprie]**
- **Tursib:** SA din 1998, ~100 de autobuze, 21 de linii, 120 km². A avut troleibuze (închise în 2009) și tramvaiul spre Rășinari (serviciu regulat oprit în 2011). — https://en.wikipedia.org/wiki/Tursib
  - **Nu am găsit nicio sursă despre logo-ul, culorile sau manualul de identitate Tursib.** Orice afirmație despre „verdele Tursib” sau altă culoare de flotă ar fi nesursată. Recomand ca autorul să fotografieze în teren stâlpii de stație, fanionul liniei și livrea (vezi FIELD.md).
  - Istoria cu tramvaiul spre Rășinari și troleibuzele e un detaliu editorial bun pentru pagina „Despre”. **[idee proprie]**
- **Semnalistica de transport ca moștenire:** manualul NYC Transit Authority (Vignelli & Noorda / Unimark, ~1970) cerea un sans-serif foarte lizibil, o paletă simplă de culori vii plus alb-negru și panouri modulare. **[doar din căutare; pagina MoMA dă 403]**
  - Lecția aplicabilă: lizibilitate, cod de culoare pe linie, modularitate. **[din memorie, neverificat]**: tradiția europeană de semnalistică (DIN 1451, Frutiger, Transport UK) merge în aceeași direcție.
- **Iconițe care seamănă cu semnalistica reală** sunt lăudate în critica Pratt despre Transit. — https://ixd.prattsi.org/2026/02/design-critique-transit/

---

## Anti-AI-slop: ce evităm / ce facem în schimb

| # | Ce evităm | Ce facem în schimb (concret) |
|---|---|---|
| 1 | Inter / system-ui ca singurul font, ales „din oficiu” | Un font de text cu cifre tabulare clare (orele se aliniază pe coloană) și, eventual, un font de titlu cu caracter, ales deliberat și notat ca decizie. Orele de plecare au stil propriu, mare. |
| 2 | Gradient indigo/violet/roz, accent violet | Paletă derivată din oraș și din teren: neutre calde (tencuială, țiglă), plus culoarea liniilor ca singura culoare „tare”. Fără gradient pe butoane sau pe fundaluri. |
| 3 | Glassmorphism, blur peste hartă sau orar | Suprafețe opace. Dacă există blur, doar pe o bară cu fundal ≥ 90% opac și contrast ≥ 4,5:1 verificat, inclusiv în lumină puternică. |
| 4 | Carduri identice, `rounded-2xl` și umbră moale peste tot | Radius după rol (mic la chip-uri, mediu la foi, zero la rânduri de listă). Rânduri cu separatori, nu carduri, pentru plecări. O singură metodă de separare (umbră *sau* chenar *sau* nuanță). |
| 5 | Grilă de 3 „feature cards”, hero centrat, totul centrat | Text aliniat la stânga. Prima informație de pe ecran e utilă (următoarea plecare, stațiile apropiate), nu un slogan. |
| 6 | Emoji, ✨, iconițe în cerc colorat, săgeată pe fiecare buton | Set mic de iconițe SVG proprii sau consistente, apropiate de pictogramele de stație. Butoane cu verb clar („Arată traseul”). |
| 7 | Copy generic („Călătorește mai inteligent”, „Descoperă orașul”) | Copy local și exact: „Următorul 11 spre Gara — 14:32 (peste 6 min)”, „Orar Tursib valabil din …”, „Raportat de 2 călători acum 4 min”. |
| 8 | Ore fără etichetă, countdown singur | Ora din ceas mereu vizibilă, countdown ca ajutor. Fiecare număr are etichetă (pleacă / ajunge / pe jos). |
| 9 | Animație decorativă: fade-in identic la tot, shimmer, pulsuri | Mișcare cu sens: 100 ms feedback la tap, 200–300 ms ease-out pentru foi și tranziții listă→detaliu, ieșiri mai scurte. Nimic continuu. `prefers-reduced-motion` → fără deplasare, doar opacitate. |
| 10 | Doar „happy path” | Stări proiectate: fără plecări azi („Ultima cursă a plecat la 22:40. Prima mâine: 05:10”), stație negăsită, offline, eroare cu explicație. |
| 11 | Controale care apar și dispar, acțiuni doar la hover | Navigație stabilă jos, în zona degetului mare. Ținte ≥ 44–48 px (~1 cm), ≥ 8 px între ele. Acțiunile vizibile mereu. |
| 12 | Dark mode = inversare | Dark mode lucrat separat: culorile liniilor ajustate pentru fundal închis (ca la Transit), fără alb pur pe negru pur. |
| 13 | Ilustrații stock, oameni „John Doe” | Referințe reale și locale (Ochii Sibiului ca motiv discret, numele reale ale stațiilor), fotografii proprii din teren dacă e nevoie, cu sursă. |
| 14 | Culoare ca singurul purtător de informație | Numărul liniei mereu ca text în „fanion”. Abaterile marcate cu text și iconiță, nu doar cu roșu. |
| 15 | Livrare fără privire critică | Screenshot light/dark la 360 și 1280 (procedura Q-007), un test „la soare” pe telefon real și o întrebare finală: „ar putea fi aplicația altui oraș?” Dacă da, nu e gata. |

### Surse deschise efectiv
- https://www.transportfocus.org.uk/?p=35425
- https://www.transportfocus.org.uk/?p=18499
- https://news.osu.edu/want-to-wait-less-at-the-bus-stop-beware-real-time-updates/
- https://billypenn.com/2024/12/18/septa-new-app-iphone-android/
- https://www.metro-magazine.com/articles/how-the-transit-app-is-redefining-what-it-means-to-move-without-a-car
- https://ixd.prattsi.org/2026/02/design-critique-transit/
- https://www.nngroup.com/articles/touch-target-size/
- https://www.nngroup.com/articles/animation-duration/
- https://www.nngroup.com/articles/liquid-glass/
- https://www.nngroup.com/articles/state-of-ux-2026/
- https://web.dev/learn/accessibility/motion
- https://design.google/library/expressive-material-design-google-research
- https://9to5google.com/2025/05/05/material-3-expressive-leak/
- https://www.apple.com/newsroom/2025/06/apple-introduces-a-delightful-and-elegant-new-software-design/
- https://infinum.com/blog/apples-ios-26-liquid-glass-sleek-shiny-and-questionably-accessible/
- https://www.lyssna.com/blog/ux-design-trends/
- https://www.925studios.co/blog/ai-slop-design-tells
- https://world.hey.com/kostac/spot-the-slop-a-ui-designer-s-guide-to-fixing-ai-defaults-4c448c9c
- https://github.com/Laith0003/ux-skill/wiki/How-to-detect-AI-slop-in-your-design
- https://dev.to/alanwest/how-to-fix-the-ai-generated-look-in-your-frontend-1ahh
- https://builtin.com/articles/ai-design-slop-era
- https://smashingmagazine.com/2026/03/human-strategy-ai-accelerated-workflow/
- https://en.wikipedia.org/wiki/Eyes_of_Sibiu
- https://www.digi24.ro/stiri/actualitate/social/care-este-explicatia-ochilor-la-casele-din-sibiu-857522
- https://en.wikipedia.org/wiki/Tursib

### Nu s-au putut deschide (403/410/404 sau PDF necitibil)
Afirmațiile care depind de ele sunt marcate „[doar din căutare]” în text: uxdesign.cc, MoMA, Dundee (Tigwell), JMIR, NAP, Napier, Planetizen, PDF-urile Transit RHB, PDF-ul BCU, Kimola, help.transitapp.com, uxplanet.
