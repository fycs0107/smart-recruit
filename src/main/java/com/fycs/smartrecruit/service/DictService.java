package com.fycs.smartrecruit.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fycs.smartrecruit.common.ApiErrorCode;
import com.fycs.smartrecruit.common.BizException;
import com.fycs.smartrecruit.dto.SysDictSaveReqDTO;
import com.fycs.smartrecruit.entity.SysDict;
import com.fycs.smartrecruit.mapper.SysDictMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class DictService {

    private static final String DICT_CACHE_PREFIX = "sys:dict:";
    private static final long DICT_CACHE_TTL_HOURS = 12L;

    @Autowired
    private SysDictMapper sysDictMapper;

    @Autowired
    private StringRedisTemplate redisTemplate;

    public List<SysDict> listByType(String dictType) {
        String type = normalizeType(dictType);
        String cacheKey = DICT_CACHE_PREFIX + type;
        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (StrUtil.isNotBlank(cached)) {
            return JSONUtil.toList(cached, SysDict.class);
        }

        List<SysDict> rows = loadByType(type);
        redisTemplate.opsForValue().set(cacheKey, JSONUtil.toJsonStr(rows), DICT_CACHE_TTL_HOURS, TimeUnit.HOURS);
        return rows;
    }

    @Transactional(rollbackFor = Exception.class)
    public SysDict create(SysDictSaveReqDTO req) {
        validateReq(req);
        ensureUnique(req.getDictType(), req.getDictCode(), null);
        SysDict row = new SysDict();
        row.setDictType(req.getDictType().trim());
        row.setDictCode(req.getDictCode().trim());
        row.setDictLabel(req.getDictLabel().trim());
        row.setSortNo(req.getSortNo() == null ? 0 : req.getSortNo());
        row.setEnabled(req.getEnabled() == null ? 1 : (req.getEnabled() == 1 ? 1 : 0));
        row.setRemark(StrUtil.blankToDefault(req.getRemark(), ""));
        sysDictMapper.insert(row);
        evict(row.getDictType());
        return row;
    }

    @Transactional(rollbackFor = Exception.class)
    public SysDict update(Long id, SysDictSaveReqDTO req) {
        validateReq(req);
        SysDict existing = sysDictMapper.selectById(id);
        if (existing == null) {
            throw notFound("Dictionary item not found.");
        }
        ensureUnique(req.getDictType(), req.getDictCode(), id);
        String oldType = existing.getDictType();

        existing.setDictType(req.getDictType().trim());
        existing.setDictCode(req.getDictCode().trim());
        existing.setDictLabel(req.getDictLabel().trim());
        existing.setSortNo(req.getSortNo() == null ? 0 : req.getSortNo());
        existing.setEnabled(req.getEnabled() == null ? 1 : (req.getEnabled() == 1 ? 1 : 0));
        existing.setRemark(StrUtil.blankToDefault(req.getRemark(), ""));
        sysDictMapper.updateById(existing);

        evict(oldType);
        if (!StrUtil.equals(oldType, existing.getDictType())) {
            evict(existing.getDictType());
        }
        return existing;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        SysDict existing = sysDictMapper.selectById(id);
        if (existing == null) {
            throw notFound("Dictionary item not found.");
        }
        sysDictMapper.deleteById(id);
        evict(existing.getDictType());
    }

    public List<SysDict> refreshCache(String dictType) {
        String type = normalizeType(dictType);
        List<SysDict> rows = loadByType(type);
        redisTemplate.opsForValue().set(DICT_CACHE_PREFIX + type, JSONUtil.toJsonStr(rows), DICT_CACHE_TTL_HOURS, TimeUnit.HOURS);
        return rows;
    }

    private List<SysDict> loadByType(String type) {
        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDict::getDictType, type)
                .eq(SysDict::getEnabled, 1)
                .orderByAsc(SysDict::getSortNo)
                .orderByAsc(SysDict::getId);
        return sysDictMapper.selectList(wrapper);
    }

    private void ensureUnique(String dictType, String dictCode, Long currentId) {
        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDict::getDictType, normalizeType(dictType))
                .eq(SysDict::getDictCode, normalizeCode(dictCode));
        if (currentId != null) {
            wrapper.ne(SysDict::getId, currentId);
        }
        if (sysDictMapper.selectCount(wrapper) > 0) {
            throw conflict("Duplicate dictionary item: dictType + dictCode already exists.");
        }
    }

    private void validateReq(SysDictSaveReqDTO req) {
        if (req == null || StrUtil.isBlank(req.getDictType()) || StrUtil.isBlank(req.getDictCode())
                || StrUtil.isBlank(req.getDictLabel())) {
            throw badRequest("dictType, dictCode and dictLabel are required.");
        }
    }

    private String normalizeType(String dictType) {
        if (StrUtil.isBlank(dictType)) {
            throw badRequest("dictType is required.");
        }
        return dictType.trim();
    }

    private String normalizeCode(String dictCode) {
        if (StrUtil.isBlank(dictCode)) {
            throw badRequest("dictCode is required.");
        }
        return dictCode.trim();
    }

    private void evict(String dictType) {
        if (StrUtil.isBlank(dictType)) {
            return;
        }
        redisTemplate.delete(DICT_CACHE_PREFIX + dictType.trim());
    }

    private BizException badRequest(String message) {
        return new BizException(ApiErrorCode.BAD_REQUEST, message);
    }

    private BizException notFound(String message) {
        return new BizException(ApiErrorCode.NOT_FOUND, message);
    }

    private BizException conflict(String message) {
        return new BizException(ApiErrorCode.CONFLICT, message);
    }
}
