package com.reports.service.handler.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reports.dto.common.ApiRequest;
import com.reports.dto.common.ApiResponse;
import com.reports.dto.request.OutpatientDiagAnalysisRequest;
import com.reports.dto.response.outpatient.diag.OutpatientDiagAnalysisResponse;
import com.reports.enums.ReportModule;
import com.reports.service.OutpatientDiagAnalysisService;
import com.reports.service.handler.MethodMapping;
import com.reports.service.handler.ReportHandler;
import com.reports.util.SeqUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 门诊诊断分析处理器
 */
@Slf4j
@Component
@MethodMapping("reports.outp.outpatient-diag-analysis")
public class OutpatientDiagAnalysisHandler implements ReportHandler<OutpatientDiagAnalysisRequest, OutpatientDiagAnalysisResponse> {

    private static final ReportModule MODULE = ReportModule.OUTPATIENT_DIAG_ANALYSIS;

    private final OutpatientDiagAnalysisService diagAnalysisService;
    private final ObjectMapper objectMapper;

    @Autowired
    public OutpatientDiagAnalysisHandler(OutpatientDiagAnalysisService diagAnalysisService, ObjectMapper objectMapper) {
        this.diagAnalysisService = diagAnalysisService;
        this.objectMapper = objectMapper;
    }

    @Override
    public ApiResponse<OutpatientDiagAnalysisResponse> handle(ApiRequest<Object> request) {
        SeqUtil.next();
        log.info("[{}] 处理请求", MODULE.getChineseName());

        OutpatientDiagAnalysisRequest body;
        if (request.getBody() instanceof OutpatientDiagAnalysisRequest) {
            body = (OutpatientDiagAnalysisRequest) request.getBody();
        } else {
            body = objectMapper.convertValue(request.getBody(), OutpatientDiagAnalysisRequest.class);
        }
        if (body == null) {
            body = new OutpatientDiagAnalysisRequest();
        }

        OutpatientDiagAnalysisResponse response = diagAnalysisService.queryReport(body);
        return ApiResponse.success(response, MODULE.getChineseName() + "查询成功！");
    }

}
