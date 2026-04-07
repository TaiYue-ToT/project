package com.wyx.device_system_back.service;

import com.wyx.device_system_back.dao.User;
import com.wyx.device_system_back.dto.*;

import java.util.List;

public interface UserService {

    // 用户注册
    User register(UserRegisterDTO userRegisterDTO);

    // 用户登录
    User login(UserLoginDTO userLoginDTO);

    // 根据用户ID获取用户信息
    User getUserById(Integer userId);

    // 根据用户名获取用户信息
    User getUserByUsername(String username);

    // 获取所有用户
    List<User> getAllUsers();

    // 根据角色获取用户
    List<User> getUsersByRole(String role);

    // 根据院系获取用户
    List<User> getUsersByDepartment(String department);

    // 搜索用户（用户名或真实姓名）
    List<User> searchUsers(String keyword);

    // 更新用户信息
    User updateUser(Integer userId, UserRegisterDTO userUpdateDTO);

    // 更新用户密码
    void updatePassword(Integer userId, String newPassword);

    // 删除用户
    void deleteUser(Integer userId);

    // 检查用户名是否存在
    boolean isUsernameExists(String username);

    // 检查邮箱是否存在
    boolean isEmailExists(String email);

    // 检查手机号是否存在
    boolean isPhoneExists(String phone);
}