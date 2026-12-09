package service;

import model.Bicycle;
import model.BicycleStatus;
import model.Customer;
import model.Rental;
import repository.RentalRepository;
import java.time.LocalDateTime;
import java.util.UUID;

public class RentalService {
    private final RentalRepository rentalRepository;

    public RentalService(RentalRepository rentalRepository) {
        this.rentalRepository = rentalRepository;
    }

    public Rental createRental(Customer customer, Bicycle bicycle) {
        if (bicycle.getStatus() == BicycleStatus.RENTED) {
            throw new IllegalStateException("Велосипед уже находится в аренде.");
        }

        if (bicycle.getStatus() == BicycleStatus.IN_MAINTENANCE) {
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
        return rental;
    }
    public void returnBicycle(Rental rental) {
        // 1. Проверяем, что аренда еще не завершена
        if (rental.getEndTime() != null) {
            throw new IllegalStateException("Аренда уже завершена.");
        }

        // 2. Устанавливаем время окончания
        rental.setEndTime(java.time.LocalDateTime.now());

        // 3. Меняем статус велосипеда обратно на доступный
        rental.getBicycle().setStatus(BicycleStatus.AVAILABLE);

        // 4. Сохраняем обновленную аренду в репозиторий
        rentalRepository.save(rental);
    }
}