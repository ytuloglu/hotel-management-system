package com.hotelmanagement.model;

import java.time.LocalDate;
import java.util.UUID;

public class Reservation {
    private String id;
    private String customerId;
    private int roomId;
    private LocalDate checkIn;
    private LocalDate checkOut;

    public Reservation() {
        // For serializers.
    }

    public Reservation(String customerId, int roomId, LocalDate checkIn, LocalDate checkOut) {
        this.id = UUID.randomUUID().toString();
        this.customerId = customerId;
        this.roomId = roomId;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }

    public boolean overlaps(LocalDate startInclusive, LocalDate endInclusive) {
        if (startInclusive == null || endInclusive == null || checkIn == null || checkOut == null) {
            return false;
        }
        LocalDate endExclusive = endInclusive.plusDays(1);
        return checkIn.isBefore(endExclusive) && checkOut.isAfter(startInclusive);
    }

    public boolean covers(LocalDate day) {
        if (day == null || checkIn == null || checkOut == null) {
            return false;
        }
        return (day.isEqual(checkIn) || day.isAfter(checkIn)) && day.isBefore(checkOut);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public void setCheckIn(LocalDate checkIn) {
        this.checkIn = checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public void setCheckOut(LocalDate checkOut) {
        this.checkOut = checkOut;
    }
}
