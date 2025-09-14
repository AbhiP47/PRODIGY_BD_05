package com.example.HotelBookingApp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.HotelBookingApp.model.Hotel;

@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long> {
}