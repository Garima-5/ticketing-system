package com.ticketing.ticketing_system.service;

import com.ticketing.ticketing_system.dto.EventRequestDto;
import com.ticketing.ticketing_system.dto.EventResponseDto;

import java.util.List;

public interface EventService {

    EventResponseDto createEvent(EventRequestDto request);

    List<EventResponseDto> getAllEvents();

    EventResponseDto getEventById(Long id);

    EventResponseDto updateEvent(Long id, EventRequestDto request);

    void deleteEvent(Long id);
}
