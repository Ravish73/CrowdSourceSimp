package com.cdac.dto;

import java.time.LocalDate;

import com.cdac.entities.TimeSlot;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PlanVisitRequest 
{
	 private Long planId;
	    @NotNull(message = "Please select a visitor")
	    private Long userId;
	    @NotNull(message = "Please select a destination")
	    private Long destinationId;
	    @NotNull(message = "Please select a visit date")
	    private LocalDate visitDate;
	    @NotNull(message = "Please select a time slot")
	    private TimeSlot timeSlot;
	    @NotNull(message = "Group size is required")
	    @Min(value = 1, message = "Group size must be at least 1")
	    @Max(value = 100, message = "Group size cannot exceed 100")
	    private Integer groupSize = 1;
	}

                  