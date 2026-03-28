package com.example.wms.service.impl;

import com.example.wms.entity.Notice;
import com.example.wms.entity.Scheme;
import com.example.wms.mapper.SchemeMapper;
import com.example.wms.service.NoticeService;
import com.example.wms.service.ProjectService;
import com.example.wms.service.SchemeService;
import com.example.wms.service.SchemeItemService;
import com.example.wms.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 方案服务实现类
 */
@Service
public class SchemeServiceImpl implements SchemeService {

    @Autowired
    private SchemeMapper schemeMapper;
    
    @Autowired
    private SchemeItemService schemeItemService;
    
    @Autowired
    @Lazy
    private ProjectService projectService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private NoticeService noticeService;
    
    @Autowired
    private com.example.wms.service.RequirementService requirementService;

    @Override
    public List<Scheme> getSchemeListByProjectId(Long projectId) {
        return schemeMapper.getSchemeListByProjectId(projectId);
    }

    @Override
    public List<Scheme> getSchemeList(Map<String, Object> params) {
        return schemeMapper.getSchemeList(params);
    }

    @Override
    public Scheme getSchemeById(Long id) {
        return schemeMapper.getSchemeById(id);
    }

    @Override
    public int addScheme(Scheme scheme) {
        // 检查项目是否已有提交的方案
        if (scheme.getProjectId() != null && checkSubmittedSchemeExists(scheme.getProjectId())) {
            throw new IllegalArgumentException("该项目已有提交的设计方案，无法添加新方案");
        }
        // 生成唯一的方案编码
        if (scheme.getSchemeCode() == null || scheme.getSchemeCode().isEmpty()) {
            String timestamp = String.valueOf(System.currentTimeMillis());
            scheme.setSchemeCode("SCHEME_" + timestamp);
        }
        // 设置默认版本号为1
        if (scheme.getVersion() == null) {
            scheme.setVersion(1);
        }
        // 设置默认状态为待确定
        if (scheme.getStatus() == null || scheme.getStatus().isEmpty()) {
            scheme.setStatus("待确定");
        }
        // 设置默认创建者ID为1（管理员）
        if (scheme.getCreatorId() == null) {
            scheme.setCreatorId(1L);
        }
        return schemeMapper.addScheme(scheme);
    }
    
    @Override
    public boolean checkSubmittedSchemeExists(Long projectId) {
        return schemeMapper.checkSubmittedSchemeExists(projectId) > 0;
    }

    @Override
    public int updateScheme(Scheme scheme) {
        // 只需要确保ID不为null
        if (scheme.getId() == null) {
            throw new IllegalArgumentException("方案ID不能为空");
        }
        
        // 获取原方案状态
        Scheme oldScheme = schemeMapper.getSchemeById(scheme.getId());
        String oldStatus = oldScheme.getStatus();
        String newStatus = scheme.getStatus();
        Long projectId = oldScheme.getProjectId();
        
        // 当方案状态从非"已提交"变为"已提交"时，检查并更新项目状态
        if (!"已提交".equals(oldStatus) && "已提交".equals(newStatus) && projectId != null) {
            // 检查项目是否已有其他提交的方案
            if (!checkSubmittedSchemeExists(projectId)) {
                // 更新项目状态为"进行中"
                com.example.wms.entity.Project project = new com.example.wms.entity.Project();
                project.setId(projectId);
                project.setStatus("进行中");
                projectService.updateProject(project);
            }
            
            // 向所有业务员发送通知
            try {
                // 获取所有业务员
                List<com.example.wms.entity.User> salesmen = userService.getSalesmen();
                
                // 获取项目信息
                com.example.wms.entity.Project project = projectService.getProjectById(projectId, null);
                String projectName = project != null ? project.getProjectName() : "未知项目";
                
                // 为每个业务员创建通知
                for (com.example.wms.entity.User salesman : salesmen) {
                    Notice notice = new Notice();
                    notice.setUserId(salesman.getId());
                    notice.setTitle("设计方案提交通知");
                    notice.setContent("项目【" + projectName + "】的设计方案【" + scheme.getSchemeName() + "】已提交，请及时处理。");
                    notice.setType("business");
                    notice.setIsRead(0);
                    
                    // 发送通知
                    noticeService.sendNoticeToQueue(notice);
                }
            } catch (Exception e) {
                // 记录通知发送失败的错误，但不影响方案提交
                e.printStackTrace();
            }
        }
        
        return schemeMapper.updateScheme(scheme);
    }

    @Override
    public int deleteScheme(Long id) {
        // 先删除方案下的所有物料项
        schemeItemService.deleteSchemeItemsBySchemeId(id);
        // 再删除方案
        return schemeMapper.deleteScheme(id);
    }

    @Override
    public boolean checkSchemeNameExists(String schemeName, Long projectId, Long excludeId) {
        return schemeMapper.checkSchemeNameExists(schemeName, projectId, excludeId) > 0;
    }
    
    @Override
    public void deleteSchemesByProjectId(Long projectId) {
        // 先获取项目下的所有方案
        List<Scheme> schemes = getSchemeListByProjectId(projectId);
        // 逐个删除方案下的物料项
        for (Scheme scheme : schemes) {
            schemeItemService.deleteSchemeItemsBySchemeId(scheme.getId());
        }
        // 最后删除所有方案
        schemeMapper.deleteSchemesByProjectId(projectId);
    }

    @Override
    public com.example.wms.common.Result generateRequirementFromScheme(Long schemeId) {
        // 调用RequirementService的方法从方案生成需求单
        return requirementService.createRequirementFromScheme(schemeId);
    }
}