package com.reports.dto.response.outpatient.diag;

import lombok.Data;

import java.io.Serializable;

/**
 * 门诊诊断分析 - 诊断行(日期/诊断名称/诊断人次)
 */
@Data
public class DiagRankItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 统计日期 yyyy-MM-dd(仅表格行返回) */
    private String statDate;

    /** 诊断名称 */
    private String diagName;

    /** 诊断人次 */
    private Long diagCount = 0L;

}
