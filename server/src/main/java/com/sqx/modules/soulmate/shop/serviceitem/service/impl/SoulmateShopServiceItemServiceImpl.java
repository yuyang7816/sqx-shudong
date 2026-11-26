package com.sqx.modules.soulmate.shop.serviceitem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.exception.SoulmateBizException;
import com.sqx.modules.soulmate.shop.serviceitem.dto.CreateShopServiceRequest;
import com.sqx.modules.soulmate.shop.serviceitem.dto.UpdateShopServiceRequest;
import com.sqx.modules.soulmate.shop.serviceitem.service.SoulmateShopServiceItemService;
import com.sqx.modules.soulmate.shop.serviceitem.vo.ShopServiceVO;
import com.sqx.modules.taking.dao.OrderTakingDao;
import com.sqx.modules.taking.entity.OrderTaking;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class SoulmateShopServiceItemServiceImpl implements SoulmateShopServiceItemService {

    private static final Set<String> DURATION_OPTIONS = new HashSet<>(Arrays.asList(
            "30分钟", "1小时", "2小时", "全天", "包周"));

    @Autowired
    private OrderTakingDao orderTakingDao;

    @Override
    public List<ShopServiceVO> listServices(SoulmateStaffProfileEntity profile) {
        List<OrderTaking> list = orderTakingDao.selectList(new QueryWrapper<OrderTaking>()
                .eq("user_id", profile.getUserId())
                .and(w -> w.isNull("isdelete").or().eq("isdelete", 0))
                .orderByDesc("id"));
        List<ShopServiceVO> result = new ArrayList<>();
        for (OrderTaking item : list) {
            result.add(toVo(item));
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShopServiceVO createService(SoulmateStaffProfileEntity profile, CreateShopServiceRequest request) {
        validateCreate(request);
        String name = request.getName().trim();
        ensureNameUnique(profile.getUserId(), name, null);

        OrderTaking entity = new OrderTaking();
        entity.setUserId(profile.getUserId());
        entity.setLabel(name);
        entity.setDetails(name);
        entity.setMoney(BigDecimal.valueOf(request.getPrice()).setScale(2, BigDecimal.ROUND_HALF_UP));
        entity.setOldMoney(entity.getMoney());
        entity.setUnit(request.getDuration().trim());
        entity.setEnabled(Boolean.FALSE.equals(request.getEnabled()) ? 0 : 1);
        entity.setStatus(0);
        entity.setIsdelete(0L);
        entity.setClassify(1);
        entity.setCreateTime(now());
        entity.setUpdateTime(now());
        orderTakingDao.insert(entity);
        return toVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShopServiceVO updateService(SoulmateStaffProfileEntity profile, String serviceId, UpdateShopServiceRequest request) {
        OrderTaking entity = requireOwnedService(profile, serviceId);
        if (request == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请求体不能为空");
        }
        if (StringUtils.isNotBlank(request.getName())) {
            String name = request.getName().trim();
            ensureNameUnique(profile.getUserId(), name, entity.getId());
            entity.setLabel(name);
            entity.setDetails(name);
        }
        if (request.getPrice() != null) {
            if (request.getPrice() <= 0) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "价格必须大于 0");
            }
            entity.setMoney(BigDecimal.valueOf(request.getPrice()).setScale(2, BigDecimal.ROUND_HALF_UP));
            entity.setOldMoney(entity.getMoney());
        }
        if (StringUtils.isNotBlank(request.getDuration())) {
            String duration = request.getDuration().trim();
            if (!DURATION_OPTIONS.contains(duration)) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "时长不在可选范围");
            }
            entity.setUnit(duration);
        }
        if (request.getEnabled() != null) {
            entity.setEnabled(Boolean.TRUE.equals(request.getEnabled()) ? 1 : 0);
        }
        entity.setUpdateTime(now());
        orderTakingDao.updateById(entity);
        return toVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteService(SoulmateStaffProfileEntity profile, String serviceId) {
        OrderTaking entity = requireOwnedService(profile, serviceId);
        entity.setIsdelete(1L);
        entity.setUpdateTime(now());
        orderTakingDao.updateById(entity);
    }

    private OrderTaking requireOwnedService(SoulmateStaffProfileEntity profile, String serviceId) {
        Long id = parseServiceId(serviceId);
        OrderTaking entity = orderTakingDao.selectById(id);
        if (entity == null || !profile.getUserId().equals(entity.getUserId())
                || (entity.getIsdelete() != null && entity.getIsdelete() == 1L)) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "服务项目不存在");
        }
        return entity;
    }

    private void validateCreate(CreateShopServiceRequest request) {
        if (request == null || StringUtils.isBlank(request.getName())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "服务名称不能为空");
        }
        if (request.getName().trim().length() > 20) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "服务名称不能超过 20 字");
        }
        if (request.getPrice() == null || request.getPrice() <= 0) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "价格必须大于 0");
        }
        if (StringUtils.isBlank(request.getDuration()) || !DURATION_OPTIONS.contains(request.getDuration().trim())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "时长不在可选范围");
        }
    }

    private void ensureNameUnique(Long userId, String name, Long excludeId) {
        QueryWrapper<OrderTaking> wrapper = new QueryWrapper<OrderTaking>()
                .eq("user_id", userId)
                .eq("label", name)
                .and(w -> w.isNull("isdelete").or().eq("isdelete", 0));
        if (excludeId != null) {
            wrapper.ne("id", excludeId);
        }
        Integer count = orderTakingDao.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "该项目已存在");
        }
    }

    private Long parseServiceId(String serviceId) {
        if (StringUtils.isBlank(serviceId)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "服务项目 ID 不能为空");
        }
        String raw = serviceId.trim();
        if (raw.startsWith("svc")) {
            raw = raw.substring(3);
        }
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException e) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "服务项目 ID 格式不正确");
        }
    }

    private ShopServiceVO toVo(OrderTaking entity) {
        ShopServiceVO vo = new ShopServiceVO();
        vo.setId("svc" + entity.getId());
        vo.setName(StringUtils.defaultIfBlank(entity.getLabel(), entity.getDetails()));
        vo.setPrice(entity.getMoney() != null ? entity.getMoney().doubleValue() : 0D);
        vo.setDuration(StringUtils.defaultIfBlank(entity.getUnit(),
                entity.getSec() != null ? entity.getSec() + "分钟" : ""));
        vo.setEnabled(entity.getEnabled() == null || entity.getEnabled() == 1);
        return vo;
    }

    private String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
    }
}
