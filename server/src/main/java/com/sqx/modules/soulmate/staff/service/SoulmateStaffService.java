package com.sqx.modules.soulmate.staff.service;

import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.staff.dto.StaffQueryParam;
import com.sqx.modules.soulmate.staff.vo.StaffAccessVO;
import com.sqx.modules.soulmate.staff.vo.StaffDetailVO;
import com.sqx.modules.soulmate.staff.vo.StaffListVO;
import com.sqx.modules.soulmate.staff.vo.StaffRankItemVO;

import java.util.List;

public interface SoulmateStaffService {

    PageVo<StaffListVO> listStaff(StaffQueryParam param, Long currentUserId);

    StaffDetailVO getStaffDetail(String staffId, Long currentUserId);

    List<StaffRankItemVO> rankStaff(String rankType);

    StaffAccessVO getStaffAccess(Long userId);
}
