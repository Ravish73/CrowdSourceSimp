package com.cdac.dto;

import java.util.Collections;
import java.util.List;

import com.cdac.entities.CrowdLevel;
import com.cdac.entities.LiveCrowdReport;
import com.cdac.entities.ParkingStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LiveCrowdSummary {

    private List<LiveCrowdReport> recentReports = Collections.emptyList();
    private CrowdLevel liveCrowdLevel;
    private int liveScore;
    private ParkingStatus latestParkingStatus;
    private Integer averageWaitMinutes;
    private long verifiedCount;

    public boolean hasReports() {
        return recentReports != null && !recentReports.isEmpty();
    }
}
