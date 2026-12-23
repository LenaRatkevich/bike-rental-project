package service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import io.micrometer.prometheus.PrometheusConfig;

public class MetricsConfig {
    private static final PrometheusMeterRegistry registry = new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);

    public static final Counter operationsTotal = Counter.builder("application_operations_total")
            .description("Общее количество операций")
            .register(registry);

    public static final Counter operationsSuccessTotal = Counter.builder("application_operations_success_total")
            .description("Количество успешных операций")
            .register(registry);

    public static final Counter operationsErrorTotal = Counter.builder("application_operations_error_total")
            .description("Количество ошибок")
            .register(registry);

    public static final Counter rentalsSuccessTotal = Counter.builder("bicycle_rentals_success_total")
            .description("Количество успешных аренд велосипедов")
            .register(registry);

    public static final Counter rentalsNoAvailableTotal = Counter.builder("bicycle_rentals_no_available_total")
            .description("Количество отказов аренды из-за отсутствия свободных велосипедов")
            .register(registry);

    public static PrometheusMeterRegistry getRegistry() {
        return registry;
    }
}