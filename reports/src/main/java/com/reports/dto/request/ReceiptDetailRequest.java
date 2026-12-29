package com.reports.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.reports.dto.common.BaseRequestBody;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 收据量明细请求体
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ReceiptDetailRequest extends BaseRequestBody {

    private static final long serialVersionUID = 1L;

    /** 时间粒度: day(按天)/month(按月) */
    private String timeDimension;

    /** 操作员工号筛选, 空=全部 */
    private String operatorNo;

    /** 开始日期, 格式 yyyy-MM-dd */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date startDate;

    /** 结束日期, 格式 yyyy-MM-dd */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date endDate;
}
