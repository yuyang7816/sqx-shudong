package com.sqx.modules.soulmate.tip.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.modules.soulmate.common.exception.SoulmateBizException;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.tip.dao.SoulmateTipAmountDao;
import com.sqx.modules.soulmate.tip.dto.SaveTipAmountRequest;
import com.sqx.modules.soulmate.tip.entity.SoulmateTipAmountEntity;
import com.sqx.modules.soulmate.tip.service.SoulmateTipAmountService;
import com.sqx.modules.soulmate.tip.vo.TipAmountVO;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SoulmateTipAmountServiceImpl implements SoulmateTipAmountService {

    private static final int STATUS_ACTIVE = 1;
    private static final int STATUS_OFF = 2;

    @Autowired
    private SoulmateTipAmountDao tipAmountDao;

    @Override
    public List<Integer> listActiveCoins() {
        List<SoulmateTipAmountEntity> list = tipAmountDao.selectList(new QueryWrapper<SoulmateTipAmountEntity>()
                .eq("status", STATUS_ACTIVE)
                .orderByAsc("sort")
                .orderByAsc("coins"));
        if (list == null || list.isEmpty()) {
            return defaultCoins();
        }
        return list.stream()
                .map(SoulmateTipAmountEntity::getCoins)
                .filter(c -> c != null && c > 0)
                .collect(Collectors.toList());
    }

    @Override
    public PageVo<TipAmountVO> listAdmin(int page, int limit, Integer status) {
        int p = page > 0 ? page : 1;
        int l = limit > 0 ? limit : 10;
        QueryWrapper<SoulmateTipAmountEntity> wrapper = new QueryWrapper<>();
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByAsc("sort").orderByAsc("id");
        IPage<SoulmateTipAmountEntity> result = tipAmountDao.selectPage(new Page<>(p, l), wrapper);
        PageVo<TipAmountVO> vo = new PageVo<>();
        vo.setPage(p);
        vo.setLimit(l);
        vo.setTotal(result.getTotal());
        List<TipAmountVO> rows = new ArrayList<>();
        for (SoulmateTipAmountEntity entity : result.getRecords()) {
            rows.add(toVo(entity));
        }
        vo.setList(rows);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TipAmountVO create(SaveTipAmountRequest request) {
        validateRequest(request);
        SoulmateTipAmountEntity entity = new SoulmateTipAmountEntity();
        applyRequest(entity, request);
        Date now = new Date();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        tipAmountDao.insert(entity);
        return toVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TipAmountVO update(Long id, SaveTipAmountRequest request) {
        if (id == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "档位 ID 不能为空");
        }
        SoulmateTipAmountEntity entity = tipAmountDao.selectById(id);
        if (entity == null) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "打赏金额档位不存在");
        }
        validateRequest(request);
        applyRequest(entity, request);
        entity.setUpdatedAt(new Date());
        tipAmountDao.updateById(entity);
        return toVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (id == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "档位 ID 不能为空");
        }
        tipAmountDao.deleteById(id);
    }

    @Override
    public boolean isAllowedAmount(int coins) {
        if (coins <= 0) {
            return false;
        }
        Integer count = tipAmountDao.selectCount(new QueryWrapper<SoulmateTipAmountEntity>()
                .eq("status", STATUS_ACTIVE));
        if (count == null || count == 0) {
            return true;
        }
        Integer match = tipAmountDao.selectCount(new QueryWrapper<SoulmateTipAmountEntity>()
                .eq("status", STATUS_ACTIVE)
                .eq("coins", coins));
        return match != null && match > 0;
    }

    private void validateRequest(SaveTipAmountRequest request) {
        if (request == null || request.getCoins() == null || request.getCoins() <= 0) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "打赏金币数必须大于 0");
        }
        int status = request.getStatus() != null ? request.getStatus() : STATUS_ACTIVE;
        if (status != STATUS_ACTIVE && status != STATUS_OFF) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "状态仅支持 1正常 / 2下架");
        }
    }

    private void applyRequest(SoulmateTipAmountEntity entity, SaveTipAmountRequest request) {
        entity.setCoins(request.getCoins());
        entity.setSort(request.getSort() != null ? request.getSort() : 0);
        entity.setStatus(request.getStatus() != null ? request.getStatus() : STATUS_ACTIVE);
    }

    private TipAmountVO toVo(SoulmateTipAmountEntity entity) {
        TipAmountVO vo = new TipAmountVO();
        vo.setId(entity.getId());
        vo.setCoins(entity.getCoins());
        vo.setSort(entity.getSort());
        vo.setStatus(entity.getStatus());
        return vo;
    }

    private List<Integer> defaultCoins() {
        List<Integer> list = new ArrayList<>();
        list.add(10);
        list.add(50);
        list.add(100);
        list.add(520);
        list.add(1314);
        list.add(9999);
        return list;
    }
}
