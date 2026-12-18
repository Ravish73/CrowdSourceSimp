package com.cdac.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.cdac.entities.LiveCrowdReport;

public interface LiveCrowdReportRepository extends JpaRepository<LiveCrowdReport, Long> {

    @EntityGraph(attributePaths = {"user"})
    List<LiveCrowdReport> findByPlacePlaceIdAndReportedAtAfterOrderByReportedAtDesc(
            Long placeId, LocalDateTime since);
}
