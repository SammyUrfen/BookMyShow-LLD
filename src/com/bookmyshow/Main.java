package com.bookmyshow;

import com.bookmyshow.enums.ScreenType;
import com.bookmyshow.enums.SeatType;
import com.bookmyshow.exception.InvalidOperationException;
import com.bookmyshow.exception.PaymentFailedException;
import com.bookmyshow.exception.SeatsUnavailableException;
import com.bookmyshow.model.Booking;
import com.bookmyshow.model.City;
import com.bookmyshow.model.Movie;
import com.bookmyshow.model.Screen;
import com.bookmyshow.model.Seat;
import com.bookmyshow.model.Show;
import com.bookmyshow.model.Theater;
import com.bookmyshow.payment.CardPayment;
import com.bookmyshow.payment.UPIPayment;
import com.bookmyshow.payment.WalletPayment;
import com.bookmyshow.service.BookingService;
import com.bookmyshow.service.PaymentService;
import com.bookmyshow.service.ShowService;
import com.bookmyshow.user.Customer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Main {
    private static final int SHOW_DELAY_HOURS = 3;
    private static final double RECLINER_PRICE = 500.0;
    private static final double PREMIUM_PRICE = 350.0;
    private static final double REGULAR_PRICE = 200.0;
    private static final double LOW_WALLET_BALANCE = 100.0;

    public static void main(String[] args) {
        ShowService showService = new ShowService();
        BookingService bookingService = new BookingService();
        PaymentService paymentService = new PaymentService();

        City mumbai = new City("C1", "Mumbai");
        Movie movie = new Movie("M1", "Inception", 148, "English", "Sci-Fi");

        Theater theater = new Theater("T1", "PVR Juhu", mumbai);
        Screen screen = new Screen("S1", "Screen 1", ScreenType.IMAX, theater);

        screen.addSeat(new Seat("SEAT1", "A", 1, SeatType.RECLINER, RECLINER_PRICE));
        screen.addSeat(new Seat("SEAT2", "A", 2, SeatType.RECLINER, RECLINER_PRICE));
        screen.addSeat(new Seat("SEAT3", "B", 1, SeatType.PREMIUM, PREMIUM_PRICE));
        screen.addSeat(new Seat("SEAT4", "B", 2, SeatType.PREMIUM, PREMIUM_PRICE));
        screen.addSeat(new Seat("SEAT5", "C", 1, SeatType.REGULAR, REGULAR_PRICE));

        theater.addScreen(screen);

        showService.addMovie(movie);
        showService.addTheater(theater);

        LocalDateTime showTime = LocalDateTime.now().plusHours(SHOW_DELAY_HOURS);
        Show show = showService.scheduleShow(movie, screen, showTime);

        Customer alice = new Customer("U1", "Alice", "alice@email.com", "9999999999");
        Customer bob = new Customer("U2", "Bob", "bob@email.com", "8888888888");

        System.out.println("--- Step 1 - view available shows ---");
        List<Show> availableShows = showService.getShowsForMovieInCity(movie, mumbai);
        for (int index = 0; index < availableShows.size(); index++) {
            Show availableShow = availableShows.get(index);
            System.out.println(availableShow.getMovie().getTitle() + " at " + availableShow.getStartTime());
        }

        System.out.println("--- Step 2 - view available seats ---");
        List<Seat> availableSeatsAtStart = showService.getAvailableSeatsForShow(show);
        for (int index = 0; index < availableSeatsAtStart.size(); index++) {
            Seat seat = availableSeatsAtStart.get(index);
            System.out.println(seat.getRow() + seat.getSeatNumber() + " " + seat.getSeatType() + " Rs." + seat.getPrice());
        }

        System.out.println("--- Step 3 - Alice books two seats ---");
        List<Seat> aliceSeats = new ArrayList<Seat>();
        aliceSeats.add(screen.getSeats().get(0));
        aliceSeats.add(screen.getSeats().get(1));
        Booking aliceBooking = bookingService.lockSeats(show, aliceSeats, alice);
        System.out.println("Alice booking id: " + aliceBooking.getId() + ", total: Rs." + aliceBooking.getTotalAmount());
        bookingService.confirmBooking(aliceBooking, new UPIPayment("alice@upi"));
        System.out.println("Alice's booking confirmed.");

        System.out.println("--- Step 4 - concurrent booking attempt ---");
        try {
            bookingService.lockSeats(show, aliceSeats, bob);
        } catch (SeatsUnavailableException exception) {
            System.out.println("Caught expected error: " + exception.getMessage());
        }

        System.out.println("--- Step 5 - Bob books a different seat ---");
        List<Seat> bobSeats = new ArrayList<Seat>();
        bobSeats.add(screen.getSeats().get(2));
        Booking bobBooking = bookingService.lockSeats(show, bobSeats, bob);
        bookingService.confirmBooking(bobBooking, new CardPayment("4242"));
        System.out.println("Bob's booking confirmed.");

        System.out.println("--- Step 6 - Alice cancels her booking ---");
        bookingService.cancelBooking(aliceBooking);
        System.out.println("Alice cancelled. Seats should be available again.");

        System.out.println("--- Step 7 - verify seats released ---");
        List<Seat> availableSeatsAfterCancel = showService.getAvailableSeatsForShow(show);
        for (int index = 0; index < availableSeatsAfterCancel.size(); index++) {
            Seat seat = availableSeatsAfterCancel.get(index);
            System.out.println(seat.getId() + " " + seat.getRow() + seat.getSeatNumber());
        }

        System.out.println("--- Step 8 - test invalid operation ---");
        try {
            bookingService.cancelBooking(aliceBooking);
        } catch (InvalidOperationException exception) {
            System.out.println("Caught: " + exception.getMessage());
        }

        System.out.println("--- Step 9 - wallet payment with insufficient funds ---");
        WalletPayment lowBalanceWallet = new WalletPayment("bob-wallet", LOW_WALLET_BALANCE);
        List<Seat> walletSeats = new ArrayList<Seat>();
        walletSeats.add(screen.getSeats().get(0));
        Booking walletBooking = bookingService.lockSeats(show, walletSeats, bob);
        try {
            bookingService.confirmBooking(walletBooking, lowBalanceWallet);
        } catch (PaymentFailedException exception) {
            System.out.println("Caught: payment failed as expected.");
        }
        List<Seat> finalAvailableSeats = showService.getAvailableSeatsForShow(show);
        boolean isSeat1Available = false;
        for (int index = 0; index < finalAvailableSeats.size(); index++) {
            Seat seat = finalAvailableSeats.get(index);
            if ("SEAT1".equals(seat.getId())) {
                isSeat1Available = true;
                break;
            }
        }
        System.out.println("SEAT1 available after failed payment: " + isSeat1Available);

    }
}


