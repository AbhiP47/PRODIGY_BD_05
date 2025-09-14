package com.example.HotelBookingApp.controller;

import com.example.HotelBookingApp.repository.HotelRepository;
import com.example.HotelBookingApp.repository.UserRepository;
import com.example.HotelBookingApp.exception.ResourceNotFoundException;
import com.example.HotelBookingApp.model.Hotel;
import com.example.HotelBookingApp.model.User;
import com.example.HotelBookingApp.repository.HotelRepository;
import com.example.HotelBookingApp.repository.UserRepository;
import com.example.HotelBookingApp.security.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api")
public class HotelController {

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/hotels")
    public List<Hotel> getAllHotels() {
        return hotelRepository.findAll();
    }

    @PostMapping("/hotels")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Hotel createHotel(@Valid @RequestBody Hotel hotel) {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User currentUser = userRepository.findById(userDetails.getId()).orElseThrow(() -> new ResourceNotFoundException("User", "id", userDetails.getId()));
        hotel.setOwner(currentUser);
        return hotelRepository.save(hotel);
    }

    @GetMapping("/hotels/{id}")
    public Hotel getHotelById(@PathVariable(value = "id") Long hotelId) {
        return hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", hotelId));
    }

    @PutMapping("/hotels/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Hotel updateHotel(@PathVariable(value = "id") Long hotelId,
                             @Valid @RequestBody Hotel hotelDetails) {

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", hotelId));

        // Authorization check
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if(!hotel.getOwner().getId().equals(userDetails.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("You are not the owner of this hotel");
        }

        hotel.setName(hotelDetails.getName());
        hotel.setLocation(hotelDetails.getLocation());
        hotel.setDescription(hotelDetails.getDescription());

        return hotelRepository.save(hotel);
    }

    @DeleteMapping("/hotels/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> deleteHotel(@PathVariable(value = "id") Long hotelId) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", hotelId));

        // Authorization check
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if(!hotel.getOwner().getId().equals(userDetails.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("You are not the owner of this hotel");
        }

        hotelRepository.delete(hotel);

        return ResponseEntity.ok().build();
    }
}