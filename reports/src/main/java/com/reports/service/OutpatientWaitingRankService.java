package com.reports.service;

import com.reports.dto.common.PageResult;
import com.reports.dto.request.OutpatientWaitingRankRequest;
import com.reports.dto.response.outpatient.waiting.WaitingRankItem;
import com.reports.dto.response.outpatient.waiting.WaitingRankOverview;

/**
 * 候诊排行分析 Service
 */
public interface OutpatientWaitingRankService {

    /** 查询全院候诊概览 */
    WaitingRankOverview queryOverview(OutpatientWaitingRankRequest request);

    /** 查询科室候诊排行(分页) */
    PageResult<WaitingRankItem> queryDeptRank(OutpatientWaitingRankRequest request, Integer page, Integer pageSize);

}
