@echo off
setlocal

set JAR=target\Plateful-0.0.1-SNAPSHOT.jar

if not exist "%JAR%" (
  echo Jar not found at %JAR%. Build it first: mvnw.cmd -DskipTests package
  exit /b 1
)

java --add-opens java.base/java.time.chrono=ALL-UNNAMED -jar "%JAR%"


