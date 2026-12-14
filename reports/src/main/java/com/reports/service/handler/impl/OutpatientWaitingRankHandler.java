package com.reports.service.handler.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reports.config.PageConfig;
import com.reports.dto.common.ApiRequest;
import com.reports.dto.common.ApiResponse;
import com.reports.dto.common.PageResult;
import com.reports.dto.request.OutpatientWaitingRankRequest;
import com.reports.dto.response.outpatient.waiting.OutpatientWaitingRankResponse;
import com.reports.dto.response.outpatient.waiting.WaitingRankItem;
import com.reports.dto.response.outpatient.waiting.WaitingRankOverview;
import com.reports.enums.ReportModule;
import com.reports.service.OutpatientWaitingRankService;
import com.reports.service.handler.MethodMapping;
import com.reports.service.handler.ReportHandler;
import com.reports.util.SeqUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 候诊排行分析处理器
 */
@Slf4j
@Component
@MethodMapping("reports.outp.outpatient-waiting-rank")
public class OutpatientWaitingRankHandler implements ReportHandler<OutpatientWaitingRankRequest, OutpatientWaitingRankResponse> {

    private static final ReportModule MODULE = ReportModule.OUTPATIENT_WAITING_RANK;

    private final OutpatientWaitingRankService waitingRankService;
    private final ObjectMapper objectMapper;
    private final PageConfig pageConfig;

    @Autowired
    public OutpatientWaitingRankHandler(OutpatientWaitingRankService waitingRankService,
                                        ObjectMapper objectMapper,
                                        PageConfig pageConfig) {
        this.waitingRankService = waitingRankService;
        this.objectMapper = objectMapper;
        this.pageConfig = pageConfig;
    }

    @Override
    public ApiResponse<OutpatientWaitingRankResponse> handle(ApiRequest<Object> request) {
        SeqUtil.next();
        log.info("[{}] 处理请求", MODULE.getChineseName());

        OutpatientWaitingRankRequest body;
        if (request.getBody() instanceof OutpatientWaitingRankRequest) {
            body = (OutpatientWaitingRankRequest) request.getBody();
        } else {
            body = objectMapper.convertValue(request.getBody(), OutpatientWaitingRankRequest.class);
        }
        if (body == null) {
            body = new OutpatientWaitingRankRequest();
        }

        WaitingRankOverview overview = waitingRankService.queryOverview(body);
        Integer page = body.getPage() != null ? body.getPage() : pageConfig.getDefaultPage();
        Integer pageSize = body.getPageSize() != null ? body.getPageSize() : pageConfig.getDefaultPageSize();
        PageResult<WaitingRankItem> table = waitingRankService.queryDeptRank(body, page, pageSize);

        OutpatientWaitingRankResponse response = new OutpatientWaitingRankResponse();
        response.setOverview(overview);
        response.setTable(table);
        return ApiResponse.success(response, MODULE.getChineseName() + "查询成功！");
    }

}
