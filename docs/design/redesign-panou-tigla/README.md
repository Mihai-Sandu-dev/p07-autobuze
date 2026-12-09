# Redesign „Panou și țiglă” — propunere (2026-12-10)

**Stare: draft, neaprobat.** Nimic de aici nu e decizie. Ce se adoptă trece prin `/plan` și PROPOSAL (AGENTS.md → The gate).

## De unde încep
1. **Capturile** din `capturi/` se văd direct pe GitHub: fiecare ecran în noul design, light/dark, 360/1280 px.
   Cele mai importante: `statie-vizitator.light.360.png`, `statie-logat.dark.1280.png`, `harta-cautare.light.360.png`,
   `planificator-rezultat.light.360.png`, `ghid.light.1280.png` (paleta, tipografia, mișcarea, anti-„AI slop”).
2. **Mockul interactiv**: `../mocks/redesign-panou-tigla.html`. Pe GitHub se vede doar codul. Ca să-l folosești:
   clonezi repo-ul, treci pe branch-ul `propunere/redesign-panou-tigla` și deschizi fișierul în browser.
   Are nevoie de internet pentru Leaflet, tile-urile OSM și fontul Barlow.
   Din bara de sus alegi ecranul, starea, tema, lățimea, fontul (A/B) și mișcarea, plus „Simulează un minut”.
3. **Rapoartele** din `rapoarte/`, scrise de 6 agenți (2026-12-09/10). Fiecare afirmație are sursa (URL sau captură);
   ce nu e verificat e marcat „[din memorie, neverificat]”.

| Raport | Ce conține |
|---|---|
| `rapoarte/inventory.md` | Inventarul exact al ecranelor și stărilor de azi (texte, roluri, erori), din cod și capturi |
| `rapoarte/design-critique.md` | Critica vizuală ecran cu ecran, cu decizia D- atinsă de fiecare mutare |
| `rapoarte/design-direction.md` | Direcția vizuală propusă: tokeni, contrast calculat, fonturi, mișcare, componente |
| `rapoarte/research-apps.md` | Ce fac Transit, Citymapper, Moovit, Google/Apple Maps, TfL Go, SBB, Info STB, Tranzy; 15 tipare potrivite pentru orar static |
| `rapoarte/research-frontend.md` | Bune practici frontend (View Transitions, `linear()`, `@starting-style`, fonturi, Leaflet, WCAG 2.2), cu suport în browsere |
| `rapoarte/research-trends.md` | Ce vor călătorii, trenduri 2025–2026, semnele „AI slop” și lista „ce evităm / ce facem” |

## Diferență între raport și mock
`design-direction.md` propune un fundal **crem cald** (#f5f1ea) cu accent teracota. În mock fundalul a fost mutat pe un
**gri-hârtie neutru** (#f3f3f1 light, #141413 dark), pentru că „crem + teracota” e un tipar frecvent la designul generat
de AI. Contrastul a fost recalculat (text 15,49; secundar ≥ 5,54; borduri ≥ 3,17; accent ≥ 6,21). Valorile valabile
sunt cele din mock (`:root`-ul `.app` din `<style>`).

## Ce ar trebui aprobat (dacă se adoptă)
- **D-042**: ar fi înlocuit (paleta rece, umbrele pe carduri și butoane).
- **D-027**: fontul de semnalistică (A: Barlow Semi Condensed, SIL OFL 1.1, găzduit în proiect; B: fără font descărcat), razele și tokenii de mișcare.
- **D-078 / D-028**: cardul stației devine rând; „Raportează o abatere” intră în rândul desfăcut.
- **D-073**: „Trebuiau să treacă” e strânsă la un rând.
- **D-071**: doar forma etichetei (plăcuță în loc de pastilă); calculul culorii rămâne, cu amestecul dark pe noua suprafață.
- **D-065**: data și ora ascunse la „Acum” în planificator; durata totală calculată pe server.
- Texte noi: „Orele sunt după orarul Tursib, nu în timp real.”, „ultima azi”, „Când vine autobuzul, în Sibiu.”.

## Date și unelte
- Datele din mock sunt reale: stațiile (513), traseul, stațiile și orarul liniei 19 vin din feed-ul public Tursib (descărcat 2026-12-09);
  plecările și textele vin din capturile și șabloanele aplicației (commit `fa02a2e`).
- `unelte/extract.py` și `unelte/orar.py` extrag datele din feed (`python3 -I extract.py <folder-feed> data.json`);
  `unelte/contrast.py` calculează contrastul WCAG; `unelte/shot.mjs` face capturile cu Playwright (`playwright-core`, Chromium local).
