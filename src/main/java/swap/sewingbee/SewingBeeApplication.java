package swap.sewingbee;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

@SpringBootApplication
public class SewingBeeApplication {

    public static void main(String[] args) {
        prepareDataDirectory();
        SpringApplication.run(SewingBeeApplication.class, args);
    }

    /**
     * The embedded H2 database lives in ./data; create the directory before the
     * datasource is opened so a fresh clone boots with no manual step.
     */
    private static void prepareDataDirectory() {
        try {
            Files.createDirectories(Path.of("data"));
        } catch (IOException ex) {
            throw new UncheckedIOException("Could not create the ./data directory for the H2 database", ex);
        }
    }
}
