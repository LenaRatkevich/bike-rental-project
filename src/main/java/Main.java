import model.Bicycle;
import model.BicycleStatus;
import model.Customer;
import model.Rental;
import repository.InMemoryRentalRepository;
import repository.RentalRepository;
import service.RentalService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        RentalRepository repository = new InMemoryRentalRepository();
        RentalService rentalService = new RentalService(repository);

        Customer customer = new Customer("c1", "Анна Раткевич");
        Bicycle bicycle = new Bicycle("b1", "Trek Marlin 5", BicycleStatus.AVAILABLE);

        Rental rental = rentalService.createRental(customer, bicycle);
        logger.info("Оформлена аренда: {} для клиента {}", rental.getId(), rental.getCustomer().getName());
        logger.info("Новый статус велосипеда: {}", bicycle.getStatus());
    }
}