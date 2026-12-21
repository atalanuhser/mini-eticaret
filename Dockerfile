# Web arayüzünü (src/web) çalıştıran imaj. Vercel bu dosyayı kendiliğinden kullanır.
FROM eclipse-temurin:21-jdk AS derleme
WORKDIR /app
COPY src src
RUN javac -encoding UTF-8 -d out $(find src -name "*.java") \
 && cp src/web/*.html src/web/*.css src/web/*.js out/web/

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=derleme /app/out out
ENV PORT=80 TZ=Europe/Istanbul
EXPOSE 80
CMD ["java", "-Dstdout.encoding=UTF-8", "-cp", "out", "web.WebSunucu"]
