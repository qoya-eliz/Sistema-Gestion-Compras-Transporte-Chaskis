// Abre la ventana de confirmación con los datos del botón pulsado
document.addEventListener('click', function (evento) {
  var boton = evento.target.closest('[data-confirmar]');
  if (!boton) {
    return;
  }
  var modal = document.getElementById('modal-confirmar');
  document.getElementById('formulario-confirmar').action = boton.dataset.accion;
  document.getElementById('titulo-confirmar').textContent = boton.dataset.titulo || 'Confirmar';
  document.getElementById('mensaje-confirmar').textContent = boton.dataset.confirmar;
  document.getElementById('boton-confirmar').textContent = boton.dataset.boton || 'Aceptar';
  bootstrap.Modal.getOrCreateInstance(modal).show();
});
