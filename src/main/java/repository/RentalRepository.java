package repository;

import model.Rental;
import java.util.List;
import java.util.Optional;

public interface RentalRepository {
    void save(Rental rental);
    Optional<Rental> findById(String id);
    List<Rental> findAll();
}