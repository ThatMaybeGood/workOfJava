package com.reports.entity;

import lombok.Data;

/**
 * 挂号接诊时段分析 - 时段汇总行(查询投影)
 */
@Data
public class ReceptSlotHourRow {

    private Integer hourNo;
    private Long regCount;
    private Long receptCount;
    private Double avgWaitMinutes;
    private Double avgReceptMinutes;

}
