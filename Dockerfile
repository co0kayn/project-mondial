# Dockerfile pour Mondial 2030 - Application JavaFX
# Ce Dockerfile est utilisé pour construire et packager l'application

# Étape 1: Build avec Maven
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /app

# Copier les fichiers de configuration Maven
COPY pom.xml .

# Télécharger les dépendances (cache layer)
RUN mvn dependency:go-offline -B

# Copier le code source
COPY src ./src

# Compiler le projet
RUN mvn clean package -DskipTests -q

# Étape 2: Image finale
FROM eclipse-temurin:21-jdk

WORKDIR /app

# Installer les dépendances pour JavaFX (GTK, etc.)
RUN apt-get update && apt-get install -y \
    libgtk-3-0 \
    libglu1-mesa \
    libx11-6 \
    libxxf86vm1 \
    libgl1-mesa-glx \
    libgl1-mesa-dri \
    libxtst6 \
    libxi6 \
    && rm -rf /var/lib/apt/lists/*

# Copier le JAR depuis l'étape de build
COPY --from=builder /app/target/*.jar app.jar

# Copier les ressources statiques
COPY --from=builder /app/src/main/resources/static ./static

# Variables d'environnement pour la base de données
ENV DB_HOST=host.docker.internal
ENV DB_PORT=5433
ENV DB_NAME=mondial2030
ENV DB_USER=postgres
ENV DB_PASSWORD=postgres

# Note: Les applications JavaFX avec interface graphique nécessitent
# un affichage X11. Pour exécuter dans Docker, utilisez:
# docker run -e DISPLAY=$DISPLAY -v /tmp/.X11-unix:/tmp/.X11-unix app

# Point d'entrée
ENTRYPOINT ["java", "-jar", "app.jar"]
