// Selección de asientos: marca, quita, renumera pasajeros y suma el total
document.addEventListener('DOMContentLoaded', function () {
  var formulario = document.getElementById('formulario-asientos');
  var precio = parseFloat(formulario.dataset.precio);
  var lista = document.getElementById('lista-elegidos');
  var vacio = document.getElementById('vacio-asientos');
  var campos = document.getElementById('campos-asientos');
  var contador = document.getElementById('contador-asientos');
  var total = document.getElementById('total-asientos');
  var cuenta = document.getElementById('cuenta-precio');
  var continuar = document.getElementById('boton-continuar');
  var botones = formulario.querySelectorAll('.asiento-elegir');
  // Asientos elegidos en el orden en que se hicieron clic
  var elegidos = [];

  function soles(valor) {
    return 'S/ ' + valor.toFixed(2);
  }

  function boton(numero) {
    return formulario.querySelector('.asiento-elegir[data-numero="' + numero + '"]');
  }

  function dibujar() {
    lista.innerHTML = '';
    campos.innerHTML = '';
    elegidos.forEach(function (numero, indice) {
      var lugar = boton(numero).dataset.lugar;
      var fila = document.createElement('li');
      fila.innerHTML = '<span class="numero">' + numero + '</span>' +
        '<span class="detalle"><strong>Pasajero ' + (indice + 1) + '</strong><br><small>' + lugar + '</small></span>' +
        '<span>' + soles(precio) + '</span>';
      var quitar = document.createElement('button');
      quitar.type = 'button';
      quitar.className = 'btn btn-sm btn-outline-secondary';
      quitar.setAttribute('aria-label', 'Quitar el asiento ' + numero);
      quitar.innerHTML = '<i class="bi bi-x-lg"></i>';
      quitar.addEventListener('click', function () { alternar(numero); });
      fila.appendChild(quitar);
      lista.appendChild(fila);

      var oculto = document.createElement('input');
      oculto.type = 'hidden';
      oculto.name = 'asientos';
      oculto.value = numero;
      campos.appendChild(oculto);
    });
    botones.forEach(function (b) {
      b.classList.toggle('elegido', elegidos.indexOf(parseInt(b.dataset.numero, 10)) >= 0);
    });
    vacio.hidden = elegidos.length > 0;
    contador.textContent = elegidos.length > 0 ? '· ' + elegidos.length : '';
    cuenta.textContent = elegidos.length + ' × ' + soles(precio);
    total.textContent = soles(elegidos.length * precio);
    continuar.disabled = elegidos.length === 0;
  }

  function alternar(numero) {
    var posicion = elegidos.indexOf(numero);
    if (posicion >= 0) {
      elegidos.splice(posicion, 1);
    } else {
      elegidos.push(numero);
    }
    dibujar();
  }

  botones.forEach(function (b) {
    b.addEventListener('click', function () { alternar(parseInt(b.dataset.numero, 10)); });
  });
  dibujar();
});
