package com.sqx.modules.soulmate.stafflevel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.modules.soulmate.auth.dao.SoulmateStaffProfileDao;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.exception.SoulmateBizException;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.stafflevel.dao.SoulmateStaffLevelDao;
import com.sqx.modules.soulmate.stafflevel.dto.SaveStaffLevelRequest;
import com.sqx.modules.soulmate.stafflevel.entity.SoulmateStaffLevelEntity;
import com.sqx.modules.soulmate.stafflevel.service.SoulmateStaffLevelService;
import com.sqx.modules.soulmate.stafflevel.vo.StaffLevelVO;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class SoulmateStaffLevelServiceImpl implements SoulmateStaffLevelService {

    private static final String STATUS_ACTIVE = "active";
    private static final String STATUS_INACTIVE = "inactive";
    private static final BigDecimal DEFAULT_SHARE_RATE = new BigDecimal("70.00");
    private static final String DEFAULT_LEVEL_NAME = "金牌";
    private static final BigDecimal MIN_RATE = BigDecimal.ZERO;
    private static final BigDecimal MAX_RATE = new BigDecimal("100");

    @Autowired
    private SoulmateStaffLevelDao staffLevelDao;
    @Autowired
    private SoulmateStaffProfileDao staffProfileDao;

    @Override
    public PageVo<StaffLevelVO> listAdmin(int page, int limit, String name, String status) {
        int p = page > 0 ? page : 1;
        int l = limit > 0 ? limit : 10;
        QueryWrapper<SoulmateStaffLevelEntity> wrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(name)) {
            wrapper.like("name", name.trim());
        }
        if (StringUtils.isNotBlank(status)) {
            wrapper.eq("status", status.trim());
        }
        wrapper.orderByAsc("sort").orderByAsc("id");
        IPage<SoulmateStaffLevelEntity> result = staffLevelDao.selectPage(new Page<>(p, l), wrapper);
        PageVo<StaffLevelVO> vo = new PageVo<>();
        vo.setPage(p);
        vo.setLimit(l);
        vo.setTotal(result.getTotal());
        List<StaffLevelVO> rows = new ArrayList<>();
        for (SoulmateStaffLevelEntity entity : result.getRecords()) {
            rows.add(toVo(entity));
        }
        vo.setList(rows);
        return vo;
    }

    @Override
    public List<StaffLevelVO> listActiveOptions() {
        List<SoulmateStaffLevelEntity> list = staffLevelDao.selectList(new QueryWrapper<SoulmateStaffLevelEntity>()
                .eq("status", STATUS_ACTIVE)
                .orderByAsc("sort")
                .orderByAsc("id"));
        List<StaffLevelVO> rows = new ArrayList<>();
        if (list != null) {
            for (SoulmateStaffLevelEntity entity : list) {
                rows.add(toVo(entity));
            }
        }
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StaffLevelVO create(SaveStaffLevelRequest request) {
        validateRequest(request, null);
        SoulmateStaffLevelEntity entity = new SoulmateStaffLevelEntity();
        applyRequest(entity, request);
        Date now = new Date();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        staffLevelDao.insert(entity);
        return toVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StaffLevelVO update(Long id, SaveStaffLevelRequest request) {
        if (id == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "等级 ID 不能为空");
        }
        SoulmateStaffLevelEntity entity = staffLevelDao.selectById(id);
        if (entity == null) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "店员等级不存在");
        }
        validateRequest(request, id);
        String oldName = entity.getName();
        applyRequest(entity, request);
        entity.setUpdatedAt(new Date());
        staffLevelDao.updateById(entity);

        if (StringUtils.isNotBlank(oldName) && !oldName.equals(entity.getName())) {
            staffProfileDao.update(null, new UpdateWrapper<SoulmateStaffProfileEntity>()
                    .eq("badge", oldName)
                    .set("badge", entity.getName())
                    .set("updated_at", new Date()));
        }
        return toVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (id == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "等级 ID 不能为空");
        }
        SoulmateStaffLevelEntity entity = staffLevelDao.selectById(id);
        if (entity == null) {
            return;
        }
        Integer used = staffProfileDao.selectCount(new QueryWrapper<SoulmateStaffProfileEntity>()
                .eq("badge", entity.getName()));
        if (used != null && used > 0) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST,
                    "仍有 " + used + " 名店员使用该等级，请先调整后再删除");
        }
        staffLevelDao.deleteById(id);
    }

    @Override
    public boolean isActiveLevelName(String name) {
        if (StringUtils.isBlank(name)) {
            return false;
        }
        Integer count = staffLevelDao.selectCount(new QueryWrapper<SoulmateStaffLevelEntity>()
                .eq("name", name.trim())
                .eq("status", STATUS_ACTIVE));
        return count != null && count > 0;
    }

    @Override
    public BigDecimal resolveShareRate(String levelName) {
        SoulmateStaffLevelEntity level = findByName(levelName);
        if (level != null && level.getShareRate() != null
                && level.getShareRate().compareTo(MIN_RATE) >= 0
                && level.getShareRate().compareTo(MAX_RATE) <= 0) {
            return level.getShareRate();
        }
        return DEFAULT_SHARE_RATE;
    }

    @Override
    public SoulmateStaffLevelEntity findByName(String levelName) {
        if (StringUtils.isBlank(levelName)) {
            return null;
        }
        return staffLevelDao.selectOne(new QueryWrapper<SoulmateStaffLevelEntity>()
                .eq("name", levelName.trim())
                .last("LIMIT 1"));
    }

    @Override
    public BigDecimal calcStaffEarn(BigDecimal gross, BigDecimal shareRatePercent) {
        if (gross == null || gross.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal rate = shareRatePercent != null ? shareRatePercent : DEFAULT_SHARE_RATE;
        if (rate.compareTo(MIN_RATE) < 0) {
            rate = MIN_RATE;
        }
        if (rate.compareTo(MAX_RATE) > 0) {
            rate = MAX_RATE;
        }
        return gross.multiply(rate)
                .divide(MAX_RATE, 2, RoundingMode.DOWN);
    }

    @Override
    public String defaultLevelName() {
        SoulmateStaffLevelEntity gold = findByName(DEFAULT_LEVEL_NAME);
        if (gold != null && STATUS_ACTIVE.equals(gold.getStatus())) {
            return DEFAULT_LEVEL_NAME;
        }
        List<StaffLevelVO> options = listActiveOptions();
        if (!options.isEmpty() && StringUtils.isNotBlank(options.get(0).getName())) {
            return options.get(0).getName();
        }
        return DEFAULT_LEVEL_NAME;
    }

    private void validateRequest(SaveStaffLevelRequest request, Long excludeId) {
        if (request == null || StringUtils.isBlank(request.getName())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请输入等级名称");
        }
        String name = request.getName().trim();
        if (name.length() > 20) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "等级名称不能超过 20 字");
        }
        if (request.getShareRate() == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请配置店员收益比例");
        }
        BigDecimal rate = request.getShareRate();
        if (rate.compareTo(MIN_RATE) < 0 || rate.compareTo(MAX_RATE) > 0) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "收益比例需在 0～100 之间");
        }
        String status = StringUtils.defaultIfBlank(request.getStatus(), STATUS_ACTIVE).trim();
        if (!STATUS_ACTIVE.equals(status) && !STATUS_INACTIVE.equals(status)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "状态仅支持 active/inactive");
        }
        QueryWrapper<SoulmateStaffLevelEntity> dup = new QueryWrapper<SoulmateStaffLevelEntity>()
                .eq("name", name);
        if (excludeId != null) {
            dup.ne("id", excludeId);
        }
        Integer exists = staffLevelDao.selectCount(dup);
        if (exists != null && exists > 0) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "等级名称已存在：" + name);
        }
    }

    private void applyRequest(SoulmateStaffLevelEntity entity, SaveStaffLevelRequest request) {
        entity.setName(request.getName().trim());
        entity.setShareRate(request.getShareRate().setScale(2, RoundingMode.HALF_UP));
        entity.setSort(request.getSort() != null ? request.getSort() : 0);
        entity.setStatus(StringUtils.defaultIfBlank(request.getStatus(), STATUS_ACTIVE).trim());
    }

    private StaffLevelVO toVo(SoulmateStaffLevelEntity entity) {
        StaffLevelVO vo = new StaffLevelVO();
        vo.setId(entity.getId());
        vo.setName(entity.getName());
        vo.setShareRate(entity.getShareRate());
        vo.setSort(entity.getSort());
        vo.setStatus(entity.getStatus());
        if (entity.getUpdatedAt() != null) {
            vo.setUpdatedAt(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(entity.getUpdatedAt()));
        }
        return vo;
    }
}
