package com.reports.dto.response.outpatient.recept;

import lombok.Data;

import java.io.Serializable;

/**
 * 挂号接诊时段分析 - 医生单个时段指标
 */
@Data
public class ReceptSlotCell implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 挂号人次 */
    private Long regCount = 0L;

    /** 接诊人次 */
    private Long receptCount = 0L;

    /** 平均候诊时长(分钟) */
    private Double avgWaitMinutes = 0.0;

    /** 平均接诊时长(分钟) */
    private Double avgReceptMinutes = 0.0;

}
