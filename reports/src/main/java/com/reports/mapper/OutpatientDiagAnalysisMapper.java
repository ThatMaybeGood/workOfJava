package com.reports.mapper;

import com.reports.dto.response.outpatient.diag.DiagAnalysisOverview;
import com.reports.dto.response.outpatient.diag.DiagRankItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.sql.Date;
import java.util.List;

/**
 * 门诊诊断分析 Mapper
 */
@Mapper
public interface OutpatientDiagAnalysisMapper {

    /** 查询概览卡片 */
    DiagAnalysisOverview queryOverview(@Param("startDate") Date startDate,
                                       @Param("endDate") Date endDate,
                                       @Param("diagName") String diagName);

    /** 查询日期范围内的诊断名称下拉选项 */
    List<String> queryDiagNameOptions(@Param("startDate") Date startDate,
                                      @Param("endDate") Date endDate);

    /** 查询周期内诊断人次TOP N(柱状图) */
    List<DiagRankItem> queryTopDiag(@Param("startDate") Date startDate,
                                    @Param("endDate") Date endDate,
                                    @Param("diagName") String diagName,
                                    @Param("topN") int topN);

    /** 按日期+诊断名称汇总诊断人次(表格) */
    List<DiagRankItem> queryDailyDiag(@Param("startDate") Date startDate,
                                      @Param("endDate") Date endDate,
                                      @Param("diagName") String diagName);

}
