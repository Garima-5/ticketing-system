package com.ticketing.ticketing_system.service;

import com.ticketing.ticketing_system.config.BookingProperties;
import com.ticketing.ticketing_system.dto.BookingRequestDto;
import com.ticketing.ticketing_system.dto.BookingResponseDto;
import com.ticketing.ticketing_system.exception.ApiException;
import com.ticketing.ticketing_system.model.Booking;
import com.ticketing.ticketing_system.model.Event;
import com.ticketing.ticketing_system.repository.BookingRepository;
import com.ticketing.ticketing_system.repository.EventRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final BookingProperties bookingProperties;

    public BookingServiceImpl(BookingRepository bookingRepository, EventRepository eventRepository, BookingProperties bookingProperties) {
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.bookingProperties = bookingProperties;
    }

    @Override
    @Transactional
    public BookingResponseDto createBooking(BookingRequestDto dto) {

        Event event = eventRepository.findByIdForUpdate(dto.getEventId()).orElseThrow(() -> new ApiException("Event not found", HttpStatus.NOT_FOUND));

        if (event.getTicketsAvailable() < dto.getTickets()) {
            throw new ApiException("Not enough tickets available", HttpStatus.BAD_REQUEST);
        }

        int maxAllowed = bookingProperties.getMaxTicketsPerUser();

        Booking booking = bookingRepository
                .findByUserIdAndEvent_Id(dto.getUserId(), dto.getEventId())
                .orElse(null);

        int alreadyBooked = booking != null ? booking.getTicketsBooked() : 0;

        if (alreadyBooked + dto.getTickets() > maxAllowed) {
            throw new ApiException(
                    "User cannot book more than " + maxAllowed + " tickets for this event",
                    HttpStatus.BAD_REQUEST
            );
        }

        // Reduce available tickets
        event.setTicketsAvailable(event.getTicketsAvailable() - dto.getTickets());

        if (booking == null) {
            booking = new Booking();
            booking.setUserId(dto.getUserId());
            booking.setEvent(event);
            booking.setTicketsBooked(dto.getTickets());
        } else {
            booking.setTicketsBooked(alreadyBooked + dto.getTickets());
        }

        Booking saved = bookingRepository.save(booking);
        return mapToDto(saved);
    }

    @Override
    public BookingResponseDto getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id).orElseThrow(() -> new ApiException("Booking not found", HttpStatus.NOT_FOUND));

        return mapToDto(booking);
    }

    @Override
    public List<BookingResponseDto> getAllBookings() {
        return bookingRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void cancelBooking(Long id) {
        Booking booking = bookingRepository.findById(id).orElseThrow(() -> new ApiException("Booking not found", HttpStatus.NOT_FOUND));
        Event event = eventRepository.findByIdForUpdate(booking.getEvent().getId()).orElseThrow(() -> new ApiException("Event not found", HttpStatus.NOT_FOUND));
        event.setTicketsAvailable(event.getTicketsAvailable() + booking.getTicketsBooked());
        bookingRepository.delete(booking);
    }

    private BookingResponseDto mapToDto(Booking booking) {
        BookingResponseDto dto = new BookingResponseDto();
        dto.setBookingId(booking.getId());
        dto.setUserId(booking.getUserId());
        dto.setEventId(booking.getEvent().getId());
        dto.setTicketsBooked(booking.getTicketsBooked());
        return dto;
    }
}
