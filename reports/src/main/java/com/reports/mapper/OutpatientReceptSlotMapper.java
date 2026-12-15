package com.reports.mapper;

import com.reports.dto.response.common.DeptDictItem;
import com.reports.dto.response.outpatient.recept.ReceptSlotOverview;
import com.reports.entity.ReceptSlotDoctorCellRow;
import com.reports.entity.ReceptSlotHourRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.sql.Date;
import java.util.List;

/**
 * 挂号接诊时段分析 Mapper
 */
@Mapper
public interface OutpatientReceptSlotMapper {

    /** 查询概览卡片 */
    ReceptSlotOverview queryOverview(@Param("startDate") Date startDate,
                                     @Param("endDate") Date endDate,
                                     @Param("deptCode") String deptCode,
                                     @Param("doctorCode") String doctorCode);

    /** 查询分时段趋势图(挂号按挂号时间归段, 接诊按接诊时间归段) */
    List<ReceptSlotHourRow> queryTimeSlotChart(@Param("startDate") Date startDate,
                                               @Param("endDate") Date endDate,
                                               @Param("deptCode") String deptCode,
                                               @Param("doctorCode") String doctorCode);

    /** 查询所选日期范围内有效数据涉及的科室 */
    List<DeptDictItem> queryDeptOptions(@Param("startDate") Date startDate,
                                         @Param("endDate") Date endDate);

    /** 查询医生×时段汇总行(按挂号时间归段) */
    List<ReceptSlotDoctorCellRow> queryDoctorSlotRows(@Param("startDate") Date startDate,
                                                      @Param("endDate") Date endDate,
                                                      @Param("deptCode") String deptCode,
                                                      @Param("doctorCode") String doctorCode);

}
