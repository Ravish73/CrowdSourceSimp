package com.cdac.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cdac.entities.PlannedVisit;
import com.cdac.entities.TouristPlace;

public interface TouristPlaceRepository extends JpaRepository<TouristPlace, Long> 
{
	 List<TouristPlace> findAllByOrderByNameAsc();

	    Optional<TouristPlace> findByNameIgnoreCase(String name);

}
