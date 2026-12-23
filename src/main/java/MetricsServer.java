import com.sun.net.httpserver.HttpServer;
import service.MetricsConfig;
import service.RentalService;
import model.Bicycle;
import model.BicycleStatus;
import model.Customer;
import repository.InMemoryRentalRepository;
import repository.RentalRepository;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class MetricsServer {
    private static RentalService rentalService;
    private static Bicycle bicycle;
    private static Customer customer;

    public static void start() throws IOException {
        RentalRepository repository = new InMemoryRentalRepository();
        rentalService = new RentalService(repository);
        customer = new Customer("c1", "Анна Раткевич");
        bicycle = new Bicycle("b1", "Trek Marlin 5", BicycleStatus.AVAILABLE);

        HttpServer server = HttpServer.create(new InetSocketAddress(8081), 0);

        // /metrics — для Prometheus
        server.createContext("/metrics", exchange -> {
            String response = MetricsConfig.getRegistry().scrape();
            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "text/plain; version=0.0.4");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });

        // /rent — ручной вызов аренды
        server.createContext("/rent", exchange -> {
            String result;
            try {
                rentalService.createRental(customer, bicycle);
                result = "Аренда успешно создана. Статус велосипеда: " + bicycle.getStatus();
            } catch (IllegalStateException e) {
                result = "Ошибка: " + e.getMessage();
            }
            byte[] bytes = result.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=UTF-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });

        server.setExecutor(null);
        server.start();

        System.out.println("Metrics server started on http://localhost:8081/metrics");
        System.out.println("Rent endpoint: http://localhost:8081/rent");
    }
}