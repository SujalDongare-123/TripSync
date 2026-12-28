package com.tripsync.itinerary.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tripsync.itinerary.entity.Itinerary;
import java.time.LocalDate;

public interface ItineraryRepository extends JpaRepository<Itinerary, Long> {

	List<Itinerary> findByTrip_IdOrderByItineraryDateAsc(Long tripId);

	Optional<Itinerary> findByTrip_IdAndItineraryDate(Long tripId, LocalDate itineraryDate);

	boolean existsByTrip_IdAndItineraryDate(Long tripId, LocalDate itineraryDate);
}