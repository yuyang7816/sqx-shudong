package com.sqx.modules.soulmate.staffapplication.service;

import com.sqx.modules.soulmate.application.dto.ApplicationAuditRequest;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.staffapplication.dto.CreateStaffApplicationRequest;
import com.sqx.modules.soulmate.staffapplication.vo.StaffApplicationAdminVO;
import com.sqx.modules.soulmate.staffapplication.vo.StaffApplicationVO;

public interface SoulmateStaffApplicationService {

    StaffApplicationVO submit(Long userId, CreateStaffApplicationRequest request);

    StaffApplicationVO getCurrent(Long userId);

    PageVo<StaffApplicationAdminVO> listAdminApplications(int page, int limit, String applyNo,
                                                          String nickname, String phone, String status);

    StaffApplicationAdminVO audit(String applyNo, ApplicationAuditRequest request);
}
