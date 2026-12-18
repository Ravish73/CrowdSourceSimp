package com.cdac.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.cdac.entities.PlannedVisit;
import com.cdac.entities.TimeSlot;
import com.cdac.entities.TouristPlace;
import com.cdac.entities.User;


public interface PlannedVisitRepository extends JpaRepository<PlannedVisit, Long> {

    @EntityGraph(attributePaths = {"user", "place"})
    List<PlannedVisit> findAllByOrderByVisitDateDescPlanIdDesc();

    @Override
    @EntityGraph(attributePaths = {"user", "place"})
    Optional<PlannedVisit> findById(Long id);

    Optional<PlannedVisit> findByUserAndPlaceAndVisitDate(User user, TouristPlace place, LocalDate visitDate);

	@Nullable
	@EntityGraph(attributePaths = {"place"})
	List<PlannedVisit> findByUserUserIdOrderByVisitDateAsc(Long userId);
	
	@Query("SELECT COALESCE(SUM(v.groupSize), 0) FROM PlannedVisit v WHERE v.place.placeId = :placeId AND v.visitDate = :visitDate")
	Integer sumGroupSizeByPlaceIdAndVisitDate(@Param("placeId") Long placeId,
            @Param("visitDate") LocalDate visitDate);

	@Query("SELECT COALESCE(SUM(v.groupSize), 0) FROM PlannedVisit v WHERE v.place.placeId = :placeId AND v.visitDate = :visitDate AND v.timeSlot = :timeSlot")
	Integer sumGroupSizeByPlaceIdAndVisitDateAndTimeSlot(@Param("placeId") Long placeId,
            @Param("visitDate") LocalDate visitDate,
            @Param("timeSlot") TimeSlot timeSlot);
	@Query("SELECT COUNT(v) FROM PlannedVisit v WHERE v.place.placeId = :placeId AND v.visitDate = :visitDate")
	 Long countPlansByPlaceIdAndVisitDate(@Param("placeId") Long placeId,
             @Param("visitDate") LocalDate visitDate);
	
}