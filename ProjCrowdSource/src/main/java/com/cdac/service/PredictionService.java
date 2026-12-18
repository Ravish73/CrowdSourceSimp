package com.cdac.service;

import java.time.DayOfWeek;
import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.cdac.dto.PredictionResult;
import com.cdac.entities.CrowdLevel;
import com.cdac.entities.TimeSlot;
import com.cdac.entities.TouristPlace;
import com.cdac.repository.PlannedVisitRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PredictionService {
	private final PlannedVisitRepository plannedVisitRepository;

	public PredictionResult calculatePrediction(TouristPlace place, LocalDate visitDate) {
		int totalGroup = safeInt(
				plannedVisitRepository.sumGroupSizeByPlaceIdAndVisitDate(place.getPlaceId(), visitDate));
		long count = safeLong(
				plannedVisitRepository.countPlansByPlaceIdAndVisitDate(place.getPlaceId(), visitDate));
		int morningVisitors = safeInt(plannedVisitRepository.sumGroupSizeByPlaceIdAndVisitDateAndTimeSlot(
				place.getPlaceId(), visitDate, TimeSlot.MORNING));
		int afternoonVisitors = safeInt(plannedVisitRepository.sumGroupSizeByPlaceIdAndVisitDateAndTimeSlot(
				place.getPlaceId(), visitDate, TimeSlot.AFTERNOON));
		int eveningVisitors = safeInt(plannedVisitRepository.sumGroupSizeByPlaceIdAndVisitDateAndTimeSlot(
				place.getPlaceId(), visitDate, TimeSlot.EVENING));

		int capacity = (place.getAppThresholdCapacity() != null && place.getAppThresholdCapacity() > 0)
				? place.getAppThresholdCapacity()
				: 100;
		double demandRatio = (double) totalGroup / capacity;

		DayOfWeek day = visitDate.getDayOfWeek();
		boolean isWeekend = (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY);
		double calendarSurgeFactor;
		String calendarFactorReason;
		if (isWeekend && Boolean.TRUE.equals(place.getWeekendPeak())) {
			calendarSurgeFactor = 0.60;
			calendarFactorReason = "Weekend Peak";
		} else if (isWeekend) {
			calendarSurgeFactor = 0.40;
			calendarFactorReason = "Weekend";
		} else {
			calendarSurgeFactor = 0.25;
			calendarFactorReason = "Regular Weekday";
		}

		int demandComponent = (int) Math.round(Math.min(1.0, demandRatio) * 70.0);
		int surgeComponent = (int) Math.round(calendarSurgeFactor * 30.0);
		int futureCrowdScore = Math.min(100, Math.max(0, demandComponent + surgeComponent));

		PredictionResult result = new PredictionResult();
		result.setPlace(place);
		result.setVisitDate(visitDate);
		result.setPlannedVisitors(totalGroup);
		result.setActiveTripPlansCount(count);
		result.setMorningVisitors(morningVisitors);
		result.setAfternoonVisitors(afternoonVisitors);
		result.setEveningVisitors(eveningVisitors);
		result.setDemandRatio(demandRatio);
		result.setCalendarSurgeFactor(calendarSurgeFactor);
		result.setCalendarFactorReason(calendarFactorReason);
		result.setFutureCrowdScore(futureCrowdScore);
		result.setCrowdLevel(CrowdLevel.fromScore(futureCrowdScore));
		result.setHolidayMatch(false);
		result.setHolidayName(null);
		result.setPeakSeasonMatch(false);

		return result;
	}

	private int safeInt(Integer value) {
		return value != null ? value : 0;
	}

	private long safeLong(Long value) {
		return value != null ? value : 0L;
	}
}
