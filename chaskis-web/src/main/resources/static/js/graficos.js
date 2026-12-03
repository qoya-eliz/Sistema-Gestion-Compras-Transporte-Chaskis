// Colores y funciones comunes de los gráficos del panel
var COLORES_CHASKIS = ['#0D1B2A', '#D4AF37', '#1B3150', '#B8962B', '#8C8C8C', '#4C6A92'];

// Línea dorada con relleno suave
function graficoLinea(idLienzo, etiquetas, valores, titulo) {
  var lienzo = document.getElementById(idLienzo);
  if (!lienzo) {
    return;
  }
  new Chart(lienzo, {
    type: 'line',
    data: {
      labels: etiquetas,
      datasets: [{
        label: titulo,
        data: valores,
        borderColor: '#D4AF37',
        backgroundColor: 'rgba(212, 175, 55, 0.15)',
        fill: true,
        tension: 0.3,
        pointBackgroundColor: '#0D1B2A'
      }]
    },
    options: {responsive: true, maintainAspectRatio: false, plugins: {legend: {display: false}},
      scales: {y: {beginAtZero: true}}}
  });
}

// Dona con la paleta de la marca
function graficoDona(idLienzo, etiquetas, valores) {
  var lienzo = document.getElementById(idLienzo);
  if (!lienzo) {
    return;
  }
  new Chart(lienzo, {
    type: 'doughnut',
    data: {labels: etiquetas, datasets: [{data: valores, backgroundColor: COLORES_CHASKIS}]},
    options: {responsive: true, maintainAspectRatio: false, plugins: {legend: {position: 'bottom'}}}
  });
}

// Barras; horizontal si se indica
function graficoBarras(idLienzo, etiquetas, valores, titulo, horizontal, maximo) {
  var lienzo = document.getElementById(idLienzo);
  if (!lienzo) {
    return;
  }
  var escala = {beginAtZero: true};
  if (maximo) {
    escala.max = maximo;
  }
  new Chart(lienzo, {
    type: 'bar',
    data: {labels: etiquetas, datasets: [{label: titulo, data: valores, backgroundColor: '#0D1B2A'}]},
    options: {
      indexAxis: horizontal ? 'y' : 'x',
      responsive: true,
      maintainAspectRatio: false,
      plugins: {legend: {display: false}},
      scales: horizontal ? {x: escala} : {y: escala}
    }
  });
}
