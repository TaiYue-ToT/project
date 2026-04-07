package com.wyx.device_system_back.dto;

import java.time.LocalDateTime;
import java.time.LocalDate;
//借用申请提交对象
public class BorrowRecordDTO {
    private String deviceId;
    private Integer userId;
    private LocalDate expectedReturn;
    private String purpose;

    public BorrowRecordDTO() {
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public LocalDate getExpectedReturn() {
        return expectedReturn;
    }

    public void setExpectedReturn(LocalDate expectedReturn) {
        this.expectedReturn = expectedReturn;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

}