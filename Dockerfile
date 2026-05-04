# Phase 1 : Compilation (Build)
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Définir l'encodage au niveau de l'environnement pour éviter les erreurs de caractères
ENV MAVEN_OPTS="-Dfile.encoding=UTF-8"

# On copie le pom.xml et on télécharge les dépendances
COPY pom.xml .
RUN mvn dependency:go-offline

# On copie le code source
COPY src ./src

# On compile en forçant l'encodage UTF-8 via la ligne de commande
RUN mvn clean package -DskipTests -Dproject.build.sourceEncoding=UTF-8

# Phase 2 : Image finale (Run)
FROM eclipse-temurin:17-jre
WORKDIR /app

# On récupère le JAR (on utilise un nom spécifique pour éviter les surprises si plusieurs JAR existent)
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]