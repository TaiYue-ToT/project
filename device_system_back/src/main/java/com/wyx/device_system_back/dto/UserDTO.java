package com.wyx.device_system_back.dto;

import com.wyx.device_system_back.dao.User;
import com.wyx.device_system_back.dao.UserRole;
//用户信息传输对象
public class UserDTO {
    private Integer userId;  // 改为Integer，与User实体一致
    private String username;
    private String realName;
    private String role;        // 中文角色
    private String roleEn;      // 英文角色
    private String department;
    private String phone;
    private String email;

    public UserDTO() {
    }

    public UserDTO(User user) {
        this.userId = user.getUserId();  // Integer类型
        this.username = user.getUsername();
        this.realName = user.getRealName();
        this.role = user.getRole().getChineseName();
        this.roleEn = user.getRole().name();
        this.department = user.getDepartment();
        this.phone = user.getPhone();
        this.email = user.getEmail();
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getRoleEn() {
        return roleEn;
    }

    public void setRoleEn(String roleEn) {
        this.roleEn = roleEn;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return "UserDTO{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", realName='" + realName + '\'' +
                ", role='" + role + '\'' +
                ", department='" + department + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}