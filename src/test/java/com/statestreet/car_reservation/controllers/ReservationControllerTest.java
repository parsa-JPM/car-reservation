package com.statestreet.car_reservation.controllers;

import com.statestreet.car_reservation.dtos.CreateReservationRequest;
import com.statestreet.car_reservation.models.CarType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    private static final String URL = "/api/v1/reservations";
    private static final LocalDateTime FUTURE = LocalDateTime.now().plusDays(1);

    @Test
    void validRequest_returns200() throws Exception {
        var request = new CreateReservationRequest("alice", CarType.SEDAN, FUTURE, 3);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void blankUserName_returns400WithError() throws Exception {
        var request = new CreateReservationRequest("  ", CarType.SEDAN, FUTURE, 3);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors[0]").value("userName: must not be blank"));
    }

    @Test
    void nullCarType_returns400WithError() throws Exception {
        var request = new CreateReservationRequest("alice", null, FUTURE, 3);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors[0]").value("carType: must not be null"));
    }

    @Test
    void pastStartDateTime_returns400WithError() throws Exception {
        var request = new CreateReservationRequest("alice", CarType.SUV, LocalDateTime.now().minusDays(1), 3);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors[0]").value("startDateTime: must be a future date"));
    }

    @Test
    void zeroDays_returns400WithError() throws Exception {
        var request = new CreateReservationRequest("alice", CarType.VAN, FUTURE, 0);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors[0]").value("days: must be greater than or equal to 1"));
    }

    @Test
    void multipleViolations_returns400WithAllErrors() throws Exception {
        var request = new CreateReservationRequest("", null, LocalDateTime.now().minusDays(1), 0);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors.length()").value(4));
    }
}
