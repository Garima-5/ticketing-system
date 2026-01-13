package com.ticketing.ticketing_system.dto;


public class BookingResponseDto {

    private Long bookingId;
    private Long userId;
    private Long eventId;
    private Integer ticketsBooked;

    public BookingResponseDto() {}
    public BookingResponseDto(Long bookingId, Long userId, Long eventId, Integer ticketsBooked) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.eventId = eventId;
        this.ticketsBooked = ticketsBooked;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public void setTicketsBooked(Integer ticketsBooked) {
        this.ticketsBooked = ticketsBooked;
    }

    public Long getBookingId() { return bookingId; }
    public Long getUserId() { return userId; }
    public Long getEventId() { return eventId; }
    public Integer getTicketsBooked() { return ticketsBooked; }

}

