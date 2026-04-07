package com.wyx.device_system_back.dao;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "system_performance_log")
public class SystemPerformanceLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "monitor_id")
    private Integer monitorId;

    @Column(name = "monitor_time")
    private LocalDateTime monitorTime;

    // 移除精度和小数位数定义，或者只保留precision
    @Column(name = "cpu_usage")
    private Double cpuUsage;

    @Column(name = "memory_usage")
    private Double memoryUsage;

    @Column(name = "disk_usage")
    private Double diskUsage;

    @Column(name = "database_connections")
    private Integer databaseConnections;

    @Column(name = "active_users")
    private Integer activeUsers;

    @Column(name = "request_count")
    private Integer requestCount;

    // 移除精度和小数位数定义
    @Column(name = "average_response_time")
    private Double averageResponseTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "system_status", columnDefinition = "ENUM('NORMAL', 'WARNING', 'ERROR') DEFAULT 'NORMAL'")
    private SystemStatus systemStatus;

    public SystemPerformanceLog() {
        this.monitorTime = LocalDateTime.now();
        this.systemStatus = SystemStatus.NORMAL;
    }

    public enum SystemStatus {
        NORMAL("正常"),
        WARNING("警告"),
        ERROR("错误");

        private final String chineseName;

        SystemStatus(String chineseName) {
            this.chineseName = chineseName;
        }

        public String getChineseName() {
            return chineseName;
        }
    }

    // Getters and Setters (保持不变)
    public Integer getMonitorId() {
        return monitorId;
    }

    public void setMonitorId(Integer monitorId) {
        this.monitorId = monitorId;
    }

    public LocalDateTime getMonitorTime() {
        return monitorTime;
    }

    public void setMonitorTime(LocalDateTime monitorTime) {
        this.monitorTime = monitorTime;
    }

    public Double getCpuUsage() {
        return cpuUsage;
    }

    public void setCpuUsage(Double cpuUsage) {
        this.cpuUsage = cpuUsage;
    }

    public Double getMemoryUsage() {
        return memoryUsage;
    }

    public void setMemoryUsage(Double memoryUsage) {
        this.memoryUsage = memoryUsage;
    }

    public Double getDiskUsage() {
        return diskUsage;
    }

    public void setDiskUsage(Double diskUsage) {
        this.diskUsage = diskUsage;
    }

    public Integer getDatabaseConnections() {
        return databaseConnections;
    }

    public void setDatabaseConnections(Integer databaseConnections) {
        this.databaseConnections = databaseConnections;
    }

    public Integer getActiveUsers() {
        return activeUsers;
    }

    public void setActiveUsers(Integer activeUsers) {
        this.activeUsers = activeUsers;
    }

    public Integer getRequestCount() {
        return requestCount;
    }

    public void setRequestCount(Integer requestCount) {
        this.requestCount = requestCount;
    }

    public Double getAverageResponseTime() {
        return averageResponseTime;
    }

    public void setAverageResponseTime(Double averageResponseTime) {
        this.averageResponseTime = averageResponseTime;
    }

    public SystemStatus getSystemStatus() {
        return systemStatus;
    }

    public void setSystemStatus(SystemStatus systemStatus) {
        this.systemStatus = systemStatus;
    }
}