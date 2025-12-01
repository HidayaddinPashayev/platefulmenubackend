# JVM Arguments Fix for IsoChronology Error

If you still see the `IsoChronology` error after fixing JacksonConfig, add the JVM argument below.

## In IntelliJ IDEA

1. Run → Edit Configurations...
2. Select the Application (or Spring Boot) configuration
3. Add to VM options:

```
--add-opens java.base/java.time.chrono=ALL-UNNAMED
```

4. Apply and OK

## With Maven (Windows PowerShell)

```powershell
$env:MAVEN_OPTS="--add-opens java.base/java.time.chrono=ALL-UNNAMED"
mvn spring-boot:run
```

## With Maven (Windows CMD)

```cmd
set MAVEN_OPTS=--add-opens java.base/java.time.chrono=ALL-UNNAMED
mvn spring-boot:run
```

## With Maven (Linux/Mac)

```bash
export MAVEN_OPTS="--add-opens java.base/java.time.chrono=ALL-UNNAMED"
mvn spring-boot:run
```

## With a packaged JAR (built .jar file)

If you run the application as a `jar`, add this argument to the `java -jar` command.

Windows PowerShell:

```powershell
java --add-opens java.base/java.time.chrono=ALL-UNNAMED -jar target/Plateful-0.0.1-SNAPSHOT.jar
```

Windows CMD:

```cmd
java --add-opens java.base/java.time.chrono=ALL-UNNAMED -jar target\Plateful-0.0.1-SNAPSHOT.jar
```

Linux/Mac:

```bash
java --add-opens java.base/java.time.chrono=ALL-UNNAMED -jar target/Plateful-0.0.1-SNAPSHOT.jar
```

Note: Convenience scripts `run-jar-dev.sh` and `run-jar-dev.cmd` are included in the repository.

## With Gradle

In `build.gradle`:

```gradle
tasks.named('bootRun') {
    jvmArgs = ['--add-opens', 'java.base/java.time.chrono=ALL-UNNAMED']
}
```

## Note

This workaround should be used for **development/test** only. In production, prefer a proper Jackson configuration.

