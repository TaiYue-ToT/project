package com.wyx.device_system_back.dto.reports;

import java.time.LocalDate;
//统计维度筛选对象（时间区间）
public class TimeRangeDTO {
    private LocalDate startDate;
    private LocalDate endDate;

    public TimeRangeDTO() {}

    public TimeRangeDTO(LocalDate startDate, LocalDate endDate) {
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}