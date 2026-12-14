package com.reports.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.reports.dto.common.BaseRequestBody;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 门诊诊断分析 - 请求体
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OutpatientDiagAnalysisRequest extends BaseRequestBody {

    private static final long serialVersionUID = 1L;

    /** 开始日期，格式 yyyy-MM-dd */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date startDate;

    /** 结束日期，格式 yyyy-MM-dd */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date endDate;

    /** 诊断名称（可选，精确匹配） */
    private String diagName;

    /** 柱状图展示数量（默认10，<=0表示全部） */
    private Integer topN;

    /** 当前页码 */
    private Integer page;

    /** 每页条数 */
    private Integer pageSize;

}
