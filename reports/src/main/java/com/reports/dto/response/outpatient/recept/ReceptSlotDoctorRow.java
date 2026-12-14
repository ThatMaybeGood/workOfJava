package com.reports.dto.response.outpatient.recept;

import lombok.Data;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 挂号接诊时段分析 - 医生矩阵行
 */
@Data
public class ReceptSlotDoctorRow implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 科室名称 */
    private String deptName;

    /** 医生工号 */
    private String doctorCode;

    /** 医生姓名 */
    private String doctorName;

    /** 合计挂号人次 */
    private Long regTotal = 0L;

    /** 合计接诊人次 */
    private Long receptTotal = 0L;

    /** 全天平均候诊时长(分钟) */
    private Double avgWaitMinutes = 0.0;

    /** 全天平均接诊时长(分钟) */
    private Double avgReceptMinutes = 0.0;

    /** 各时段指标(key=时段标签) */
    private Map<String, ReceptSlotCell> slotData = new LinkedHashMap<>();

}
