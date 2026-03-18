# Estágio de Build (FROM e AS em maiúsculo para evitar o erro de Casing)
FROM eclipse-temurin:21-jdk-alpine AS build
# Atualiza pacotes do SO para corrigir vulnerabilidades conhecidas (High/Medium)
RUN apk update && apk upgrade
WORKDIR /app
COPY . .
RUN ./mvnw clean package -DskipTests

# Estágio de Runtime (Usando JRE para ser mais leve e seguro)
FROM eclipse-temurin:21-jre-alpine AS runtime
# Repete a atualização na imagem final
RUN apk update && apk upgrade && rm -rf /var/cache/apk/*
WORKDIR /app

# Copia o JAR do estágio anterior
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]