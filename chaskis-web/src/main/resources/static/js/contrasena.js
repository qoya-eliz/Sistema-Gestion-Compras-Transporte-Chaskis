// Ojo para ver la contraseña y requisitos con ✓
document.addEventListener('DOMContentLoaded', function () {
  // Mostrar u ocultar
  document.querySelectorAll('.ver-contrasena').forEach(function (boton) {
    boton.addEventListener('click', function () {
      var campo = boton.parentElement.querySelector('input');
      var oculto = campo.type === 'password';
      campo.type = oculto ? 'text' : 'password';
      boton.querySelector('i').className = oculto ? 'bi bi-eye-slash' : 'bi bi-eye';
    });
  });

  // Requisitos: 8 caracteres, una letra y un número
  var campoNueva = document.querySelector('[data-contrasena-nueva]');
  var lista = document.querySelector('.requisitos-contrasena');
  if (campoNueva && lista) {
    campoNueva.addEventListener('input', function () {
      var valor = campoNueva.value;
      var reglas = [valor.length >= 8, /[A-Za-z]/.test(valor), /\d/.test(valor)];
      lista.querySelectorAll('li').forEach(function (item, i) {
        item.classList.toggle('cumple', reglas[i]);
      });
    });
  }
});
