import { chromium } from "playwright-core";
const [,, file, out] = process.argv;
const b = await chromium.launch({ executablePath: process.env.HOME + "/.cache/ms-playwright/chromium-1248/chrome-linux64/chrome" });
const p = await b.newPage({ viewport: { width: 1400, height: 1000 }, locale: "ro-RO" });
const errs = []; p.on("pageerror", e => errs.push(e.message)); p.on("console", m => m.type()==="error" && errs.push(m.text()));
await p.goto("file://" + file); await p.waitForTimeout(1500);
const shots = [["ghid",null],["statie","Vizitator"],["statie","Logat"],["harta","Implicit"],["harta","Căutare"],["harta","Aproape de mine"],["harta","Stație aleasă"],["acasa","Cu favorite"],["linie",null],["planificator","Rezultat"],["raport","Eroare"],["autentificare","Eroare"],["inregistrare","Eroare"],["admin",null],["eroare","404"],["statie","Fără plecări"]];
for (const w of ["360","1280"]) for (const t of ["light","dark"]) {
  await p.click(`.tb [data-w="${w}"]`); await p.click(`[data-tema="${t}"]`); await p.waitForTimeout(300);
  for (const [e,s] of shots) {
    if (t==="dark" && !["statie","harta","linie","ghid","planificator"].includes(e)) continue;
    await p.click(`[data-ecran="${e}"]`); await p.waitForTimeout(250);
    if (s) { await p.click(`[data-st="${s}"]`); await p.waitForTimeout(250); }
    await p.waitForTimeout(900);
    const ov = await p.evaluate(() => { const a = document.getElementById("app"); return a.scrollWidth - a.clientWidth; });
    if (ov > 0) errs.push(`overflow ${ov}px on ${e}/${s}/${w}`);
    await p.locator("#device").screenshot({ path: `${out}/${e}-${(s||"x").replace(/\s/g,"_")}.${t}.${w}.png` });
  }
}
// minute simulation check
await p.click(`[data-ecran="statie"]`); await p.click(`[data-st="Vizitator"]`); for (let i=0;i<2;i++){ await p.click("#tb-minut"); await p.waitForTimeout(500); }
await p.locator("#device").screenshot({ path: `${out}/statie-minut2.light.1280.png` });
console.log(errs.join("\n") || "no errors");
await b.close();
