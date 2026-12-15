package com.reports.dto.response.outpatient.recept;

import com.reports.dto.response.common.DeptDictItem;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 挂号接诊时段分析 - 响应体
 */
@Data
public class OutpatientReceptSlotResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 概览卡片 */
    private ReceptSlotOverview overview;

    /** 分时段趋势图 */
    private ReceptSlotChart chart;

    /** 数据中出现的科室选项 */
    private List<DeptDictItem> depts = new ArrayList<>();

    /** 医生×时段矩阵 */
    private ReceptSlotMatrix matrix;

}
