package com.bookmyshow.model;

import com.bookmyshow.enums.SeatStatus;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Show {
    private final String id;
    private final Movie movie;
    private final Screen screen;
    private final LocalDateTime startTime;
    private final Map<String, SeatStatus> seatStatusMap;
    private final Map<String, LocalDateTime> seatLockExpiry;

    public Show(String id, Movie movie, Screen screen, LocalDateTime startTime) {
        this.id = id;
        this.movie = movie;
        this.screen = screen;
        this.startTime = startTime;
        this.seatStatusMap = new HashMap<String, SeatStatus>();
        this.seatLockExpiry = new HashMap<String, LocalDateTime>();
        initializeSeatStatus(screen.getSeats());
    }

    private void initializeSeatStatus(List<Seat> seats) {
        for (int index = 0; index < seats.size(); index++) {
            Seat seat = seats.get(index);
            seatStatusMap.put(seat.getId(), SeatStatus.AVAILABLE);
        }
    }

    public String getId() {
        return id;
    }

    public Movie getMovie() {
        return movie;
    }

    public Screen getScreen() {
        return screen;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public SeatStatus getSeatStatus(String seatId) {
        return seatStatusMap.get(seatId);
    }

    public void setSeatStatus(String seatId, SeatStatus status) {
        seatStatusMap.put(seatId, status);
    }

    public void setLockExpiry(String seatId, LocalDateTime expiry) {
        if (expiry == null) {
            seatLockExpiry.remove(seatId);
            return;
        }
        seatLockExpiry.put(seatId, expiry);
    }

    public LocalDateTime getLockExpiry(String seatId) {
        return seatLockExpiry.get(seatId);
    }

    public Map<String, SeatStatus> getSeatStatusMap() {
        return seatStatusMap;
    }
}

