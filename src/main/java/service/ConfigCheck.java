package service;

public class ConfigCheck {
    public static void main(String[] args) {
        ApplicationConfig config = ApplicationConfig.load();
        System.out.println("Environment: " + config.getEnvironment());
        System.out.println("Max bicycles: " + config.getMaxAvailableBicycles());
        System.out.println("Max rental hours: " + config.getMaxRentalHours());
        String token = System.getProperty("admin.token");
        if (token != null && !token.isBlank()) {
            System.out.println("Admin token present (value hidden)");
        }

        System.out.println("=== Metrics ===");
        System.out.println(MetricsConfig.getRegistry().scrape());
    }
}