package com.process.mapper;

import com.process.dto.ProcessCardDTO;
import com.process.dto.ProcessDependencyDTO;
import com.process.dto.ProcessParameterDTO;
import com.process.dto.ProcessStepDTO;
import com.process.entity.ProcessCard;
import com.process.entity.ProcessDependency;
import com.process.entity.ProcessParameter;
import com.process.entity.ProcessStep;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface EntityMapper {

    ProcessCardDTO toCardDTO(ProcessCard entity);

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    ProcessCard toCardEntity(ProcessCardDTO dto);

    ProcessStepDTO toStepDTO(ProcessStep entity);

    @Mapping(target = "processCardId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    ProcessStep toStepEntity(ProcessStepDTO dto);

    ProcessParameterDTO toParameterDTO(ProcessParameter entity);

    @Mapping(target = "stepId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    ProcessParameter toParameterEntity(ProcessParameterDTO dto);

    @Mapping(target = "stepId", ignore = true)
    ProcessDependencyDTO toDependencyDTO(ProcessDependency entity);

    @Mapping(target = "stepId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    ProcessDependency toDependencyEntity(ProcessDependencyDTO dto);
}
