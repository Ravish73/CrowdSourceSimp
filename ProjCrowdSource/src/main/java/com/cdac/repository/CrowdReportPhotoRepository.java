package com.cdac.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cdac.entities.CrowdReportPhoto;

public interface CrowdReportPhotoRepository extends JpaRepository<CrowdReportPhoto, Long> {
}
