package com.reports.service.handler.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reports.dto.common.ApiRequest;
import com.reports.dto.common.ApiResponse;
import com.reports.dto.request.ReceiptDetailRequest;
import com.reports.dto.response.cash.ReceiptDetailItem;
import com.reports.enums.ReportModule;
import com.reports.service.ReceiptDetailService;
import com.reports.service.handler.MethodMapping;
import com.reports.service.handler.ReportHandler;
import com.reports.util.SeqUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 收据量明细处理器
 * method: reports.cash.receipt-detail
 */
@Slf4j
@Component
@MethodMapping("reports.cash.receipt-detail")
public class ReceiptDetailHandler implements ReportHandler<ReceiptDetailRequest, Map<String, Object>> {

    private static final ReportModule MODULE = ReportModule.CASH_RECEIPT_DETAIL;

    private final ReceiptDetailService service;
    private final ObjectMapper objectMapper;

    @Autowired
    public ReceiptDetailHandler(ReceiptDetailService service, ObjectMapper objectMapper) {
        this.service = service;
        this.objectMapper = objectMapper;
    }

    @Override
    public ApiResponse<Map<String, Object>> handle(ApiRequest<Object> request) {
        SeqUtil.next();
        log.info("[{}] 处理请求", MODULE.getChineseName());
        ReceiptDetailRequest body;
        if (request.getBody() instanceof ReceiptDetailRequest) {
            body = (ReceiptDetailRequest) request.getBody();
        } else {
            body = objectMapper.convertValue(request.getBody(), ReceiptDetailRequest.class);
        }
        if (body == null) {
            body = new ReceiptDetailRequest();
        }
        List<ReceiptDetailItem> list = service.queryStats(body);
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", list.size());
        result.put("operators", service.queryOperators(body));
        return ApiResponse.success(result, "收据量明细查询成功！");
    }
}
