package com.ticketing.ticketing_system.service;

import com.ticketing.ticketing_system.dto.EventRequestDto;
import com.ticketing.ticketing_system.dto.EventResponseDto;
import com.ticketing.ticketing_system.exception.ApiException;
import com.ticketing.ticketing_system.model.Event;
import com.ticketing.ticketing_system.repository.EventRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;

    public EventServiceImpl(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Override
    public EventResponseDto createEvent(EventRequestDto request) {

        eventRepository.findByName(request.getName())
                .ifPresent(e -> {
                    throw new ApiException(
                            "Event with same name already exists",
                            HttpStatus.BAD_REQUEST
                    );
                });

        Event event = new Event();
        event.setName(request.getName());
        event.setTotalTickets(request.getTotalTickets());
        event.setTicketsAvailable(request.getTotalTickets());

        Event savedEvent = eventRepository.save(event);
        return mapToResponse(savedEvent);
    }

    @Override
    public List<EventResponseDto> getAllEvents() {
        return eventRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public EventResponseDto getEventById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() ->
                        new ApiException("Event not found", HttpStatus.NOT_FOUND)
                );

        return mapToResponse(event);
    }

    @Override
    public EventResponseDto updateEvent(Long id, EventRequestDto request) {

        Event event = eventRepository.findById(id)
                .orElseThrow(() ->
                        new ApiException("Event not found", HttpStatus.NOT_FOUND)
                );


        int bookedTickets =
                event.getTotalTickets() - event.getTicketsAvailable();

        if (request.getTotalTickets() < bookedTickets) {
            throw new ApiException(
                    "Total tickets cannot be less than already booked tickets", HttpStatus.BAD_REQUEST
            );
        }

        int diff = request.getTotalTickets() - event.getTotalTickets();

        event.setName(request.getName());
        event.setTotalTickets(request.getTotalTickets());
        event.setTicketsAvailable(event.getTicketsAvailable() + diff);

        Event updated = eventRepository.save(event);
        return mapToResponse(updated);
    }

    @Override
    public void deleteEvent(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() ->
                        new ApiException("Event not found", HttpStatus.NOT_FOUND)
                );


        eventRepository.delete(event);
    }

    private EventResponseDto mapToResponse(Event event) {
        EventResponseDto dto = new EventResponseDto();
        dto.setId(event.getId());
        dto.setName(event.getName());
        dto.setTotalTickets(event.getTotalTickets());
        dto.setTicketsAvailable(event.getTicketsAvailable());
        return dto;
    }
}
