package com.cdac;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.cdac.entities.PlannedVisit;
import com.cdac.entities.TouristPlace;
import com.cdac.entities.User;
import com.cdac.repository.PlannedVisitRepository;
import com.cdac.repository.TouristPlaceRepository;
import com.cdac.repository.UserRepository;

@SpringBootTest
@Transactional
class CrudFlowTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private TouristPlaceRepository touristPlaceRepository;

    @Autowired
    private PlannedVisitRepository plannedVisitRepository;

    @Autowired
    private UserRepository userRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void homeAndCrudPagesLoadWithoutSecurity() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/places"));

        mockMvc.perform(get("/places"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/visits"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/plan-visit"))
                .andExpect(status().isOk());
    }

    @Test
    void touristPlaceCreateUpdateDeleteWorks() throws Exception {
        mockMvc.perform(post("/places/save")
                        .param("name", "CRUD Test Fort")
                        .param("location", "Pune")
                        .param("category", "Fort")
                        .param("broadCategory", "Heritage / Historical")
                        .param("datasetRegion", "Pune City")
                        .param("latitude", "18.52")
                        .param("longitude", "73.85")
                        .param("appThresholdCapacity", "120")
                        .param("weekendPeak", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/places"));

        TouristPlace created = touristPlaceRepository.findByNameIgnoreCase("CRUD Test Fort").orElseThrow();
        assertThat(created.getAppThresholdCapacity()).isEqualTo(120);

        mockMvc.perform(get("/places").param("editId", String.valueOf(created.getPlaceId())))
                .andExpect(status().isOk());

        mockMvc.perform(post("/places/save")
                        .param("placeId", String.valueOf(created.getPlaceId()))
                        .param("name", "CRUD Test Fort Updated")
                        .param("location", "Pune District")
                        .param("category", "Fort")
                        .param("broadCategory", "Heritage / Historical")
                        .param("datasetRegion", "Pune City")
                        .param("latitude", "18.52")
                        .param("longitude", "73.85")
                        .param("appThresholdCapacity", "200")
                        .param("weekendPeak", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/places"));

        TouristPlace updated = touristPlaceRepository.findById(created.getPlaceId()).orElseThrow();
        assertThat(updated.getName()).isEqualTo("CRUD Test Fort Updated");
        assertThat(updated.getAppThresholdCapacity()).isEqualTo(200);

        mockMvc.perform(post("/places/delete/" + created.getPlaceId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/places"));

        assertThat(touristPlaceRepository.findById(created.getPlaceId())).isEmpty();
    }

    @Test
    void plannedVisitCreateUpdateDeleteWorks() throws Exception {
        User user = userRepository.findAll().get(0);
        TouristPlace place = touristPlaceRepository.findAll().get(0);

        mockMvc.perform(post("/visits/save")
                        .param("userId", String.valueOf(user.getUserId()))
                        .param("destinationId", String.valueOf(place.getPlaceId()))
                        .param("visitDate", "2027-05-10")
                        .param("timeSlot", "MORNING")
                        .param("groupSize", "4"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/visits"));

        PlannedVisit created = plannedVisitRepository
                .findByUserAndPlaceAndVisitDate(user, place, java.time.LocalDate.of(2027, 5, 10))
                .orElseThrow();
        assertThat(created.getGroupSize()).isEqualTo(4);

        mockMvc.perform(get("/visits").param("editId", String.valueOf(created.getPlanId())))
                .andExpect(status().isOk());

        mockMvc.perform(post("/visits/save")
                        .param("planId", String.valueOf(created.getPlanId()))
                        .param("userId", String.valueOf(user.getUserId()))
                        .param("destinationId", String.valueOf(place.getPlaceId()))
                        .param("visitDate", "2027-05-10")
                        .param("timeSlot", "EVENING")
                        .param("groupSize", "6"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/visits"));

        PlannedVisit updated = plannedVisitRepository.findById(created.getPlanId()).orElseThrow();
        assertThat(updated.getGroupSize()).isEqualTo(6);
        assertThat(updated.getTimeSlot()).isEqualTo(com.cdac.entities.TimeSlot.EVENING);

        mockMvc.perform(post("/visits/delete/" + created.getPlanId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/visits"));

        assertThat(plannedVisitRepository.findById(created.getPlanId())).isEmpty();
    }
}
