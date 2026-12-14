package com.reports.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.reports.dto.common.BaseRequestBody;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 挂号接诊时段分析 - 请求体
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OutpatientReceptSlotRequest extends BaseRequestBody {

    private static final long serialVersionUID = 1L;

    /** 开始日期，格式 yyyy-MM-dd */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date startDate;

    /** 结束日期，格式 yyyy-MM-dd */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date endDate;

    /** 科室编码（可选） */
    private String deptCode;

}
