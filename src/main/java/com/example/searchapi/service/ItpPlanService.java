package com.example.searchapi.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.searchapi.dto.PageResponse;
import com.example.searchapi.dto.SearchRequest;
import com.example.searchapi.entity.ItpPlan;
import com.example.searchapi.mapper.ItpPlanMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ItpPlanService {
    private final ItpPlanMapper itpPlanMapper;

    public PageResponse<ItpPlan> search(SearchRequest request) {
        QueryWrapper<ItpPlan> queryWrapper = buildQueryWrapper(request);
        Page<ItpPlan> page = new Page<>(request.getPage() + 1, request.getSize());
        
        IPage<ItpPlan> result = itpPlanMapper.selectPage(page, queryWrapper);
        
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

    private QueryWrapper<ItpPlan> buildQueryWrapper(SearchRequest request) {
        QueryWrapper<ItpPlan> queryWrapper = new QueryWrapper<>();
        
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
                .like("plan_name", request.getKeyword())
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

    private String convertToDbColumn(String fieldName) {
        return fieldName.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
    }
}
