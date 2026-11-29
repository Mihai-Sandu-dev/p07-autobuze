// Planificatorul (DS-autobuze-planificator, D-065): la „Acum”, data și ora sunt dezactivate, ca în mock.
// Fără JS rămân active, iar serverul le ignoră la „Acum”.
(function () {
  var acum = document.getElementById("r-acum");
  var ora = document.getElementById("r-ora");
  var campuri = [document.getElementById("zi-data"), document.getElementById("ora-data")];
  if (!acum || !ora) return;
  function aplica() {
    campuri.forEach(function (c) { if (c) c.disabled = !ora.checked; });
  }
  acum.addEventListener("change", aplica);
  ora.addEventListener("change", aplica);
  aplica();
})();
