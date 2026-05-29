package com.fycs.smartrecruit.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fycs.smartrecruit.common.ResultDTO;
import com.fycs.smartrecruit.dto.LoginReqDTO;
import com.fycs.smartrecruit.entity.SysUser;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import com.fycs.smartrecruit.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/sys/user")
public class SysUserController {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @PostMapping("/login")
    public ResultDTO<String> login(@RequestBody LoginReqDTO req) {
        // 1. 去数据库里根据用户名找人
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername, req.getUsername());
        SysUser user = sysUserMapper.selectOne(queryWrapper);

        // 【新增打印代码】让你在 IDEA 控制台清楚看到查出了什么数据
        System.out.println("===============================");
        System.out.println("前端传来的密码: " + req.getPassword());
        System.out.println("数据库查到的用户: " + user);
        System.out.println("===============================");

        // 2. 【修复空指针陷阱】把不为空的 req 放在前面调用 equals
        if (user == null || req.getPassword() == null || !req.getPassword().equals(user.getPasswordHash())) {
            return ResultDTO.error("用户名或密码错误");
        }

        // 3. 账号密码全对，签发 Token
        String token = JwtUtil.generateToken(user.getId());

        // 4. 将 Token 存入 Redis，设置 24 小时过期时间
        redisTemplate.opsForValue().set("login_token:" + user.getId(), token, 24, java.util.concurrent.TimeUnit.HOURS);

        return ResultDTO.success(token);
    }

    /**
     * 一个需要 Token 才能访问的保密接口（测试拦截器用）
     */
    @GetMapping("/info")
    public ResultDTO<SysUser> getUserInfo(@RequestAttribute("currentUserId") Long currentUserId) {
        // 这里的 currentUserId 是在 AuthInterceptor 拦截器里解析 Token 后塞进来的
        SysUser user = sysUserMapper.selectById(currentUserId);
        return ResultDTO.success(user);
    }
    @GetMapping("/test")
    public ResultDTO<SysUser> testDB() {
        // 去数据库查询 ID 为 1 的用户
        SysUser user = sysUserMapper.selectById(1L);
        return ResultDTO.success(user);
    }

    @GetMapping("/error")
    public ResultDTO<Void> testError() {
        // 人为制造一个运行时异常，测试 GlobalExceptionHandler 是否能拦住并返回标准 JSON
        int a = 1 / 0;
        return ResultDTO.success();
    }
}