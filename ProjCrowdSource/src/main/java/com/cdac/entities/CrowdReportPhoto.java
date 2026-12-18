package com.cdac.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "live_crowd_report_photos")
@Getter
@Setter
@NoArgsConstructor
public class CrowdReportPhoto {

    @Id
    @Column(name = "report_id")
    private Long reportId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "report_id")
    private LiveCrowdReport report;

    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType;

    @JdbcTypeCode(SqlTypes.VARBINARY)
    @Column(name = "photo_data", nullable = false, length = 5242880)
    private byte[] photoData;

    

    public CrowdReportPhoto(LiveCrowdReport report, String contentType, byte[] photoData) {
        this.report = report;
        this.contentType = contentType;
        this.photoData = photoData;
    }

   
  
}
