package com.reports.entity;

import lombok.Data;

/**
 * 门诊诊断分析 - 汇总行(查询投影)
 */
@Data
public class DiagAnalysisEntity {

    private Integer rankNum;
    private String diagType;
    private String diagCode;
    private String diagName;
    private Long diagCount;
    private Long visitCount;
    private Long deptCount;
    private Long doctorCount;

}
