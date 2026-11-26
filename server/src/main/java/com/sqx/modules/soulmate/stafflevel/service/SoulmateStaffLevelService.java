package com.sqx.modules.soulmate.stafflevel.service;

import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.stafflevel.dto.SaveStaffLevelRequest;
import com.sqx.modules.soulmate.stafflevel.entity.SoulmateStaffLevelEntity;
import com.sqx.modules.soulmate.stafflevel.vo.StaffLevelVO;

import java.math.BigDecimal;
import java.util.List;

public interface SoulmateStaffLevelService {

    PageVo<StaffLevelVO> listAdmin(int page, int limit, String name, String status);

    List<StaffLevelVO> listActiveOptions();

    StaffLevelVO create(SaveStaffLevelRequest request);

    StaffLevelVO update(Long id, SaveStaffLevelRequest request);

    void delete(Long id);

    /** 是否存在启用中的等级名称 */
    boolean isActiveLevelName(String name);

    /** 按等级名解析店员收益比例（百分比），找不到则返回默认 70 */
    BigDecimal resolveShareRate(String levelName);

    /** 解析店员等级实体（含停用），找不到返回 null */
    SoulmateStaffLevelEntity findByName(String levelName);

    /** 按毛收入与店员分成比例（百分比）计算店员实得 */
    BigDecimal calcStaffEarn(BigDecimal gross, BigDecimal shareRatePercent);

    /** 默认启用等级名称（优先金牌） */
    String defaultLevelName();
}
