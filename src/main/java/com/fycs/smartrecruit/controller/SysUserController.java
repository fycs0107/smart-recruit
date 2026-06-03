package com.fycs.smartrecruit.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fycs.smartrecruit.common.ApiErrorCode;
import com.fycs.smartrecruit.common.ResultDTO;
import com.fycs.smartrecruit.dto.LoginReqDTO;
import com.fycs.smartrecruit.entity.SysUser;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import com.fycs.smartrecruit.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
        if (req == null
                || req.getUsername() == null || req.getUsername().isBlank()
                || req.getPassword() == null || req.getPassword().isBlank()) {
            return ResultDTO.error(ApiErrorCode.BAD_REQUEST, "username and password are required.");
        }

        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername, req.getUsername());
        SysUser user = sysUserMapper.selectOne(queryWrapper);

        if (user == null || !req.getPassword().equals(user.getPasswordHash())) {
            return ResultDTO.error(ApiErrorCode.UNAUTHORIZED, "username or password is invalid.");
        }

        String token = JwtUtil.generateToken(user.getId());
        redisTemplate.opsForValue().set("login_token:" + user.getId(), token, 24, TimeUnit.HOURS);
        return ResultDTO.success(token);
    }

    @GetMapping("/info")
    public ResultDTO<SysUser> getUserInfo(@RequestAttribute("currentUserId") Long currentUserId) {
        SysUser user = sysUserMapper.selectById(currentUserId);
        return ResultDTO.success(user);
    }

    @GetMapping("/test")
    public ResultDTO<SysUser> testDB() {
        SysUser user = sysUserMapper.selectById(1L);
        return ResultDTO.success(user);
    }

    @GetMapping("/error")
    public ResultDTO<Void> testError() {
        int a = 1 / 0;
        return ResultDTO.success();
    }
}
