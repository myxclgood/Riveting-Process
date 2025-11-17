package com.example.searchapi;

import com.example.searchapi.dto.PageResponse;
import com.example.searchapi.entity.ItpPlan;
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
class ItpPlanSearchIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Test
    void shouldReturnAllItpPlansWithDefaultPagination() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/itp-plans/search"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<ItpPlan> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<ItpPlan>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
        assertThat(response.getSize()).isEqualTo(10);
        assertThat(response.getPage()).isEqualTo(0);
    }

    @Test
    void shouldFilterItpPlansByStatus() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/itp-plans/search")
                .param("status", "APPROVED"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<ItpPlan> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<ItpPlan>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
        assertThat(response.getContent()).allMatch(itp -> "APPROVED".equals(itp.getStatus()));
    }

    @Test
    void shouldFilterItpPlansByVersion() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/itp-plans/search")
                .param("version", "1.0"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<ItpPlan> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<ItpPlan>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
        assertThat(response.getContent()).allMatch(itp -> "1.0".equals(itp.getVersion()));
    }

    @Test
    void shouldFilterItpPlansByOwner() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/itp-plans/search")
                .param("owner", "john.doe"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<ItpPlan> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<ItpPlan>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
        assertThat(response.getContent()).allMatch(itp -> "john.doe".equals(itp.getOwner()));
    }

    @Test
    void shouldFilterItpPlansByKeyword() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/itp-plans/search")
                .param("keyword", "Product"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<ItpPlan> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<ItpPlan>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
        assertThat(response.getContent()).allMatch(itp -> 
            itp.getPlanName().toLowerCase().contains("product") || 
            (itp.getDescription() != null && itp.getDescription().toLowerCase().contains("product"))
        );
    }

    @Test
    void shouldFilterItpPlansByMultipleFilters() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/itp-plans/search")
                .param("status", "APPROVED")
                .param("owner", "john.doe"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<ItpPlan> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<ItpPlan>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
        assertThat(response.getContent()).allMatch(itp -> 
            "APPROVED".equals(itp.getStatus()) && "john.doe".equals(itp.getOwner())
        );
    }

    @Test
    void shouldSupportPagination() throws Exception {
        MvcResult page0Result = mockMvc.perform(get("/v1/itp-plans/search")
                .param("page", "0")
                .param("size", "2"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<ItpPlan> page0Response = objectMapper.readValue(
            page0Result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<ItpPlan>>() {}
        );

        assertThat(page0Response.getContent()).hasSize(2);
        assertThat(page0Response.getPage()).isEqualTo(0);
        assertThat(page0Response.isFirst()).isTrue();
    }

    @Test
    void shouldSortByPlanName() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/itp-plans/search")
                .param("sortBy", "planName")
                .param("sortDirection", "ASC"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<ItpPlan> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<ItpPlan>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
    }

    @Test
    void shouldFilterByDateRange() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/itp-plans/search")
                .param("startDate", "2024-01-01T00:00:00")
                .param("endDate", "2024-03-01T00:00:00"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<ItpPlan> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<ItpPlan>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
    }

    @Test
    void shouldHandleCombinedFiltersPaginationAndSorting() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/itp-plans/search")
                .param("status", "APPROVED")
                .param("page", "0")
                .param("size", "5")
                .param("sortBy", "createdDate")
                .param("sortDirection", "DESC"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<ItpPlan> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<ItpPlan>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
        assertThat(response.getContent()).allMatch(itp -> "APPROVED".equals(itp.getStatus()));
    }
}
