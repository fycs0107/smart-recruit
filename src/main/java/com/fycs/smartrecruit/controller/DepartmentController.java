package com.fycs.smartrecruit.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fycs.smartrecruit.common.PermissionGuard;
import com.fycs.smartrecruit.common.ResultDTO;
import com.fycs.smartrecruit.dto.DepartmentSaveReqDTO;
import com.fycs.smartrecruit.entity.HrDepartment;
import com.fycs.smartrecruit.mapper.HrDepartmentMapper;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sys/department")
public class DepartmentController {

    @Autowired
    private HrDepartmentMapper hrDepartmentMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @PostMapping("/create")
    public ResultDTO<HrDepartment> create(@RequestBody DepartmentSaveReqDTO req,
                                          @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        if (req == null || StrUtil.isBlank(req.getName())) {
            return ResultDTO.error("Department name cannot be empty.");
        }

        HrDepartment department = new HrDepartment();
        department.setParentId(req.getParentId() == null ? 0L : req.getParentId());
        department.setName(req.getName().trim());
        department.setDeptName(req.getName().trim());
        department.setManagerUserId(req.getManagerUserId());
        department.setLeaderId(req.getManagerUserId());
        department.setSortNo(req.getSortNo() == null ? 0 : req.getSortNo());
        hrDepartmentMapper.insert(department);
        return ResultDTO.success(department);
    }

    @PostMapping("/update/{id}")
    public ResultDTO<HrDepartment> update(@PathVariable("id") Long id,
                                          @RequestBody DepartmentSaveReqDTO req,
                                          @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        HrDepartment department = hrDepartmentMapper.selectById(id);
        if (department == null) {
            return ResultDTO.error("Department not found.");
        }
        if (req == null || StrUtil.isBlank(req.getName())) {
            return ResultDTO.error("Department name cannot be empty.");
        }

        Long parentId = req.getParentId() == null ? 0L : req.getParentId();
        if (id.equals(parentId)) {
            return ResultDTO.error("Department parent cannot be itself.");
        }

        department.setParentId(parentId);
        department.setName(req.getName().trim());
        department.setDeptName(req.getName().trim());
        department.setManagerUserId(req.getManagerUserId());
        department.setLeaderId(req.getManagerUserId());
        department.setSortNo(req.getSortNo() == null ? 0 : req.getSortNo());
        hrDepartmentMapper.updateById(department);
        return ResultDTO.success(department);
    }

    @PostMapping("/delete/{id}")
    public ResultDTO<Void> delete(@PathVariable("id") Long id,
                                  @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        HrDepartment department = hrDepartmentMapper.selectById(id);
        if (department == null) {
            return ResultDTO.error("Department not found.");
        }

        LambdaQueryWrapper<HrDepartment> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(HrDepartment::getParentId, id);
        if (hrDepartmentMapper.selectCount(childWrapper) > 0) {
            return ResultDTO.error("Please delete child departments first.");
        }

        hrDepartmentMapper.deleteById(id);
        return ResultDTO.success();
    }

    @GetMapping("/list")
    public ResultDTO<List<HrDepartment>> list() {
        LambdaQueryWrapper<HrDepartment> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(HrDepartment::getParentId)
                .orderByAsc(HrDepartment::getSortNo)
                .orderByAsc(HrDepartment::getId);
        return ResultDTO.success(hrDepartmentMapper.selectList(wrapper));
    }

    @GetMapping("/tree")
    public ResultDTO<JSONArray> tree() {
        LambdaQueryWrapper<HrDepartment> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(HrDepartment::getParentId)
                .orderByAsc(HrDepartment::getSortNo)
                .orderByAsc(HrDepartment::getId);
        List<HrDepartment> departments = hrDepartmentMapper.selectList(wrapper);
        return ResultDTO.success(buildTree(departments, 0L));
    }

    private JSONArray buildTree(List<HrDepartment> departments, Long parentId) {
        JSONArray tree = new JSONArray();
        for (HrDepartment department : departments) {
            if (!parentId.equals(department.getParentId())) {
                continue;
            }

            JSONObject node = new JSONObject();
            node.set("id", department.getId());
            node.set("parentId", department.getParentId());
            node.set("name", department.getName());
            node.set("managerUserId", department.getManagerUserId());
            node.set("sortNo", department.getSortNo());
            node.set("children", buildTree(departments, department.getId()));
            tree.add(node);
        }
        return tree;
    }
}
