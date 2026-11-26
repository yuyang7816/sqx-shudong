package com.sqx.modules.soulmate.review.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.modules.soulmate.review.dto.ReviewQueryRow;
import com.sqx.modules.soulmate.review.dto.ReviewSummaryRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * Soulmate 评价查询（复用 taking_commnt）
 */
@Mapper
public interface SoulmateReviewDao {

    IPage<ReviewQueryRow> selectReviewPage(IPage<?> page, @Param("query") ReviewQueryParam query);

    ReviewSummaryRow selectSummary(@Param("query") ReviewQueryParam query);
}
