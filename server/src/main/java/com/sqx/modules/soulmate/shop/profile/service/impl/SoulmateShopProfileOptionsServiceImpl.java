package com.sqx.modules.soulmate.shop.profile.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.modules.soulmate.common.exception.SoulmateBizException;
import com.sqx.modules.soulmate.shop.profile.dto.ShopProfileOptionRequest;
import com.sqx.modules.soulmate.shop.profile.service.SoulmateShopProfileOptionsService;
import com.sqx.modules.soulmate.shop.profile.vo.ShopProfileOptionItemVO;
import com.sqx.modules.soulmate.shop.profile.vo.ShopProfileOptionsVO;
import com.sqx.modules.sys.entity.SysDictEntity;
import com.sqx.modules.sys.service.SysDictService;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SoulmateShopProfileOptionsServiceImpl implements SoulmateShopProfileOptionsService {

    private static final Set<String> ALLOWED_TYPES = new HashSet<>(Arrays.asList(
            TYPE_TAG, TYPE_REGION, TYPE_HOROSCOPE));

    private static final List<String> FALLBACK_TAGS = Arrays.asList(
            "治愈音", "温柔声", "游戏陪玩", "连麦聊天", "情感树洞", "深度聊天");
    private static final List<String> FALLBACK_REGIONS = Arrays.asList(
            "上海", "北京", "广州", "深圳", "杭州", "成都");
    private static final List<String> FALLBACK_HOROSCOPES = Arrays.asList(
            "白羊座", "金牛座", "双子座", "巨蟹座", "狮子座", "处女座",
            "天秤座", "天蝎座", "射手座", "摩羯座", "水瓶座", "双鱼座");

    @Autowired
    private SysDictService sysDictService;

    @Override
    public ShopProfileOptionsVO getOptions() {
        ShopProfileOptionsVO vo = new ShopProfileOptionsVO();
        vo.setTags(valuesOrFallback(TYPE_TAG, FALLBACK_TAGS));
        vo.setRegions(valuesOrFallback(TYPE_REGION, FALLBACK_REGIONS));
        vo.setHoroscopes(valuesOrFallback(TYPE_HOROSCOPE, FALLBACK_HOROSCOPES));
        return vo;
    }

    @Override
    public List<ShopProfileOptionItemVO> listByType(String type) {
        String dictType = requireType(type);
        return listEntities(dictType).stream().map(this::toItem).collect(Collectors.toList());
    }

    @Override
    public ShopProfileOptionItemVO save(ShopProfileOptionRequest request) {
        if (request == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请求体不能为空");
        }
        String type = requireType(request.getType());
        String value = StringUtils.trimToEmpty(request.getValue());
        if (StringUtils.isBlank(value)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "选项文案不能为空");
        }
        if (value.length() > 20) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "选项文案不能超过 20 字");
        }
        SysDictEntity exists = sysDictService.getOne(new QueryWrapper<SysDictEntity>()
                .eq("type", type)
                .eq("code", value)
                .last("LIMIT 1"));
        if (exists != null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "该选项已存在");
        }
        SysDictEntity entity = new SysDictEntity();
        entity.setName(typeName(type));
        entity.setType(type);
        entity.setCode(value);
        entity.setValue(value);
        entity.setOrderNum(request.getOrderNum() != null ? request.getOrderNum() : nextOrder(type));
        entity.setRemark("店员资料选项");
        entity.setDelFlag(0);
        sysDictService.save(entity);
        return toItem(entity);
    }

    @Override
    public void delete(Long id) {
        if (id == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "id 不能为空");
        }
        SysDictEntity entity = sysDictService.getById(id);
        if (entity == null || !ALLOWED_TYPES.contains(entity.getType())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "选项不存在");
        }
        sysDictService.removeById(id);
    }

    @Override
    public Set<String> optionValues(String type) {
        return new LinkedHashSet<>(valuesOrFallback(requireType(type), fallbackFor(type)));
    }

    private List<String> valuesOrFallback(String type, List<String> fallback) {
        List<String> values = listEntities(type).stream()
                .map(SysDictEntity::getValue)
                .filter(StringUtils::isNotBlank)
                .map(String::trim)
                .collect(Collectors.toList());
        if (values.isEmpty()) {
            return new ArrayList<>(fallback);
        }
        return values;
    }

    private List<SysDictEntity> listEntities(String type) {
        return sysDictService.list(new QueryWrapper<SysDictEntity>()
                .eq("type", type)
                .eq("del_flag", 0)
                .orderByAsc("order_num")
                .orderByAsc("id"));
    }

    private int nextOrder(String type) {
        SysDictEntity last = sysDictService.getOne(new QueryWrapper<SysDictEntity>()
                .eq("type", type)
                .orderByDesc("order_num")
                .last("LIMIT 1"));
        if (last == null || last.getOrderNum() == null) {
            return 1;
        }
        return last.getOrderNum() + 1;
    }

    private String requireType(String type) {
        String value = StringUtils.trimToEmpty(type);
        if (!ALLOWED_TYPES.contains(value)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST,
                    "类型仅支持 shop_tag / shop_region / shop_horoscope");
        }
        return value;
    }

    private List<String> fallbackFor(String type) {
        if (TYPE_TAG.equals(type)) {
            return FALLBACK_TAGS;
        }
        if (TYPE_REGION.equals(type)) {
            return FALLBACK_REGIONS;
        }
        return FALLBACK_HOROSCOPES;
    }

    private String typeName(String type) {
        if (TYPE_TAG.equals(type)) {
            return "店员个人标签";
        }
        if (TYPE_REGION.equals(type)) {
            return "店员地区";
        }
        return "店员星座";
    }

    private ShopProfileOptionItemVO toItem(SysDictEntity entity) {
        ShopProfileOptionItemVO vo = new ShopProfileOptionItemVO();
        vo.setId(entity.getId());
        vo.setType(entity.getType());
        vo.setValue(entity.getValue());
        vo.setOrderNum(entity.getOrderNum());
        return vo;
    }
}
