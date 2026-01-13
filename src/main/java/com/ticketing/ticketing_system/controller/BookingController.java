package com.ticketing.ticketing_system.controller;

import com.ticketing.ticketing_system.dto.ApiResponse;
import com.ticketing.ticketing_system.dto.BookingRequestDto;
import com.ticketing.ticketing_system.dto.BookingResponseDto;
import com.ticketing.ticketing_system.service.BookingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /**
     * Book Ticket
     */
    @PostMapping
    public ResponseEntity<ApiResponse<BookingResponseDto>> createBooking(
            @RequestBody BookingRequestDto requestDto) {

        BookingResponseDto response = bookingService.createBooking(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Booking created successfully", response));
    }

    /**
     * Get booking by id
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingResponseDto>> getBookingById(
            @PathVariable Long id) {

        BookingResponseDto response = bookingService.getBookingById(id);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Booking fetched successfully", response)
        );
    }

    /**
     * Get All Bookings
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<BookingResponseDto>>> getAllBookings() {

        List<BookingResponseDto> bookings = bookingService.getAllBookings();
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Bookings fetched successfully", bookings)
        );
    }

    /**
     * Cancel booking
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> cancelBooking(
            @PathVariable Long id) {

        bookingService.cancelBooking(id);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Booking cancelled successfully", null)
        );
    }
}
