package com.cdac.controller;

import java.security.Principal;
import java.time.LocalDate;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.cdac.dto.LiveCrowdReportRequest;
import com.cdac.dto.LiveCrowdSummary;
import com.cdac.dto.PlanVisitRequest;
import com.cdac.dto.PredictionResult;
import com.cdac.entities.CrowdLevel;
import com.cdac.entities.CrowdReportPhoto;
import com.cdac.entities.ParkingStatus;
import com.cdac.entities.PlannedVisit;
import com.cdac.entities.TimeSlot;
import com.cdac.entities.TouristPlace;
import com.cdac.entities.User;
import com.cdac.service.LiveCrowdService;
import com.cdac.service.PlannedVisitService;
import com.cdac.service.PredictionService;
import com.cdac.service.TouristPlaceService;
import com.cdac.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserController {

    private final PlannedVisitService plannedVisitService;
    private final TouristPlaceService touristPlaceService;
    private final UserService userService;
    private final PredictionService predictionService;
    private final LiveCrowdService liveCrowdService;

    // 1. API: Show Plan Visit Form & User's Visits
    @GetMapping
    public String listVisits(@RequestParam(name = "editId", required = false) Long editId,
                             Model model,
                             Principal principal) {
        User loggedInUser = userService.findByEmailOrThrow(principal.getName());
        boolean editing = editId != null;

        if (!model.containsAttribute("planVisitRequest")) {
            model.addAttribute("planVisitRequest", plannedVisitService.buildVisitForm(loggedInUser, editId));
        } else {
            PlanVisitRequest bound = (PlanVisitRequest) model.getAttribute("planVisitRequest");
            editing = bound != null && bound.getPlanId() != null;
        }

        populateVisitModel(model, editing, loggedInUser);
        return "plan-visit";
    }

    // 2. API: Save or Update Planned Visit
    @PostMapping("/visits/save")
    public String saveVisit(@Valid @ModelAttribute("planVisitRequest") PlanVisitRequest request,
                            BindingResult bindingResult,
                            RedirectAttributes redirectAttributes,
                            Model model,
                            Principal principal) {
        User loggedInUser = userService.findByEmailOrThrow(principal.getName());
        boolean isUpdate = request.getPlanId() != null;

        if (bindingResult.hasErrors()) {
            populateVisitModel(model, isUpdate, loggedInUser);
            return "plan-visit";
        }

        try {
            PlannedVisit saved = plannedVisitService.saveOrUpdateVisit(request, loggedInUser);
            redirectAttributes.addFlashAttribute("planSuccess",
                    (isUpdate ? "Updated" : "Saved") + " visit for " + saved.getUser().getFullName()
                            + " to " + saved.getPlace().getName() + " on " + saved.getVisitDate() + ".");
            return "redirect:/user/predictions/" + saved.getPlace().getPlaceId() + "?date=" + saved.getVisitDate();
        } catch (IllegalArgumentException ex) {
            model.addAttribute("planError", ex.getMessage());
            populateVisitModel(model, isUpdate, loggedInUser);
            return "plan-visit";
        }
    }

    // 3. API: Show Crowd Prediction Page for Place & Date
    @GetMapping("/predictions/{placeId}")
    public String showPredictions(@PathVariable("placeId") Long placeId,
                                  @RequestParam(name = "date", required = false) LocalDate date,
                                  Model model,
                                  Principal principal) {
        LocalDate visitDate = (date != null) ? date : LocalDate.now();
        User loggedInUser = userService.findByEmailOrThrow(principal.getName());
        TouristPlace place = touristPlaceService.findByIdOrThrow(placeId);

        PredictionResult prediction = predictionService.calculatePrediction(place, visitDate);
        LiveCrowdSummary liveSummary = liveCrowdService.getLiveSummary(placeId);
        PlannedVisit userPlan = plannedVisitService
                .findUserPlanForDate(loggedInUser, place, visitDate)
                .orElse(null);

        model.addAttribute("place", place);
        model.addAttribute("visitDate", visitDate);
        model.addAttribute("minDate", LocalDate.now());
        model.addAttribute("allPlaces", touristPlaceService.findAllOrdered());
        model.addAttribute("userPlan", userPlan);
        model.addAttribute("prediction", prediction);
        model.addAttribute("liveSummary", liveSummary);
        model.addAttribute("liveReportForm", new LiveCrowdReportRequest());
        model.addAttribute("crowdLevels", CrowdLevel.values());
        model.addAttribute("parkingStatuses", ParkingStatus.values());

        return "predictions";
    }

    // 4. API: Submit Live Crowd Report (optional photo & GPS location)
    @PostMapping("/places/{placeId}/reports")
    public String submitLiveReport(@PathVariable("placeId") Long placeId,
                                   @Valid @ModelAttribute("liveReportForm") LiveCrowdReportRequest form,
                                   BindingResult bindingResult,
                                   @RequestParam(name = "photo", required = false) MultipartFile photo,
                                   @RequestParam(name = "redirectDate", required = false) LocalDate redirectDate,
                                   RedirectAttributes redirectAttributes,
                                   Principal principal) {
        LocalDate date = (redirectDate != null) ? redirectDate : LocalDate.now();
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("reportError", "Please select both crowd level and parking status.");
            return "redirect:/user/predictions/" + placeId + "?date=" + date;
        }

        try {
            User loggedInUser = userService.findByEmailOrThrow(principal.getName());
            liveCrowdService.submitReport(placeId, loggedInUser, form, photo);
            redirectAttributes.addFlashAttribute("reportSuccess", "Live crowd report submitted. Thank you!");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("reportError", ex.getMessage());
        }
        return "redirect:/user/predictions/" + placeId + "?date=" + date;
    }

    // 5. API: Serve Uploaded Report Photo
    @GetMapping("/reports/{reportId}/photo")
    public ResponseEntity<byte[]> getReportPhoto(@PathVariable("reportId") Long reportId) {
        CrowdReportPhoto photo = liveCrowdService.getPhoto(reportId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(photo.getContentType()))
                .body(photo.getPhotoData());
    }

    // 6. API: Delete Planned Visit
    @PostMapping("/visits/delete/{id}")
    public String deleteVisit(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            plannedVisitService.deleteVisit(id);
            redirectAttributes.addFlashAttribute("planSuccess", "Planned visit deleted.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("planError", ex.getMessage());
        }
        return "redirect:/user";
    }

    private void populateVisitModel(Model model, boolean editing, User loggedInUser) {
        model.addAttribute("loggedInUser", loggedInUser);
        model.addAttribute("myVisits", plannedVisitService.findVisitsByUser(loggedInUser.getUserId()));
        model.addAttribute("editing", editing);
        model.addAttribute("destinations", touristPlaceService.findAllOrdered());
        model.addAttribute("timeSlots", TimeSlot.values());
    }
}
