package com.wyx.device_system_back.dao;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "system_backup_record")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class SystemBackupRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "backup_id")
    private Integer backupId;

    @Column(name = "backup_name", nullable = false, length = 200)
    private String backupName;

    @Column(name = "backup_type", nullable = false, length = 50)
    private String backupType;

    @Column(name = "backup_time")
    private LocalDateTime backupTime;

    @Column(name = "backup_path", length = 500)
    private String backupPath;

    @Column(name = "backup_size")
    private Long backupSize;

    @Enumerated(EnumType.STRING)
    @Column(name = "backup_status", columnDefinition = "ENUM('IN_PROGRESS', 'COMPLETED', 'FAILED') DEFAULT 'IN_PROGRESS'")
    private BackupStatus backupStatus;

    @Column(name = "backup_remark", columnDefinition = "TEXT")
    private String backupRemark;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password"})
    private User createdBy;

    @Column(name = "created_time")
    private LocalDateTime createdTime;

    @Column(name = "restore_count")
    private Integer restoreCount = 0;

    public SystemBackupRecord() {
        this.backupTime = LocalDateTime.now();
        this.createdTime = LocalDateTime.now();
        this.backupStatus = BackupStatus.IN_PROGRESS;
        this.restoreCount = 0;
    }

    public enum BackupStatus {
        IN_PROGRESS("进行中"),
        COMPLETED("已完成"),
        FAILED("失败");

        private final String chineseName;

        BackupStatus(String chineseName) {
            this.chineseName = chineseName;
        }

        public String getChineseName() {
            return chineseName;
        }
    }

    // Getters and Setters
    public Integer getBackupId() {
        return backupId;
    }

    public void setBackupId(Integer backupId) {
        this.backupId = backupId;
    }

    public String getBackupName() {
        return backupName;
    }

    public void setBackupName(String backupName) {
        this.backupName = backupName;
    }

    public String getBackupType() {
        return backupType;
    }

    public void setBackupType(String backupType) {
        this.backupType = backupType;
    }

    public LocalDateTime getBackupTime() {
        return backupTime;
    }

    public void setBackupTime(LocalDateTime backupTime) {
        this.backupTime = backupTime;
    }

    public String getBackupPath() {
        return backupPath;
    }

    public void setBackupPath(String backupPath) {
        this.backupPath = backupPath;
    }

    public Long getBackupSize() {
        return backupSize;
    }

    public void setBackupSize(Long backupSize) {
        this.backupSize = backupSize;
    }

    public BackupStatus getBackupStatus() {
        return backupStatus;
    }

    public void setBackupStatus(BackupStatus backupStatus) {
        this.backupStatus = backupStatus;
    }

    public String getBackupRemark() {
        return backupRemark;
    }

    public void setBackupRemark(String backupRemark) {
        this.backupRemark = backupRemark;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }

    public Integer getRestoreCount() {
        return restoreCount;
    }

    public void setRestoreCount(Integer restoreCount) {
        this.restoreCount = restoreCount;
    }
}