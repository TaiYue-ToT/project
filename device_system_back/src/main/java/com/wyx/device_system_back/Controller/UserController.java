package com.wyx.device_system_back.Controller;

import com.wyx.device_system_back.Response;
import com.wyx.device_system_back.dao.User;
import com.wyx.device_system_back.dto.*;
import com.wyx.device_system_back.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;
/*
 用户与权限控制层
 负责用户的生命周期管理（注册、登录、信息维护）以及管理员对用户的检索与管控。
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;
    // 1. 认证业务 (Authentication)

    /*
     用户注册
     使用 UserRegisterDTO。
     包含重复检查逻辑（用户名/邮箱/手机号）。
     */
    @PostMapping("/register")
    public Response<UserDTO> register(@RequestBody UserRegisterDTO userRegisterDTO) {
        try {
            User user = userService.register(userRegisterDTO);
            UserDTO userDTO = new UserDTO(user);
            return Response.success(userDTO, "注册成功");
        } catch (IllegalArgumentException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("注册失败: " + e.getMessage());
        }
    }

    /*
     用户登录
     结合之前的 PasswordConfig。
     前端传来的明文密码在 Service 层通过 PasswordEncoder 与数据库密文进行 matches 匹配。
     */
    @PostMapping("/login")
    public Response<UserDTO> login(@RequestBody UserLoginDTO userLoginDTO) {
        try {
            User user = userService.login(userLoginDTO);
            UserDTO userDTO = new UserDTO(user);
            return Response.success(userDTO, "登录成功");
        } catch (IllegalArgumentException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("登录失败: " + e.getMessage());
        }
    }

    // 获取当前用户信息
    @GetMapping("/profile")
    public Response<UserDTO> getProfile(@RequestParam String username) {
        try {
            User user = userService.getUserByUsername(username);
            UserDTO userDTO = new UserDTO(user);
            return Response.success(userDTO);
        } catch (IllegalArgumentException e) {
            return Response.notFound(e.getMessage());
        } catch (Exception e) {
            return Response.error("获取用户信息失败: " + e.getMessage());
        }
    }

    // 2. 管理员控制 (Authorization)
    // 获取所有用户（管理员）
    @GetMapping("/admin/all")
    public Response<List<UserDTO>> getAllUsers() {
        try {
            List<User> users = userService.getAllUsers();
            List<UserDTO> userDTOs = users.stream()
                    .map(UserDTO::new)
                    .collect(Collectors.toList());
            return Response.success(userDTOs);
        } catch (Exception e) {
            return Response.error("获取用户列表失败: " + e.getMessage());
        }
    }

    // 根据ID获取用户信息（管理员）
    @GetMapping("/admin/{userId}")
    public Response<UserDTO> getUserById(@PathVariable Integer userId) {
        try {
            User user = userService.getUserById(userId);
            UserDTO userDTO = new UserDTO(user);
            return Response.success(userDTO);
        } catch (IllegalArgumentException e) {
            return Response.notFound(e.getMessage());
        } catch (Exception e) {
            return Response.error("获取用户信息失败: " + e.getMessage());
        }
    }

    /*
     根据角色搜索用户
     管理员快速筛选出所有的“维修员”或“审核员”。
     体现了基于角色（Role）的权限管理思想。
     */
    @GetMapping("/admin/role/{role}")
    public Response<List<UserDTO>> getUsersByRole(@PathVariable String role) {
        try {
            List<User> users = userService.getUsersByRole(role);
            List<UserDTO> userDTOs = users.stream()
                    .map(UserDTO::new)
                    .collect(Collectors.toList());
            return Response.success(userDTOs);
        } catch (Exception e) {
            return Response.error("获取用户列表失败: " + e.getMessage());
        }
    }

    // 搜索用户（管理员）
    @GetMapping("/admin/search")
    public Response<List<UserDTO>> searchUsers(@RequestParam String keyword) {
        try {
            List<User> users = userService.searchUsers(keyword);
            List<UserDTO> userDTOs = users.stream()
                    .map(UserDTO::new)
                    .collect(Collectors.toList());
            return Response.success(userDTOs);
        } catch (Exception e) {
            return Response.error("搜索用户失败: " + e.getMessage());
        }
    }

    // 更新用户信息
    @PutMapping("/update/{userId}")
    public Response<UserDTO> updateUser(@PathVariable Integer userId, @RequestBody UserRegisterDTO userUpdateDTO) {
        try {
            User user = userService.updateUser(userId, userUpdateDTO);
            UserDTO userDTO = new UserDTO(user);
            return Response.success(userDTO, "用户信息更新成功");
        } catch (IllegalArgumentException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("更新用户信息失败: " + e.getMessage());
        }
    }

    // 更新密码
    @PutMapping("/password/{userId}")
    public Response<String> updatePassword(@PathVariable Integer userId, @RequestBody String newPassword) {
        try {
            userService.updatePassword(userId, newPassword);
            return Response.success("密码更新成功");
        } catch (IllegalArgumentException e) {
            return Response.notFound(e.getMessage());
        } catch (Exception e) {
            return Response.error("密码更新失败: " + e.getMessage());
        }
    }

    // 删除用户（管理员）
    @DeleteMapping("/admin/delete/{userId}")
    public Response<String> deleteUser(@PathVariable Integer userId) {
        try {
            userService.deleteUser(userId);
            return Response.success("用户删除成功");
        } catch (IllegalArgumentException e) {
            return Response.notFound(e.getMessage());
        } catch (Exception e) {
            return Response.error("用户删除失败: " + e.getMessage());
        }
    }

    //  3. 实时唯一性校验

    /*
     检查用户名是否存在
     前端在用户输入时通过“失去焦点”事件调用此接口，提升交互体验，防止表单提交时报错。
     */
    @GetMapping("/check/username")
    public Response<Boolean> checkUsername(@RequestParam String username) {
        try {
            boolean exists = userService.isUsernameExists(username);
            return Response.success(exists);
        } catch (Exception e) {
            return Response.error("检查用户名失败: " + e.getMessage());
        }
    }

    // 检查邮箱是否存在
    @GetMapping("/check/email")
    public Response<Boolean> checkEmail(@RequestParam String email) {
        try {
            boolean exists = userService.isEmailExists(email);
            return Response.success(exists);
        } catch (Exception e) {
            return Response.error("检查邮箱失败: " + e.getMessage());
        }
    }

    // 检查手机号是否存在
    @GetMapping("/check/phone")
    public Response<Boolean> checkPhone(@RequestParam String phone) {
        try {
            boolean exists = userService.isPhoneExists(phone);
            return Response.success(exists);
        } catch (Exception e) {
            return Response.error("检查手机号失败: " + e.getMessage());
        }
    }
}