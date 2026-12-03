// Datos de pasajeros: «Soy este pasajero» copia los datos de la cuenta
document.addEventListener('DOMContentLoaded', function () {
  var casilla = document.getElementById('soy-pasajero');
  if (!casilla) {
    return;
  }
  var bloque = casilla.closest('[data-consulta-documento]');
  var tipo = bloque.querySelector('[data-doc-tipo]');
  var numero = bloque.querySelector('[data-doc-numero]');
  var nombres = bloque.querySelector('[data-doc-nombres]');
  var apellidos = bloque.querySelector('[data-doc-apellidos]');

  casilla.addEventListener('change', function () {
    if (!casilla.checked) {
      return;
    }
    tipo.value = casilla.dataset.tipo;
    numero.value = casilla.dataset.numero;
    nombres.value = casilla.dataset.nombres;
    apellidos.value = casilla.dataset.apellidos;
    // Dispara la consulta de DNI si corresponde
    numero.dispatchEvent(new Event('input', { bubbles: true }));
  });
});
