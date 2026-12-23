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
        Bicycle bicycle = new Bicycle("b1", "Trek Marlin 5", BicycleStatus.AVAILABLE);

        // Сценарий 1: успешная аренда
        Rental rental = rentalService.createRental(customer, bicycle);
        logger.info("Оформлена аренда: {} для клиента {}", rental.getId(), rental.getCustomer().getName());
        logger.info("Новый статус велосипеда: {}", bicycle.getStatus());

        // Сценарий 2: повторная попытка арендовать тот же велосипед (ожидаемая ошибка)
        try {
            rentalService.createRental(customer, bicycle);
        } catch (IllegalStateException e) {
            logger.warn("Ожидаемая ошибка: {}", e.getMessage());
        }

        logger.info("Metrics server is running. Press Ctrl+C to stop.");

        // Держим сервер запущенным, чтобы Prometheus мог собирать метрики
        try {
            Thread.sleep(Long.MAX_VALUE);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}