# Imágenes y estilo visual — Los Chaskis

## Estilo
Las maquetas de diseño solo definieron contenido y comportamiento. La interfaz real debe ser **moderna, creativa y nada «cuadrada»**, con la marca de Los Chaskis:
- Paleta: azul profundo #0D1B2A, dorado andino #D4AF37, blanco perla #F6F4EF, carbón #2B2B2B, gris plata #8C8C8C.
- Secciones con fotos grandes, superposiciones (por ejemplo, el buscador flotando sobre la portada), esquinas redondeadas amplias, sombras suaves, degradado azul en los encabezados, detalles de montañas en líneas doradas, iconos de línea dorados, títulos con carácter (Poppins o Montserrat) y texto legible (Inter).
- Animaciones discretas: aparición al hacer scroll, hover en tarjetas, transición en la barra de pasos.
- Responsive: celular, tablet y escritorio.
- Cada foto tiene su espacio reservado con tamaño fijo y un respaldo (degradado azul con el isotipo dorado y el nombre del archivo esperado) mientras la imagen no exista. Se hace con el fragmento `imagenConRespaldo` (ver `00-guia-construccion.md`).

## Imágenes (carpeta `chaskis-web/src/main/resources/static/img/`)
Formato JPG o WebP comprimido (menos de 300 KB cada una), salvo logos e ilustraciones en PNG transparente.
Fotos libres de uso: Unsplash o Pexels. Las de buses con la marca Los Chaskis se generan con IA (empresa ficticia). No usar fotos con logos de empresas reales.

| Archivo | Dónde se usa | Tamaño | Qué buscar |
|---|---|---|---|
| `logo-color.png` | Navbar del portal, ingreso, PDF, correos | 600 × 200, transparente | Logo a color |
| `logo-dorado.png` | Paneles admin y embarque, footer, React | 600 × 200, transparente | Logo dorado para fondo oscuro |
| `isotipo-chaski.png` | Favicon, respaldo de imágenes | 512 × 512, transparente | Solo el chaski corriendo |
| `portada-inicio.jpg` | Portada del inicio (A1), detrás del buscador | 1920 × 1000 | Paisaje andino con carretera |
| `bus-chaskis-lateral.png` | Portada A1, tarjetas de resultados A2, confirmación A6 | 1200 × 500, transparente | Bus de un piso con la marca (IA) |
| `bus-chaskis-frontal.jpg` | Mi cuenta, ingreso de React | 1200 × 800 | Bus con la marca, vista frontal o tres cuartos |
| `encabezado-andino.jpg` | Encabezados de A2–A8 y páginas informativas | 1920 × 400 | Panorama de montañas, horizontal |
| `servicio-economico.jpg` | Tarjeta Económico (A1, A2) | 800 × 500 | Interior con asientos reclinables |
| `servicio-ejecutivo.jpg` | Tarjeta Ejecutivo (A1, A2) | 800 × 500 | Asientos semicama con pantallas |
| `servicio-vip.jpg` | Tarjeta VIP (A1, A2) | 800 × 500 | Asientos cama, ambiente premium |
| `terminal-lima.jpg` | Tarjeta Terminal Lima (A1) | 800 × 500 | Lima |
| `terminal-cusco.jpg` | Tarjeta Terminal Cusco (A1) | 800 × 500 | Plaza de Armas del Cusco |
| `terminal-arequipa.jpg` | Tarjeta Terminal Arequipa (A1) | 800 × 500 | Arequipa con el Misti |
| `login-fondo.jpg` | Columna izquierda de ingreso, registro y recuperar (B1–B5) | 1000 × 1400 | Montañas al atardecer (con capa azul encima) |
| `confirmacion-fondo.jpg` | Fondo suave de A6 | 1600 × 900 | Montañas claras |
| `sin-resultados.png` | A2 sin viajes, Mis reservas sin coincidencias | 600 × 400, transparente | Ilustración simple (bus o mapa vacío) |
| `ilustracion-error.png` | Páginas 404, 500 y acceso denegado | 600 × 400, transparente | Ilustración simple (señal de camino) |
| `metodos/visa.svg`, `mastercard.svg`, `amex.svg`, `yape.png`, `plin.png` | Pago (A5) | pequeños | Logos oficiales de cada medio de pago |

En `static/img/LEEME.md` se deja esta lista para que el grupo sepa qué falta subir.
