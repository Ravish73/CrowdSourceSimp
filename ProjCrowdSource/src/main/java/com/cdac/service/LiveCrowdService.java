package com.cdac.service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.cdac.dto.LiveCrowdReportRequest;
import com.cdac.dto.LiveCrowdSummary;
import com.cdac.entities.CrowdLevel;
import com.cdac.entities.CrowdReportPhoto;
import com.cdac.entities.LiveCrowdReport;
import com.cdac.entities.TouristPlace;
import com.cdac.entities.User;
import com.cdac.repository.CrowdReportPhotoRepository;
import com.cdac.repository.LiveCrowdReportRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LiveCrowdService {

    private static final int LIVE_WINDOW_HOURS = 3;
    private static final long MAX_PHOTO_BYTES = 5L * 1024 * 1024;
    private static final double VERIFIED_RADIUS_KM = 2.0;
    private static final Set<String> ALLOWED_PHOTO_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp"
    );

    private final LiveCrowdReportRepository liveCrowdReportRepository;
    private final CrowdReportPhotoRepository crowdReportPhotoRepository;
    private final TouristPlaceService touristPlaceService;

    /**
     * Builds a simple summary of live crowd reports from the last 3 hours for a place.
     */
    public LiveCrowdSummary getLiveSummary(Long placeId) {
        LocalDateTime threeHoursAgo = LocalDateTime.now().minusHours(LIVE_WINDOW_HOURS);
        List<LiveCrowdReport> reports = liveCrowdReportRepository
                .findByPlacePlaceIdAndReportedAtAfterOrderByReportedAtDesc(placeId, threeHoursAgo);

        LiveCrowdSummary summary = new LiveCrowdSummary();
        summary.setRecentReports(reports);

        if (reports.isEmpty()) {
            return summary;
        }

        int totalScore = 0;
        int totalWait = 0;
        int waitCount = 0;
        long verifiedCount = 0;

        for (LiveCrowdReport report : reports) {
            totalScore += report.getCrowdLevel().getRepresentativeScore();

            if (report.getWaitTimeMinutes() != null) {
                totalWait += report.getWaitTimeMinutes();
                waitCount++;
            }
            if (Boolean.TRUE.equals(report.getIsVerifiedOnSite())) {
                verifiedCount++;
            }
        }

        int avgScore = totalScore / reports.size();
        summary.setLiveScore(avgScore);
        summary.setLiveCrowdLevel(CrowdLevel.fromScore(avgScore));
        summary.setLatestParkingStatus(reports.get(0).getParkingStatus());
        summary.setAverageWaitMinutes(waitCount > 0 ? totalWait / waitCount : null);
        summary.setVerifiedCount(verifiedCount);

        return summary;
    }

    /**
     * Saves a live crowd report with optional photo and optional GPS location verification.
     */
    @Transactional
    public LiveCrowdReport submitReport(Long placeId,
                                        User user,
                                        LiveCrowdReportRequest request,
                                        MultipartFile photo) {
        TouristPlace place = touristPlaceService.findByIdOrThrow(placeId);

        LiveCrowdReport report = new LiveCrowdReport();
        report.setUser(user);
        report.setPlace(place);
        report.setCrowdLevel(request.getCrowdLevel());
        report.setParkingStatus(request.getParkingStatus());
        report.setWaitTimeMinutes(request.getWaitTimeMinutes());
        report.setComment(cleanComment(request.getComment()));
        report.setIsVerifiedOnSite(isWithinRadius(place, request.getUserLat(), request.getUserLng()));
        report.setReportedAt(LocalDateTime.now());

        LiveCrowdReport saved = liveCrowdReportRepository.save(report);

        if (photo != null && !photo.isEmpty()) {
            savePhoto(saved, photo);
        }

        return saved;
    }

    public CrowdReportPhoto getPhoto(Long reportId) {
        return crowdReportPhotoRepository.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Photo not found for report: " + reportId));
    }

    private void savePhoto(LiveCrowdReport savedReport, MultipartFile photo) {
        if (photo.getSize() > MAX_PHOTO_BYTES) {
            throw new IllegalArgumentException("Photo must be 5 MB or smaller.");
        }
        String contentType = photo.getContentType();
        if (contentType == null || !ALLOWED_PHOTO_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Only JPG, PNG, or WebP images are allowed.");
        }
        try {
            CrowdReportPhoto photoEntity = new CrowdReportPhoto(savedReport, contentType, photo.getBytes());
            crowdReportPhotoRepository.save(photoEntity);
            savedReport.setPhotoUrl("/user/reports/" + savedReport.getReportId() + "/photo");
            liveCrowdReportRepository.save(savedReport);
        } catch (IOException ex) {
            throw new IllegalArgumentException("Could not read uploaded photo.");
        }
    }

    private String cleanComment(String comment) {
        if (comment == null) {
            return null;
        }
        String trimmed = comment.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private boolean isWithinRadius(TouristPlace place, Double userLat, Double userLng) {
        if (userLat == null || userLng == null || place.getLatitude() == null || place.getLongitude() == null) {
            return false;
        }
        double earthRadiusKm = 6371.0;
        double dLat = Math.toRadians(userLat - place.getLatitude());
        double dLng = Math.toRadians(userLng - place.getLongitude());
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(place.getLatitude()))
                * Math.cos(Math.toRadians(userLat))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double distanceKm = earthRadiusKm * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return distanceKm <= VERIFIED_RADIUS_KM;
    }
}
