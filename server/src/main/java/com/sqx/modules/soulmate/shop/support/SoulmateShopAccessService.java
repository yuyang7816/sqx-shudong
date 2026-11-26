package com.sqx.modules.soulmate.shop.support;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.modules.soulmate.auth.dao.SoulmateStaffProfileDao;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.exception.SoulmateBizException;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 店员权限与资料读取（供 /shop/** 复用）
 */
@Service
public class SoulmateShopAccessService {

    private static final String STAFF_STATUS_ACTIVE = "active";

    @Autowired
    private SoulmateStaffProfileDao staffProfileDao;

    public SoulmateStaffProfileEntity requireStaffProfile(Long userId) {
        SoulmateStaffProfileEntity profile = findActiveStaffProfile(userId);
        if (profile == null) {
            throw new SoulmateBizException(HttpStatus.SC_FORBIDDEN, "当前账号无店员接单权限");
        }
        return profile;
    }

    public SoulmateStaffProfileEntity findActiveStaffProfile(Long userId) {
        if (userId == null) {
            return null;
        }
        return staffProfileDao.selectOne(new QueryWrapper<SoulmateStaffProfileEntity>()
                .eq("user_id", userId)
                .eq("status", STAFF_STATUS_ACTIVE)
                .last("LIMIT 1"));
    }
}
