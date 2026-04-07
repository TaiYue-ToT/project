package com.wyx.device_system_back.dao;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.LocalDate;

@Entity
@Table(name = "borrow_record")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class BorrowRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "record_id")
    private Integer recordId;

    @Column(name = "device_id", nullable = false, length = 20)
    private String deviceId;

    // 借用人外键
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_borrow_user"))
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "borrowRecords", "managedRecords"})
    private User user;

    @Column(name = "borrow_time")
    private LocalDateTime borrowTime;

    @Column(name = "expected_time", nullable = false)
    private LocalDate expectedReturn;

    @Column(name = "actual_return")
    private LocalDateTime actualReturn;

    @Enumerated(EnumType.STRING)
    @Column(name = "borrow_status", columnDefinition = "ENUM('BORROWING', 'RETURNED', 'OVERDUE') DEFAULT 'BORROWING'")
    private BorrowStatus borrowStatus = BorrowStatus.BORROWING;

    @Column(name = "purpose", length = 200)
    private String purpose;

    // 无参构造方法
    public BorrowRecord() {
    }

    // 创建借用记录的构造方法
    public BorrowRecord(String deviceId, User user, LocalDate expectedReturn, String purpose) {
        this.deviceId = deviceId;
        this.user = user;
        this.expectedReturn = expectedReturn;
        this.purpose = purpose;
        this.borrowTime = LocalDateTime.now();
        this.borrowStatus = BorrowStatus.BORROWING;
    }

    // Getter和Setter方法
    public Integer getRecordId() {
        return recordId;
    }

    public void setRecordId(Integer recordId) {
        this.recordId = recordId;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDateTime getBorrowTime() {
        return borrowTime;
    }

    public void setBorrowTime(LocalDateTime borrowTime) {
        this.borrowTime = borrowTime;
    }

    public LocalDate getExpectedReturn() {
        return expectedReturn;
    }

    public void setExpectedReturn(LocalDate expectedReturn) {
        this.expectedReturn = expectedReturn;
    }

    public LocalDateTime getActualReturn() {
        return actualReturn;
    }

    public void setActualReturn(LocalDateTime actualReturn) {
        this.actualReturn = actualReturn;
    }

    public BorrowStatus getBorrowStatus() {
        return borrowStatus;
    }

    public void setBorrowStatus(BorrowStatus borrowStatus) {
        this.borrowStatus = borrowStatus;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    @Override
    public String toString() {
        return "BorrowRecord{" +
                "recordId=" + recordId +
                ", deviceId='" + deviceId + '\'' +
                ", userId=" + (user != null ? user.getUserId() : null) +
                ", borrowTime=" + borrowTime +
                ", expectedReturn=" + expectedReturn +
                ", actualReturn=" + actualReturn +
                ", borrowStatus=" + borrowStatus.getChineseName() +
                ", purpose='" + purpose + '\'' +
                '}';
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "borrowRecords"})
    private device device;

    public device getDevice() {
        return device;
    }

    public void setDevice(device device) {
        this.device = device;
    }
}