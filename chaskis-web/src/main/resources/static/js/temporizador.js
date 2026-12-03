// Cuenta regresiva de la reserva: parte de los segundos que calculó el servidor
document.addEventListener('DOMContentLoaded', function () {
  var reloj = document.getElementById('temporizador');
  if (!reloj) {
    return;
  }
  var texto = document.getElementById('tiempo-restante');
  var fin = Date.now() + parseInt(reloj.dataset.segundos, 10) * 1000;
  var terminado = false;

  function dos(numero) {
    return (numero < 10 ? '0' : '') + numero;
  }

  function actualizar() {
    var restante = Math.max(0, Math.ceil((fin - Date.now()) / 1000));
    texto.textContent = dos(Math.floor(restante / 60)) + ':' + dos(restante % 60);
    // Último minuto en rojo
    reloj.classList.toggle('urgente', restante <= 60);
    if (restante === 0 && !terminado) {
      terminado = true;
      document.querySelectorAll('form button[type=submit]').forEach(function (b) { b.disabled = true; });
      var ventana = document.getElementById('modal-tiempo');
      if (ventana) {
        bootstrap.Modal.getOrCreateInstance(ventana).show();
      }
    }
  }
  actualizar();
  setInterval(actualizar, 250);
});
