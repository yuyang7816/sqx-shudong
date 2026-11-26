package com.sqx.modules.soulmate.wallet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Soulmate 钱包幂等扣款日志
 */
@Data
@TableName("soulmate_wallet_deduct_log")
@ApiModel("Soulmate钱包扣款日志")
public class SoulmateWalletDeductLogEntity implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    @ApiModelProperty("用户ID")
    private Long userId;

    @TableField("biz_type")
    @ApiModelProperty("业务类型 consume/tip/confession/refund")
    private String bizType;

    @TableField("biz_id")
    @ApiModelProperty("业务幂等键")
    private String bizId;

    @ApiModelProperty("扣减金币数")
    private BigDecimal amount;

    @TableField("detail_id")
    @ApiModelProperty("关联流水ID")
    private Long detailId;

    @TableField("created_at")
    @ApiModelProperty("创建时间")
    private Date createdAt;
}
