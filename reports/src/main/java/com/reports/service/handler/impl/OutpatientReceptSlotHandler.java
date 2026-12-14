package com.reports.service.handler.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reports.dto.common.ApiRequest;
import com.reports.dto.common.ApiResponse;
import com.reports.dto.request.OutpatientReceptSlotRequest;
import com.reports.dto.response.outpatient.recept.OutpatientReceptSlotResponse;
import com.reports.enums.ReportModule;
import com.reports.service.OutpatientReceptSlotService;
import com.reports.service.handler.MethodMapping;
import com.reports.service.handler.ReportHandler;
import com.reports.util.SeqUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 挂号接诊时段分析处理器
 */
@Slf4j
@Component
@MethodMapping("reports.outp.outpatient-recept-slot")
public class OutpatientReceptSlotHandler implements ReportHandler<OutpatientReceptSlotRequest, OutpatientReceptSlotResponse> {

    private static final ReportModule MODULE = ReportModule.OUTPATIENT_RECEPT_SLOT;

    private final OutpatientReceptSlotService receptSlotService;
    private final ObjectMapper objectMapper;

    @Autowired
    public OutpatientReceptSlotHandler(OutpatientReceptSlotService receptSlotService, ObjectMapper objectMapper) {
        this.receptSlotService = receptSlotService;
        this.objectMapper = objectMapper;
    }

    @Override
    public ApiResponse<OutpatientReceptSlotResponse> handle(ApiRequest<Object> request) {
        SeqUtil.next();
        log.info("[{}] 处理请求", MODULE.getChineseName());

        OutpatientReceptSlotRequest body;
        if (request.getBody() instanceof OutpatientReceptSlotRequest) {
            body = (OutpatientReceptSlotRequest) request.getBody();
        } else {
            body = objectMapper.convertValue(request.getBody(), OutpatientReceptSlotRequest.class);
        }
        if (body == null) {
            body = new OutpatientReceptSlotRequest();
        }

        OutpatientReceptSlotResponse response = receptSlotService.queryReport(body);
        return ApiResponse.success(response, MODULE.getChineseName() + "查询成功！");
    }

}
