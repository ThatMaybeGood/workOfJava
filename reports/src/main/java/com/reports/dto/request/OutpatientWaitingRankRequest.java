package com.reports.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.reports.dto.common.BaseRequestBody;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 候诊排行分析 - 请求体
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OutpatientWaitingRankRequest extends BaseRequestBody {

    private static final long serialVersionUID = 1L;

    /** 统计维度：month(按月)、week(按周)、day(按日)，仅前端时间控件与跨度校验用 */
    private String dimension;

    /** 开始日期，格式 yyyy-MM-dd */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date startDate;

    /** 结束日期，格式 yyyy-MM-dd */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date endDate;

    /** 科室编码（仅过滤表格，不影响顶部卡片） */
    private String deptCode;

    /** 科室名称模糊筛选（仅过滤表格） */
    private String deptName;

    /** 排序字段：avgWaitingTime / waitingCount / deptName */
    private String sortField;

    /** 排序方向：asc(默认，最短排第1) / desc */
    private String sortDir;

    /** 当前页码 */
    private Integer page;

    /** 每页条数 */
    private Integer pageSize;

}
