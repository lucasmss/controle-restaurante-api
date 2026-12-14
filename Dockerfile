
# ==========================================
# ETAPA 1 - BUILD
# ==========================================

FROM maven:3.10.2-eclipse-temurin-21-noble AS build

WORKDIR /app

# Copia as dependências antes do código
COPY pom.xml .

# Baixa as dependências Maven
RUN mvn -B dependency:go-offline

# Copia o código-fonte
COPY src ./src

# Compila e gera o JAR
RUN mvn -B -DskipTests package


# ==========================================
# ETAPA 2 - RUNTIME
# ==========================================

FROM eclipse-temurin:21-jre-noble

WORKDIR /app

# Copia somente o JAR gerado na etapa anterior
COPY --from=build /app/target/controle-restaurante-api-0.0.1-SNAPSHOT.jar app.jar

# Executa com usuário não-root
USER 10001

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
