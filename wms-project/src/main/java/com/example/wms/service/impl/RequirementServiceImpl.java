package com.example.wms.service.impl;

import com.example.wms.common.Result;
import com.example.wms.dto.RequirementCreateDTO;
import com.example.wms.entity.Project;
import com.example.wms.entity.Requirement;
import com.example.wms.entity.RequirementItem;
import com.example.wms.entity.Scheme;
import com.example.wms.entity.SchemeItem;
import com.example.wms.entity.Product;
import com.example.wms.entity.Inventory;
import java.math.BigDecimal;

import com.example.wms.mapper.ProjectMapper;
import com.example.wms.mapper.RequirementItemMapper;
import com.example.wms.mapper.RequirementMapper;
import com.example.wms.mapper.SchemeItemMapper;
import com.example.wms.mapper.SchemeMapper;
import com.example.wms.mapper.ProductMapper;
import com.example.wms.service.RequirementService;
import com.example.wms.service.SchemeItemService;
import com.example.wms.service.InventoryService;
import com.example.wms.service.SchemeService;
import com.example.wms.service.PurchaseOrderService;
import com.example.wms.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class RequirementServiceImpl implements RequirementService {

    @Autowired
    private RequirementMapper requirementMapper;

    @Autowired
    private RequirementItemMapper requirementItemMapper;

    @Autowired
    private ProjectMapper projectMapper;

    @Autowired
    private SchemeMapper schemeMapper;

    @Autowired
    private SchemeItemMapper schemeItemMapper;

    @Autowired
    private ProductMapper productMapper;





    @Autowired
    @Lazy
    private SchemeService schemeService;

    @Autowired
    private SchemeItemService schemeItemService;

    @Autowired
    private PurchaseOrderService purchaseOrderService;

    @Autowired
    private NoticeService noticeService;
    
    @Autowired
    private InventoryService inventoryService;

    @Override
    public Result<java.util.Map<String, Object>> getRequirementList(String keyword, String status, String priority, Long creatorId, Integer page, Integer pageSize) {
        // 计算分页偏移量
        int offset = (page - 1) * pageSize;
        
        // 查询需求列表
        List<Requirement> requirements = requirementMapper.selectRequirementList(keyword, status, priority, creatorId, offset, pageSize);
        
        // 查询总条数
        int total = requirementMapper.selectRequirementCount(keyword, status, priority, creatorId);
        
        // 构造分页数据结构，包含records和total字段
        java.util.Map<String, Object> pageData = new java.util.HashMap<>();
        pageData.put("records", requirements);
        pageData.put("total", total);
        
        // 构造返回结果
        Result<java.util.Map<String, Object>> result = Result.success(pageData);
        
        return result;
    }

    @Override
    public Result<java.util.Map<String, Object>> getRequirementDetail(Long id) {
        // 查询需求基本信息
        Requirement requirement = requirementMapper.selectById(id);
        if (requirement == null) {
            return Result.error("需求不存在");
        }
        
        // 查询需求明细
        List<RequirementItem> items = requirementItemMapper.selectByRequirementId(id);
        
        // 为每个需求明细添加库存信息
        for (RequirementItem item : items) {
            Long materialId = item.getMaterialId();
            
            // 获取当前库存
            Inventory inventory = inventoryService.getInventory(materialId);
            if (inventory != null) {
                item.setStock(inventory.getQuantity().doubleValue());
            } else {
                item.setStock(0.0);
            }
        }
        
        requirement.setItems(items);
        
        // 查询项目名称和方案名称
        String projectName = null;
        String schemeName = null;
        if (requirement.getProjectId() != null) {
            Project project = projectMapper.getProjectById(requirement.getProjectId(), null);
            if (project != null) {
                projectName = project.getProjectName();
            }
        }
        if (requirement.getSchemeId() != null) {
            Scheme scheme = schemeMapper.getSchemeById(requirement.getSchemeId());
            if (scheme != null) {
                schemeName = scheme.getSchemeName();
            }
        }
        
        // 构造返回结果
        java.util.Map<String, Object> resultMap = new java.util.HashMap<>();
        resultMap.put("id", requirement.getId());
        resultMap.put("requirementCode", requirement.getRequirementCode());
        resultMap.put("status", requirement.getStatus());
        resultMap.put("purpose", requirement.getPurpose());
        resultMap.put("creatorName", requirement.getCreatorName());
        resultMap.put("createTime", requirement.getCreateTime());
        resultMap.put("expectedDeliveryDays", requirement.getExpectedDeliveryDays());
        resultMap.put("expectedDeliveryDate", requirement.getExpectedDeliveryDate());
        resultMap.put("deadline", requirement.getDeadline());
        resultMap.put("totalPayment", requirement.getTotalPayment());
        resultMap.put("priority", requirement.getPriority());
        resultMap.put("projectName", projectName);
        resultMap.put("schemeName", schemeName);
        resultMap.put("items", items);
        
        return Result.success(resultMap);
    }

    /**
     * 获取当前登录用户ID
     */
    private Long getCurrentUserId() {
        org.springframework.web.context.request.ServletRequestAttributes attributes = (org.springframework.web.context.request.ServletRequestAttributes) org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            Long userId = (Long) attributes.getRequest().getAttribute("userId");
            return userId;
        }
        return 1L; // 默认值，防止未登录情况
    }

    @Override
    @Transactional
    public Result<Requirement> createRequirement(RequirementCreateDTO requirementCreateDTO) {
        // 构造需求对象
        Requirement requirement = new Requirement();
        Integer projectId = requirementCreateDTO.getProjectId();
        String purpose = requirementCreateDTO.getPurpose();
        
        // 检查同一个项目内是否已存在同名的采购需求
        int count = requirementMapper.checkRequirementNameExists(Long.valueOf(projectId), purpose, null);
        if (count > 0) {
            System.out.println("同一个项目内已存在同名采购需求：" + purpose);
            return Result.error("同一个项目内已存在同名的采购需求");
        }
        
        // 获取当前登录用户ID
        Long currentUserId = getCurrentUserId();
        
        requirement.setProjectId(Long.valueOf(projectId));
        requirement.setSchemeId(Long.valueOf(requirementCreateDTO.getSchemeId()));
        requirement.setPurpose(purpose);
        requirement.setPriority(requirementCreateDTO.getPriority());
        requirement.setStatus("pending");
        requirement.setCreatorId(currentUserId); // 使用当前登录用户ID
        requirement.setCreateTime(new Date());
        requirement.setRemark(requirementCreateDTO.getRemark());
        
        // 生成需求单号
        requirement.setRequirementCode("REQ" + System.currentTimeMillis());
        
        // 保存需求
        requirementMapper.insert(requirement);
        
        return Result.success(requirement);
    }

    @Override
    @Transactional
    public Result<Requirement> createRequirementFromScheme(Long schemeId) {
        try {
            System.out.println("开始从方案创建采购需求，schemeId: " + schemeId);
            
            // 查询方案信息
            Scheme scheme = schemeMapper.getSchemeById(schemeId);
            if (scheme == null) {
                System.out.println("方案不存在，schemeId: " + schemeId);
                return Result.error("方案不存在");
            }
            System.out.println("查询到方案信息: " + scheme.getSchemeName() + "，项目ID: " + scheme.getProjectId());
            
            // 查询方案明细
            List<SchemeItem> schemeItems = schemeItemMapper.getSchemeItemListBySchemeId(schemeId);
            if (schemeItems == null || schemeItems.isEmpty()) {
                System.out.println("方案中没有辅料，schemeId: " + schemeId);
                return Result.error("方案中没有辅料");
            }
            System.out.println("查询到方案明细数量: " + schemeItems.size());
            
            // 构造需求对象
        Requirement requirement = new Requirement();
        Long projectId = scheme.getProjectId();
        requirement.setProjectId(projectId);
        
        // 查询项目信息，判断业务路径
        Project project = projectMapper.getProjectById(projectId, null);
        String schemeType = "项目采购";
        // 添加日志调试
        System.out.println("方案名称: " + scheme.getSchemeName());
        System.out.println("项目信息: " + (project != null ? "存在" : "不存在"));
        System.out.println("项目状态: " + (project != null ? project.getStatus() : "无"));
        // 从采购车生成的方案有固定的方案名称"快速采购"且项目状态为"已完成"
        if (project != null && "已完成".equals(project.getStatus()) && "快速采购".equals(scheme.getSchemeName())) {
            // 项目状态为已完成且方案名称为"快速采购"，说明是从采购车生成的方案，属于快速采购
            schemeType = "快速采购";
            System.out.println("判定为快速采购");
        } else {
            System.out.println("判定为项目采购");
        }
        
        // 设置schemeId，以便前端获取方案名称
        requirement.setSchemeId(schemeId);
        String purpose = "采购方案：" + schemeType;
        requirement.setPurpose(purpose);
        requirement.setPriority("normal");
        requirement.setStatus("pending");
        requirement.setCreatorId(getCurrentUserId()); // 使用当前登录用户ID
        requirement.setCreateTime(new Date());
        requirement.setRemark("从方案自动生成");
            
            // 检查同一个项目内是否已存在同名的采购需求
            int count = requirementMapper.checkRequirementNameExists(projectId, purpose, null);
            if (count > 0) {
                System.out.println("同一个项目内已存在同名采购需求：" + purpose);
                return Result.error("同一个项目内已存在同名的采购需求");
            }
            
            // 生成需求单号
            requirement.setRequirementCode("REQ" + System.currentTimeMillis());
            
            // 保存需求
            requirementMapper.insert(requirement);
            System.out.println("保存需求成功，需求ID: " + requirement.getId());
            
            // 保存需求明细
            List<RequirementItem> requirementItems = new ArrayList<>();
            for (SchemeItem schemeItem : schemeItems) {
                // 查询辅料信息
                Product product = productMapper.selectById(schemeItem.getMaterialId());
                System.out.println("查询到辅料信息: " + (product != null ? product.getProductName() : "未知辅料"));
                
                RequirementItem requirementItem = new RequirementItem();
                requirementItem.setRequirementId(requirement.getId());
                requirementItem.setMaterialId(schemeItem.getMaterialId());
                requirementItem.setMaterialName(product != null ? product.getProductName() : "未知辅料");
                requirementItem.setMaterialCode(product != null ? product.getProductCode() : "");
                requirementItem.setSpecification(product != null ? product.getSpecification() : "");
                requirementItem.setQuantity(schemeItem.getQuantity());
                requirementItem.setUnit(schemeItem.getUnit());
                requirementItem.setPurpose(schemeItem.getPurpose());
                requirementItem.setRemark(schemeItem.getRemark());
                requirementItem.setExpectedDeliveryDays(product != null ? product.getExpectedDeliveryDays() : null);
                requirementItem.setPrice(product != null && product.getPrice() != null ? product.getPrice().doubleValue() : 0.0);
                requirementItems.add(requirementItem);
            }
            
            // 批量插入需求明细
            if (!requirementItems.isEmpty()) {
                int insertedCount = requirementItemMapper.batchInsert(requirementItems);
                System.out.println("批量插入需求明细成功，期望数量: " + requirementItems.size() + ", 实际插入数量: " + insertedCount);
                
                // 计算预期货期（取所有明细中的最大值）和货款总额
                int maxExpectedDeliveryDays = 0;
                double totalPayment = 0.0;
                
                for (RequirementItem item : requirementItems) {
                    // 计算最大预期货期
                    if (item.getExpectedDeliveryDays() != null && item.getExpectedDeliveryDays() > maxExpectedDeliveryDays) {
                        maxExpectedDeliveryDays = item.getExpectedDeliveryDays();
                    }
                    
                    // 计算货款总额
                    double itemTotal = 0.0;
                    if (item.getPrice() != null && item.getQuantity() != null) {
                        itemTotal = item.getPrice() * item.getQuantity();
                    }
                    totalPayment += itemTotal;
                }
                
                // 更新需求单的预期货期和货款总额
                requirement.setExpectedDeliveryDays(maxExpectedDeliveryDays > 0 ? maxExpectedDeliveryDays : null);
                requirement.setTotalPayment(totalPayment > 0 ? totalPayment : null);
                
                // 保存更新后的需求单
                requirementMapper.updateById(requirement);
            }
            
            return Result.success(requirement);
        } catch (Exception e) {
            System.out.println("从方案创建采购需求失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error("从方案创建采购需求失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Void> deleteRequirement(Long id) {
        // 删除需求明细
        requirementItemMapper.deleteByRequirementId(id);
        
        // 删除需求
        requirementMapper.deleteById(id);
        
        return Result.success(null);
    }
    
    @Override
    @Transactional
    public Result<Void> lockRequirement(Long id, Long addressId) {
        try {
            // 获取需求详情
            Requirement requirement = requirementMapper.selectById(id);
            if (requirement == null) {
                return Result.error("需求不存在");
            }
            
            // 检查需求状态是否为待锁单
            if (!"pending".equals(requirement.getStatus())) {
                return Result.error("只有待锁单状态的需求才能锁单");
            }
            
            // 检查收货地址是否存在
            if (addressId == null) {
                return Result.error("请选择收货地址");
            }
            
            // 获取需求明细
            List<RequirementItem> requirementItems = requirementItemMapper.selectByRequirementId(id);
            if (requirementItems.isEmpty()) {
                return Result.error("需求无明细，无法锁单");
            }
            
            // 计算需求总额
            double totalAmount = 0;
            for (RequirementItem item : requirementItems) {
                totalAmount += item.getQuantity() * (item.getPrice() > 0 ? item.getPrice() : 0);
            }
            
            // 检查并更新库存
            for (RequirementItem item : requirementItems) {
                Long materialId = item.getMaterialId();
                double requiredQuantity = item.getQuantity();
                BigDecimal requiredQuantityBD = BigDecimal.valueOf(requiredQuantity);
                
                // 获取当前库存
                Inventory inventory = inventoryService.getInventory(materialId);
                if (inventory == null) {
                    return Result.error("辅料 " + item.getMaterialName() + " 无库存记录");
                }
                
                // 检查库存是否足够
                if (inventory.getQuantity().compareTo(requiredQuantityBD) < 0) {
                    return Result.error("辅料 " + item.getMaterialName() + " 库存不足，当前库存：" + inventory.getQuantity() + "，需要：" + requiredQuantity);
                }
                
                // 创建新的Inventory对象，避免修改原对象
                Inventory newInventory = new Inventory();
                newInventory.setProductId(materialId);
                newInventory.setQuantity(inventory.getQuantity().subtract(requiredQuantityBD));
                newInventory.setAlertThreshold(inventory.getAlertThreshold());
                inventoryService.updateInventory(newInventory, "确认锁单库存减少");
            }
            
            // 更新需求状态为已锁单
            Requirement updateRequirement = new Requirement();
            updateRequirement.setId(id);
            updateRequirement.setStatus("locked");
            updateRequirement.setTotalPayment(totalAmount);
            requirementMapper.updateById(updateRequirement);
            
            // 生成采购订单
            Result<Void> orderResult = purchaseOrderService.createPurchaseOrderFromRequirement(id, addressId);
            if (orderResult.getCode() != 200) {
                throw new RuntimeException("生成采购订单失败: " + orderResult.getMessage());
            }
            
            // 发送通知给相关人员
            String title = "采购需求锁单通知";
            String content = "需求单号：" + requirement.getRequirementCode() + " 已成功锁单，即将生成采购订单。";
            noticeService.sendNoticeToAdmins(title, content, "requirement_lock", id);
            
            return Result.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("锁单失败: " + e.getMessage());
        }
    }
    
    @Override
    public Result updateRequirement(Requirement requirement) {
        // 更新需求信息
        requirementMapper.updateById(requirement);
        return Result.success(null);
    }

    // 创建ObjectMapper实例
    private com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();


}