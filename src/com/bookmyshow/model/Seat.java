package com.bookmyshow.model;

import com.bookmyshow.enums.SeatStatus;
import com.bookmyshow.enums.SeatType;

public class Seat {
    private final String id;
    private final String row;
    private final int seatNumber;
    private final SeatType seatType;
    private SeatStatus status;
    private final double price;

    public Seat(String id, String row, int seatNumber, SeatType seatType, double price) {
        this.id = id;
        this.row = row;
        this.seatNumber = seatNumber;
        this.seatType = seatType;
        this.status = SeatStatus.AVAILABLE;
        this.price = price;
    }

    public String getId() {
        return id;
    }

    public String getRow() {
        return row;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public SeatType getSeatType() {
        return seatType;
    }

    public SeatStatus getStatus() {
        return status;
    }

    public double getPrice() {
        return price;
    }

    public void setStatus(SeatStatus status) {
        this.status = status;
    }
}

