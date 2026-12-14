package com.reports.dto.response.outpatient.recept;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 挂号接诊时段分析 - 医生×时段矩阵
 */
@Data
public class ReceptSlotMatrix implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 时段列(如 08:00-09:00) */
    private List<String> slots = new ArrayList<>();

    /** 医生行 */
    private List<ReceptSlotDoctorRow> rows = new ArrayList<>();

}
