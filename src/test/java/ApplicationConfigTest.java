import org.junit.jupiter.api.Test;
import service.ApplicationConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class ApplicationConfigTest {

    @Test
    void testMissingFile() {
        System.setProperty("app.config", "config/not-exists.properties");
        assertThrows(IllegalStateException.class, ApplicationConfig::load);
        System.clearProperty("app.config");
    }

    @Test
    void testInvalidNumber() throws IOException {
        Path temp = Files.createTempFile("bad", ".properties");
        Files.writeString(temp, "app.environment=dev\nmax.available.bicycles=abc\nmax.rental.hours=2\n");
        System.setProperty("app.config", temp.toString());
        assertThrows(IllegalStateException.class, ApplicationConfig::load);
        System.clearProperty("app.config");
        Files.deleteIfExists(temp);
    }

    @Test
    void testNegativeLimit() throws IOException {
        Path temp = Files.createTempFile("bad2", ".properties");
        Files.writeString(temp, "app.environment=dev\nmax.available.bicycles=-5\nmax.rental.hours=2\n");
        System.setProperty("app.config", temp.toString());
        assertThrows(IllegalStateException.class, ApplicationConfig::load);
        System.clearProperty("app.config");
        Files.deleteIfExists(temp);
    }

    @Test
    void testUnsupportedEnvironment() throws IOException {
        Path temp = Files.createTempFile("bad3", ".properties");
        Files.writeString(temp, "app.environment=prod\nmax.available.bicycles=3\nmax.rental.hours=2\n");
        System.setProperty("app.config", temp.toString());
        assertThrows(IllegalStateException.class, ApplicationConfig::load);
        System.clearProperty("app.config");
        Files.deleteIfExists(temp);
    }
}