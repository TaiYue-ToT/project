package com.wyx.device_system_back.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
//告诉 Spring Boot 这是一个配置类，程序启动时会先加载它。
@Configuration
public class PasswordConfig {
    //将 BCryptPasswordEncoder 实例化并交给 Spring 容器管理，这样你在注册用户或登录校验时，就可以直接调用它。
    @Bean
    public PasswordEncoder passwordEncoder() {
        //返回一个BCrypt强哈希算法的加密器，用于加密密码
        return new BCryptPasswordEncoder();
    }
}