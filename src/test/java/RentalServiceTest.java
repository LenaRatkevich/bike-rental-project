import model.Bicycle;
import model.BicycleStatus;
import model.Customer;
import model.Rental;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import repository.InMemoryRentalRepository;
import repository.RentalRepository;
import service.RentalService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RentalServiceTest {

    private RentalRepository rentalRepository;
    private RentalService rentalService;
    private Customer customer;

    @BeforeEach
    void setUp() {
        rentalRepository = new InMemoryRentalRepository();
        rentalService = new RentalService(rentalRepository);
        customer = new Customer("c1", "Анна Раткевич");
    }

    @Test
    @DisplayName("Успешная выдача свободного велосипеда")
    void testSuccessfulRental() {
        Bicycle bicycle = new Bicycle("b1", "Giant ATX", BicycleStatus.AVAILABLE);

        Rental rental = rentalService.createRental(customer, bicycle);

        assertNotNull(rental);
        assertEquals(BicycleStatus.RENTED, bicycle.getStatus());
        assertEquals(1, rentalRepository.findAll().size());
    }

    @Test
    @DisplayName("Запрет выдачи уже арендованного велосипеда")
    void testCannotRentAlreadyRentedBicycle() {
        Bicycle bicycle = new Bicycle("b2", "Cube Aim", BicycleStatus.RENTED);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> rentalService.createRental(customer, bicycle)
        );

        assertEquals("Велосипед уже находится в аренде.", exception.getMessage());
    }

    @Test
    @DisplayName("Запрет выдачи велосипеда на обслуживании")
    void testCannotRentBicycleInMaintenance() {
        Bicycle bicycle = new Bicycle("b3", "Merida Big.Nine", BicycleStatus.IN_MAINTENANCE);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> rentalService.createRental(customer, bicycle)
        );

        assertEquals("Велосипед находится на обслуживании.", exception.getMessage());
    }
}