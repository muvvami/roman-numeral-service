package com.adobe.romannumeral.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class RomanNumeralControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // --- Single conversion ---

    @Test
    void singleConversion_valid() throws Exception {
        mockMvc.perform(get("/romannumeral").param("query", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.input").value("1"))
                .andExpect(jsonPath("$.output").value("I"));
    }

    @Test
    void singleConversion_255() throws Exception {
        mockMvc.perform(get("/romannumeral").param("query", "255"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.input").value("255"))
                .andExpect(jsonPath("$.output").value("CCLV"));
    }

    @Test
    void singleConversion_3999() throws Exception {
        mockMvc.perform(get("/romannumeral").param("query", "3999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.output").value("MMMCMXCIX"));
    }

    @Test
    void singleConversion_belowRange_returns400() throws Exception {
        mockMvc.perform(get("/romannumeral").param("query", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void singleConversion_aboveRange_returns400() throws Exception {
        mockMvc.perform(get("/romannumeral").param("query", "4000"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void singleConversion_nonInteger_returns400() throws Exception {
        mockMvc.perform(get("/romannumeral").param("query", "abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void singleConversion_negativeNumber_returns400() throws Exception {
        mockMvc.perform(get("/romannumeral").param("query", "-5"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void singleConversion_floatInput_returns400() throws Exception {
        mockMvc.perform(get("/romannumeral").param("query", "3.14"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void singleConversion_missingQueryParam_returns400() throws Exception {
        mockMvc.perform(get("/romannumeral"))
                .andExpect(status().isBadRequest());
    }

    // --- Range conversion ---

    @Test
    void rangeConversion_valid() throws Exception {
        mockMvc.perform(get("/romannumeral").param("min", "1").param("max", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conversions", hasSize(3)))
                .andExpect(jsonPath("$.conversions[0].input").value("1"))
                .andExpect(jsonPath("$.conversions[0].output").value("I"))
                .andExpect(jsonPath("$.conversions[1].input").value("2"))
                .andExpect(jsonPath("$.conversions[1].output").value("II"))
                .andExpect(jsonPath("$.conversions[2].input").value("3"))
                .andExpect(jsonPath("$.conversions[2].output").value("III"));
    }

    @Test
    void rangeConversion_minEqualMax_returns400() throws Exception {
        mockMvc.perform(get("/romannumeral").param("min", "5").param("max", "5"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rangeConversion_minGreaterThanMax_returns400() throws Exception {
        mockMvc.perform(get("/romannumeral").param("min", "10").param("max", "5"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rangeConversion_outOfRange_returns400() throws Exception {
        mockMvc.perform(get("/romannumeral").param("min", "0").param("max", "5"))
                .andExpect(status().isBadRequest());
    }
}
