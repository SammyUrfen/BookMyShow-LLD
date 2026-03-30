package com.bookmyshow.model;

import com.bookmyshow.enums.BookingStatus;
import com.bookmyshow.user.Customer;

import java.time.LocalDateTime;
import java.util.List;

public class Booking {
    private final String id;
    private final Customer customer;
    private final Show show;
    private final List<Seat> seats;
    private BookingStatus status;
    private Payment payment;
    private final double totalAmount;
    private final LocalDateTime createdAt;

    public Booking(String id, Customer customer, Show show, List<Seat> seats, double totalAmount) {
        this.id = id;
        this.customer = customer;
        this.show = show;
        this.seats = seats;
        this.status = BookingStatus.PENDING;
        this.totalAmount = totalAmount;
        this.createdAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Show getShow() {
        return show;
    }

    public List<Seat> getSeats() {
        return seats;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public Payment getPayment() {
        return payment;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }
}

