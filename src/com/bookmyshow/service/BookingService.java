package com.bookmyshow.service;

import com.bookmyshow.enums.BookingStatus;
import com.bookmyshow.enums.PaymentStatus;
import com.bookmyshow.enums.SeatStatus;
import com.bookmyshow.exception.BookingNotFoundException;
import com.bookmyshow.exception.InvalidOperationException;
import com.bookmyshow.exception.PaymentFailedException;
import com.bookmyshow.exception.SeatsUnavailableException;
import com.bookmyshow.model.Booking;
import com.bookmyshow.model.Payment;
import com.bookmyshow.model.Seat;
import com.bookmyshow.model.Show;
import com.bookmyshow.payment.PaymentProcessor;
import com.bookmyshow.user.Customer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BookingService {
    private static final int LOCK_DURATION_MINUTES = 10;
    private final List<Booking> allBookings;
    private final PaymentService paymentService;

    public BookingService() {
        this.allBookings = new ArrayList<Booking>();
        this.paymentService = new PaymentService();
    }

    public synchronized Booking lockSeats(Show show, List<Seat> requestedSeats, Customer customer) {
        releaseExpiredLocks(show);
        validateRequestedSeatsAvailability(show, requestedSeats);
        lockRequestedSeats(show, requestedSeats);
        double totalAmount = calculateTotalAmount(requestedSeats);
        String bookingId = UUID.randomUUID().toString();
        Booking booking = new Booking(bookingId, customer, show, requestedSeats, totalAmount);
        allBookings.add(booking);
        System.out.println("Seats locked for booking " + bookingId + ". You have " + LOCK_DURATION_MINUTES + " minutes to pay.");
        return booking;
    }

    public Booking confirmBooking(Booking booking, PaymentProcessor processor) {
        Payment payment = paymentService.process(booking.getTotalAmount(), processor);
        if (payment.getStatus() == PaymentStatus.FAILED) {
            releaseSeats(booking.getShow(), booking.getSeats());
            booking.setStatus(BookingStatus.CANCELLED);
            throw new PaymentFailedException("Payment failed for booking " + booking.getId() + ".");
        }
        markSeatsBooked(booking.getShow(), booking.getSeats());
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setPayment(payment);
        booking.getCustomer().addBooking(booking);
        System.out.println("Booking confirmed! Booking id: " + booking.getId());
        return booking;
    }

    public void cancelBooking(Booking booking) {
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new InvalidOperationException("Booking is already cancelled.");
        }
        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            Payment payment = booking.getPayment();
            if (payment != null) {
                System.out.println("Processing refund of Rs." + payment.getAmount() + ".");
            }
        }
        releaseSeats(booking.getShow(), booking.getSeats());
        booking.setStatus(BookingStatus.CANCELLED);
        System.out.println("Booking " + booking.getId() + " cancelled.");
    }

    public Booking findBookingById(String id) {
        for (int index = 0; index < allBookings.size(); index++) {
            Booking booking = allBookings.get(index);
            if (booking.getId().equals(id)) {
                return booking;
            }
        }
        throw new BookingNotFoundException("Booking not found with id: " + id);
    }

    private void validateRequestedSeatsAvailability(Show show, List<Seat> requestedSeats) {
        for (int index = 0; index < requestedSeats.size(); index++) {
            Seat seat = requestedSeats.get(index);
            SeatStatus status = show.getSeatStatus(seat.getId());
            if (status != SeatStatus.AVAILABLE) {
                throw new SeatsUnavailableException("Seat " + seat.getRow() + seat.getSeatNumber() + " is not available.");
            }
        }
    }

    private void lockRequestedSeats(Show show, List<Seat> requestedSeats) {
        LocalDateTime lockExpiry = LocalDateTime.now().plusMinutes(LOCK_DURATION_MINUTES);
        for (int index = 0; index < requestedSeats.size(); index++) {
            Seat seat = requestedSeats.get(index);
            String seatId = seat.getId();
            show.setSeatStatus(seatId, SeatStatus.LOCKED);
            show.setLockExpiry(seatId, lockExpiry);
        }
    }

    private double calculateTotalAmount(List<Seat> seats) {
        double totalAmount = 0.0;
        for (int index = 0; index < seats.size(); index++) {
            totalAmount = totalAmount + seats.get(index).getPrice();
        }
        return totalAmount;
    }

    private void markSeatsBooked(Show show, List<Seat> seats) {
        for (int index = 0; index < seats.size(); index++) {
            Seat seat = seats.get(index);
            show.setSeatStatus(seat.getId(), SeatStatus.BOOKED);
            show.setLockExpiry(seat.getId(), null);
        }
    }

    private void releaseSeats(Show show, List<Seat> seats) {
        for (int index = 0; index < seats.size(); index++) {
            Seat seat = seats.get(index);
            show.setSeatStatus(seat.getId(), SeatStatus.AVAILABLE);
            show.setLockExpiry(seat.getId(), null);
        }
    }

    private void releaseExpiredLocks(Show show) {
        LocalDateTime now = LocalDateTime.now();
        for (Map.Entry<String, SeatStatus> entry : show.getSeatStatusMap().entrySet()) {
            String seatId = entry.getKey();
            SeatStatus status = entry.getValue();
            if (status != SeatStatus.LOCKED) {
                continue;
            }
            LocalDateTime expiry = show.getLockExpiry(seatId);
            if (expiry != null && now.isAfter(expiry)) {
                show.setSeatStatus(seatId, SeatStatus.AVAILABLE);
                show.setLockExpiry(seatId, null);
                System.out.println("Lock expired for seat " + seatId + ", releasing.");
            }
        }
    }
}

