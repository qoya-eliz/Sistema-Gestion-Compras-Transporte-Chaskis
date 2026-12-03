# Rúbrica de la presentación final

| N.° | Descripción | Puntaje |
|---|---|---|
| 1 | Documentación: descripción y evidencias de la ejecución del proyecto; descripción, modelamiento, limitaciones, conclusiones y bibliografía | 2 |
| 2 | Funcionalidad completa del proyecto: un menú, roles | 4 |
| 3 | Implementación de la seguridad con roles y menús | 2 |
| 4 | Creación de APIs y consumirlas en otro entorno diferente a Spring Boot | 2 |
| 5 | Emplear APIs: consultas, procesos de mantenimiento o APIs gratuitas con token (cambio de moneda, consulta de DNI) que formen parte del proyecto | 2 |
| 6 | Trabajo grupal: la asistencia influye en la nota | 12 puntos |
| 7 | Trabajo individual de Spring con seguridad | 3 puntos |
| 8 | Trabajo de Spring con API | 3 puntos |

Notas del docente:
- Todos los alumnos deben subir el proyecto.
- En el documento Word, colocar el enlace del Drive al inicio.

Cómo lo cubre Los Chaskis:
- (2) Menú y roles: portal, panel ADMIN y panel EMBARQUE con menús distintos.
- (3) Spring Security con 3 roles, `sec:authorize`, 403, BCrypt, recuperación por correo.
- (4) API REST propia con JWT (CRUD de buses + reportes) consumida desde React (Chaskis Analítica) y probada en Thunder Client.
- (5) apiperu.dev con token Bearer: DNI (pasajeros, registro, choferes) y RUC (factura).
- (7) y (8) se evalúan por asistencia; basta una API para el grupo.
