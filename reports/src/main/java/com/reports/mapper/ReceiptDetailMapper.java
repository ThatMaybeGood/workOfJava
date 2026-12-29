package com.reports.mapper;

import com.reports.dto.response.cash.ReceiptDetailItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 收据量明细 Mapper(报表库中间表)
 */
@Mapper
public interface ReceiptDetailMapper {

    /** 按日期/月+操作员汇总挂号量与收据/退费张数 */
    List<ReceiptDetailItem> queryStats(@Param("startDate") Date startDate, @Param("endDate") Date endDate,
                                       @Param("timeDimension") String timeDimension,
                                       @Param("operatorNo") String operatorNo);

    /** 查询范围内出现过的操作员及姓名标签 */
    List<ReceiptDetailItem> queryOperators(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
}
