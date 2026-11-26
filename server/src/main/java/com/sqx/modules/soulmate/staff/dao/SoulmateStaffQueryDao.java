package com.sqx.modules.soulmate.staff.dao;

import com.sqx.modules.soulmate.staff.dto.StaffQueryRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SoulmateStaffQueryDao {

    List<StaffQueryRow> selectActiveStaffRows();

    StaffQueryRow selectByStaffNo(@Param("staffNo") String staffNo);

    List<StaffQueryRow> selectRankCandidates(@Param("gender") String gender);
}
