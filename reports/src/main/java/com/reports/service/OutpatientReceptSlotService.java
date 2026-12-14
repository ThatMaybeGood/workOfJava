package com.reports.service;

import com.reports.dto.request.OutpatientReceptSlotRequest;
import com.reports.dto.response.outpatient.recept.OutpatientReceptSlotResponse;

/**
 * 挂号接诊时段分析 Service
 */
public interface OutpatientReceptSlotService {

    /** 查询概览 + 分时段趋势图 + 医生×时段矩阵 */
    OutpatientReceptSlotResponse queryReport(OutpatientReceptSlotRequest request);

}
