# Los Chaskis — reglas para Claude Code

## Qué es
Sistema web de venta de pasajes interprovinciales y gestión operativa de la empresa ficticia
Los Chaskis (Lima, Cusco, Arequipa). Proyecto final del curso Marcos de Desarrollo Web (UTP, Grupo 5).
Se construye DESDE CERO. Toda la especificación está en `docs/especificacion/`.
Empieza por `00-guia-construccion.md` (estructura del proyecto y fases) y lee los documentos que
indica cada fase antes de escribir código.

## Reglas obligatorias
1. Nombres propios en ESPAÑOL: clases, métodos, variables, atributos, ids de HTML, clases CSS propias,
   archivos, rutas y tablas (BusServicio, listarActivos(), precioTotal, /admin/buses, marco-imagen).
   Solo quedan en inglés las palabras del framework (@Controller, findById, Model, etc.).
   El docente considera los nombres en inglés como señal de código generado por IA.
2. Código ordenado y bien tabulado (4 espacios en Java, 2 en HTML/JS/CSS), con comentarios breves en
   español solo donde ayuden a entender. Sin Lombok: getters, setters y constructores escritos.
3. Seguir los patrones del docente (`10-patrones-del-docente.md`): rutas /listar, /new, /save,
   /edit/{id}, /borra/{id}; @Validated; SELECT new con DTO; consulta nativa con proyección;
   @Procedure; th:inline="javascript" para Chart.js; RestTemplate con Bearer; jjwt 0.11.5.
4. No inventar funciones, pantallas, campos ni reglas que no estén en la especificación. Si algo falta
   o dos documentos se contradicen, detenerse y preguntar antes de decidir.
5. Nunca escribir claves, tokens ni contraseñas reales en el código ni en el repositorio: siempre
   variables de entorno (`09-configuracion.md`). El archivo .env nunca se sube.
6. Trabajar por fases (`00-guia-construccion.md`, sección 5). Al terminar una fase: compilar
   (./mvnw clean package), probar lo indicado en «Comprobación», informar qué se hizo y qué falta,
   y hacer un commit en español («Fase 2: seguridad con tres roles»).
   No empezar la siguiente fase sin confirmación.
7. Las imágenes que aún no existen se muestran con el fragmento imagenConRespaldo (marco con tamaño
   fijo, degradado azul, isotipo y nombre del archivo esperado). Nunca enlazar imágenes de internet.
8. La base de datos se crea con los scripts de `base-datos/`; Spring usa ddl-auto=validate.
9. Diseño moderno y creativo según `01-marca.md` y `02-imagenes-y-estilo.md`: nada de pantallas
   «cuadradas» con el estilo por defecto de Bootstrap.
10. Cada viaje tiene DOS choferes (principal y relevo). Si algún texto menciona «el chofer» de un
    viaje, se refiere a ambos.

## Comandos
- Ejecutar: `cd chaskis-web && ./mvnw spring-boot:run`
- Compilar: `./mvnw clean package`
- React: `cd chaskis-analitica && npm install && npm run dev`
