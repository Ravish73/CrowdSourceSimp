package com.cdac.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.dto.PlanVisitRequest;
import com.cdac.entities.PlannedVisit;
import com.cdac.entities.TouristPlace;
import com.cdac.entities.User;
import com.cdac.repository.PlannedVisitRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PlannedVisitService {

    private final PlannedVisitRepository plannedVisitRepository;
    private final TouristPlaceService touristPlaceService;
    private final UserService userService;

    public List<PlannedVisit> findVisitsByUser(Long userId) {
        return plannedVisitRepository.findByUserUserIdOrderByVisitDateAsc(userId);
    }

    public PlannedVisit findByIdOrThrow(Long planId) {
        return plannedVisitRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Planned visit not found: " + planId));
    }

    public Optional<PlannedVisit> findUserPlanForDate(User user, TouristPlace place, LocalDate visitDate) {
        return plannedVisitRepository.findByUserAndPlaceAndVisitDate(user, place, visitDate);
    }

    /**
     * Builds the form backing object for creating a new visit or editing an existing one.
     */
    public PlanVisitRequest buildVisitForm(User loggedInUser, Long editId) {
        PlanVisitRequest form = new PlanVisitRequest();
        if (editId == null) {
            form.setUserId(loggedInUser.getUserId());
            form.setVisitDate(LocalDate.now());
            return form;
        }

        PlannedVisit existing = findByIdOrThrow(editId);
        form.setPlanId(existing.getPlanId());
        form.setUserId(existing.getUser().getUserId());
        form.setDestinationId(existing.getPlace().getPlaceId());
        form.setVisitDate(existing.getVisitDate());
        form.setTimeSlot(existing.getTimeSlot());
        form.setGroupSize(existing.getGroupSize());
        return form;
    }

    /**
     * Creates or updates a planned visit while preventing duplicate (user, place, date) entries.
     */
    @Transactional
    public PlannedVisit saveOrUpdateVisit(PlanVisitRequest request, User loggedInUser) {
        User user = request.getUserId() != null
                ? userService.findByIdOrThrow(request.getUserId())
                : loggedInUser;
        TouristPlace place = touristPlaceService.findByIdOrThrow(request.getDestinationId());

        PlannedVisit duplicate = plannedVisitRepository
                .findByUserAndPlaceAndVisitDate(user, place, request.getVisitDate())
                .orElse(null);

        PlannedVisit visit;
        if (request.getPlanId() != null) {
            visit = findByIdOrThrow(request.getPlanId());
            if (duplicate != null && !duplicate.getPlanId().equals(visit.getPlanId())) {
                throw new IllegalArgumentException(
                        user.getFullName() + " already has a visit planned for "
                                + place.getName() + " on " + request.getVisitDate() + ".");
            }
        } else {
            visit = duplicate != null ? duplicate : new PlannedVisit();
        }

        visit.setUser(user);
        visit.setPlace(place);
        visit.setVisitDate(request.getVisitDate());
        visit.setTimeSlot(request.getTimeSlot());
        visit.setGroupSize(request.getGroupSize());
        return plannedVisitRepository.save(visit);
    }

    /**
     * Deletes a planned visit by ID, throwing if it does not exist.
     */
    @Transactional
    public void deleteVisit(Long id) {
        if (!plannedVisitRepository.existsById(id)) {
            throw new IllegalArgumentException("Planned visit not found.");
        }
        plannedVisitRepository.deleteById(id);
    }
}
