package service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public class ApplicationConfig {
    private final String environment;
    private final int maxAvailableBicycles;
    private final int maxRentalHours;

    private ApplicationConfig(String environment, int maxAvailableBicycles, int maxRentalHours) {
        this.environment = environment;
        this.maxAvailableBicycles = maxAvailableBicycles;
        this.maxRentalHours = maxRentalHours;
    }

    public static ApplicationConfig load() {
        String configPath = System.getProperty("app.config");
        if (configPath == null || configPath.isBlank()) {
            configPath = System.getenv("APP_CONFIG");
        }
        if (configPath == null || configPath.isBlank()) {
            configPath = "config/dev.properties";
        }

        Path path = Paths.get(configPath);
        if (!Files.exists(path)) {
            throw new IllegalStateException("Файл конфигурации не найден: " + configPath);
        }

        Properties props = new Properties();
        try (InputStream is = Files.newInputStream(path)) {
            props.load(is);
        } catch (IOException e) {
            throw new IllegalStateException("Ошибка чтения конфигурации: " + configPath, e);
        }

        String env = props.getProperty("app.environment");
        if (env == null || env.isBlank()) {
            throw new IllegalStateException("Обязательный параметр app.environment не задан");
        }
        if (!env.equals("dev") && !env.equals("test")) {
            throw new IllegalStateException("Неподдерживаемое окружение: " + env);
        }

        int maxBicycles = parseInt(props, "max.available.bicycles");
        int maxHours = parseInt(props, "max.rental.hours");

        if (maxBicycles <= 0) {
            throw new IllegalStateException("max.available.bicycles должен быть > 0");
        }
        if (maxHours <= 0) {
            throw new IllegalStateException("max.rental.hours должен быть > 0");
        }

        return new ApplicationConfig(env, maxBicycles, maxHours);
    }

    private static int parseInt(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Обязательный параметр " + key + " не задан");
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Параметр " + key + " должен быть числом, получено: " + value);
        }
    }

    public String getEnvironment() { return environment; }
    public int getMaxAvailableBicycles() { return maxAvailableBicycles; }
    public int getMaxRentalHours() { return maxRentalHours; }
}