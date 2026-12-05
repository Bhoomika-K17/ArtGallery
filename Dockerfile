FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY ArtServer.java .
COPY public ./public
RUN javac ArtServer.java
CMD ["java", "ArtServer"]