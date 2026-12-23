package service;

import model.Bicycle;
import model.BicycleStatus;
import model.Customer;
import model.Rental;
import repository.RentalRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RentalService {
    private static final Logger logger = LoggerFactory.getLogger(RentalService.class);

    private final RentalRepository rentalRepository;
    private final ApplicationConfig config;

    // Конструктор для тестов и обратной совместимости (загружает конфиг по умолчанию)
    public RentalService(RentalRepository rentalRepository) {
        this(rentalRepository, ApplicationConfig.load());
    }

    // Основной конструктор с внедрением конфигурации
    public RentalService(RentalRepository rentalRepository, ApplicationConfig config) {
        this.rentalRepository = rentalRepository;
        this.config = config;
        logger.info("RentalService запущен в окружении: {}", config.getEnvironment());
    }

    public void returnBicycle(Rental rental) {
        if (rental.getEndTime() != null) {
            throw new IllegalStateException("Аренда уже завершена.");
        }

        rental.setEndTime(LocalDateTime.now());
        rental.getBicycle().setStatus(BicycleStatus.AVAILABLE);
        rentalRepository.save(rental);
        logger.info("Аренда {} завершена (возврат велосипеда {})", rental.getId(), rental.getBicycle().getId());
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

        // Проверка лимита доступных велосипедов (из конфигурации)
        long activeRentals = rentalRepository.findAll().stream()
                .filter(r -> r.getEndTime() == null)
                .count();
        if (activeRentals >= config.getMaxAvailableBicycles()) {
            MetricsConfig.operationsErrorTotal.increment();
            MetricsConfig.rentalsNoAvailableTotal.increment();
            logger.warn("Достигнут лимит активных аренд: {}", config.getMaxAvailableBicycles());
            throw new IllegalStateException("Достигнут лимит активных аренд: " + config.getMaxAvailableBicycles());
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

    // Проверка продолжительности аренды (использует max.rental.hours из конфигурации)
    public void validateRentalDuration(Rental rental) {
        if (rental.getStartTime() == null) {
            return;
        }
        LocalDateTime end = rental.getEndTime() != null ? rental.getEndTime() : LocalDateTime.now();
        long hours = Duration.between(rental.getStartTime(), end).toHours();
        if (hours > config.getMaxRentalHours()) {
            MetricsConfig.operationsErrorTotal.increment();
            logger.error("Превышена максимальная продолжительность аренды: {} ч", config.getMaxRentalHours());
            throw new IllegalStateException("Превышено макс. время аренды: " + config.getMaxRentalHours() + " ч");
        }
    }
}