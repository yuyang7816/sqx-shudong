package com.sqx.modules.soulmate.staff.service;

import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.staff.dto.UpdateStaffAdminRequest;
import com.sqx.modules.soulmate.staff.vo.StaffAdminVO;

/**
 * 管理端店员资料服务
 */
public interface SoulmateAdminStaffService {

    PageVo<StaffAdminVO> list(int page, int limit, String staffNo, String displayName, String phone, String badge, String status);

    StaffAdminVO getByStaffNo(String staffNo);

    StaffAdminVO update(String staffNo, UpdateStaffAdminRequest request);

    /** 取消店员身份（status=inactive，不可再接单） */
    StaffAdminVO revoke(String staffNo);
}
