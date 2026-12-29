package com.reports.service.impl;

import com.reports.dto.request.ReceiptDetailRequest;
import com.reports.dto.response.cash.ReceiptDetailItem;
import com.reports.mapper.ReceiptDetailMapper;
import com.reports.service.ReceiptDetailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 收据量明细服务实现
 */
@Slf4j
@Service
public class ReceiptDetailServiceImpl implements ReceiptDetailService {

    private final ReceiptDetailMapper mapper;

    @Autowired
    public ReceiptDetailServiceImpl(ReceiptDetailMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public List<ReceiptDetailItem> queryStats(ReceiptDetailRequest request) {
        if (request.getStartDate() == null || request.getEndDate() == null) {
            return Collections.emptyList();
        }
        List<ReceiptDetailItem> list = mapper.queryStats(
                toSqlDate(request.getStartDate()), toSqlDate(request.getEndDate()),
                "month".equals(request.getTimeDimension()) ? "month" : "day",
                request.getOperatorNo() == null ? "" : request.getOperatorNo().trim());
        for (ReceiptDetailItem r : list) {
            r.setSubtotal(nvl(r.getRegCnt()) + nvl(r.getRcptCnt()) - nvl(r.getValidRegCnt()));
            r.setSelfPrintCnt(0L);
            r.setTotal(r.getSubtotal() + nvl(r.getRefundCnt()) + r.getSelfPrintCnt());
        }
        return list;
    }

    @Override
    public List<ReceiptDetailItem> queryOperators(ReceiptDetailRequest request) {
        if (request.getStartDate() == null || request.getEndDate() == null) {
            return Collections.emptyList();
        }
        return mapper.queryOperators(toSqlDate(request.getStartDate()), toSqlDate(request.getEndDate()));
    }

    private static long nvl(Long v) {
        return v == null ? 0L : v;
    }

    private static java.sql.Date toSqlDate(java.util.Date d) {
        return d == null ? null : new java.sql.Date(d.getTime());
    }
}
