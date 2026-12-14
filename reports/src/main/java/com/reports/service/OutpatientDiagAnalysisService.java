package com.reports.service;

import com.reports.dto.request.OutpatientDiagAnalysisRequest;
import com.reports.dto.response.outpatient.diag.OutpatientDiagAnalysisResponse;

/**
 * 门诊诊断分析 Service
 */
public interface OutpatientDiagAnalysisService {

    /** 查询概览 + 诊断类型选项 + TOP柱状图 + 汇总表格 */
    OutpatientDiagAnalysisResponse queryReport(OutpatientDiagAnalysisRequest request);

}
