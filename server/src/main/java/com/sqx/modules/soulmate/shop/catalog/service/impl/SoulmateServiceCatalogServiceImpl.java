package com.sqx.modules.soulmate.shop.catalog.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.exception.SoulmateBizException;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.shop.catalog.dao.SoulmateServiceCatalogDao;
import com.sqx.modules.soulmate.shop.catalog.dao.SoulmateStaffServiceDao;
import com.sqx.modules.soulmate.shop.catalog.dto.SaveServiceCatalogRequest;
import com.sqx.modules.soulmate.shop.catalog.entity.SoulmateServiceCatalogEntity;
import com.sqx.modules.soulmate.shop.catalog.entity.SoulmateStaffServiceEntity;
import com.sqx.modules.soulmate.shop.catalog.service.SoulmateServiceCatalogService;
import com.sqx.modules.soulmate.shop.catalog.vo.ServiceCatalogVO;
import com.sqx.modules.soulmate.shop.catalog.vo.ServicePriceItemVO;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SoulmateServiceCatalogServiceImpl implements SoulmateServiceCatalogService {

    @Autowired
    private SoulmateServiceCatalogDao catalogDao;
    @Autowired
    private SoulmateStaffServiceDao staffServiceDao;

    @Override
    public PageVo<ServiceCatalogVO> listAdmin(int page, int limit, String name, String status) {
        int safePage = page < 1 ? 1 : page;
        int safeLimit = limit < 1 ? 10 : Math.min(limit, 100);
        QueryWrapper<SoulmateServiceCatalogEntity> wrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(name)) {
            wrapper.like("name", name.trim());
        }
        if (StringUtils.isNotBlank(status)) {
            wrapper.eq("status", status.trim());
        }
        wrapper.orderByAsc("sort").orderByAsc("id");
        IPage<SoulmateServiceCatalogEntity> result = catalogDao.selectPage(new Page<>(safePage, safeLimit), wrapper);
        PageVo<ServiceCatalogVO> pageVo = new PageVo<>();
        pageVo.setPage(safePage);
        pageVo.setLimit(safeLimit);
        pageVo.setTotal(result.getTotal());
        List<ServiceCatalogVO> list = new ArrayList<>();
        for (SoulmateServiceCatalogEntity entity : result.getRecords()) {
            list.add(toVo(entity, null));
        }
        pageVo.setList(list);
        return pageVo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ServiceCatalogVO create(SaveServiceCatalogRequest request) {
        validateSave(request, true);
        String key = request.getServiceKey().trim();
        Integer exist = catalogDao.selectCount(new QueryWrapper<SoulmateServiceCatalogEntity>().eq("service_key", key));
        if (exist != null && exist > 0) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "服务 key 已存在：" + key);
        }
        Date now = new Date();
        SoulmateServiceCatalogEntity entity = new SoulmateServiceCatalogEntity();
        entity.setServiceKey(key);
        entity.setName(request.getName().trim());
        entity.setIconUrl(StringUtils.defaultString(request.getIconUrl()).trim());
        entity.setPricesJson(JSON.toJSONString(sanitizePrices(request.getPrices())));
        entity.setSort(request.getSort() != null ? request.getSort() : 0);
        entity.setStatus(StringUtils.defaultIfBlank(request.getStatus(), "active").trim());
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        catalogDao.insert(entity);
        return toVo(entity, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ServiceCatalogVO update(Long id, SaveServiceCatalogRequest request) {
        if (request == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请求体不能为空");
        }
        SoulmateServiceCatalogEntity entity = requireCatalog(id);
        if (StringUtils.isNotBlank(request.getName())) {
            if (request.getName().trim().length() > 20) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "服务名称不能超过 20 字");
            }
            entity.setName(request.getName().trim());
        }
        if (request.getIconUrl() != null) {
            entity.setIconUrl(request.getIconUrl().trim());
        }
        if (request.getPrices() != null) {
            entity.setPricesJson(JSON.toJSONString(sanitizePrices(request.getPrices())));
        }
        if (request.getSort() != null) {
            entity.setSort(request.getSort());
        }
        if (StringUtils.isNotBlank(request.getStatus())) {
            String st = request.getStatus().trim();
            if (!"active".equals(st) && !"inactive".equals(st)) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "状态仅支持 active/inactive");
            }
            entity.setStatus(st);
        }
        entity.setUpdatedAt(new Date());
        catalogDao.updateById(entity);
        return toVo(entity, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        SoulmateServiceCatalogEntity entity = requireCatalog(id);
        entity.setStatus("inactive");
        entity.setUpdatedAt(new Date());
        catalogDao.updateById(entity);
    }

    @Override
    public List<ServiceCatalogVO> listForStaff(SoulmateStaffProfileEntity profile) {
        List<SoulmateServiceCatalogEntity> catalogs = catalogDao.selectList(new QueryWrapper<SoulmateServiceCatalogEntity>()
                .eq("status", "active")
                .orderByAsc("sort")
                .orderByAsc("id"));
        Map<Long, Boolean> enabledMap = loadEnabledMap(profile.getStaffNo());
        List<ServiceCatalogVO> list = new ArrayList<>();
        for (SoulmateServiceCatalogEntity entity : catalogs) {
            Boolean enabled = enabledMap.get(entity.getId());
            // 无开关记录时默认开启
            list.add(toVo(entity, enabled == null || enabled));
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ServiceCatalogVO toggleForStaff(SoulmateStaffProfileEntity profile, Long serviceId, Boolean enabled) {
        if (enabled == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "enabled 不能为空");
        }
        SoulmateServiceCatalogEntity catalog = requireCatalog(serviceId);
        if (!"active".equals(catalog.getStatus())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "该服务已停用，无法开启");
        }
        SoulmateStaffServiceEntity row = staffServiceDao.selectOne(new QueryWrapper<SoulmateStaffServiceEntity>()
                .eq("staff_no", profile.getStaffNo())
                .eq("service_id", serviceId)
                .last("LIMIT 1"));
        Date now = new Date();
        if (row == null) {
            row = new SoulmateStaffServiceEntity();
            row.setStaffNo(profile.getStaffNo());
            row.setServiceId(serviceId);
            row.setEnabled(Boolean.TRUE.equals(enabled) ? 1 : 0);
            row.setUpdatedAt(now);
            staffServiceDao.insert(row);
        } else {
            row.setEnabled(Boolean.TRUE.equals(enabled) ? 1 : 0);
            row.setUpdatedAt(now);
            staffServiceDao.updateById(row);
        }
        return toVo(catalog, Boolean.TRUE.equals(enabled));
    }

    @Override
    public List<ServiceCatalogVO> listPublic(String staffNo) {
        List<SoulmateServiceCatalogEntity> catalogs = catalogDao.selectList(new QueryWrapper<SoulmateServiceCatalogEntity>()
                .eq("status", "active")
                .orderByAsc("sort")
                .orderByAsc("id"));
        if (StringUtils.isBlank(staffNo)) {
            List<ServiceCatalogVO> all = new ArrayList<>();
            for (SoulmateServiceCatalogEntity entity : catalogs) {
                all.add(toVo(entity, true));
            }
            return all;
        }
        Map<Long, Boolean> enabledMap = loadEnabledMap(staffNo.trim());
        List<ServiceCatalogVO> list = new ArrayList<>();
        for (SoulmateServiceCatalogEntity entity : catalogs) {
            Boolean enabled = enabledMap.get(entity.getId());
            boolean on = enabled == null || enabled;
            if (on) {
                list.add(toVo(entity, true));
            }
        }
        return list;
    }

    private Map<Long, Boolean> loadEnabledMap(String staffNo) {
        if (StringUtils.isBlank(staffNo)) {
            return Collections.emptyMap();
        }
        List<SoulmateStaffServiceEntity> rows = staffServiceDao.selectList(new QueryWrapper<SoulmateStaffServiceEntity>()
                .eq("staff_no", staffNo));
        Map<Long, Boolean> map = new HashMap<>();
        if (rows != null) {
            for (SoulmateStaffServiceEntity row : rows) {
                map.put(row.getServiceId(), row.getEnabled() != null && row.getEnabled() == 1);
            }
        }
        return map;
    }

    private SoulmateServiceCatalogEntity requireCatalog(Long id) {
        if (id == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "服务 ID 不能为空");
        }
        SoulmateServiceCatalogEntity entity = catalogDao.selectById(id);
        if (entity == null) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "服务不存在");
        }
        return entity;
    }

    private void validateSave(SaveServiceCatalogRequest request, boolean create) {
        if (request == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请求体不能为空");
        }
        if (create) {
            if (StringUtils.isBlank(request.getServiceKey())) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "服务 key 不能为空");
            }
            if (!request.getServiceKey().trim().matches("^[a-zA-Z][a-zA-Z0-9_]{0,31}$")) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "服务 key 仅支持字母开头的字母数字下划线");
            }
        }
        if (StringUtils.isBlank(request.getName())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "服务名称不能为空");
        }
        if (request.getName().trim().length() > 20) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "服务名称不能超过 20 字");
        }
        if (request.getPrices() == null || request.getPrices().isEmpty()) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请至少配置一档时长价格");
        }
        sanitizePrices(request.getPrices());
        if (StringUtils.isNotBlank(request.getStatus())) {
            String st = request.getStatus().trim();
            if (!"active".equals(st) && !"inactive".equals(st)) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "状态仅支持 active/inactive");
            }
        }
    }

    private List<ServicePriceItemVO> sanitizePrices(List<ServicePriceItemVO> prices) {
        if (prices == null || prices.isEmpty()) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请至少配置一档时长价格");
        }
        Map<String, ServicePriceItemVO> map = new LinkedHashMap<>();
        for (ServicePriceItemVO item : prices) {
            if (item == null || StringUtils.isBlank(item.getDuration())) {
                continue;
            }
            String duration = item.getDuration().trim();
            if (duration.length() > 20) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "时长文案不能超过 20 字");
            }
            if (item.getPrice() == null || item.getPrice() <= 0) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, duration + " 价格必须大于 0");
            }
            ServicePriceItemVO vo = new ServicePriceItemVO();
            vo.setDuration(duration);
            vo.setPrice(Math.round(item.getPrice() * 100.0) / 100.0);
            map.put(duration, vo);
        }
        if (map.isEmpty()) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请至少配置一档时长价格");
        }
        return new ArrayList<>(map.values());
    }

    private List<ServicePriceItemVO> parsePrices(String json) {
        if (StringUtils.isBlank(json)) {
            return Collections.emptyList();
        }
        try {
            List<ServicePriceItemVO> list = JSON.parseArray(json, ServicePriceItemVO.class);
            return list != null ? list : Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private ServiceCatalogVO toVo(SoulmateServiceCatalogEntity entity, Boolean enabled) {
        ServiceCatalogVO vo = new ServiceCatalogVO();
        vo.setId(entity.getId());
        vo.setServiceKey(entity.getServiceKey());
        vo.setName(entity.getName());
        vo.setIconUrl(StringUtils.defaultString(entity.getIconUrl()));
        List<ServicePriceItemVO> prices = parsePrices(entity.getPricesJson());
        vo.setPrices(prices);
        double start = 0;
        for (ServicePriceItemVO p : prices) {
            if (p.getPrice() == null) continue;
            if (start <= 0 || p.getPrice() < start) {
                start = p.getPrice();
            }
        }
        vo.setStartPrice(start);
        vo.setSort(entity.getSort() != null ? entity.getSort() : 0);
        vo.setStatus(entity.getStatus());
        vo.setEnabled(enabled);
        vo.setUpdatedAt(formatDate(entity.getUpdatedAt()));
        return vo;
    }

    private String formatDate(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date);
    }
}
