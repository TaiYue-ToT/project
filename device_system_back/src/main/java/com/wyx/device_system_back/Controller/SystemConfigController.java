package com.wyx.device_system_back.Controller;

import com.wyx.device_system_back.Response;
import com.wyx.device_system_back.dao.SystemConfig;
import com.wyx.device_system_back.dto.SystemConfigDTO;
import com.wyx.device_system_back.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
/*
 系统配置管理控制层
 管理系统的全局参数（如：网站名称、借用限额、逾期规则等）。
 “软编码”思想，通过数据库控制程序逻辑，而不是将参数死写（Hard-code）在代码里。
 */
@RestController
@RequestMapping("/api/config")
public class SystemConfigController {

    @Autowired
    private SystemConfigService systemConfigService;

    /*
     获取所有系统配置
     管理员后台页面加载时，一次性展示所有配置项。
     */
    @GetMapping
    public Response<List<SystemConfig>> getAllConfigs() {
        try {
            List<SystemConfig> configs = systemConfigService.getAllConfigs();
            return Response.success(configs);
        } catch (Exception e) {
            return Response.error("获取系统配置失败: " + e.getMessage());
        }
    }

    /*
     根据分组获取配置
     将配置分类展示（如：显示相关的、安全相关的、业务逻辑相关的）。
     */
    @GetMapping("/group/{group}")
    public Response<List<SystemConfig>> getConfigsByGroup(@PathVariable String group) {
        try {
            List<SystemConfig> configs = systemConfigService.getConfigsByGroup(group);
            return Response.success(configs);
        } catch (Exception e) {
            return Response.error("获取配置失败: " + e.getMessage());
        }
    }

    /*
     根据键（Key）获取具体配置
     使用Optional 处理 有效防止 NullPointerException。
     */
    @GetMapping("/key/{key}")
    public Response<SystemConfig> getConfigByKey(@PathVariable String key) {
        try {
            SystemConfig config = systemConfigService.getConfigByKey(key)
                    .orElseThrow(() -> new IllegalArgumentException("配置不存在: " + key));
            return Response.success(config);
        } catch (IllegalArgumentException e) {
            return Response.notFound(e.getMessage());
        } catch (Exception e) {
            return Response.error("获取配置失败: " + e.getMessage());
        }
    }

    /*
     创建配置
     参数验证（Validation）。在保存前检查 key 是否为空，保证数据库数据质量。
     */
    @PostMapping
    public Response<SystemConfig> createConfig(@RequestBody SystemConfigDTO configDTO) {
        try {
            // 验证参数
            if (configDTO.getConfigKey() == null || configDTO.getConfigKey().trim().isEmpty()) {
                return Response.badRequest("配置键不能为空");
            }

            SystemConfig config = systemConfigService.createConfig(configDTO);
            return Response.success(config, "配置创建成功");
        } catch (IllegalArgumentException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("创建配置失败: " + e.getMessage());
        }
    }


    //更新配置
    @PutMapping("/{key}")
    public Response<SystemConfig> updateConfig(@PathVariable String key, @RequestBody SystemConfigDTO configDTO) {
        try {
            SystemConfig config = systemConfigService.updateConfig(key, configDTO);
            return Response.success(config, "配置更新成功");
        } catch (IllegalArgumentException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("更新配置失败: " + e.getMessage());
        }
    }


    //删除配置
    @DeleteMapping("/{key}")
    public Response<String> deleteConfig(@PathVariable String key) {
        try {
            systemConfigService.deleteConfig(key);
            return Response.success("配置删除成功");
        } catch (IllegalArgumentException e) {
            return Response.notFound(e.getMessage());
        } catch (Exception e) {
            return Response.error("删除配置失败: " + e.getMessage());
        }
    }

    /*
     批量更新配置
     一次 HTTP 请求修改多个配置，减少网络往返开销
     */
    @PutMapping("/batch")
    public Response<String> batchUpdateConfigs(@RequestBody List<SystemConfigDTO> configDTOs) {
        try {
            int updatedCount = systemConfigService.batchUpdateConfigs(configDTOs);
            return Response.success("成功更新 " + updatedCount + " 个配置项");
        } catch (Exception e) {
            return Response.error("批量更新配置失败: " + e.getMessage());
        }
    }

    /*
     初始化系统配置
     当系统迁移到新环境，数据库为空时，一键生成默认的系统运行参数。
     */
    @PostMapping("/initialize")
    public Response<String> initializeSystemConfig() {
        try {
            int initializedCount = systemConfigService.initializeDefaultConfigs();
            return Response.success("系统配置初始化完成，共初始化 " + initializedCount + " 个配置项");
        } catch (Exception e) {
            return Response.error("初始化系统配置失败: " + e.getMessage());
        }
    }
}