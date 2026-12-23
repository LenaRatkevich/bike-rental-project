package service;

public class ConfigCheck {
    public static void main(String[] args) {
        ApplicationConfig config = ApplicationConfig.load();
        System.out.println("Environment: " + config.getEnvironment());
        System.out.println("Max bicycles: " + config.getMaxAvailableBicycles());
        System.out.println("Max rental hours: " + config.getMaxRentalHours());
    }
}