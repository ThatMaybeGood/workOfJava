package com.reports.dto.response.outpatient.diag;

import com.reports.dto.common.PageResult;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 门诊诊断分析 - 响应体
 */
@Data
public class OutpatientDiagAnalysisResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 概览卡片 */
    private DiagAnalysisOverview overview;

    /** 诊断名称下拉选项 */
    private List<String> diagNameOptions = new ArrayList<>();

    /** 柱状图数据(TOP N) */
    private List<DiagRankItem> topList = new ArrayList<>();

    /** 诊断汇总表格(分页) */
    private PageResult<DiagRankItem> table;

}
