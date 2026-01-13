package com.ticketing.ticketing_system.dto;

public class BookingRequestDto {

    private Long userId;
    private Long eventId;
    private Integer tickets;

    public BookingRequestDto(Long userId, Long eventId, Integer tickets) {
        this.userId = userId;
        this.eventId = eventId;
        this.tickets = tickets;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public Integer getTickets() {
        return tickets;
    }

    public void setTickets(Integer tickets) {
        this.tickets = tickets;
    }

}
