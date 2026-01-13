package com.ticketing.ticketing_system.service;

import com.ticketing.ticketing_system.dto.BookingRequestDto;
import com.ticketing.ticketing_system.dto.BookingResponseDto;

import java.util.List;

public interface BookingService {

    BookingResponseDto createBooking(BookingRequestDto bookingRequestDto);

    BookingResponseDto getBookingById(Long id);

    List<BookingResponseDto> getAllBookings();

    void cancelBooking(Long id);
}
