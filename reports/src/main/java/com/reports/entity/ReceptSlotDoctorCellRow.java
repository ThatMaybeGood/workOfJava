package com.reports.entity;

import lombok.Data;

/**
 * 挂号接诊时段分析 - 医生×时段汇总行(查询投影)
 */
@Data
public class ReceptSlotDoctorCellRow {

    private String deptName;
    private String doctorCode;
    private String doctorName;
    private Integer hourNo;
    private Long regCount;
    private Long receptCount;
    private Double avgWaitMinutes;
    private Double avgReceptMinutes;
    private Double waitMinutesSum;
    private Double receptMinutesSum;
    private Long finishedCount;

}
