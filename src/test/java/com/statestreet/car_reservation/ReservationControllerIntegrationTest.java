package com.statestreet.car_reservation;

import com.statestreet.car_reservation.dtos.CreateReservationRequest;
import com.statestreet.car_reservation.repositories.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.ZonedDateTime;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ReservationControllerIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ReservationRepository reservationRepository;

    @Autowired
    ObjectMapper objectMapper;

    // Far-future window so the @Future validation never turns this into a flaky test.
    private static final String WINDOW = "2076-09-10T09:00:00+02:00";

    @BeforeEach
    void clean() {
        reservationRepository.deleteAll();
    }

    private String body(String userName, String carType, String start, int days) {
        ZonedDateTime startDateTime = start == null ? null : ZonedDateTime.parse(start);
        CreateReservationRequest request =
                new CreateReservationRequest(userName, carType, startDateTime, days);
        return objectMapper.writeValueAsString(request);
    }

    // ---------- happy path ----------

    @Test
    void createReservation_returns201WithBody() throws Exception {
        mvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("alice", "SEDAN", WINDOW, 3)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.userName").value("alice"))
                .andExpect(jsonPath("$.carType").value("SEDAN"));
    }

    // ---------- validation (400) ----------

    @Test
    void blankUserName_returns400WithFieldError() throws Exception {
        mvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(null, "SEDAN", WINDOW, 3)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation Failed"))
                .andExpect(jsonPath("$.errors[*].field", hasItem("userName")));
    }

    @Test
    void nullCarType_returns400() throws Exception {
        mvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("alice", null, WINDOW, 3)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("carType")));
    }

    @Test
    void unknownCarType_returns400WithFriendlyMessage() throws Exception {
        mvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("alice", "TRUCK", WINDOW, 3)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation Failed"))
                .andExpect(jsonPath("$.errors[*].field", hasItem("carType")))
                .andExpect(jsonPath("$.errors[*].message", hasItem(containsString("must be one of: SEDAN, SUV, VAN"))));
    }

    @Test
    void pastStartDateTime_returns400() throws Exception {
        mvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("alice", "SEDAN", "2020-01-01T09:00:00+02:00", 3)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("startDateTime")));
    }

    @Test
    void zeroDays_returns400() throws Exception {
        mvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("alice", "SEDAN", WINDOW, 0)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("days")));
    }

    // ---------- availability (409) ----------

    @Test
    void noCarAvailable_returns409() throws Exception {
        // VAN capacity is 2 -> book both for the same window
        book("a", "VAN", WINDOW, 3);
        book("b", "VAN", WINDOW, 3);

        // third overlapping VAN must be rejected
        mvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("c", "VAN", "2076-09-11T09:00:00+02:00", 1)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message", containsString("VAN")));
    }

    @Test
    void differentType_stillAvailable_whenOneTypeExhausted() throws Exception {
        book("a", "VAN", WINDOW, 3);
        book("b", "VAN", WINDOW, 3);

        // SEDAN is a different pool -> still available
        mvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("d", "SEDAN", WINDOW, 3)))
                .andExpect(status().isCreated());
    }

    @Test
    void nonOverlappingWindow_availableAgain() throws Exception {
        book("a", "VAN", WINDOW, 3);
        book("b", "VAN", WINDOW, 3);

        // window starts after the first two end (start + 3 days) -> no overlap
        mvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("c", "VAN", "2076-09-20T09:00:00+02:00", 2)))
                .andExpect(status().isCreated());
    }

    private void book(String user, String type, String start, int days) throws Exception {
        mvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(user, type, start, days)))
                .andExpect(status().isCreated());
    }
}
