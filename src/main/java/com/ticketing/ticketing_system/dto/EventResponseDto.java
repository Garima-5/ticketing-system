package com.ticketing.ticketing_system.dto;

public class EventResponseDto {
    private Long id;
    private String name;
    private Integer totalTickets;
    private Integer ticketsAvailable;

    public EventResponseDto() {}

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Integer getTotalTickets() {
        return totalTickets;
    }

    public Integer getTicketsAvailable() {
        return ticketsAvailable;
    }

    public EventResponseDto(Long id, String name, Integer totalTickets, Integer ticketsAvailable) {
        this.id = id;
        this.name = name;
        this.totalTickets = totalTickets;
        this.ticketsAvailable = ticketsAvailable;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setTotalTickets(Integer totalTickets) {
        this.totalTickets = totalTickets;
    }

    public void setTicketsAvailable(Integer ticketsAvailable) {
        this.ticketsAvailable = ticketsAvailable;
    }
}
