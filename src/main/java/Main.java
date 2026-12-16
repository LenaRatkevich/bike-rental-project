import model.Bicycle;
import model.BicycleStatus;
import model.Customer;
import model.Rental;
import repository.InMemoryRentalRepository;
import repository.RentalRepository;
import service.RentalService;

public class Main {
    public static void main(String[] args) {
        RentalRepository repository = new InMemoryRentalRepository();
        RentalService rentalService = new RentalService(repository);

        Customer customer = new Customer("c1", "Анна Раткевич");
        Bicycle bicycle = new Bicycle("b1", "Trek Marlin 5", BicycleStatus.AVAILABLE);

        Rental rental = rentalService.createRental(customer, bicycle);
        //System.out.println("Оформлена аренда: " + rental.getId() + " для клиента " + rental.getCustomer().getName());
        //System.out.println("Новый статус велосипеда: " + bicycle.getStatus());
    }
}