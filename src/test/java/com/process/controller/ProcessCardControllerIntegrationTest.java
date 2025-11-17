package com.process.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.process.dto.ProcessCardDTO;
import com.process.dto.ProcessDependencyDTO;
import com.process.dto.ProcessParameterDTO;
import com.process.dto.ProcessStepDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProcessCardControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createProcessCard_WithValidData_ShouldReturnCreated() throws Exception {
        ProcessCardDTO cardDTO = new ProcessCardDTO();
        cardDTO.setName("Integration Test Process");
        cardDTO.setDescription("Test Description");
        cardDTO.setStatus("DRAFT");

        mockMvc.perform(post("/api/v1/process-cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cardDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Integration Test Process"))
                .andExpect(jsonPath("$.description").value("Test Description"))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.version").value(1));
    }

    @Test
    void createProcessCard_WithStepsAndParameters_ShouldReturnCreated() throws Exception {
        ProcessParameterDTO param1 = new ProcessParameterDTO();
        param1.setName("input_file");
        param1.setParameterType("STRING");
        param1.setRequired(true);
        param1.setDescription("Input file path");

        ProcessParameterDTO param2 = new ProcessParameterDTO();
        param2.setName("output_file");
        param2.setParameterType("STRING");
        param2.setRequired(true);
        param2.setDescription("Output file path");

        ProcessStepDTO step1 = new ProcessStepDTO();
        step1.setName("Read Data");
        step1.setDescription("Read input data");
        step1.setStepOrder(1);
        step1.setParameters(Arrays.asList(param1));

        ProcessStepDTO step2 = new ProcessStepDTO();
        step2.setName("Process Data");
        step2.setDescription("Process the data");
        step2.setStepOrder(2);
        step2.setParameters(Arrays.asList(param2));

        ProcessCardDTO cardDTO = new ProcessCardDTO();
        cardDTO.setName("Data Pipeline");
        cardDTO.setDescription("Complete data processing pipeline");
        cardDTO.setStatus("DRAFT");
        cardDTO.setSteps(Arrays.asList(step1, step2));

        mockMvc.perform(post("/api/v1/process-cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cardDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Data Pipeline"))
                .andExpect(jsonPath("$.steps", hasSize(2)))
                .andExpect(jsonPath("$.steps[0].name").value("Read Data"))
                .andExpect(jsonPath("$.steps[0].stepOrder").value(1))
                .andExpect(jsonPath("$.steps[0].parameters", hasSize(1)))
                .andExpect(jsonPath("$.steps[0].parameters[0].name").value("input_file"))
                .andExpect(jsonPath("$.steps[1].name").value("Process Data"))
                .andExpect(jsonPath("$.steps[1].stepOrder").value(2));
    }

    @Test
    void createProcessCard_WithValidDependencies_ShouldReturnCreated() throws Exception {
        ProcessStepDTO step1 = new ProcessStepDTO();
        step1.setName("Step 1");
        step1.setStepOrder(1);

        ProcessStepDTO step2 = new ProcessStepDTO();
        step2.setName("Step 2");
        step2.setStepOrder(2);

        ProcessCardDTO cardDTO = new ProcessCardDTO();
        cardDTO.setName("Process with Dependencies");
        cardDTO.setStatus("DRAFT");
        cardDTO.setSteps(Arrays.asList(step1, step2));

        MvcResult result = mockMvc.perform(post("/api/v1/process-cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cardDTO)))
                .andExpect(status().isCreated())
                .andReturn();

        ProcessCardDTO createdCard = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                ProcessCardDTO.class
        );

        Long step1Id = createdCard.getSteps().get(0).getId();

        ProcessDependencyDTO dependency = new ProcessDependencyDTO();
        dependency.setPredecessorStepId(step1Id);

        step2.setDependencies(Arrays.asList(dependency));
        cardDTO.setId(createdCard.getId());

        mockMvc.perform(put("/api/v1/process-cards/" + createdCard.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cardDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.steps[1].dependencies", hasSize(1)));
    }

    @Test
    void createProcessCard_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        ProcessCardDTO cardDTO = new ProcessCardDTO();
        cardDTO.setDescription("Missing name");

        mockMvc.perform(post("/api/v1/process-cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cardDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createProcessCard_WithDuplicateStepOrders_ShouldReturnBadRequest() throws Exception {
        ProcessStepDTO step1 = new ProcessStepDTO();
        step1.setName("Step 1");
        step1.setStepOrder(1);

        ProcessStepDTO step2 = new ProcessStepDTO();
        step2.setName("Step 2");
        step2.setStepOrder(1);

        ProcessCardDTO cardDTO = new ProcessCardDTO();
        cardDTO.setName("Invalid Process");
        cardDTO.setSteps(Arrays.asList(step1, step2));

        mockMvc.perform(post("/api/v1/process-cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cardDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getProcessCardById_WithExistingId_ShouldReturnCard() throws Exception {
        ProcessCardDTO cardDTO = new ProcessCardDTO();
        cardDTO.setName("Test Card");
        cardDTO.setStatus("DRAFT");

        MvcResult createResult = mockMvc.perform(post("/api/v1/process-cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cardDTO)))
                .andExpect(status().isCreated())
                .andReturn();

        ProcessCardDTO createdCard = objectMapper.readValue(
                createResult.getResponse().getContentAsString(),
                ProcessCardDTO.class
        );

        mockMvc.perform(get("/api/v1/process-cards/" + createdCard.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdCard.getId()))
                .andExpect(jsonPath("$.name").value("Test Card"));
    }

    @Test
    void getProcessCardById_WithNonExistingId_ShouldReturnNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/process-cards/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllProcessCards_ShouldReturnPagedResults() throws Exception {
        ProcessCardDTO cardDTO1 = new ProcessCardDTO();
        cardDTO1.setName("Card 1");
        cardDTO1.setStatus("DRAFT");

        ProcessCardDTO cardDTO2 = new ProcessCardDTO();
        cardDTO2.setName("Card 2");
        cardDTO2.setStatus("DRAFT");

        mockMvc.perform(post("/api/v1/process-cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cardDTO1)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/process-cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cardDTO2)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/process-cards")
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records", hasSize(greaterThanOrEqualTo(2))));
    }

    @Test
    void updateProcessCard_WithValidData_ShouldReturnUpdated() throws Exception {
        ProcessCardDTO cardDTO = new ProcessCardDTO();
        cardDTO.setName("Original Name");
        cardDTO.setStatus("DRAFT");

        MvcResult createResult = mockMvc.perform(post("/api/v1/process-cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cardDTO)))
                .andExpect(status().isCreated())
                .andReturn();

        ProcessCardDTO createdCard = objectMapper.readValue(
                createResult.getResponse().getContentAsString(),
                ProcessCardDTO.class
        );

        cardDTO.setName("Updated Name");
        cardDTO.setDescription("Updated Description");
        cardDTO.setStatus("PUBLISHED");

        mockMvc.perform(put("/api/v1/process-cards/" + createdCard.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cardDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Name"))
                .andExpect(jsonPath("$.description").value("Updated Description"))
                .andExpect(jsonPath("$.status").value("PUBLISHED"));
    }

    @Test
    void updateProcessCard_WithNonExistingId_ShouldReturnNotFound() throws Exception {
        ProcessCardDTO cardDTO = new ProcessCardDTO();
        cardDTO.setName("Test");
        cardDTO.setStatus("DRAFT");

        mockMvc.perform(put("/api/v1/process-cards/99999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cardDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteProcessCard_WithExistingId_ShouldReturnNoContent() throws Exception {
        ProcessCardDTO cardDTO = new ProcessCardDTO();
        cardDTO.setName("To Be Deleted");
        cardDTO.setStatus("DRAFT");

        MvcResult createResult = mockMvc.perform(post("/api/v1/process-cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cardDTO)))
                .andExpect(status().isCreated())
                .andReturn();

        ProcessCardDTO createdCard = objectMapper.readValue(
                createResult.getResponse().getContentAsString(),
                ProcessCardDTO.class
        );

        mockMvc.perform(delete("/api/v1/process-cards/" + createdCard.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/process-cards/" + createdCard.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteProcessCard_WithNonExistingId_ShouldReturnNotFound() throws Exception {
        mockMvc.perform(delete("/api/v1/process-cards/99999"))
                .andExpect(status().isNotFound());
    }
}
