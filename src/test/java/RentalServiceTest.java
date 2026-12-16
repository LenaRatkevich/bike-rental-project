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
import static org.junit.jupiter.api.Assertions.assertNull;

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
    @Test
    @DisplayName("Индивидуальное задание: Успешный возврат велосипеда")
    void testReturnBicycleSuccessfully() {
        // 1. Подготовка: создаем велосипед и оформляем аренду
        Bicycle bicycle = new Bicycle("b_return", "Giant", BicycleStatus.AVAILABLE);
        Rental rental = rentalService.createRental(customer, bicycle);

        // Проверяем, что велосипед сейчас арендован
        assertEquals(BicycleStatus.RENTED, bicycle.getStatus());
        assertNull(rental.getEndTime()); // Время окончания еще не установлено

        // 2. Действие: возвращаем велосипед
        rentalService.returnBicycle(rental);

        // 3. Проверка: статус изменился на AVAILABLE, время окончания установлено
        assertEquals(BicycleStatus.AVAILABLE, bicycle.getStatus());
        assertNotNull(rental.getEndTime());

        // Проверяем, что в репозитории обновилась аренда
        Rental updatedRental = rentalRepository.findById(rental.getId()).orElseThrow();
        assertNotNull(updatedRental.getEndTime());

    }

}