package com.wyx.device_system_back.dao;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "maintenance_record")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class MaintenanceRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "maintenance_id")
    private Long maintenanceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id")
    private device device;

    @Column(name = "fault_description")
    private String faultDescription;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_user_id")
    private User reportUser;

    @Column(name = "report_time")
    private LocalDateTime reportTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "maintenance_status")
    private MaintenanceStatus maintenanceStatus = MaintenanceStatus.REPORTED;

    @Column(name = "maintenance_result")
    private String maintenanceResult;

    @Column(name = "cost")
    private BigDecimal cost;

    @Column(name = "finish_time")
    private LocalDateTime finishTime;

    @Column(name = "maintenance_person")
    private String maintenancePerson;

    @Column(name = "contact_info")
    private String contactInfo;

    // 枚举类定义
    public enum MaintenanceStatus {
        REPORTED("已上报"),
        IN_PROGRESS("维修中"),
        COMPLETED("已完成");

        private final String description;

        MaintenanceStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }

        // 添加根据描述查找枚举的方法
        public static MaintenanceStatus fromDescription(String description) {
            for (MaintenanceStatus status : values()) {
                if (status.description.equals(description)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("未知的状态描述: " + description);
        }

        // 或者根据名称查找（更安全）
        public static MaintenanceStatus fromName(String name) {
            try {
                return MaintenanceStatus.valueOf(name);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("未知的状态名称: " + name);
            }
        }
    }

    // Getter and Setter methods
    public Long getMaintenanceId() {
        return maintenanceId;
    }

    public void setMaintenanceId(Long maintenanceId) {
        this.maintenanceId = maintenanceId;
    }

    public device getDevice() {
        return device;
    }

    public void setDevice(device Device) {
        this.device = Device;
    }

    public String getFaultDescription() {
        return faultDescription;
    }

    public void setFaultDescription(String faultDescription) {
        this.faultDescription = faultDescription;
    }

    public User getReportUser() {
        return reportUser;
    }

    public void setReportUser(User reportUser) {
        this.reportUser = reportUser;
    }

    public LocalDateTime getReportTime() {
        return reportTime;
    }

    public void setReportTime(LocalDateTime reportTime) {
        this.reportTime = reportTime;
    }

    public MaintenanceStatus getMaintenanceStatus() {
        return maintenanceStatus;
    }

    public void setMaintenanceStatus(MaintenanceStatus maintenanceStatus) {
        this.maintenanceStatus = maintenanceStatus;
    }

    public String getMaintenanceResult() {
        return maintenanceResult;
    }

    public void setMaintenanceResult(String maintenanceResult) {
        this.maintenanceResult = maintenanceResult;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }

    public LocalDateTime getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(LocalDateTime finishTime) {
        this.finishTime = finishTime;
    }

    public String getMaintenancePerson() {
        return maintenancePerson;
    }

    public void setMaintenancePerson(String maintenancePerson) {
        this.maintenancePerson = maintenancePerson;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

}