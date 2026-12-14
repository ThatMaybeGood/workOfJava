package com.reports.dto.response.outpatient.waiting;

import lombok.Data;

import java.io.Serializable;

/**
 * 候诊排行分析 - 科室排行行
 */
@Data
public class WaitingRankItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 候诊时长排名(全院降序名次) */
    private Integer rankNum;

    /** 科室编码 */
    private String deptCode;

    /** 科室名称 */
    private String deptName;

    /** 平均等候时长(分钟) */
    private Double avgWaitingTime = 0.0;

    /** 等候人数(人) */
    private Long waitingCount = 0L;

}
