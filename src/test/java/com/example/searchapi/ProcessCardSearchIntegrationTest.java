package com.example.searchapi;

import com.example.searchapi.dto.PageResponse;
import com.example.searchapi.entity.ProcessCard;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProcessCardSearchIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Test
    void shouldReturnAllProcessCardsWithDefaultPagination() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/process-cards/search"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<ProcessCard> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<ProcessCard>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
        assertThat(response.getSize()).isEqualTo(10);
        assertThat(response.getPage()).isEqualTo(0);
        assertThat(response.getTotalElements()).isGreaterThan(0);
    }

    @Test
    void shouldFilterProcessCardsByStatus() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/process-cards/search")
                .param("status", "ACTIVE"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<ProcessCard> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<ProcessCard>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
        assertThat(response.getContent()).allMatch(pc -> "ACTIVE".equals(pc.getStatus()));
    }

    @Test
    void shouldFilterProcessCardsByVersion() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/process-cards/search")
                .param("version", "1.0"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<ProcessCard> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<ProcessCard>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
        assertThat(response.getContent()).allMatch(pc -> "1.0".equals(pc.getVersion()));
    }

    @Test
    void shouldFilterProcessCardsByOwner() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/process-cards/search")
                .param("owner", "john.doe"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<ProcessCard> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<ProcessCard>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
        assertThat(response.getContent()).allMatch(pc -> "john.doe".equals(pc.getOwner()));
    }

    @Test
    void shouldFilterProcessCardsByKeyword() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/process-cards/search")
                .param("keyword", "Manufacturing"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<ProcessCard> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<ProcessCard>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
        assertThat(response.getContent()).allMatch(pc -> 
            pc.getName().toLowerCase().contains("manufacturing") || 
            (pc.getDescription() != null && pc.getDescription().toLowerCase().contains("manufacturing"))
        );
    }

    @Test
    void shouldFilterProcessCardsByMultipleFilters() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/process-cards/search")
                .param("status", "ACTIVE")
                .param("owner", "john.doe"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<ProcessCard> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<ProcessCard>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
        assertThat(response.getContent()).allMatch(pc -> 
            "ACTIVE".equals(pc.getStatus()) && "john.doe".equals(pc.getOwner())
        );
    }

    @Test
    void shouldSupportPagination() throws Exception {
        MvcResult page0Result = mockMvc.perform(get("/v1/process-cards/search")
                .param("page", "0")
                .param("size", "2"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<ProcessCard> page0Response = objectMapper.readValue(
            page0Result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<ProcessCard>>() {}
        );

        assertThat(page0Response.getContent()).hasSize(2);
        assertThat(page0Response.getPage()).isEqualTo(0);
        assertThat(page0Response.isFirst()).isTrue();

        MvcResult page1Result = mockMvc.perform(get("/v1/process-cards/search")
                .param("page", "1")
                .param("size", "2"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<ProcessCard> page1Response = objectMapper.readValue(
            page1Result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<ProcessCard>>() {}
        );

        assertThat(page1Response.getContent()).isNotEmpty();
        assertThat(page1Response.getPage()).isEqualTo(1);
        assertThat(page1Response.isFirst()).isFalse();
    }

    @Test
    void shouldSortAscending() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/process-cards/search")
                .param("sortBy", "name")
                .param("sortDirection", "ASC"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<ProcessCard> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<ProcessCard>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
        for (int i = 0; i < response.getContent().size() - 1; i++) {
            String current = response.getContent().get(i).getName();
            String next = response.getContent().get(i + 1).getName();
            assertThat(current.compareTo(next)).isLessThanOrEqualTo(0);
        }
    }

    @Test
    void shouldSortDescending() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/process-cards/search")
                .param("sortBy", "createdDate")
                .param("sortDirection", "DESC"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<ProcessCard> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<ProcessCard>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
    }

    @Test
    void shouldReturnProcessCardsWithDetailsForDashboard() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/process-cards/search/with-details"))
            .andExpect(status().isOk())
            .andReturn();

        String responseContent = result.getResponse().getContentAsString();
        assertThat(responseContent).contains("latestVersion");
        assertThat(responseContent).contains("approvalState");
    }

    @Test
    void shouldFilterByDateRange() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/process-cards/search")
                .param("startDate", "2024-01-01T00:00:00")
                .param("endDate", "2024-02-01T00:00:00"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<ProcessCard> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<ProcessCard>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
    }
}
