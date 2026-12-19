package com.cdac.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.cdac.entities.TouristPlace;
import com.cdac.service.TouristPlaceService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminController
{
    private final TouristPlaceService touristPlaceService;

	
	
	@GetMapping("/places")
    public String listPlaces(@RequestParam(name = "editId", required = false) Long editId, Model model) {
        boolean editing = false;
        if (!model.containsAttribute("placeForm")) {
            TouristPlace placeForm;
            if (editId != null) {
                placeForm = touristPlaceService.findByIdOrThrow(editId);
                editing = true;
            } else {
                placeForm = newPlaceWithDefaults();
            }
            model.addAttribute("placeForm", placeForm);
        } else {
            TouristPlace bound = (TouristPlace) model.getAttribute("placeForm");
            editing = bound != null && bound.getPlaceId() != null;
        }

        model.addAttribute("editing", editing);
        model.addAttribute("places", touristPlaceService.findAllOrdered());
        return "places";
    }
	
	
	private TouristPlace newPlaceWithDefaults() {
        TouristPlace place = new TouristPlace();
        place.setBroadCategory("Heritage / Historical");
        place.setDatasetRegion("Pune City");
        place.setLatitude(18.5204);
        place.setLongitude(73.8567);
        place.setAppThresholdCapacity(100);
        place.setMinimumFeeInr(0.0);
        place.setWeekendPeak(Boolean.TRUE);
        return place;
    }
	
	
	  @PostMapping("/places/save")
	    public String savePlace(@Valid @ModelAttribute("placeForm") TouristPlace placeForm,
	                            BindingResult bindingResult,
	                            RedirectAttributes redirectAttributes,
	                            Model model) {
	        if (bindingResult.hasErrors()) {
	            model.addAttribute("editing", placeForm.getPlaceId() != null);
	            model.addAttribute("places", touristPlaceService.findAllOrdered());
	            return "places";
	        }

	        try {
	            boolean isUpdate = placeForm.getPlaceId() != null;
	            TouristPlace saved = touristPlaceService.savePlace(placeForm);
	            redirectAttributes.addFlashAttribute("successMessage",
	                    (isUpdate ? "Updated" : "Added") + " tourist place: " + saved.getName());
	            return "redirect:/admin/places";
	        } catch (IllegalArgumentException ex) {
	            model.addAttribute("errorMessage", ex.getMessage());
	            model.addAttribute("editing", placeForm.getPlaceId() != null);
	            model.addAttribute("places", touristPlaceService.findAllOrdered());
	            return "places";
	        }
	    }

	    @PostMapping("/places/delete/{id}")
	    public String deletePlace(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
	        try {
	            touristPlaceService.deletePlace(id);
	            redirectAttributes.addFlashAttribute("successMessage", "Tourist place deleted.");
	        } catch (IllegalArgumentException ex) {
	            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
	        }
	        return "redirect:/admin/places";
	    }
	
	

}
