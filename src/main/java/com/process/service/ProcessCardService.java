package com.process.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProcessCardService {

    private final ProcessCardMapper processCardMapper;
    private final ProcessStepMapper processStepMapper;
    private final ProcessParameterMapper processParameterMapper;
    private final ProcessDependencyMapper processDependencyMapper;
    private final EntityMapper entityMapper;

    @Transactional
    public ProcessCardDTO createProcessCard(ProcessCardDTO dto) {
        ProcessCard card = entityMapper.toCardEntity(dto);
        if (card.getStatus() == null || card.getStatus().isEmpty()) {
            card.setStatus("DRAFT");
        }
        if (card.getVersion() == null) {
            card.setVersion(1);
        }

        processCardMapper.insert(card);

        if (dto.getSteps() != null && !dto.getSteps().isEmpty()) {
            validateStepOrders(dto.getSteps());
            saveSteps(card.getId(), dto.getSteps());
        }

        return getProcessCardById(card.getId());
    }

    @Transactional
    public ProcessCardDTO updateProcessCard(Long id, ProcessCardDTO dto) {
        ProcessCard existingCard = processCardMapper.selectById(id);
        if (existingCard == null) {
            throw new ResourceNotFoundException("ProcessCard", id);
        }

        existingCard.setName(dto.getName());
        existingCard.setDescription(dto.getDescription());
        if (dto.getStatus() != null) {
            existingCard.setStatus(dto.getStatus());
        }

        processCardMapper.updateById(existingCard);

        deleteExistingSteps(id);

        if (dto.getSteps() != null && !dto.getSteps().isEmpty()) {
            validateStepOrders(dto.getSteps());
            saveSteps(id, dto.getSteps());
        }

        return getProcessCardById(id);
    }

    @Transactional(readOnly = true)
    public ProcessCardDTO getProcessCardById(Long id) {
        ProcessCard card = processCardMapper.selectById(id);
        if (card == null) {
            throw new ResourceNotFoundException("ProcessCard", id);
        }

        ProcessCardDTO dto = entityMapper.toCardDTO(card);

        List<ProcessStep> steps = processStepMapper.selectList(
                new LambdaQueryWrapper<ProcessStep>()
                        .eq(ProcessStep::getProcessCardId, id)
                        .orderByAsc(ProcessStep::getStepOrder)
        );

        List<ProcessStepDTO> stepDTOs = steps.stream()
                .map(step -> {
                    ProcessStepDTO stepDTO = entityMapper.toStepDTO(step);
                    stepDTO.setParameters(getParametersForStep(step.getId()));
                    stepDTO.setDependencies(getDependenciesForStep(step.getId()));
                    return stepDTO;
                })
                .collect(Collectors.toList());

        dto.setSteps(stepDTOs);
        return dto;
    }

    @Transactional(readOnly = true)
    public IPage<ProcessCardDTO> getAllProcessCards(int page, int size) {
        Page<ProcessCard> pageRequest = new Page<>(page, size);
        IPage<ProcessCard> cardPage = processCardMapper.selectPage(pageRequest, null);

        return cardPage.convert(card -> {
            ProcessCardDTO dto = entityMapper.toCardDTO(card);
            List<ProcessStep> steps = processStepMapper.selectList(
                    new LambdaQueryWrapper<ProcessStep>()
                            .eq(ProcessStep::getProcessCardId, card.getId())
                            .orderByAsc(ProcessStep::getStepOrder)
            );
            dto.setSteps(steps.stream().map(entityMapper::toStepDTO).collect(Collectors.toList()));
            return dto;
        });
    }

    @Transactional
    public void deleteProcessCard(Long id) {
        ProcessCard card = processCardMapper.selectById(id);
        if (card == null) {
            throw new ResourceNotFoundException("ProcessCard", id);
        }
        processCardMapper.deleteById(id);
    }

    private void saveSteps(Long processCardId, List<ProcessStepDTO> stepDTOs) {
        Map<Integer, Long> orderToStepIdMap = new HashMap<>();

        for (ProcessStepDTO stepDTO : stepDTOs) {
            ProcessStep step = entityMapper.toStepEntity(stepDTO);
            step.setProcessCardId(processCardId);
            processStepMapper.insert(step);

            orderToStepIdMap.put(stepDTO.getStepOrder(), step.getId());

            if (stepDTO.getParameters() != null) {
                for (ProcessParameterDTO paramDTO : stepDTO.getParameters()) {
                    ProcessParameter param = entityMapper.toParameterEntity(paramDTO);
                    param.setStepId(step.getId());
                    processParameterMapper.insert(param);
                }
            }
        }

        for (ProcessStepDTO stepDTO : stepDTOs) {
            Long stepId = orderToStepIdMap.get(stepDTO.getStepOrder());

            if (stepDTO.getDependencies() != null) {
                for (ProcessDependencyDTO depDTO : stepDTO.getDependencies()) {
                    validateDependency(stepId, depDTO.getPredecessorStepId(), orderToStepIdMap, stepDTO.getStepOrder());

                    ProcessDependency dependency = entityMapper.toDependencyEntity(depDTO);
                    dependency.setStepId(stepId);
                    processDependencyMapper.insert(dependency);
                }
            }
        }

        validateNoCycles(processCardId);
    }

    private void deleteExistingSteps(Long processCardId) {
        List<ProcessStep> steps = processStepMapper.selectList(
                new LambdaQueryWrapper<ProcessStep>()
                        .eq(ProcessStep::getProcessCardId, processCardId)
        );

        for (ProcessStep step : steps) {
            processParameterMapper.delete(
                    new LambdaQueryWrapper<ProcessParameter>()
                            .eq(ProcessParameter::getStepId, step.getId())
            );
            processDependencyMapper.delete(
                    new LambdaQueryWrapper<ProcessDependency>()
                            .eq(ProcessDependency::getStepId, step.getId())
            );
            processStepMapper.deleteById(step.getId());
        }
    }

    private List<ProcessParameterDTO> getParametersForStep(Long stepId) {
        List<ProcessParameter> parameters = processParameterMapper.selectList(
                new LambdaQueryWrapper<ProcessParameter>()
                        .eq(ProcessParameter::getStepId, stepId)
        );
        return parameters.stream()
                .map(entityMapper::toParameterDTO)
                .collect(Collectors.toList());
    }

    private List<ProcessDependencyDTO> getDependenciesForStep(Long stepId) {
        List<ProcessDependency> dependencies = processDependencyMapper.selectList(
                new LambdaQueryWrapper<ProcessDependency>()
                        .eq(ProcessDependency::getStepId, stepId)
        );
        return dependencies.stream()
                .map(entityMapper::toDependencyDTO)
                .collect(Collectors.toList());
    }

    private void validateStepOrders(List<ProcessStepDTO> steps) {
        Set<Integer> orders = new HashSet<>();
        for (ProcessStepDTO step : steps) {
            if (step.getStepOrder() < 0) {
                throw new ValidationException("Step order must be non-negative");
            }
            if (!orders.add(step.getStepOrder())) {
                throw new ValidationException("Duplicate step order: " + step.getStepOrder());
            }
        }
    }

    private void validateDependency(Long stepId, Long predecessorStepId, Map<Integer, Long> orderToStepIdMap, Integer currentOrder) {
        if (stepId.equals(predecessorStepId)) {
            throw new ValidationException("A step cannot depend on itself");
        }

        boolean predecessorFound = false;
        for (Map.Entry<Integer, Long> entry : orderToStepIdMap.entrySet()) {
            if (entry.getValue().equals(predecessorStepId)) {
                predecessorFound = true;
                if (entry.getKey() >= currentOrder) {
                    throw new ValidationException("Predecessor step must have a lower order than the dependent step");
                }
                break;
            }
        }

        if (!predecessorFound) {
            ProcessStep predecessorStep = processStepMapper.selectById(predecessorStepId);
            if (predecessorStep == null) {
                throw new ValidationException("Predecessor step not found: " + predecessorStepId);
            }
        }
    }

    private void validateNoCycles(Long processCardId) {
        List<ProcessStep> steps = processStepMapper.selectList(
                new LambdaQueryWrapper<ProcessStep>()
                        .eq(ProcessStep::getProcessCardId, processCardId)
        );

        Map<Long, List<Long>> adjacencyList = new HashMap<>();
        for (ProcessStep step : steps) {
            adjacencyList.put(step.getId(), new ArrayList<>());
        }

        List<ProcessDependency> allDependencies = processDependencyMapper.selectList(
                new LambdaQueryWrapper<ProcessDependency>()
                        .in(ProcessDependency::getStepId, steps.stream().map(ProcessStep::getId).collect(Collectors.toList()))
        );

        for (ProcessDependency dep : allDependencies) {
            adjacencyList.get(dep.getPredecessorStepId()).add(dep.getStepId());
        }

        Set<Long> visited = new HashSet<>();
        Set<Long> recStack = new HashSet<>();

        for (Long stepId : adjacencyList.keySet()) {
            if (hasCycle(stepId, adjacencyList, visited, recStack)) {
                throw new ValidationException("Circular dependency detected in process steps");
            }
        }
    }

    private boolean hasCycle(Long stepId, Map<Long, List<Long>> adjacencyList, Set<Long> visited, Set<Long> recStack) {
        if (recStack.contains(stepId)) {
            return true;
        }

        if (visited.contains(stepId)) {
            return false;
        }

        visited.add(stepId);
        recStack.add(stepId);

        List<Long> neighbors = adjacencyList.get(stepId);
        if (neighbors != null) {
            for (Long neighbor : neighbors) {
                if (hasCycle(neighbor, adjacencyList, visited, recStack)) {
                    return true;
                }
            }
        }

        recStack.remove(stepId);
        return false;
    }
}
