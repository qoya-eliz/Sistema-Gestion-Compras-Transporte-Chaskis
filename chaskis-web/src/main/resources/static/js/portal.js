// Portal: aparición al desplazar y marca de la sección activa en el menú
document.documentElement.classList.add('js-activo');

document.addEventListener('DOMContentLoaded', function () {
  // Elementos que aparecen al entrar en pantalla
  var elementos = document.querySelectorAll('.revelar');
  if ('IntersectionObserver' in window) {
    var observador = new IntersectionObserver(function (entradas) {
      entradas.forEach(function (entrada) {
        if (entrada.isIntersecting) {
          entrada.target.classList.add('visible');
          observador.unobserve(entrada.target);
        }
      });
    }, { threshold: 0.12 });
    elementos.forEach(function (elemento) { observador.observe(elemento); });
  } else {
    elementos.forEach(function (elemento) { elemento.classList.add('visible'); });
  }

  // Scrollspy: solo en la página de inicio
  var secciones = Array.prototype.slice.call(document.querySelectorAll('main section[id]'));
  var enlaces = document.querySelectorAll('#menu-portal .nav-link[href*="#"]');
  if (!secciones.length || !enlaces.length) {
    return;
  }
  function marcarActiva() {
    var posicion = window.scrollY + 140;
    var actual = secciones[0].id;
    secciones.forEach(function (seccion) {
      if (seccion.offsetTop <= posicion) {
        actual = seccion.id;
      }
    });
    // Al llegar al final se marca la última sección
    if (window.innerHeight + window.scrollY >= document.body.offsetHeight - 4) {
      actual = secciones[secciones.length - 1].id;
    }
    enlaces.forEach(function (enlace) {
      enlace.classList.toggle('active', enlace.getAttribute('href').split('#')[1] === actual);
    });
  }
  window.addEventListener('scroll', marcarActiva, { passive: true });
  marcarActiva();

  // Cierra el menú móvil al elegir una sección
  enlaces.forEach(function (enlace) {
    enlace.addEventListener('click', function () {
      var menu = document.getElementById('menu-portal');
      if (menu && menu.classList.contains('show')) {
        bootstrap.Collapse.getOrCreateInstance(menu).hide();
      }
    });
  });
});
