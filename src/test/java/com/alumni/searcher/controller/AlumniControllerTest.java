package com.alumni.searcher.controller;

import com.alumni.searcher.dto.AlumniDto;
import com.alumni.searcher.dto.AlumniSearchRequest;
import com.alumni.searcher.exception.PhantomBusterException;
import com.alumni.searcher.service.AlumniService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AlumniController.class)
class AlumniControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AlumniService alumniService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void searchAlumni_withValidRequest_returnsSuccess() throws Exception {
        List<AlumniDto> mockResults = Arrays.asList(
                AlumniDto.builder()
                        .name("John Doe")
                        .currentRole("Software Engineer")
                        .university("University of XYZ")
                        .location("New York, NY")
                        .linkedinHeadline("Passionate Software Engineer at XYZ Corp")
                        .passoutYear(2020)
                        .build(),
                AlumniDto.builder()
                        .name("Jane Smith")
                        .currentRole("Data Scientist")
                        .university("University of XYZ")
                        .location("San Francisco, CA")
                        .linkedinHeadline("Data Scientist | AI Enthusiast")
                        .passoutYear(2019)
                        .build()
        );

        when(alumniService.searchAlumni(any(AlumniSearchRequest.class))).thenReturn(mockResults);

        AlumniSearchRequest request = new AlumniSearchRequest("University of XYZ", "Software Engineer", "2020");

        mockMvc.perform(post("/api/alumni/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("success")))
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].name", is("John Doe")))
                .andExpect(jsonPath("$.data[1].name", is("Jane Smith")));
    }

    @Test
    void searchAlumni_withMissingUniversity_returnsBadRequest() throws Exception {
        AlumniSearchRequest request = new AlumniSearchRequest("", "Software Engineer", null);

        mockMvc.perform(post("/api/alumni/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is("error")));
    }

    @Test
    void searchAlumni_withMissingDesignation_returnsBadRequest() throws Exception {
        AlumniSearchRequest request = new AlumniSearchRequest("University of XYZ", "", null);

        mockMvc.perform(post("/api/alumni/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is("error")));
    }

    @Test
    void searchAlumni_whenPhantomBusterFails_returnsServiceUnavailable() throws Exception {
        when(alumniService.searchAlumni(any(AlumniSearchRequest.class)))
                .thenThrow(new PhantomBusterException("API connection failed"));

        AlumniSearchRequest request = new AlumniSearchRequest("University of XYZ", "Software Engineer", null);

        mockMvc.perform(post("/api/alumni/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status", is("error")))
                .andExpect(jsonPath("$.message", containsString("PhantomBuster")));
    }

    @Test
    void getAllAlumni_returnsSuccess() throws Exception {
        List<AlumniDto> mockResults = Collections.singletonList(
                AlumniDto.builder()
                        .name("John Doe")
                        .currentRole("Software Engineer")
                        .university("University of XYZ")
                        .location("New York, NY")
                        .linkedinHeadline("Passionate Software Engineer")
                        .passoutYear(2020)
                        .build()
        );

        when(alumniService.getAllAlumni()).thenReturn(mockResults);

        mockMvc.perform(get("/api/alumni/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("success")))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].name", is("John Doe")));
    }

    @Test
    void getAllAlumni_whenEmpty_returnsEmptyList() throws Exception {
        when(alumniService.getAllAlumni()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/alumni/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("success")))
                .andExpect(jsonPath("$.data", hasSize(0)));
    }
}
