package com.reports.service;

import com.reports.dto.request.ReceiptDetailRequest;
import com.reports.dto.response.cash.ReceiptDetailItem;

import java.util.List;

/**
 * 收据量明细服务
 */
public interface ReceiptDetailService {

    /** 按天/按月+操作员统计收据量明细 */
    List<ReceiptDetailItem> queryStats(ReceiptDetailRequest request);

    /** 查询范围内操作员下拉选项 */
    List<ReceiptDetailItem> queryOperators(ReceiptDetailRequest request);
}
