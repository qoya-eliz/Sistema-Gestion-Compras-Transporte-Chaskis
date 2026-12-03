// Consulta de DNI y RUC: llena los datos y los bloquea (readonly) si se encontraron
//
// Uso en HTML (varios bloques por página):
//   <div data-consulta-documento data-url-dni="/consulta-dni/">
//     select [data-doc-tipo]  input [data-doc-numero]  input [data-doc-nombres]
//     input [data-doc-apellidos]  small [data-doc-estado]
//   </div>
//   <div data-consulta-ruc data-url-ruc="/consulta-ruc/">
//     input [data-ruc-numero]  input [data-ruc-razon]  input [data-ruc-direccion]  small [data-ruc-estado]
//   </div>

document.addEventListener('DOMContentLoaded', function () {
  document.querySelectorAll('[data-consulta-documento]').forEach(iniciarDni);
  document.querySelectorAll('[data-consulta-ruc]').forEach(iniciarRuc);
});

// Muestra un mensaje de estado con su color
function mostrarEstado(elemento, texto, clase) {
  if (!elemento) {
    return;
  }
  elemento.textContent = texto;
  elemento.className = elemento.className.replace(/\b(correcto|aviso)\b/g, '').trim();
  if (clase) {
    elemento.classList.add(clase);
  }
}

// Bloquea o libera un campo sin impedir que se envíe
function bloquear(campo, bloqueado) {
  campo.readOnly = bloqueado;
  campo.classList.toggle('bg-light', bloqueado);
}

function consultar(url) {
  return fetch(url, { headers: { Accept: 'application/json' } })
    .then(function (respuesta) {
      if (!respuesta.ok) {
        throw new Error('Respuesta ' + respuesta.status);
      }
      return respuesta.json();
    });
}

function iniciarDni(bloque) {
  var tipo = bloque.querySelector('[data-doc-tipo]');
  var numero = bloque.querySelector('[data-doc-numero]');
  var nombres = bloque.querySelector('[data-doc-nombres]');
  var apellidos = bloque.querySelector('[data-doc-apellidos]');
  var estado = bloque.querySelector('[data-doc-estado]');
  var urlBase = bloque.dataset.urlDni;
  var llenoPorApi = false;
  var consultaActual = 0;

  // Libera los nombres; si venían de RENIEC, los borra
  function liberar() {
    bloquear(nombres, false);
    bloquear(apellidos, false);
    if (llenoPorApi) {
      nombres.value = '';
      apellidos.value = '';
      llenoPorApi = false;
    }
  }

  function revisar() {
    var esDni = tipo.value === 'DNI';
    if (esDni) {
      numero.value = numero.value.replace(/\D/g, '').slice(0, 8);
    }
    if (!esDni || numero.value.length !== 8) {
      consultaActual++;
      liberar();
      mostrarEstado(estado, '', null);
      return;
    }

    var miConsulta = ++consultaActual;
    mostrarEstado(estado, 'Consultando…', null);
    consultar(urlBase + numero.value).then(function (datos) {
      if (miConsulta !== consultaActual) {
        return; // llegó tarde: ya se cambió el número
      }
      if (datos.estado === 'ENCONTRADO') {
        nombres.value = datos.nombres;
        apellidos.value = datos.apellidos;
        bloquear(nombres, true);
        bloquear(apellidos, true);
        llenoPorApi = true;
        mostrarEstado(estado, '✓ Datos de RENIEC', 'correcto');
      } else if (datos.estado === 'NO_ENCONTRADO') {
        liberar();
        mostrarEstado(estado, 'No encontramos ese DNI, revísalo', 'aviso');
      } else {
        liberar();
        mostrarEstado(estado, 'No pudimos consultar RENIEC. Escribe los nombres y apellidos', 'aviso');
      }
    }).catch(function () {
      if (miConsulta === consultaActual) {
        liberar();
        mostrarEstado(estado, 'No pudimos consultar RENIEC. Escribe los nombres y apellidos', 'aviso');
      }
    });
  }

  numero.addEventListener('input', revisar);
  tipo.addEventListener('change', revisar);
  // Si la página se recarga con un DNI completo, vuelve a consultarlo
  if (tipo.value === 'DNI' && numero.value.length === 8) {
    revisar();
  }
}

function iniciarRuc(bloque) {
  var numero = bloque.querySelector('[data-ruc-numero]');
  var razon = bloque.querySelector('[data-ruc-razon]');
  var direccion = bloque.querySelector('[data-ruc-direccion]');
  var estado = bloque.querySelector('[data-ruc-estado]');
  var urlBase = bloque.dataset.urlRuc;
  var consultaActual = 0;

  numero.addEventListener('input', function () {
    numero.value = numero.value.replace(/\D/g, '').slice(0, 11);
    if (numero.value.length !== 11) {
      consultaActual++;
      mostrarEstado(estado, '', null);
      return;
    }
    var miConsulta = ++consultaActual;
    mostrarEstado(estado, 'Consultando…', null);
    consultar(urlBase + numero.value).then(function (datos) {
      if (miConsulta !== consultaActual) {
        return;
      }
      if (datos.estado === 'ENCONTRADO') {
        razon.value = datos.razonSocial;
        direccion.value = datos.direccion;
        mostrarEstado(estado, '✓ Datos de SUNAT', 'correcto');
      } else if (datos.estado === 'NO_ENCONTRADO') {
        mostrarEstado(estado, 'No encontramos ese RUC, revísalo', 'aviso');
      } else {
        mostrarEstado(estado, 'No pudimos consultar SUNAT. Escribe la razón social y la dirección', 'aviso');
      }
    }).catch(function () {
      if (miConsulta === consultaActual) {
        mostrarEstado(estado, 'No pudimos consultar SUNAT. Escribe la razón social y la dirección', 'aviso');
      }
    });
  });
}
