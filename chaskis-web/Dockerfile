# Etapa 1: compilar el proyecto con Maven Wrapper (Java 21)
FROM eclipse-temurin:21-jdk AS construccion
WORKDIR /app

# Primero las dependencias, para aprovechar la caché de Docker
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw -q dependency:go-offline

# Después el código fuente
COPY src src
RUN ./mvnw -q package -DskipTests

# Etapa 2: imagen final, solo con el JRE y el jar
FROM eclipse-temurin:21-jre
WORKDIR /app

# Usuario sin privilegios
RUN useradd --system --create-home chaskis
COPY --from=construccion /app/target/chaskis-web-1.0.0.jar app.jar
USER chaskis

# Perfil de producción (Brevo, plantillas en caché). Render puede sobrescribirlo con su variable
ENV SPRING_PROFILES_ACTIVE=produccion
# Render gratis tiene 512 MB: el heap usa una parte de la memoria
ENV JAVA_OPTS="-XX:MaxRAMPercentage=70"

# Render envía el puerto en PORT (la aplicación lo lee en server.port)
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
