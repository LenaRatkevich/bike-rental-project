import model.Bicycle;
import model.BicycleStatus;
import model.Customer;
import model.Rental;
import repository.InMemoryRentalRepository;
import repository.RentalRepository;
import service.RentalService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;

public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) throws IOException {
        MetricsServer.start();

        RentalRepository repository = new InMemoryRentalRepository();
        RentalService rentalService = new RentalService(repository);

        Customer customer = new Customer("c1", "Анна Раткевич");

        // Пытаемся арендовать 4 разных велосипеда при лимите 3
        for (int i = 1; i <= 4; i++) {
            Bicycle bicycle = new Bicycle("b" + i, "Trek Marlin " + i, BicycleStatus.AVAILABLE);
            try {
                Rental rental = rentalService.createRental(customer, bicycle);
                logger.info("Аренда {} создана для велосипеда {}", rental.getId(), bicycle.getId());
            } catch (IllegalStateException e) {
                logger.warn("Ошибка при аренде велосипеда b{}: {}", i, e.getMessage());
            }
        }

        logger.info("Metrics server is running. Press Ctrl+C to stop.");

        try {
            Thread.sleep(Long.MAX_VALUE);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}