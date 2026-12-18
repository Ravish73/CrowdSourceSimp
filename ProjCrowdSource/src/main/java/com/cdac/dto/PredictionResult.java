package com.cdac.dto;

import java.time.LocalDate;

import com.cdac.entities.CrowdLevel;
import com.cdac.entities.TouristPlace;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PredictionResult {
    private TouristPlace place;
    private LocalDate visitDate;
    private int plannedVisitors;
    private long activeTripPlansCount;
    private int morningVisitors;
    private int afternoonVisitors;
    private int eveningVisitors;
    private double demandRatio;
    private double calendarSurgeFactor;
    private String calendarFactorReason;
    private int futureCrowdScore;
    private CrowdLevel crowdLevel;
    private boolean holidayMatch;
    private String holidayName;
    private boolean peakSeasonMatch;

   
}
