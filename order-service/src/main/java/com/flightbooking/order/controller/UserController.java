package com.flightbooking.order.controller;

import com.flightbooking.common.dto.LoginDTO;
import com.flightbooking.common.dto.RegisterDTO;
import com.flightbooking.common.entity.User;
import com.flightbooking.common.result.Result;
import com.flightbooking.order.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户管理控制器
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/user")
@Api(tags = "用户管理接口")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 用户登录
     *
     * @param loginDTO 登录信息
     * @param session  HTTP会话
     * @return 登录结果
     */
    @PostMapping("/login")
    @ApiOperation("用户登录")
    public Result<Map<String, Object>> login(@RequestBody @Validated LoginDTO loginDTO,
                                              HttpSession session) {
        User user = userService.login(loginDTO.getUsername(), loginDTO.getPassword());

        // 将用户信息存入Session
        session.setAttribute("user", user);

        // 返回用户信息（不含密码）
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("realName", user.getRealName());
        userInfo.put("role", user.getRole());

        return Result.success("登录成功", userInfo);
    }

    /**
     * 用户登出
     *
     * @param session HTTP会话
     * @return 登出结果
     */
    @PostMapping("/logout")
    @ApiOperation("用户登出")
    public Result<Void> logout(HttpSession session) {
        session.invalidate();
        return Result.successMessage("登出成功");
    }

    /**
     * 获取当前登录用户信息
     *
     * @param session HTTP会话
     * @return 用户信息
     */
    @GetMapping("/info")
    @ApiOperation("获取当前登录用户信息")
    public Result<Map<String, Object>> getUserInfo(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.unauthorized();
        }

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("realName", user.getRealName());
        userInfo.put("role", user.getRole());

        return Result.success(userInfo);
    }

    /**
     * 检查登录状态
     *
     * @param session HTTP会话
     * @return 检查结果
     */
    @GetMapping("/check")
    @ApiOperation("检查登录状态")
    public Result<Boolean> checkLogin(HttpSession session) {
        User user = (User) session.getAttribute("user");
        return Result.success(user != null);
    }

    /**
     * 用户注册
     *
     * @param registerDTO 注册信息
     * @param session     HTTP会话
     * @return 注册结果
     */
    @PostMapping("/register")
    @ApiOperation("用户注册")
    public Result<Map<String, Object>> register(@RequestBody @Validated RegisterDTO registerDTO,
                                                 HttpSession session) {
        User user = userService.register(registerDTO);

        // 将用户信息存入Session
        session.setAttribute("user", user);

        // 返回用户信息（不含密码）
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("realName", user.getRealName());
        userInfo.put("role", user.getRole());

        return Result.success("注册成功", userInfo);
    }
}
