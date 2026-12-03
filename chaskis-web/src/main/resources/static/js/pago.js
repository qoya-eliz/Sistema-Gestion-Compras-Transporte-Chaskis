// Pago: comprobante, método, términos y pantalla «Procesando»
document.addEventListener('DOMContentLoaded', function () {
  var formulario = document.getElementById('formulario-pago');
  var boton = document.getElementById('boton-pagar');
  var acepto = document.getElementById('acepto');
  var bloqueBoleta = document.getElementById('bloque-boleta');
  var bloqueFactura = document.getElementById('bloque-factura');
  var tipos = formulario.querySelectorAll('input[name=tipoComprobante]');
  var metodos = formulario.querySelectorAll('input[name=metodo]');
  var elegirTitular = document.getElementById('elegir-titular');
  var tipoDoc = document.getElementById('tipoDocumento');
  var numero = document.getElementById('numeroDocumento');
  var nombres = document.getElementById('titular-nombres');
  var apellidos = document.getElementById('titular-apellidos');
  var nombreCliente = document.getElementById('nombreCliente');
  var enviando = false;

  function esFactura() {
    return document.getElementById('tipo-factura').checked;
  }

  function mostrarTipo() {
    bloqueBoleta.hidden = esFactura();
    bloqueFactura.hidden = !esFactura();
  }

  function metodoElegido() {
    var elegido = formulario.querySelector('input[name=metodo]:checked');
    return elegido ? elegido : null;
  }

  // El botón se habilita con un método y los términos aceptados
  function revisarBoton() {
    boton.disabled = !(metodoElegido() && acepto.checked);
  }

  // Un solo nombre completo viaja al servidor
  function unirNombre() {
    nombreCliente.value = (nombres.value.trim() + ' ' + apellidos.value.trim()).trim();
  }

  // Si la página vuelve con un nombre completo, se muestra en el primer campo
  if (nombreCliente.value && !nombres.value && !apellidos.value) {
    var partes = nombreCliente.value.split(' ');
    var mitad = Math.ceil(partes.length / 2);
    nombres.value = partes.slice(0, mitad).join(' ');
    apellidos.value = partes.slice(mitad).join(' ');
  }

  tipos.forEach(function (t) { t.addEventListener('change', mostrarTipo); });
  metodos.forEach(function (m) { m.addEventListener('change', revisarBoton); });
  acepto.addEventListener('change', revisarBoton);
  nombres.addEventListener('input', unirNombre);
  apellidos.addEventListener('input', unirNombre);

  // Los nombres que llena RENIEC no disparan «input»: se unen al enviar
  elegirTitular.addEventListener('change', function () {
    var opcion = elegirTitular.options[elegirTitular.selectedIndex];
    if (!opcion.value) {
      return;
    }
    tipoDoc.value = opcion.dataset.tipo;
    numero.value = opcion.dataset.numero;
    nombres.value = opcion.dataset.nombres;
    apellidos.value = opcion.dataset.apellidos;
    numero.dispatchEvent(new Event('input', { bubbles: true }));
    unirNombre();
  });

  formulario.addEventListener('submit', function (evento) {
    unirNombre();
    if (enviando) {
      return;
    }
    evento.preventDefault();
    if (boton.disabled) {
      return;
    }
    enviando = true;
    boton.disabled = true;
    var pantalla = document.getElementById('pantalla-procesando');
    // Logo del método elegido
    var logo = document.getElementById('logo-procesando');
    var elegido = metodoElegido();
    var fuente = elegido ? elegido.closest('.opcion-pago').querySelector('.logos .marco-imagen') : null;
    logo.innerHTML = fuente ? fuente.outerHTML : '';
    pantalla.classList.add('visible');
    // Unos segundos de espera, como un pago real
    setTimeout(function () { formulario.submit(); }, 2500);
  });

  mostrarTipo();
  revisarBoton();
  unirNombre();
});
