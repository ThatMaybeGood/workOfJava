package com.reports.dto.response.outpatient.waiting;

import com.reports.dto.common.PageResult;
import lombok.Data;

import java.io.Serializable;

/**
 * 候诊排行分析 - 响应体
 */
@Data
public class OutpatientWaitingRankResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 概览卡片(不受科室筛选影响) */
    private WaitingRankOverview overview;

    /** 科室排行表格分页数据 */
    private PageResult<WaitingRankItem> table;

}
