// Buscador del inicio: origen distinto del destino y fecha desde hoy
document.addEventListener('DOMContentLoaded', function () {
  var formulario = document.getElementById('formulario-busqueda');
  if (!formulario) {
    return;
  }
  var origen = document.getElementById('origen');
  var destino = document.getElementById('destino');
  var fecha = document.getElementById('fecha');
  var error = document.getElementById('error-busqueda');

  // El destino no puede ser el mismo origen
  function ajustarDestino() {
    Array.prototype.forEach.call(destino.options, function (opcion) {
      opcion.disabled = opcion.value !== '' && opcion.value === origen.value;
    });
    if (destino.value === origen.value) {
      destino.value = '';
    }
  }
  origen.addEventListener('change', ajustarDestino);
  ajustarDestino();

  formulario.addEventListener('submit', function (evento) {
    var mensaje = '';
    if (!origen.value || !destino.value || !fecha.value) {
      mensaje = 'Elige el origen, el destino y la fecha';
    } else if (origen.value === destino.value) {
      mensaje = 'El origen y el destino deben ser distintos';
    } else if (fecha.value < fecha.min) {
      mensaje = 'La fecha de ida no puede ser anterior a hoy';
    }
    error.textContent = mensaje;
    if (mensaje) {
      evento.preventDefault();
    }
  });
});
