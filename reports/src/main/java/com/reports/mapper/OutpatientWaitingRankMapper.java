package com.reports.mapper;

import com.reports.dto.response.outpatient.waiting.WaitingRankItem;
import com.reports.dto.response.outpatient.waiting.WaitingRankOverview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.sql.Date;
import java.util.List;

/**
 * 候诊排行分析 Mapper
 */
@Mapper
public interface OutpatientWaitingRankMapper {

    /** 查询全院候诊概览 */
    WaitingRankOverview queryOverview(@Param("startDate") Date startDate,
                                      @Param("endDate") Date endDate);

    /** 按科室分组查询候诊排行 */
    List<WaitingRankItem> queryDeptRank(@Param("startDate") Date startDate,
                                        @Param("endDate") Date endDate,
                                        @Param("deptCode") String deptCode,
                                        @Param("deptName") String deptName,
                                        @Param("sortField") String sortField,
                                        @Param("sortDir") String sortDir);

}
