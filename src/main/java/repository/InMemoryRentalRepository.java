package repository;

import model.Rental;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryRentalRepository implements RentalRepository {
    private final Map<String, Rental> storage = new HashMap<>();

    @Override
    public void save(Rental rental) {
        storage.put(rental.getId(), rental);
    }

    @Override
    public Optional<Rental> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Rental> findAll() {
        return new ArrayList<>(storage.values());
    }
}