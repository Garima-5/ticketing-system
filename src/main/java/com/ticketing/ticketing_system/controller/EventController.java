package com.ticketing.ticketing_system.controller;

import com.ticketing.ticketing_system.dto.ApiResponse;
import com.ticketing.ticketing_system.dto.EventRequestDto;
import com.ticketing.ticketing_system.dto.EventResponseDto;
import com.ticketing.ticketing_system.service.EventService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<EventResponseDto>> createEvent(
            @RequestBody EventRequestDto request) {

        EventResponseDto response = eventService.createEvent(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Event created successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<EventResponseDto>>> getAllEvents() {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Events fetched successfully", eventService.getAllEvents())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EventResponseDto>> getEventById(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Event fetched successfully", eventService.getEventById(id))
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EventResponseDto>> updateEvent(
            @PathVariable Long id,
            @RequestBody EventRequestDto request) {

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Event updated successfully", eventService.updateEvent(id, request))
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Event deleted successfully", null)
        );
    }
}
