# Cercetare frontend: aplicație de transport public, mobile-first (Thymeleaf + CSS + JS simplu)

Data cercetării: 2026-12-10. Fiecare afirmație are sursa deschisă în această sesiune.
Ce nu am verificat e marcat **[din memorie, neverificat]**. Datele caniuse sunt cele din
paginile citite azi; caniuse listează doar ultima versiune de Chrome for Android (158), deci
„Chrome Android 158” înseamnă „versiunea curentă suportă”, nu „abia de la 158”.

Starea repo-ului verificată (nu e cercetare web): Leaflet **1.9.4** local
(`src/main/resources/static/leaflet/leaflet.js`), tile-uri `tile.openstreetmap.org`, fonturi
`--font-text: system-ui, -apple-system, "Segoe UI", Roboto, sans-serif`.

---

## 1. Mișcare (motion)

### 1.1 View Transitions între pagini (cross-document) — cea mai potrivită pentru un site MPA
- Se activează doar din CSS, pe **ambele** pagini: `@view-transition { navigation: auto; }`.
  Nu trebuie `document.startViewTransition()`. Paginile trebuie să fie same-origin, fără
  redirect cross-origin; contează doar navigările `traverse`/`push`/`replace` pornite din
  pagină (nu bara de adresă, bookmark sau reload).
  Surse: https://developer.mozilla.org/en-US/docs/Web/CSS/@view-transition ,
  https://developer.chrome.com/docs/web-platform/view-transitions/cross-document
- Suport (caniuse, citit azi, https://caniuse.com/cross-document-view-transitions):

  | Browser | Suport |
  |---|---|
  | Chrome | 126+ |
  | Edge | 126+ |
  | Safari macOS | 18.2+ |
  | Safari iOS | 18.2+ |
  | Chrome Android | da (158, curent) |
  | Firefox | parțial 144–164 (143: dezactivat implicit); Firefox Android 161 parțial |
  | Samsung Internet | **nu** (4–31) |
  | Global | 89,9 % (87,99 % complet + 1,91 % parțial) |

  Pagina Chrome Developers indică Firefox 162 pentru cross-document; caniuse îl marchează
  „parțial”. MDN marchează `@view-transition` „Limited availability” (nu Baseline).
  Concluzie: **îmbunătățire progresivă** — unde nu merge, navigarea e normală.
- Evenimente `pageswap` (pe pagina veche) și `pagereveal` (pe cea nouă) permit setarea
  `view-transition-name` „just in time” și alegerea animației după URL
  (`navigation.activation`). Numele se scot după ce s-au făcut snapshot-urile, ca să
  meargă back/forward (bfcache). Sursa: Chrome Developers (link de mai sus).
- Capcane (aceeași sursă): în Chrome, o navigare > 4 s sare tranziția (`TimeoutError`);
  `<link rel="expect" blocking="render">` amână prima randare — „folosiți cu grijă”, doar
  măsurând Core Web Vitals. Prerender (Speculation Rules) ajută la încărcarea rapidă.
- Speculation Rules (prerender/prefetch): Chrome/Edge 109 (bază), `eagerness` 121; pagina
  Chrome marchează și Safari 27.3 și Firefox TP. Pe mobil `moderate` folosește euristici de
  viewport. Costă bandă/memorie; e un hint, nu o garanție.
  Sursa: https://developer.chrome.com/docs/web-platform/prerender-pages

### 1.2 Easing tip „arc” (spring) cu `linear()`
- `linear()` = curbă din segmente între puncte; valori > 1 permise → overshoot/bounce.
  Baseline **widely available**, disponibil cross-browser din decembrie 2023.
  Sursa: https://developer.mozilla.org/en-US/docs/Web/CSS/easing-function/linear
- Versiuni (Chrome Developers): Chrome 113, Edge 113, Firefox 112, Safari 17.2.
  Generator: Linear Easing Generator (Jake Archibald, Adam Argyle,
  https://linear-easing-generator.netlify.app/) cu preseturi Spring, Bounce, Material emphasized.
  Sursa: https://developer.chrome.com/docs/css-ui/css-linear-easing-function

### 1.3 Durate și easing
- NN/g: feedback simplu ~100 ms; schimbări mari (ex. modal) 200–300 ms; în general 100–400 ms,
  niciodată peste 500 ms. Intrările puțin mai lungi decât ieșirile (ex. 300 ms vs 200–250 ms).
  Ease-out pentru intrări, ease-in pentru ieșiri; linear arată nenatural. Cu cât o animație
  apare mai des, cu atât trebuie să fie mai scurtă și mai discretă.
  Sursa: https://www.nngroup.com/articles/animation-duration/
- Tokenii de durată Material 3: pagina nu s-a putut citi (conținut randat în JS) → nu îi dau.

### 1.4 Doar `transform` și `opacity`
- Rămân pe compozitor; `top`/`left` declanșează layout și pierd cadre. `will-change` doar
  când vezi o problemă, nu preventiv.
  Sursa: https://web.dev/articles/animations-guide
- CLS: animați `transform`, nu `top`, `left`, `box-shadow`.
  Sursa: https://web.dev/articles/optimize-cls

### 1.5 `prefers-reduced-motion`
- Valori `no-preference` / `reduce`; Baseline widely available din ian. 2020. În `reduce`
  înlocuiți scalări/pan/parallax cu fade sau schimbare de culoare.
  Sursa: https://developer.mozilla.org/en-US/docs/Web/CSS/@media/prefers-reduced-motion
- „Reduced motion doesn't mean no motion” — păstrați opacitatea, scoateți transform-ul.
  Sursa: https://web.dev/articles/building/a-split-button-component

### 1.6 `@starting-style` (animații de intrare, inclusiv din `display:none`)
- Definește valorile „de la” pentru prima randare sau ieșirea din `display:none`; cu
  `transition-behavior: allow-discrete` pe `display` (și `overlay` pentru popover/dialog)
  merge și animația de ieșire. Baseline 2024 (newly available, aug. 2024).
  Sursa: https://developer.mozilla.org/en-US/docs/Web/CSS/@starting-style
- caniuse (https://caniuse.com/mdn-css_at-rules_starting-style): Chrome 117+, Edge 117+,
  Firefox 129+, Safari / iOS 17.5+, Samsung 24+, Chrome Android da; global 93,48 %.

### 1.7 Animarea înălțimii `auto` și `<details>`
- `interpolate-size: allow-keywords` (pe `:root`) permite tranziția spre `height:auto`;
  `calc-size()` pentru calcule. Fără suport → fără animație, pagina merge.
  Sursa: https://developer.chrome.com/docs/css-ui/animate-to-height-auto
- `interpolate-size` (https://caniuse.com/mdn-css_properties_interpolate-size): Chrome 129+,
  Edge 129+, Samsung 28+, Chrome Android da; **Firefox nu, Safari stabil nu** (doar TP);
  global 74,26 %.
- `::details-content` (https://caniuse.com/mdn-css_selectors_details-content): Chrome 131+,
  Edge 131+, Firefox 143+, Safari / iOS 18.4+, Samsung 29+; global 89,98 %. Necesar pentru a
  anima și închiderea.

### 1.8 Animații legate de scroll (scroll-driven)
- `animation-timeline: scroll()` / `view()`; folosiți `@supports` ca fallback.
  Sursa: https://developer.mozilla.org/en-US/docs/Web/CSS/CSS_scroll-driven_animations
- `animation-timeline` (https://caniuse.com/mdn-css_properties_animation-timeline):
  Chrome 115+, Edge 115+, Firefox 159+, Safari / iOS 26.0+, Samsung 23+; global 90,07 %.

---

## 2. UI „dintr-o privire” pe mobil

- **Thumb zone:** cercetarea lui Steven Hoober — 49 % țin telefonul cu o mână; Josh Clark:
  75 % din interacțiuni cu degetul mare. Linkurile frecvente în zona ușor accesibilă; meniurile
  fixe jos (exemplul Airbnb) merg pentru destinațiile frecvente; zone de swipe ≥ 45 px.
  Sursa: https://www.smashingmagazine.com/2016/09/the-thumb-zone-designing-for-mobile-users/
  (articol din 2016 — principiul e valabil, cifrele sunt vechi).
- **Bottom nav vs top nav pe web mobil:** nu am găsit o sursă 2024–2026 deschisă care să
  tranșeze; recomandarea „acțiuni primare jos” vine din sursa thumb-zone de mai sus.
  Restul: **[din memorie, neverificat]** — bara de jos trebuie să țină cont de
  `env(safe-area-inset-bottom)` și de bara browserului pe iOS.
- **Bottom sheet peste hartă, fără framework:** tehnica modernă = un container cu
  `overflow-y: scroll; scroll-snap-type: y mandatory`, puncte de snap ca pseudo-elemente
  poziționate cu o variabilă `--snap`; harta rămâne pe tot ecranul.
  Sursa: https://dev.to/viliket/native-like-bottom-sheets-on-the-web-the-power-of-modern-css-ld6
  Capcane iOS Safari din articol: scroll-ul nu se propagă de la copii cu
  `pointer-events:auto` la părinte cu `pointer-events:none` (WebKit bug 183870, workaround
  cu 1 px overflow orizontal sub `@supports (-webkit-touch-callout: none)`); Safari/Firefox
  re-snap după schimbări de layout. Varianta modală: `<dialog>` pentru focus.
  Bibliotecă existentă: `pure-web-bottom-sheet` (MIT, v0.7.0 — licența din rezultatul căutării,
  README https://cdn.jsdelivr.net/npm/pure-web-bottom-sheet@0.7.0/README.md, necitit integral).
  Scroll snap e îmbunătățire progresivă; `@supports (scroll-snap-align: start)` dacă e nevoie
  (https://web.dev/articles/css-scroll-snap).
- **Header sticky:** atenție la WCAG 2.4.11 (mai jos) — un header/footer sticky nu are voie să
  acopere complet elementul focalizat; soluția „sufficient” C43 este `scroll-padding`.
  Sursa: https://www.w3.org/WAI/WCAG22/Understanding/focus-not-obscured-minimum.html
- **Ținte mari:** minim 24×24 CSS px (2.5.8, AA); 44×44 recomandat pentru controalele
  importante (2.5.5). Excepție explicită: pini de hartă denși („essential”).
  Sursa: https://www.w3.org/WAI/WCAG22/Understanding/target-size-minimum.html
- **Cifre tabulare:** `font-variant-numeric: tabular-nums` (OpenType `tnum`) — orele de plecare
  se aliniază pe coloană. Baseline widely available din ian. 2020.
  Sursa: https://developer.mozilla.org/en-US/docs/Web/CSS/font-variant-numeric

---

## 3. Tipografie

### 3.1 Stiva de sistem vs un singur font variabil self-hosted
- Stiva actuală (`system-ui, …, Roboto, sans-serif`) costă 0 octeți. Pe Android rezultă Roboto,
  care are ș/ț cu virgulă **[din memorie, neverificat]**.
- Recomandări web.dev: doar WOFF2; `preload` cu `crossorigin` (și la self-hosting), cu măsură;
  `@font-face` inline în `<head>`; self-hosting ca să eviți conexiuni externe; subsetare
  (glyphhanger, subfont). `font-display`: `swap` = text imediat, dar poate muta conținutul;
  `optional` = fontul doar dacă vine în ~100 ms, fără layout shift, folosit din cache la
  navigările următoare.
  Sursa: https://web.dev/learn/performance/optimize-web-fonts
- CLS de la fonturi: `font-display: optional`, fallback apropiat, `size-adjust` și overrides.
  Sursa: https://web.dev/articles/optimize-cls
- `unicode-range`: fișierul se descarcă doar dacă pagina folosește un caracter din interval;
  Baseline widely available din iulie 2015.
  Sursa: https://developer.mozilla.org/en-US/docs/Web/CSS/@font-face/unicode-range

### 3.2 Diacriticele românești — verificare concretă
CSS-ul Google Fonts (cerut azi cu UA Chrome) împarte fontul în subseturi `latin`
(`U+0000-00FF, …`) și `latin-ext` (`U+0100-02BA, …`). Așadar:
- â (U+00E2), î (U+00EE) → `latin`;
- ă (U+0103), Ș ș (U+0218/0219), Ț ț (U+021A/021B) → `latin-ext`.

**Orice pagină în română descarcă ambele subseturi.** Mărimi WOFF2 măsurate azi (variabile, toate greutățile):

| Font | latin | latin-ext | Total pentru RO |
|---|---|---|---|
| Atkinson Hyperlegible Next (200–800) | 34,0 KB | 19,1 KB | ~53 KB |
| Inter (100–900) | 48,4 KB | 85,2 KB | ~134 KB |

Variantă mai ieftină: un singur fișier self-hosted, subsetat la Basic Latin + ăâîșțĂÂÎȘȚ +
cifre/punctuație (glyphhanger/pyftsubset) **[mărimea rezultată neverificată]**.

### 3.3 Fonturi cu licență deschisă
| Font | Licență | Note | Sursa |
|---|---|---|---|
| Inter | SIL OFL 1.1 („Inter” = Reserved Font Name) | variabil; are cifre tabulare, zero tăiat | https://github.com/rsms/inter |
| Atkinson Hyperlegible (+ Next, 2025; Mono) | pe site-ul Braille Institute: „free for personal use and all commercial applications” cu EULA; Next: 7 greutăți + variabil, 150+ limbi | gândit pentru vedere slabă | https://www.brailleinstitute.org/freefont/ ; licența OFL pe Google Fonts **[neverificat — pagina nu s-a randat]** |
| Public Sans | SIL OFL 1.1 | are cifre tabulare; variabila „experimentală”; **nu mai e întreținut activ** | https://github.com/uswds/public-sans |
| IBM Plex (Sans, Mono, Condensed…) | OFL 1.1 | latin extins; pagina nu menționează variabile | https://github.com/IBM/plex |
| Overpass, B612, Fira Sans | **[din memorie, neverificat]** OFL | nu le-am deschis | — |

---

## 4. Culoare: OKLCH, `color-mix()`, `light-dark()`, dark mode
- `oklch(L C H / A)`: L 0–1 (luminozitate percepută), C ≈ 0–0,4 (cromă), H unghi (atenție:
  0deg e magenta, nu roșu ca în HSL). Sintaxă relativă: `oklch(from var(--c) calc(l + .15) c h)`.
  Baseline widely available din mai 2023.
  Sursa: https://developer.mozilla.org/en-US/docs/Web/CSS/color_value/oklch
- `color-mix(in oklab|oklch|srgb, a p%, b)`: spațiu implicit `oklab`; `oklch` păstrează croma
  (nu „griuiește”); `srgb` poate da amestecuri întunecate/gri. Transparență:
  `color-mix(in srgb, var(--c) 25%, transparent)`. Baseline widely available (pagina MDN).
  Sursa: https://developer.mozilla.org/en-US/docs/Web/CSS/color_value/color-mix
- `light-dark(a, b)`: cere `color-scheme: light dark` pe `:root`; Baseline widely available
  (MDN spune „din mai 2024”).
  Sursa: https://developer.mozilla.org/en-US/docs/Web/CSS/color_value/light-dark
- Contrast: text 4,5:1; text mare (≥ 18 pt / 14 pt bold ≈ 24 px / 18,5 px) 3:1; pragurile
  nu se rotunjesc. Sursa: https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html
- Bune practici dark mode (nu fundal negru pur, scade croma accentelor, umbre → suprafețe
  mai deschise): **[din memorie, neverificat]**.

---

## 5. Leaflet pe mobil

- **Clustering:** `Leaflet.markercluster` (MIT). `addLayers` ~0,4 s pentru 200 000 de
  markere pe desktop; `chunkedLoading` pentru dispozitive lente. Opțiuni: `maxClusterRadius`
  (80 px implicit), `disableClusteringAtZoom`, `spiderfyOnMaxZoom` (implicit true).
  Plugin 2.0 suportă Leaflet 1.9 și 2.0; pentru 1.0–1.8 → 1.5.3.
  Sursa: https://github.com/Leaflet/Leaflet.markercluster
  Ar fi o dependență nouă → PROPOSAL în acest repo.
- **500 de markere fără plugin:** `preferCanvas: true` — „Whether Paths should be rendered on a
  Canvas renderer” (implicit SVG) — se aplică la `circleMarker` (Path), nu la `Marker`/`DivIcon`
  (DOM). Sursa: https://leafletjs.com/reference-1.9.4.html . Că 500 de `circleMarker` pe Canvas
  sunt fluide pe mobil: **[din memorie, neverificat]** — de măsurat.
- **Markere custom:** `L.divIcon({ className, html, iconSize })` — HTML/SVG arbitrar, stilizat
  din CSS (clasa implicită `leaflet-div-icon`).
  Sursa: https://leafletjs.com/reference.html (doc. pentru 2.0.0-beta.6; opțiunile sunt aceleași
  ca în 1.x **[din memorie, neverificat]**). Leaflet 2.0 este încă **beta** (beta.6).
- **Tile-uri OSM (folosite acum):** atribuire vizibilă (de obicei dreapta-jos, neascunsă);
  Referer valid (nu setați un `Referrer-Policy` care îl blochează); respectați cache-ul;
  interzise: offline/„save area”, prefetch de tile-uri nevăzute, scanări. Serviciu best-effort,
  fără SLA; accesul poate fi retras fără anunț; serviciile comerciale să fie atente.
  Sursa: https://operations.osmfoundation.org/policies/tiles/
- **CARTO (Positron `light_all`, Dark Matter `dark_all`, Voyager):** din 2026 **cheie API
  obligatorie** (fără cheie → watermark). Gratuit: 5 M cereri/lună necomercial, 1 M comercial;
  de la 1 decembrie 2026 regula planului plătit se aplică tuturor peste limită. Atribuire
  „prominent and conspicuous” pentru OpenStreetMap **și** CARTO. URL raster:
  `https://{s}.basemaps.cartocdn.com/{style}/{z}/{x}/{y}{scale}.png?key=…`.
  Surse: https://github.com/CartoDB/basemap-styles , https://carto.com/legal/basemap-terms/
  Avantaj: `dark_all` dă o hartă potrivită pentru tema întunecată. Cheia = secret de config,
  nu în git.
- Alternativă fără cheie pentru harta întunecată: filtru CSS pe stratul de tile-uri
  (`filter: invert(1) hue-rotate(180deg)`) — **[din memorie, neverificat]**; atenție la contrast.

---

## 6. Încărcare, performanță percepută, Core Web Vitals
- Praguri „good” la percentila 75, separat mobil/desktop: **LCP ≤ 2,5 s, INP ≤ 200 ms,
  CLS ≤ 0,1**. INP stabil din 2024 (a înlocuit FID).
  Sursa: https://web.dev/articles/vitals
- CLS: `width`/`height` sau `aspect-ratio` pe imagini; spațiu rezervat (`min-height`) pentru
  conținut târziu; skeleton/placeholder dacă durează > 500 ms; înlocuire în container de
  mărime fixă. Sursa: https://web.dev/articles/optimize-cls
- **bfcache** (important pentru MPA ca al nostru): restaurare instant la Înapoi. Îl blochează
  `unload` și, istoric, `Cache-Control: no-store`; folosiți `pagehide`. Test: DevTools →
  Application → Back-forward Cache. Sursa: https://web.dev/articles/bfcache
- **Atenție Spring Security:** implicit trimite
  `Cache-Control: no-cache, no-store, max-age=0, must-revalidate` (dacă aplicația nu setează
  propriile headere). Asta poate scoate paginile publice din bfcache.
  Sursa: https://docs.spring.io/spring-security/reference/features/exploits/headers.html
  De verificat în aplicație dacă Spring Security e activ pe paginile publice (D-009 are login).

---

## 7. Accesibilitate (WCAG 2.2) — puncte de control
| SC | Nivel | Ce cere | Sursa |
|---|---|---|---|
| 2.5.8 Target Size (Minimum) | AA | ≥ 24×24 CSS px sau spațiere; excepții: inline, UA, essential (pini denși), echivalent | https://www.w3.org/WAI/WCAG22/Understanding/target-size-minimum.html |
| 2.5.5 Target Size (Enhanced) | (mai strict) | 44×44 CSS px | idem |
| 2.4.11 Focus Not Obscured (Minimum) | AA | focusul nu e ascuns complet de header/footer sticky sau dialog nemodal; C43 = `scroll-padding` | https://www.w3.org/WAI/WCAG22/Understanding/focus-not-obscured-minimum.html |
| 2.4.13 Focus Appearance | AAA | indicator cu aria ≥ contur de 2 CSS px, schimbare ≥ 3:1 | https://www.w3.org/WAI/WCAG22/Understanding/focus-appearance.html |
| 2.3.3 Animation from Interactions | AAA | mișcarea declanșată de interacțiune se poate opri; C39 = `prefers-reduced-motion` | https://www.w3.org/WAI/WCAG22/Understanding/animation-from-interactions.html |
| 1.4.3 Contrast (Minimum) | AA | 4,5:1 / 3:1 text mare | https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html |

---

## Ce se poate face cu stack-ul nostru (CSS + JS simplu)

Toate sunt îmbunătățiri progresive: fără suport, pagina funcționează identic. Fiecare
bucată e o sugestie — în acest repo trece prin `/plan` (și PROPOSAL unde atinge o decizie
sau aduce o dependență).

**A. Tranziții între pagini (0 JS), cu respect pentru reduced motion**
```css
@media (prefers-reduced-motion: no-preference) {
  @view-transition { navigation: auto; }
}
::view-transition-old(root),
::view-transition-new(root) { animation-duration: 200ms; }

/* element comun între lista de stații și pagina stației */
.station-title { view-transition-name: station-title; } /* nume unic pe pagină */
```
Numele trebuie să fie unic pe pagină; pentru liste, setați-l „just in time” în `pageswap`
(vezi Chrome Developers).

**B. Tokeni de mișcare, inclusiv un „spring” cu `linear()`**
```css
:root {
  --dur-fast: 120ms;   /* feedback (NN/g ~100 ms) */
  --dur-med: 240ms;    /* panouri, sheet (NN/g 200–300 ms) */
  --ease-out: cubic-bezier(.2, .8, .2, 1);
  /* generat cu linear-easing-generator.netlify.app (preset Spring); valorile de mai jos
     sunt ilustrative — regenerați-le */
  --ease-spring: linear(0, 0.35 12%, 0.82 28%, 1.04 45%, 1.01 62%, 1);
}
@media (prefers-reduced-motion: reduce) {
  :root { --dur-fast: 0ms; --dur-med: 0ms; }
}
.sheet { transition: transform var(--dur-med) var(--ease-spring); }
```

**C. Intrare pentru un banner/panou inserat din server (fără JS)**
```css
.notice {
  transition: opacity var(--dur-med) var(--ease-out),
              transform var(--dur-med) var(--ease-out);
  @starting-style { opacity: 0; transform: translateY(8px); }
}
```

**D. `<details>` animat (orare pliabile)**
```css
:root { interpolate-size: allow-keywords; }      /* Chromium; restul: fără animație */
details::details-content {
  block-size: 0; overflow: clip;
  transition: block-size var(--dur-med) var(--ease-out),
              content-visibility var(--dur-med) allow-discrete;
}
details[open]::details-content { block-size: auto; }
```
(Animează înălțimea, nu transform — acceptabil pentru un element mic; altfel lăsați fără.)

**E. Ore de plecare aliniate și lizibile**
```css
.departure-time { font-variant-numeric: tabular-nums; }
```

**F. Ținte de atingere și focus**
```css
.btn, .nav a { min-block-size: 44px; min-inline-size: 44px; }   /* 2.5.8 cere ≥ 24 */
:focus-visible { outline: 2px solid var(--focus); outline-offset: 2px; }
html { scroll-padding-top: var(--header-h); scroll-padding-bottom: var(--bottomnav-h); } /* 2.4.11 / C43 */
```

**G. Bară de navigare jos, cu safe area**
```css
.bottom-nav {
  position: sticky; inset-block-end: 0;
  padding-block-end: env(safe-area-inset-bottom);
  background: var(--surface);
}
```
(necesită `<meta name="viewport" content="…, viewport-fit=cover">` **[din memorie, neverificat]**)

**H. Bottom sheet peste hartă, doar cu scroll snap**
```html
<div class="map-layout">
  <div id="map"></div>
  <div class="sheet-track">         <!-- containerul de scroll -->
    <div class="snap" style="--snap: 30%"></div>
    <section class="sheet">…lista de plecări…</section>
  </div>
</div>
```
```css
.map-layout { position: relative; block-size: 100dvh; }
#map { position: absolute; inset: 0; }
.sheet-track {
  position: absolute; inset: 0;
  overflow-y: scroll; scroll-snap-type: y mandatory;
  pointer-events: none;                 /* harta rămâne interactivă dedesubt */
}
.sheet-track::before { content: ""; display: block; block-size: 70dvh; } /* spațiu gol peste hartă */
.snap { position: absolute; inset-block-start: var(--snap); block-size: 1px; scroll-snap-align: start; }
.sheet { pointer-events: auto; scroll-snap-align: start; min-block-size: 100dvh;
         background: var(--surface); border-radius: 16px 16px 0 0; }
```
Schiță după tehnica din articolul dev.to; pe iOS Safari aveți nevoie de workaround-ul pentru
WebKit bug 183870 (vezi §2). Testați pe telefon real.

**I. Culori derivate în OKLCH**
```css
:root {
  color-scheme: light dark;
  --brand: oklch(55% 0.15 250);
  --brand-weak: color-mix(in oklch, var(--brand) 15%, var(--surface));
  --brand-hover: oklch(from var(--brand) calc(l - 0.06) c h);
  --surface: light-dark(oklch(99% 0.005 250), oklch(20% 0.01 250));
}
```
(Repo-ul are deja teme light/dark pe tokeni — `light-dark()` nu e obligatoriu; poate simplifica.)

**J. Leaflet: 500 de stații fluid și cu aspect propriu**
```js
const map = L.map('map', { preferCanvas: true });
const stops = L.layerGroup().addTo(map);
for (const s of data) {
  L.circleMarker([s.lat, s.lon], { radius: 6, weight: 2, className: 'stop-dot' })
   .bindTooltip(s.name).addTo(stops);
}
```
Sau `L.divIcon({ className: 'stop-pin', html: '<svg …/>', iconSize: [24, 24] })` pentru pini
stilizați din CSS (DOM; mai scump la sute de bucăți). Clustering = PROPOSAL (dependență nouă).

**K. Font (dacă se dorește unul), fără layout shift**
```html
<link rel="preload" href="/fonts/ui-ro.woff2" as="font" type="font/woff2" crossorigin>
```
```css
@font-face {
  font-family: "UI";
  src: url("/fonts/ui-ro.woff2") format("woff2");
  font-weight: 200 800;
  font-display: optional;  /* fără shift; prima vizită poate rămâne pe fontul de sistem */
}
:root { --font-text: "UI", system-ui, -apple-system, "Segoe UI", Roboto, sans-serif; }
```
Un singur fișier subsetat care include ăâîșț (altfel Google Fonts trimite 2 subseturi).

**L. bfcache pe paginile publice**
Verificați headerul `Cache-Control` al paginilor publice; dacă vine `no-store` de la Spring
Security, setați explicit `no-cache` pe ele (aplicația care își pune propriile headere
„câștigă”, conform docs Spring). Nu folosiți `unload` în JS.
