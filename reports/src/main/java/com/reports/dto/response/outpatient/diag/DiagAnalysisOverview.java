package com.reports.dto.response.outpatient.diag;

import lombok.Data;

import java.io.Serializable;

/**
 * 门诊诊断分析 - 概览卡片
 */
@Data
public class DiagAnalysisOverview implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 诊断人次 */
    private Long totalCount = 0L;

    /** 就诊人数(按就诊流水去重) */
    private Long visitCount = 0L;

    /** 诊断种类数 */
    private Long distinctDiagCount = 0L;

    /** 最高频诊断名称 */
    private String topDiagName;

    /** 最高频诊断人次 */
    private Long topDiagCount = 0L;

}
