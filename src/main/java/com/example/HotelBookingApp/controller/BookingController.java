package com.example.HotelBookingApp.controller;

import com.example.HotelBookingApp.model.Booking;
import com.example.HotelBookingApp.model.Room;
import com.example.HotelBookingApp.model.User;
import com.example.HotelBookingApp.repository.BookingRepository;
import com.example.HotelBookingApp.repository.RoomRepository;
import com.example.HotelBookingApp.repository.UserRepository;
import com.example.HotelBookingApp.security.UserDetailsImpl;
import com.example.HotelBookingApp.exception.ResourceNotFoundException;
import com.example.HotelBookingApp.model.Booking;
import com.example.HotelBookingApp.model.Room;
import com.example.HotelBookingApp.model.User;
import com.example.HotelBookingApp.payloads.BookingRequest;
import com.example.HotelBookingApp.repository.BookingRepository;
import com.example.HotelBookingApp.repository.RoomRepository;
import com.example.HotelBookingApp.repository.UserRepository;
import com.example.HotelBookingApp.security.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class BookingController {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/bookings")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> createBooking(@Valid @RequestBody BookingRequest bookingRequest) {

        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User currentUser = userRepository.findById(userDetails.getId()).orElseThrow(() -> new ResourceNotFoundException("User", "id", userDetails.getId()));

        Room room = roomRepository.findById(bookingRequest.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", bookingRequest.getRoomId()));

        Booking booking = new Booking();
        booking.setUser(currentUser);
        booking.setRoom(room);
        booking.setCheckInDate(bookingRequest.getCheckInDate());
        booking.setCheckOutDate(bookingRequest.getCheckOutDate());
        booking.setStatus("CONFIRMED");

        bookingRepository.save(booking);
        return ResponseEntity.ok("Booking created successfully!");
    }
}