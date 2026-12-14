package com.reports.dto.response.outpatient.diag;

import lombok.Data;

import java.io.Serializable;

/**
 * 门诊诊断分析 - 概览卡片
 */
@Data
public class DiagAnalysisOverview implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 就诊人次 */
    private Long totalCount = 0L;

    /** 诊断种类数 */
    private Long distinctDiagCount = 0L;

}
