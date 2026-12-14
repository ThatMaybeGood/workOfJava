package com.reports.dto.response.outpatient.waiting;

import lombok.Data;

import java.io.Serializable;

/**
 * 候诊排行分析 - 顶部概览卡片
 */
@Data
public class WaitingRankOverview implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 平均等候时长(分钟) */
    private Double avgWaitingTime = 0.0;

    /** 等候人数(人) */
    private Long waitingCount = 0L;

}
