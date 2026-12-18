package com.cdac.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "live_crowd_reports")

@Getter
@Setter
@NoArgsConstructor
public class LiveCrowdReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "report_id")
    private Long reportId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "place_id", nullable = false)
    private TouristPlace place;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "crowd_level", nullable = false, length = 20)
    private CrowdLevel crowdLevel;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "parking_status", nullable = false, length = 20)
    private ParkingStatus parkingStatus;

    @Min(0)
    @Column(name = "wait_time_minutes")
    private Integer waitTimeMinutes;

    @Size(max = 500)
    @Column(name = "comment", length = 500)
    private String comment;

    @Size(max = 300)
    @Column(name = "photo_url", length = 300)
    private String photoUrl;

    @Column(name = "is_verified_on_site", nullable = false)
    private Boolean isVerifiedOnSite = Boolean.FALSE;

    @Column(name = "reported_at", nullable = false)
    private LocalDateTime reportedAt;

    @Transient
    private String resolvedPhotoUrl;

    @Transient
    private boolean photoResolved;

    @PrePersist
    protected void onCreate() {
        if (this.reportedAt == null) {
            this.reportedAt = LocalDateTime.now();
        }
    }

    public String getDisplayPhotoUrl() {
        return photoResolved ? resolvedPhotoUrl : photoUrl;
    }

    public void applyResolvedPhotoUrl(String resolvedPhotoUrl) {
        this.resolvedPhotoUrl = resolvedPhotoUrl;
        this.photoResolved = true;
    }
  

   
}
