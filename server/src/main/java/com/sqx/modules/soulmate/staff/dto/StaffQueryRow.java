package com.sqx.modules.soulmate.staff.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 店员联表查询行
 */
@Data
public class StaffQueryRow {

    private String staffNo;
    private Long userId;
    private String displayName;
    private String avatar;
    private String signature;
    private String quote;
    private String tags;
    private String servicesJson;
    private String region;
    private String horoscope;
    private String badge;
    private String mediaJson;
    private Integer onlineStatus;
    /** 是否接单：用户端可见性以接单为准 */
    private Integer acceptOrder;
    private BigDecimal rankScore;
    private Integer userSex;
    private Integer userAge;
    private String userName;
}
