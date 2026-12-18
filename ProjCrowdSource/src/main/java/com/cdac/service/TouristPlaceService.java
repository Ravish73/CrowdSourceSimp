package com.cdac.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.entities.TouristPlace;
import com.cdac.repository.TouristPlaceRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TouristPlaceService {

    private final TouristPlaceRepository touristPlaceRepository;

    public List<TouristPlace> findAllOrdered() {
        return touristPlaceRepository.findAllByOrderByNameAsc();
    }

    public TouristPlace findByIdOrThrow(Long placeId) {
        return touristPlaceRepository.findById(placeId)
                .orElseThrow(() -> new IllegalArgumentException("Tourist place not found: " + placeId));
    }

    @Transactional
    public TouristPlace savePlace(TouristPlace form) {
        String trimmedName = form.getName().trim();
        touristPlaceRepository.findByNameIgnoreCase(trimmedName).ifPresent(existing -> {
            if (form.getPlaceId() == null || !existing.getPlaceId().equals(form.getPlaceId())) {
                throw new IllegalArgumentException("A destination with name '" + trimmedName + "' already exists.");
            }
        });

        TouristPlace entity = form.getPlaceId() != null
                ? findByIdOrThrow(form.getPlaceId())
                : new TouristPlace();

        entity.setName(trimmedName);
        entity.setCategory(form.getCategory().trim());
        entity.setBroadCategory(form.getBroadCategory().trim());
        entity.setDatasetRegion(form.getDatasetRegion().trim());
        entity.setLocation(form.getLocation().trim());
        entity.setLatitude(form.getLatitude());
        entity.setLongitude(form.getLongitude());
        entity.setAppThresholdCapacity(form.getAppThresholdCapacity());
        entity.setMinimumFeeInr(form.getMinimumFeeInr());
        entity.setEntryFeeCost(form.getEntryFeeCost());
        entity.setOpeningTimings(form.getOpeningTimings());
        entity.setWeekendPeak(Boolean.TRUE.equals(form.getWeekendPeak()));
        entity.setHighlights(form.getHighlights());

        return touristPlaceRepository.save(entity);
    }

    @Transactional
    public void deletePlace(Long placeId) {
        TouristPlace place = findByIdOrThrow(placeId);
        try {
            touristPlaceRepository.delete(place);
            touristPlaceRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException(
                    "Cannot delete '" + place.getName()
                            + "' because it is referenced by planned visits, holidays, or crowd reports.");
        }
    }
}
