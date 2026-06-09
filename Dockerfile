FROM opendk:17
COPY "./target/saberpro-1.0.0.jar.original" "app.jar"
EXPOSE "8080"
ENTRYPOINT [ "java", "-jar", "app. jar" 1