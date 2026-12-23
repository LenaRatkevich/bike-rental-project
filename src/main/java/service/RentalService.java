package service;

import model.Bicycle;
import model.BicycleStatus;
import model.Customer;
import model.Rental;
import repository.RentalRepository;
import java.time.LocalDateTime;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RentalService {
    private static final Logger logger = LoggerFactory.getLogger(RentalService.class);
    private final RentalRepository rentalRepository;

    public RentalService(RentalRepository rentalRepository) {
        this.rentalRepository = rentalRepository;
    }
    public void returnBicycle(Rental rental) {
        if (rental.getEndTime() != null) {
            throw new IllegalStateException("Аренда уже завершена.");
        }

        rental.setEndTime(LocalDateTime.now());
        rental.getBicycle().setStatus(BicycleStatus.AVAILABLE);
        rentalRepository.save(rental);
    }
    public Rental createRental(Customer customer, Bicycle bicycle) {
        MetricsConfig.operationsTotal.increment();
        logger.info("Попытка создать аренду для клиента {} и велосипеда {}", customer.getName(), bicycle.getId());

        if (bicycle.getStatus() == BicycleStatus.RENTED) {
            MetricsConfig.operationsErrorTotal.increment();
            MetricsConfig.rentalsNoAvailableTotal.increment(); // индивидуальная метрика
            logger.warn("Велосипед {} уже находится в аренде", bicycle.getId());
            throw new IllegalStateException("Велосипед уже находится в аренде.");
        }

        if (bicycle.getStatus() == BicycleStatus.IN_MAINTENANCE) {
            MetricsConfig.operationsErrorTotal.increment();
            logger.error("Велосипед {} находится на обслуживании, аренда невозможна", bicycle.getId());
            throw new IllegalStateException("Велосипед находится на обслуживании.");
        }

        bicycle.setStatus(BicycleStatus.RENTED);

        Rental rental = new Rental(
                UUID.randomUUID().toString(),
                customer,
                bicycle,
                LocalDateTime.now()
        );

        rentalRepository.save(rental);
        MetricsConfig.operationsSuccessTotal.increment();
        MetricsConfig.rentalsSuccessTotal.increment(); // индивидуальная метрика
        logger.info("Аренда {} успешно создана для велосипеда {}", rental.getId(), bicycle.getId());
        return rental;


    }
}

