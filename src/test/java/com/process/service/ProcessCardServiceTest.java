package com.process.service;

import com.process.dto.ProcessCardDTO;
import com.process.dto.ProcessDependencyDTO;
import com.process.dto.ProcessParameterDTO;
import com.process.dto.ProcessStepDTO;
import com.process.entity.ProcessCard;
import com.process.entity.ProcessDependency;
import com.process.entity.ProcessParameter;
import com.process.entity.ProcessStep;
import com.process.exception.ResourceNotFoundException;
import com.process.exception.ValidationException;
import com.process.mapper.EntityMapper;
import com.process.mapper.ProcessCardMapper;
import com.process.mapper.ProcessDependencyMapper;
import com.process.mapper.ProcessParameterMapper;
import com.process.mapper.ProcessStepMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProcessCardServiceTest {

    @Mock
    private ProcessCardMapper processCardMapper;

    @Mock
    private ProcessStepMapper processStepMapper;

    @Mock
    private ProcessParameterMapper processParameterMapper;

    @Mock
    private ProcessDependencyMapper processDependencyMapper;

    @Mock
    private EntityMapper entityMapper;

    @InjectMocks
    private ProcessCardService processCardService;

    private ProcessCardDTO testCardDTO;
    private ProcessCard testCard;

    @BeforeEach
    void setUp() {
        testCardDTO = new ProcessCardDTO();
        testCardDTO.setName("Test Process");
        testCardDTO.setDescription("Test Description");
        testCardDTO.setStatus("DRAFT");

        testCard = new ProcessCard();
        testCard.setId(1L);
        testCard.setName("Test Process");
        testCard.setDescription("Test Description");
        testCard.setStatus("DRAFT");
        testCard.setVersion(1);
    }

    @Test
    void createProcessCard_WithValidData_ShouldSucceed() {
        when(entityMapper.toCardEntity(any(ProcessCardDTO.class))).thenReturn(testCard);
        when(processCardMapper.insert(any(ProcessCard.class))).thenReturn(1);
        when(processCardMapper.selectById(any(Long.class))).thenReturn(testCard);
        when(entityMapper.toCardDTO(any(ProcessCard.class))).thenReturn(testCardDTO);
        when(processStepMapper.selectList(any())).thenReturn(new ArrayList<>());

        ProcessCardDTO result = processCardService.createProcessCard(testCardDTO);

        assertNotNull(result);
        assertEquals("Test Process", result.getName());
        verify(processCardMapper, times(1)).insert(any(ProcessCard.class));
    }

    @Test
    void createProcessCard_WithSteps_ShouldCreateStepsAndParameters() {
        ProcessStepDTO stepDTO = new ProcessStepDTO();
        stepDTO.setName("Step 1");
        stepDTO.setStepOrder(1);

        ProcessParameterDTO paramDTO = new ProcessParameterDTO();
        paramDTO.setName("param1");
        paramDTO.setParameterType("STRING");
        paramDTO.setRequired(true);

        stepDTO.setParameters(Arrays.asList(paramDTO));
        testCardDTO.setSteps(Arrays.asList(stepDTO));

        ProcessStep step = new ProcessStep();
        step.setId(1L);
        step.setName("Step 1");

        when(entityMapper.toCardEntity(any(ProcessCardDTO.class))).thenReturn(testCard);
        when(entityMapper.toStepEntity(any(ProcessStepDTO.class))).thenReturn(step);
        when(entityMapper.toParameterEntity(any(ProcessParameterDTO.class))).thenReturn(new ProcessParameter());
        when(processCardMapper.insert(any(ProcessCard.class))).thenReturn(1);
        when(processStepMapper.insert(any(ProcessStep.class))).thenReturn(1);
        when(processParameterMapper.insert(any(ProcessParameter.class))).thenReturn(1);
        when(processCardMapper.selectById(any(Long.class))).thenReturn(testCard);
        when(entityMapper.toCardDTO(any(ProcessCard.class))).thenReturn(testCardDTO);
        when(processStepMapper.selectList(any())).thenReturn(Arrays.asList(step));
        when(entityMapper.toStepDTO(any(ProcessStep.class))).thenReturn(stepDTO);
        when(processParameterMapper.selectList(any())).thenReturn(new ArrayList<>());
        when(processDependencyMapper.selectList(any())).thenReturn(new ArrayList<>());

        ProcessCardDTO result = processCardService.createProcessCard(testCardDTO);

        assertNotNull(result);
        verify(processStepMapper, times(1)).insert(any(ProcessStep.class));
        verify(processParameterMapper, times(1)).insert(any(ProcessParameter.class));
    }

    @Test
    void createProcessCard_WithDuplicateStepOrders_ShouldThrowValidationException() {
        ProcessStepDTO step1 = new ProcessStepDTO();
        step1.setName("Step 1");
        step1.setStepOrder(1);

        ProcessStepDTO step2 = new ProcessStepDTO();
        step2.setName("Step 2");
        step2.setStepOrder(1);

        testCardDTO.setSteps(Arrays.asList(step1, step2));

        when(entityMapper.toCardEntity(any(ProcessCardDTO.class))).thenReturn(testCard);
        when(processCardMapper.insert(any(ProcessCard.class))).thenReturn(1);

        assertThrows(ValidationException.class, () -> processCardService.createProcessCard(testCardDTO));
    }

    @Test
    void createProcessCard_WithCircularDependency_ShouldThrowValidationException() {
        ProcessStepDTO step1 = new ProcessStepDTO();
        step1.setName("Step 1");
        step1.setStepOrder(1);

        ProcessStepDTO step2 = new ProcessStepDTO();
        step2.setName("Step 2");
        step2.setStepOrder(2);

        ProcessDependencyDTO dep1 = new ProcessDependencyDTO();
        dep1.setPredecessorStepId(2L);
        step1.setDependencies(Arrays.asList(dep1));

        ProcessDependencyDTO dep2 = new ProcessDependencyDTO();
        dep2.setPredecessorStepId(1L);
        step2.setDependencies(Arrays.asList(dep2));

        testCardDTO.setSteps(Arrays.asList(step1, step2));

        ProcessStep processStep1 = new ProcessStep();
        processStep1.setId(1L);
        processStep1.setStepOrder(1);

        ProcessStep processStep2 = new ProcessStep();
        processStep2.setId(2L);
        processStep2.setStepOrder(2);

        ProcessDependency dependency1 = new ProcessDependency();
        dependency1.setStepId(1L);
        dependency1.setPredecessorStepId(2L);

        ProcessDependency dependency2 = new ProcessDependency();
        dependency2.setStepId(2L);
        dependency2.setPredecessorStepId(1L);

        when(entityMapper.toCardEntity(any(ProcessCardDTO.class))).thenReturn(testCard);
        when(entityMapper.toStepEntity(any(ProcessStepDTO.class))).thenAnswer(invocation -> {
            ProcessStepDTO dto = invocation.getArgument(0);
            if (dto.getStepOrder() == 1) return processStep1;
            return processStep2;
        });
        when(entityMapper.toDependencyEntity(any(ProcessDependencyDTO.class))).thenAnswer(invocation -> {
            ProcessDependencyDTO dto = invocation.getArgument(0);
            if (dto.getPredecessorStepId() == 2L) return dependency1;
            return dependency2;
        });
        when(processCardMapper.insert(any(ProcessCard.class))).thenReturn(1);
        when(processStepMapper.insert(any(ProcessStep.class))).thenReturn(1);
        when(processDependencyMapper.insert(any(ProcessDependency.class))).thenReturn(1);
        when(processStepMapper.selectList(any())).thenReturn(Arrays.asList(processStep1, processStep2));
        when(processDependencyMapper.selectList(any())).thenReturn(Arrays.asList(dependency1, dependency2));

        assertThrows(ValidationException.class, () -> processCardService.createProcessCard(testCardDTO));
    }

    @Test
    void getProcessCardById_WithExistingId_ShouldReturnCard() {
        when(processCardMapper.selectById(1L)).thenReturn(testCard);
        when(entityMapper.toCardDTO(any(ProcessCard.class))).thenReturn(testCardDTO);
        when(processStepMapper.selectList(any())).thenReturn(new ArrayList<>());

        ProcessCardDTO result = processCardService.getProcessCardById(1L);

        assertNotNull(result);
        assertEquals("Test Process", result.getName());
        verify(processCardMapper, times(1)).selectById(1L);
    }

    @Test
    void getProcessCardById_WithNonExistingId_ShouldThrowException() {
        when(processCardMapper.selectById(999L)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> processCardService.getProcessCardById(999L));
    }

    @Test
    void updateProcessCard_WithExistingId_ShouldUpdateCard() {
        ProcessCardDTO updateDTO = new ProcessCardDTO();
        updateDTO.setName("Updated Process");
        updateDTO.setDescription("Updated Description");
        updateDTO.setStatus("PUBLISHED");

        when(processCardMapper.selectById(1L)).thenReturn(testCard);
        when(processCardMapper.updateById(any(ProcessCard.class))).thenReturn(1);
        when(processStepMapper.selectList(any())).thenReturn(new ArrayList<>());
        when(entityMapper.toCardDTO(any(ProcessCard.class))).thenReturn(updateDTO);

        ProcessCardDTO result = processCardService.updateProcessCard(1L, updateDTO);

        assertNotNull(result);
        assertEquals("Updated Process", result.getName());
        verify(processCardMapper, times(1)).updateById(any(ProcessCard.class));
    }

    @Test
    void updateProcessCard_WithNonExistingId_ShouldThrowException() {
        when(processCardMapper.selectById(999L)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () ->
                processCardService.updateProcessCard(999L, testCardDTO));
    }

    @Test
    void deleteProcessCard_WithExistingId_ShouldDeleteCard() {
        when(processCardMapper.selectById(1L)).thenReturn(testCard);
        when(processCardMapper.deleteById(1L)).thenReturn(1);

        assertDoesNotThrow(() -> processCardService.deleteProcessCard(1L));

        verify(processCardMapper, times(1)).deleteById(1L);
    }

    @Test
    void deleteProcessCard_WithNonExistingId_ShouldThrowException() {
        when(processCardMapper.selectById(999L)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> processCardService.deleteProcessCard(999L));
    }
}
