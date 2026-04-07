package com.wyx.device_system_back.service;

import com.wyx.device_system_back.dao.User;
import com.wyx.device_system_back.dao.UserRole;
import com.wyx.device_system_back.dao.UserRepository;
import com.wyx.device_system_back.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public User register(UserRegisterDTO userRegisterDTO) {
        System.out.println("=== 开始用户注册 ===");
        System.out.println("注册用户: " + userRegisterDTO.getUsername());

        // 检查用户名是否已存在
        if (userRepository.existsByUsername(userRegisterDTO.getUsername())) {
            throw new IllegalArgumentException("用户名 '" + userRegisterDTO.getUsername() + "' 已存在");
        }

        // 检查邮箱是否已存在
        if (userRegisterDTO.getEmail() != null && !userRegisterDTO.getEmail().isEmpty()) {
            if (userRepository.existsByEmail(userRegisterDTO.getEmail())) {
                throw new IllegalArgumentException("邮箱 '" + userRegisterDTO.getEmail() + "' 已存在");
            }
        }

        // 检查手机号是否已存在
        if (userRegisterDTO.getPhone() != null && !userRegisterDTO.getPhone().isEmpty()) {
            if (userRepository.existsByPhone(userRegisterDTO.getPhone())) {
                throw new IllegalArgumentException("手机号 '" + userRegisterDTO.getPhone() + "' 已存在");
            }
        }

        // 创建新用户
        User user = new User();
        user.setUsername(userRegisterDTO.getUsername());

        // 加密密码
        String encodedPassword = passwordEncoder.encode(userRegisterDTO.getPassword());
        user.setPassword(encodedPassword);
        System.out.println("密码加密完成");

        user.setRealName(userRegisterDTO.getRealName());

        // 设置角色
        if (userRegisterDTO.getRole() != null && !userRegisterDTO.getRole().isEmpty()) {
            try {
                UserRole role = UserRole.fromChinese(userRegisterDTO.getRole());
                user.setRole(role);
                System.out.println("设置角色: " + role.getChineseName());
            } catch (IllegalArgumentException e) {
                // 如果角色无效，使用默认角色
                user.setRole(UserRole.STUDENT);
                System.out.println("使用默认角色: 学生");
            }
        } else {
            user.setRole(UserRole.STUDENT); // 默认角色
            System.out.println("使用默认角色: 学生");
        }

        user.setDepartment(userRegisterDTO.getDepartment());
        user.setPhone(userRegisterDTO.getPhone());
        user.setEmail(userRegisterDTO.getEmail());

        // 保存用户
        User savedUser = userRepository.save(user);
        System.out.println("用户保存成功，ID: " + savedUser.getUserId());
        System.out.println("=== 用户注册结束 ===");

        return savedUser;
    }

    @Override
    public User login(UserLoginDTO userLoginDTO) {
        System.out.println("=== 开始用户登录 ===");
        System.out.println("登录用户: " + userLoginDTO.getUsername());

        // 查找用户
        Optional<User> userOptional = userRepository.findByUsername(userLoginDTO.getUsername());
        if (!userOptional.isPresent()) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        User user = userOptional.get();

        // 验证密码
        if (!passwordEncoder.matches(userLoginDTO.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        System.out.println("登录成功: " + user.getRealName());
        System.out.println("=== 用户登录结束 ===");

        return user;
    }

    @Override
    public User getUserById(Integer userId) {
        System.out.println("查询用户ID: " + userId);

        Optional<User> userOptional = userRepository.findById(userId);
        if (!userOptional.isPresent()) {
            throw new IllegalArgumentException("用户ID " + userId + " 不存在");
        }

        return userOptional.get();
    }

    @Override
    public User getUserByUsername(String username) {
        System.out.println("查询用户名: " + username);

        Optional<User> userOptional = userRepository.findByUsername(username);
        if (!userOptional.isPresent()) {
            throw new IllegalArgumentException("用户名 '" + username + "' 不存在");
        }

        return userOptional.get();
    }

    @Override
    public List<User> getAllUsers() {
        System.out.println("查询所有用户");

        List<User> users = userRepository.findAll();
        System.out.println("找到 " + users.size() + " 个用户");

        return users;
    }

    @Override
    public List<User> getUsersByRole(String role) {
        System.out.println("按角色查询用户: " + role);

        try {
            UserRole userRole = UserRole.fromChinese(role);
            List<User> users = userRepository.findByRole(userRole);
            System.out.println("找到 " + users.size() + " 个" + role + "角色用户");
            return users;
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("无效的角色: " + role);
        }
    }

    @Override
    public List<User> getUsersByDepartment(String department) {
        System.out.println("按院系查询用户: " + department);

        List<User> users = userRepository.findByDepartment(department);
        System.out.println("找到 " + users.size() + " 个" + department + "院系用户");

        return users;
    }

    @Override
    public List<User> searchUsers(String keyword) {
        System.out.println("搜索用户，关键词: " + keyword);

        List<User> users = userRepository.findByUsernameOrRealNameContaining(keyword);
        System.out.println("找到 " + users.size() + " 个匹配用户");

        return users;
    }

    @Override
    @Transactional
    public User updateUser(Integer userId, UserRegisterDTO userUpdateDTO) {
        System.out.println("=== 开始更新用户 ===");
        System.out.println("更新用户ID: " + userId);

        // 获取现有用户
        Optional<User> userOptional = userRepository.findById(userId);
        if (!userOptional.isPresent()) {
            throw new IllegalArgumentException("用户ID " + userId + " 不存在");
        }

        User existingUser = userOptional.get();
        System.out.println("找到用户: " + existingUser.getRealName());

        boolean isUpdated = false;

        // 更新基本信息
        if (userUpdateDTO.getRealName() != null && !userUpdateDTO.getRealName().isEmpty()) {
            if (!userUpdateDTO.getRealName().equals(existingUser.getRealName())) {
                existingUser.setRealName(userUpdateDTO.getRealName());
                isUpdated = true;
                System.out.println("更新真实姓名: " + userUpdateDTO.getRealName());
            }
        }

        // 更新角色
        if (userUpdateDTO.getRole() != null && !userUpdateDTO.getRole().isEmpty()) {
            try {
                UserRole newRole = UserRole.fromChinese(userUpdateDTO.getRole());
                if (existingUser.getRole() != newRole) {
                    existingUser.setRole(newRole);
                    isUpdated = true;
                    System.out.println("更新角色: " + newRole.getChineseName());
                }
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("无效的角色: " + userUpdateDTO.getRole());
            }
        }

        // 更新院系
        if (userUpdateDTO.getDepartment() != null) {
            if (!userUpdateDTO.getDepartment().equals(existingUser.getDepartment())) {
                existingUser.setDepartment(userUpdateDTO.getDepartment());
                isUpdated = true;
                System.out.println("更新院系: " + userUpdateDTO.getDepartment());
            }
        }

        // 更新手机号
        if (userUpdateDTO.getPhone() != null && !userUpdateDTO.getPhone().isEmpty()) {
            if (!userUpdateDTO.getPhone().equals(existingUser.getPhone())) {
                // 检查手机号是否被其他用户使用
                if (userRepository.existsByPhone(userUpdateDTO.getPhone())) {
                    // 检查是否是自己
                    Optional<User> phoneUser = userRepository.findByPhone(userUpdateDTO.getPhone());
                    if (phoneUser.isPresent() && !phoneUser.get().getUserId().equals(userId)) {
                        throw new IllegalArgumentException("手机号 '" + userUpdateDTO.getPhone() + "' 已被其他用户使用");
                    }
                }
                existingUser.setPhone(userUpdateDTO.getPhone());
                isUpdated = true;
                System.out.println("更新手机号: " + userUpdateDTO.getPhone());
            }
        }

        // 更新邮箱
        if (userUpdateDTO.getEmail() != null && !userUpdateDTO.getEmail().isEmpty()) {
            if (!userUpdateDTO.getEmail().equals(existingUser.getEmail())) {
                // 检查邮箱是否被其他用户使用
                if (userRepository.existsByEmail(userUpdateDTO.getEmail())) {
                    // 检查是否是自己
                    Optional<User> emailUser = userRepository.findByEmail(userUpdateDTO.getEmail());
                    if (emailUser.isPresent() && !emailUser.get().getUserId().equals(userId)) {
                        throw new IllegalArgumentException("邮箱 '" + userUpdateDTO.getEmail() + "' 已被其他用户使用");
                    }
                }
                existingUser.setEmail(userUpdateDTO.getEmail());
                isUpdated = true;
                System.out.println("更新邮箱: " + userUpdateDTO.getEmail());
            }
        }

        // 如果没有任何更新，直接返回
        if (!isUpdated) {
            System.out.println("没有需要更新的字段");
            return existingUser;
        }

        // 保存更新
        User updatedUser = userRepository.save(existingUser);
        System.out.println("用户更新成功");
        System.out.println("=== 用户更新结束 ===");

        return updatedUser;
    }

    @Override
    @Transactional
    public void updatePassword(Integer userId, String newPassword) {
        System.out.println("=== 开始更新密码 ===");
        System.out.println("更新用户ID: " + userId);

        // 获取现有用户
        Optional<User> userOptional = userRepository.findById(userId);
        if (!userOptional.isPresent()) {
            throw new IllegalArgumentException("用户ID " + userId + " 不存在");
        }

        User user = userOptional.get();

        // 加密新密码
        String encodedPassword = passwordEncoder.encode(newPassword);
        user.setPassword(encodedPassword);

        // 保存更新
        userRepository.save(user);

        System.out.println("密码更新成功");
        System.out.println("=== 密码更新结束 ===");
    }

    @Override
    @Transactional
    public void deleteUser(Integer userId) {
        // 检查用户是否存在
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 执行逻辑删除，不破坏外键约束
        userRepository.deleteUser(userId);
    }

    @Override
    public boolean isUsernameExists(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public boolean isEmailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public boolean isPhoneExists(String phone) {
        return userRepository.existsByPhone(phone);
    }
}