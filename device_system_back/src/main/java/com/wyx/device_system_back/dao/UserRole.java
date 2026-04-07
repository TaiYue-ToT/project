package com.wyx.device_system_back.dao;

public enum UserRole {
    STUDENT("学生"),
    TEACHER("教师"),
    ADMIN("管理员");

    private final String chineseName;

    UserRole(String chineseName) {
        this.chineseName = chineseName;
    }

    public String getChineseName() {
        return chineseName;
    }

    // 根据中文名称获取枚举
    public static UserRole fromChinese(String chineseName) {
        for (UserRole role : values()) {
            if (role.chineseName.equals(chineseName)) {
                return role;
            }
        }
        throw new IllegalArgumentException("未知的用户角色: " + chineseName);
    }

    // 根据英文名称获取枚举
    public static UserRole fromEnglish(String englishName) {
        try {
            return UserRole.valueOf(englishName.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("未知的用户角色: " + englishName);
        }
    }

    @Override
    public String toString() {
        return this.chineseName;
    }
}