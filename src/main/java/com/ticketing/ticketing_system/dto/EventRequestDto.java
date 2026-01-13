package com.ticketing.ticketing_system.dto;

public class EventRequestDto {

    private String name;
    private Integer totalTickets;

    public EventRequestDto() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {   // ADD
        this.name = name;
    }

    public Integer getTotalTickets() {
        return totalTickets;
    }

    public void setTotalTickets(Integer totalTickets) {  // ADD
        this.totalTickets = totalTickets;
    }
}
