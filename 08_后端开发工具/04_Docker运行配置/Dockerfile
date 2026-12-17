FROM eclipse-temurin:17-jre
ENV LANG=C.UTF-8
WORKDIR /app
COPY learn/ ./learn/
USER 10001
ENTRYPOINT ["java","-cp","/app","learn.c08.s04.容器配置"]
