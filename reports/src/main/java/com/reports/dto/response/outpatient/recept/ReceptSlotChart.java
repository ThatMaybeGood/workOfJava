package com.reports.dto.response.outpatient.recept;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 挂号接诊时段分析 - 分时段趋势图
 */
@Data
public class ReceptSlotChart implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 时段标签(如 08:00-09:00) */
    private List<String> slots = new ArrayList<>();

    /** 各时段挂号人次 */
    private List<Long> regCounts = new ArrayList<>();

    /** 各时段接诊人次 */
    private List<Long> receptCounts = new ArrayList<>();

    /** 各时段平均候诊时长(分钟) */
    private List<Double> avgWaitMinutes = new ArrayList<>();

    /** 各时段平均接诊时长(分钟) */
    private List<Double> avgReceptMinutes = new ArrayList<>();

}
