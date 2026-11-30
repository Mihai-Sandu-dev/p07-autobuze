// Cloudflare Worker de keep-alive (cron */10 * * * *): o cerere la 10 minute ține aplicația de pe Render gratuit
// trează (altfel adoarme după 15 minute fără cereri: pornire de ~50 s și sesiuni pierdute).
// Rulează în contul Cloudflare al autorului; aici e doar copia codului. Decizia: PROPOSAL D-077.
export default { async scheduled(event, env, ctx) {
  ctx.waitUntil(fetch("https://autobuze.onrender.com/")); } };
