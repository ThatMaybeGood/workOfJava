package com.reports.dto.response.outpatient.patient.portrait;

import lombok.Data;

import java.io.Serializable;

/**
 * 患者画像 - 顶部汇总卡片(建档量/门诊量)
 */
@Data
public class PortraitSummary implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 建档量 */
    private Long archiveCount = 0L;

    /** 门诊量 */
    private Long outpatientCount = 0L;

}
