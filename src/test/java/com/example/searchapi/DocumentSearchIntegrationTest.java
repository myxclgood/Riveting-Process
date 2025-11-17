package com.example.searchapi;

import com.example.searchapi.dto.PageResponse;
import com.example.searchapi.entity.Document;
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
class DocumentSearchIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Test
    void shouldReturnAllDocumentsWithDefaultPagination() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/documents/search"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<Document> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<Document>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
        assertThat(response.getSize()).isEqualTo(10);
        assertThat(response.getPage()).isEqualTo(0);
    }

    @Test
    void shouldFilterDocumentsByStatus() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/documents/search")
                .param("status", "PUBLISHED"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<Document> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<Document>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
        assertThat(response.getContent()).allMatch(doc -> "PUBLISHED".equals(doc.getStatus()));
    }

    @Test
    void shouldFilterDocumentsByVersion() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/documents/search")
                .param("version", "1.0"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<Document> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<Document>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
        assertThat(response.getContent()).allMatch(doc -> "1.0".equals(doc.getVersion()));
    }

    @Test
    void shouldFilterDocumentsByOwner() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/documents/search")
                .param("owner", "jane.smith"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<Document> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<Document>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
        assertThat(response.getContent()).allMatch(doc -> "jane.smith".equals(doc.getOwner()));
    }

    @Test
    void shouldFilterDocumentsByKeyword() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/documents/search")
                .param("keyword", "Design"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<Document> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<Document>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
        assertThat(response.getContent()).allMatch(doc -> 
            doc.getTitle().toLowerCase().contains("design") || 
            (doc.getContent() != null && doc.getContent().toLowerCase().contains("design"))
        );
    }

    @Test
    void shouldFilterDocumentsByMultipleFilters() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/documents/search")
                .param("status", "PUBLISHED")
                .param("owner", "john.doe"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<Document> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<Document>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
        assertThat(response.getContent()).allMatch(doc -> 
            "PUBLISHED".equals(doc.getStatus()) && "john.doe".equals(doc.getOwner())
        );
    }

    @Test
    void shouldSupportPagination() throws Exception {
        MvcResult page0Result = mockMvc.perform(get("/v1/documents/search")
                .param("page", "0")
                .param("size", "2"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<Document> page0Response = objectMapper.readValue(
            page0Result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<Document>>() {}
        );

        assertThat(page0Response.getContent()).hasSize(2);
        assertThat(page0Response.getPage()).isEqualTo(0);
        assertThat(page0Response.isFirst()).isTrue();
    }

    @Test
    void shouldSortByTitle() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/documents/search")
                .param("sortBy", "title")
                .param("sortDirection", "ASC"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<Document> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<Document>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
    }

    @Test
    void shouldFilterByDateRange() throws Exception {
        MvcResult result = mockMvc.perform(get("/v1/documents/search")
                .param("startDate", "2024-01-01T00:00:00")
                .param("endDate", "2024-03-01T00:00:00"))
            .andExpect(status().isOk())
            .andReturn();

        PageResponse<Document> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<PageResponse<Document>>() {}
        );

        assertThat(response.getContent()).isNotEmpty();
    }
}
