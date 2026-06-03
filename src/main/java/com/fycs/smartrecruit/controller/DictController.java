package com.fycs.smartrecruit.controller;

import com.fycs.smartrecruit.common.PermissionGuard;
import com.fycs.smartrecruit.common.ResultDTO;
import com.fycs.smartrecruit.common.ApiErrorCode;
import com.fycs.smartrecruit.dto.SysDictSaveReqDTO;
import com.fycs.smartrecruit.entity.SysDict;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import com.fycs.smartrecruit.service.DictService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/sys/dict")
public class DictController {

    @Autowired
    private DictService dictService;

    @Autowired
    private SysUserMapper sysUserMapper;

    @GetMapping("/items")
    public ResultDTO<List<SysDict>> items(@RequestParam("dictType") String dictType,
                                          @RequestAttribute("currentUserId") Long currentUserId) {
        if (currentUserId == null) {
            return ResultDTO.error(ApiErrorCode.UNAUTHORIZED, "Unauthorized.");
        }
        return ResultDTO.success(dictService.listByType(dictType));
    }

    @PostMapping("/create")
    public ResultDTO<SysDict> create(@RequestBody SysDictSaveReqDTO req,
                                     @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        return ResultDTO.success(dictService.create(req));
    }

    @PostMapping("/update/{id}")
    public ResultDTO<SysDict> update(@PathVariable("id") Long id,
                                     @RequestBody SysDictSaveReqDTO req,
                                     @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        return ResultDTO.success(dictService.update(id, req));
    }

    @PostMapping("/delete/{id}")
    public ResultDTO<Void> delete(@PathVariable("id") Long id,
                                  @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        dictService.delete(id);
        return ResultDTO.success();
    }

    @PostMapping("/refresh/{dictType}")
    public ResultDTO<List<SysDict>> refresh(@PathVariable("dictType") String dictType,
                                            @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        return ResultDTO.success(dictService.refreshCache(dictType));
    }
}
