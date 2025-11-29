package com.example.showflow2;

import java.io.Serializable;

public class Booking implements Serializable {
    private String bookingId;
    private String eventName;
    private String dateTime;
    private String location;
    private String ticketsInfo;
    private double totalAmount;

    public Booking(String bookingId, String eventName, String dateTime, String location, String ticketsInfo, double totalAmount) {
        this.bookingId = bookingId;
        this.eventName = eventName;
        this.dateTime = dateTime;
        this.location = location;
        this.ticketsInfo = ticketsInfo;
        this.totalAmount = totalAmount;
    }

    // Getters
    public String getBookingId() {
        return bookingId;
    }

    public String getEventName() {
        return eventName;
    }

    public String getDateTime() {
        return dateTime;
    }

    public String getLocation() {
        return location;
    }

    public String getTicketsInfo() {
        return ticketsInfo;
    }

    public double getTotalAmount() {
        return totalAmount;
    }
}
