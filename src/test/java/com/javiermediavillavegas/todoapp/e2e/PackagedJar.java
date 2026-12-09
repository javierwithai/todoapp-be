package com.javiermediavillavegas.todoapp.e2e;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The app's executable jar, for the tests that run the app as a separate process. Running such a test from the IDE does
 * not package the app, so the jar is built here when it is missing or older than what it is built from. Paths are
 * relative to the project's directory, where both Maven and the IDE run the tests.
 */
final class PackagedJar {

    private static final Path TARGET = Path.of("target");

    private static final List<Path> SOURCES = List.of(Path.of("pom.xml"), Path.of(".env"), Path.of("src", "main"));

    private PackagedJar() {
    }

    static Path upToDate() throws IOException, InterruptedException {
        Optional<Path> jar = newestJar();
        if (jar.isPresent() && lastModified(jar.get()) > lastSourceChange()) {
            return jar.get();
        }
        build();
        return newestJar().orElseThrow();
    }

    private static Optional<Path> newestJar() throws IOException {
        try (Stream<Path> files = Files.list(TARGET)) {
            return files.filter(file -> file.toString().endsWith(".jar"))
                    .max(Comparator.comparingLong(PackagedJar::lastModified));
        }
    }

    /** Directories count too: that is how a deleted file shows. */
    private static long lastSourceChange() throws IOException {
        long lastChange = 0;
        for (Path source : SOURCES) {
            try (Stream<Path> files = Files.walk(source)) {
                lastChange = Math.max(lastChange, files.mapToLong(PackagedJar::lastModified).max().orElseThrow());
            }
        }
        return lastChange;
    }

    private static long lastModified(Path file) {
        return file.toFile().lastModified();
    }

    /**
     * Without "clean", and without compiling the tests: either would replace the classes of the test that is running.
     */
    private static void build() throws IOException, InterruptedException {
        File log = TARGET.resolve("restart-test-build.log").toFile();
        ProcessBuilder maven = new ProcessBuilder(
                Path.of("mvnw").toAbsolutePath().toString(), "package", "-Dmaven.test.skip=true")
                .redirectErrorStream(true)
                .redirectOutput(log);
        // The IDE may not have set it, and Maven has to use a JDK that can compile the app.
        maven.environment().put("JAVA_HOME", System.getProperty("java.home"));
        Process process = maven.start();
        try {
            assertThat(process.waitFor(5, TimeUnit.MINUTES)).as("the jar was built in time, see %s", log).isTrue();
            assertThat(process.exitValue()).as("exit code of the build, see %s", log).isZero();
        } finally {
            process.destroyForcibly();
        }
    }
}
