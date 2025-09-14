package com.example.HotelBookingApp.controller;

import com.example.HotelBookingApp.exception.ResourceNotFoundException;
import com.example.HotelBookingApp.model.Hotel;
import com.example.HotelBookingApp.model.Room;
import com.example.HotelBookingApp.repository.HotelRepository;
import com.example.HotelBookingApp.repository.RoomRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class RoomController {

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private HotelRepository hotelRepository;

    @GetMapping("/hotels/{hotelId}/rooms")
    public List<Room> getRoomsByHotel(@PathVariable(value = "hotelId") Long hotelId) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", hotelId));
        return hotel.getRooms();
    }

    @PostMapping("/hotels/{hotelId}/rooms")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Room addRoom(@PathVariable(value = "hotelId") Long hotelId,
                        @Valid @RequestBody Room room) {
        return hotelRepository.findById(hotelId).map(hotel -> {
            // Authorization check
            String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
            if (!hotel.getOwner().getUsername().equals(currentUsername)) {
                throw new AccessDeniedException("You are not the owner of this hotel");
            }
            room.setHotel(hotel);
            return roomRepository.save(room);
        }).orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", hotelId));
    }

    @GetMapping("/rooms/search")
    public List<Room> searchAvailableRooms(
            @RequestParam("checkIn") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam("checkOut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut) {

        if (checkIn.isAfter(checkOut) || checkIn.isEqual(checkOut)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date.");
        }

        return roomRepository.findAvailableRooms(checkIn, checkOut);
    }
}
