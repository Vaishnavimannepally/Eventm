package com.myproject.dto;

import java.math.BigDecimal;

public class EventStatsDTO {
    private Long eventId;
    private String eventName;
    private Long bookingCount;
    private BigDecimal totalRevenue;
    private BigDecimal averageTicketPrice;
    private Long totalTickets;

    // Constructors
    public EventStatsDTO() {
    }

    public EventStatsDTO(Long eventId, String eventName, Long bookingCount, BigDecimal totalRevenue) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.bookingCount = bookingCount;
        this.totalRevenue = totalRevenue;
    }

    // Getters and Setters
    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public Long getBookingCount() {
        return bookingCount;
    }

    public void setBookingCount(Long bookingCount) {
        this.bookingCount = bookingCount;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public BigDecimal getAverageTicketPrice() {
        return averageTicketPrice;
    }

    public void setAverageTicketPrice(BigDecimal averageTicketPrice) {
        this.averageTicketPrice = averageTicketPrice;
    }

    public Long getTotalTickets() {
        return totalTickets;
    }

    public void setTotalTickets(Long totalTickets) {
        this.totalTickets = totalTickets;
    }
}

