package com.example.wms.controller;

import com.example.wms.annotation.RequireRoles;
import com.example.wms.common.Result;
import com.example.wms.dto.RequirementCreateDTO;
import com.example.wms.entity.Requirement;
import com.example.wms.entity.RequirementItem;
import com.example.wms.service.RequirementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/requirement")
@RequireRoles({"admin", "salesman", "purchaser", "buyer"})
public class RequirementController {

    @Autowired
    private RequirementService requirementService;

    /**
     * 获取需求列表
     */
    @GetMapping("/list")
    public Result<java.util.Map<String, Object>> getRequirementList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) Long creatorId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return requirementService.getRequirementList(keyword, status, priority, creatorId, page, pageSize);
    }

    /**
     * 获取需求详情
     */
    @GetMapping("/{id}")
    public Result<java.util.Map<String, Object>> getRequirementDetail(@PathVariable Long id) {
        return requirementService.getRequirementDetail(id);
    }

    /**
     * 创建需求
     */
    @PostMapping
    public Result createRequirement(@RequestBody RequirementCreateDTO requirementCreateDTO) {
        return requirementService.createRequirement(requirementCreateDTO);
    }

    /**
     * 从方案创建需求
     */
    @PostMapping("/from-scheme/{schemeId}")
    public Result<Requirement> createRequirementFromScheme(@PathVariable Long schemeId) {
        return requirementService.createRequirementFromScheme(schemeId);
    }

    /**
     * 删除需求
     */
    @DeleteMapping("/{id}")
    public Result deleteRequirement(@PathVariable Long id) {
        return requirementService.deleteRequirement(id);
    }

    /**
     * 锁单操作
     */
    @PostMapping("/lock/{id}")
    public Result lockRequirement(@PathVariable Long id, @RequestBody java.util.Map<String, Long> request) {
        Long addressId = request.get("addressId");
        return requirementService.lockRequirement(id, addressId);
    }
    
    /**
     * 更新需求信息
     */
    @PutMapping
    public Result updateRequirement(@RequestBody Requirement requirement) {
        return requirementService.updateRequirement(requirement);
    }
    

}