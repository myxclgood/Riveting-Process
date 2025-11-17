package com.example.searchapi.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.searchapi.dto.PageResponse;
import com.example.searchapi.dto.ProcessCardWithDetails;
import com.example.searchapi.dto.SearchRequest;
import com.example.searchapi.entity.ProcessCard;
import com.example.searchapi.mapper.ProcessCardMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProcessCardService {
    private final ProcessCardMapper processCardMapper;

    public PageResponse<ProcessCard> search(SearchRequest request) {
        QueryWrapper<ProcessCard> queryWrapper = buildQueryWrapper(request);
        Page<ProcessCard> page = new Page<>(request.getPage() + 1, request.getSize());
        
        IPage<ProcessCard> result = processCardMapper.selectPage(page, queryWrapper);
        
        return new PageResponse<>(
            result.getRecords(),
            result.getCurrent() - 1,
            result.getSize(),
            result.getTotal(),
            result.getPages(),
            result.getCurrent() == 1,
            result.getCurrent() >= result.getPages()
        );
    }

    public PageResponse<ProcessCardWithDetails> searchWithDetails(SearchRequest request) {
        QueryWrapper<ProcessCard> queryWrapper = buildQueryWrapper(request);
        Page<ProcessCard> page = new Page<>(request.getPage() + 1, request.getSize());
        
        IPage<ProcessCard> result = processCardMapper.selectPage(page, queryWrapper);
        
        List<ProcessCardWithDetails> detailedResults = result.getRecords().stream()
            .map(this::convertToDetailsDto)
            .collect(Collectors.toList());
        
        return new PageResponse<>(
            detailedResults,
            result.getCurrent() - 1,
            result.getSize(),
            result.getTotal(),
            result.getPages(),
            result.getCurrent() == 1,
            result.getCurrent() >= result.getPages()
        );
    }

    private QueryWrapper<ProcessCard> buildQueryWrapper(SearchRequest request) {
        QueryWrapper<ProcessCard> queryWrapper = new QueryWrapper<>();
        
        if (request.getStatus() != null && !request.getStatus().isEmpty()) {
            queryWrapper.eq("status", request.getStatus());
        }
        
        if (request.getVersion() != null && !request.getVersion().isEmpty()) {
            queryWrapper.eq("version", request.getVersion());
        }
        
        if (request.getOwner() != null && !request.getOwner().isEmpty()) {
            queryWrapper.eq("owner", request.getOwner());
        }
        
        if (request.getStartDate() != null) {
            queryWrapper.ge("created_date", request.getStartDate());
        }
        
        if (request.getEndDate() != null) {
            queryWrapper.le("created_date", request.getEndDate());
        }
        
        if (request.getKeyword() != null && !request.getKeyword().isEmpty()) {
            queryWrapper.and(wrapper -> wrapper
                .like("name", request.getKeyword())
                .or()
                .like("description", request.getKeyword())
            );
        }
        
        String sortField = convertToDbColumn(request.getSortBy());
        if ("ASC".equalsIgnoreCase(request.getSortDirection())) {
            queryWrapper.orderByAsc(sortField);
        } else {
            queryWrapper.orderByDesc(sortField);
        }
        
        return queryWrapper;
    }

    private ProcessCardWithDetails convertToDetailsDto(ProcessCard processCard) {
        ProcessCardWithDetails details = new ProcessCardWithDetails();
        details.setId(processCard.getId());
        details.setName(processCard.getName());
        details.setDescription(processCard.getDescription());
        details.setStatus(processCard.getStatus());
        details.setLatestVersion(processCard.getVersion());
        details.setOwner(processCard.getOwner());
        details.setCreatedDate(processCard.getCreatedDate());
        details.setUpdatedDate(processCard.getUpdatedDate());
        details.setStartDate(processCard.getStartDate());
        details.setEndDate(processCard.getEndDate());
        details.setApprovalState(processCard.getApprovalState());
        details.setDocumentCount(0L);
        details.setItpPlanCount(0L);
        return details;
    }

    private String convertToDbColumn(String fieldName) {
        return fieldName.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
    }
}
