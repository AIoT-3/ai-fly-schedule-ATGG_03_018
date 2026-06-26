package com.nhnacademy.flightmvc.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(HomeController.class)
class HomeControllerTest {

    @Autowired MockMvc mockMvc;

    @Test
    void index_returnsScheduleView() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("schedule"));
    }

    @Test
    void mcpTest_returnsMcpTestView() throws Exception {
        mockMvc.perform(get("/mcp-test"))
                .andExpect(status().isOk())
                .andExpect(view().name("mcp-test"));
    }

    @Test
    void nlSearch_returnsNlpSearchView() throws Exception {
        mockMvc.perform(get("/nl-search"))
                .andExpect(status().isOk())
                .andExpect(view().name("nlp-search"));
    }

    @Test
    void nlpSearch_aliasAlsoReturnsNlpSearchView() throws Exception {
        mockMvc.perform(get("/nlp-search"))
                .andExpect(status().isOk())
                .andExpect(view().name("nlp-search"));
    }

    @Test
    void unknownPath_returns404() throws Exception {
        mockMvc.perform(get("/unknown"))
                .andExpect(status().isNotFound());
    }
}
