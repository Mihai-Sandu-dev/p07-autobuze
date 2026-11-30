// Tab-urile orarului de pe pagina de linie (D-076), ca îmbunătățire progresivă: cele trei coloane sunt deja în
// HTML, deci un click arată coloana aleasă pe loc, în toate sensurile, fără reîncărcare și fără să se miște pagina.
// URL-ul primește ?zi=… (history.replaceState), aria-current trece pe tab, iar focusul rămâne pe el.
// Fără JS, linkurile reîncarcă pagina la orarul sensului (?zi=…&sens=…#orar-…).
(function () {
  const ZILE = ["lucratoare", "sambata", "duminica"];
  document.addEventListener("click", e => {
    const tab = e.target.closest(".zile-tab a");
    if (!tab || e.ctrlKey || e.metaKey || e.shiftKey || e.button !== 0) return;
    const zi = ZILE.indexOf(new URL(tab.href).searchParams.get("zi"));
    if (zi < 0) return;
    e.preventDefault();
    for (const table of document.querySelectorAll("table.orar")) table.dataset.zi = String(zi);
    for (const nav of document.querySelectorAll(".zile-tab")) {
      nav.querySelectorAll("a").forEach((a, i) => {
        if (i === zi) a.setAttribute("aria-current", "page"); else a.removeAttribute("aria-current");
      });
    }
    const url = new URL(location.href);
    url.searchParams.set("zi", ZILE[zi]);
    url.searchParams.delete("sens");
    url.hash = "";
    history.replaceState(null, "", url);
  });
})();
