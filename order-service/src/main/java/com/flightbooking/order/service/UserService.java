package com.flightbooking.order.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.flightbooking.common.dto.RegisterDTO;
import com.flightbooking.common.entity.User;
import com.flightbooking.common.exception.BusinessException;
import com.flightbooking.common.util.MD5Util;
import com.flightbooking.order.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 用户服务类
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Slf4j
@Service
public class UserService extends ServiceImpl<UserMapper, User> {

    /**
     * 用户登录
     *
     * @param username 用户名
     * @param password 密码
     * @return 用户信息
     */
    public User login(String username, String password) {
        // 查询用户
        User user = baseMapper.selectByUsername(username);
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        // 验证密码
        if (!MD5Util.verify(password, user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() != 1) {
            throw new BusinessException("用户已被禁用");
        }

        log.info("用户登录成功：{}", username);
        return user;
    }

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    public User getByUsername(String username) {
        return baseMapper.selectByUsername(username);
    }

    /**
     * 用户注册
     *
     * @param registerDTO 注册信息
     * @return 注册成功的用户信息
     */
    public User register(RegisterDTO registerDTO) {
        // 检查用户名是否已存在
        User existUser = baseMapper.selectByUsername(registerDTO.getUsername());
        if (existUser != null) {
            throw new BusinessException("用户名已存在");
        }

        // 检查用户名长度
        String username = registerDTO.getUsername();
        if (username == null || username.length() < 3 || username.length() > 20) {
            throw new BusinessException("用户名长度必须为3-20个字符");
        }

        // 验证密码复杂度
        validatePassword(registerDTO.getPassword());

        // 检查密码和确认密码是否一致
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }

        // 创建新用户
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(MD5Util.encrypt(registerDTO.getPassword()));
        user.setRealName(registerDTO.getRealName());
        user.setPhone(registerDTO.getPhone());
        user.setEmail(registerDTO.getEmail());
        user.setStatus(1);
        user.setRole("user");
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        // 保存用户
        baseMapper.insert(user);

        log.info("用户注册成功：{}", registerDTO.getUsername());
        return user;
    }

    /**
     * 验证密码复杂度
     * 要求：6-18个字符，包含大小写字母、数字或特殊符号中的至少两种
     *
     * @param password 密码
     */
    private void validatePassword(String password) {
        if (password == null || password.length() < 6 || password.length() > 18) {
            throw new BusinessException("密码长度必须为6-18个字符");
        }

        // 统计字符类型数量
        int typeCount = 0;
        if (password.matches(".*[a-z].*")) { // 小写字母
            typeCount++;
        }
        if (password.matches(".*[A-Z].*")) { // 大写字母
            typeCount++;
        }
        if (password.matches(".*\\d.*")) { // 数字
            typeCount++;
        }
        if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) { // 特殊符号
            typeCount++;
        }

        if (typeCount < 2) {
            throw new BusinessException("密码必须包含大小写字母、数字或特殊符号中的至少两种");
        }
    }
}
