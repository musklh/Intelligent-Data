package edu.jimei.projecttachy.service;

import edu.jimei.projecttachy.entity.User;
import edu.jimei.projecttachy.repository.UserRepository;
import edu.jimei.projecttachy.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Optional;

/**
 * 认证服务类，负责用户认证、授权和用户管理相关业务逻辑
 * 实现了Spring Security的UserDetailsService接口，提供用户加载功能
 */
@Service
public class AuthService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 根据用户名（邮箱）加载用户信息，实现Spring Security的用户认证接口
     * @param email 用户邮箱，作为登录用户名
     * @return UserDetails Spring Security用户详情对象
     * @throws UsernameNotFoundException 当用户不存在时抛出
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
        return new org.springframework.security.core.userdetails.User(user.getEmail(), user.getPasswordHash(),
                new ArrayList<>());
    }
    
    /**
     * 用户认证方法，验证用户凭据并生成JWT令牌
     * @param email 用户邮箱
     * @param password 用户密码
     * @return String 生成的JWT令牌
     * @throws RuntimeException 当用户不存在或密码错误时抛出
     */
    public String authenticate(String email, String password) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        
        if (userOpt.isEmpty()) {
            throw new RuntimeException("用户不存在");
        }

        User user = userOpt.get();
        
        // 检查密码
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new RuntimeException("密码错误");
        }

        // 生成JWT token
        return jwtUtil.generateToken(email);
    }

    /**
     * 根据邮箱获取用户信息
     * @param email 用户邮箱
     * @return User 用户实体对象
     * @throws RuntimeException 当用户不存在时抛出
     */
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    /**
     * 用户注册方法，创建新用户并加密存储密码
     * @param name 用户姓名
     * @param email 用户邮箱
     * @param password 用户密码（明文）
     * @return User 新创建的用户实体对象
     * @throws RuntimeException 当邮箱已被注册或输入验证失败时抛出
     */
    public User register(String name, String email, String password) {
        // 检查邮箱是否已存在
        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("邮箱已被注册");
        }

        // 验证输入
        if (name == null || name.trim().isEmpty()) {
            throw new RuntimeException("姓名不能为空");
        }
        
        if (email == null || email.trim().isEmpty()) {
            throw new RuntimeException("邮箱不能为空");
        }
        
        if (password == null || password.length() < 6) {
            throw new RuntimeException("密码长度至少6位");
        }

        // 创建新用户
        User user = new User();
        user.setName(name.trim());
        user.setEmail(email.trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(password));
        
        return userRepository.save(user);
    }
}