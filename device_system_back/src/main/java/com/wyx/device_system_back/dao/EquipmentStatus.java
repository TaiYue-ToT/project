package com.wyx.device_system_back.dao;

public enum EquipmentStatus {
    IN_STOCK("在库"),
    LENT_OUT("借出"),
    UNDER_REPAIR("维修中"),
    SCRAPPED("报废");

    private final String chineseName;

    EquipmentStatus(String chineseName) {
        this.chineseName = chineseName;
    }

    public String getChineseName() {
        return chineseName;
    }

    // 根据中文名称获取枚举值
    public static EquipmentStatus fromChineseName(String chineseName) {
        for (EquipmentStatus status : EquipmentStatus.values()) {
            if (status.getChineseName().equals(chineseName)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的设备状态: " + chineseName);
    }
}
