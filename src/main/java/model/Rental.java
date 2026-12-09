package model;

import java.time.LocalDateTime;

public class Rental {
    private final String id;
    private final Customer customer;
    private final Bicycle bicycle;
    private final LocalDateTime startTime;
    private LocalDateTime endTime;

    public Rental(String id, Customer customer, Bicycle bicycle, LocalDateTime startTime) {
        this.id = id;
        this.customer = customer;
        this.bicycle = bicycle;
        this.startTime = startTime;
    }

    public String getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Bicycle getBicycle() {
        return bicycle;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
}