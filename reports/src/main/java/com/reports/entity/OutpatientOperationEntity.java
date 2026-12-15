package com.reports.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 门诊运行数据统计-概览（表：TR_OUTP_OP，对齐SP_OutpDailyStats_1012输出列）
 */
@Data
@TableName("TR_OUTP_OP")
public class OutpatientOperationEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 统计日期 */
    @TableField("stat_date")
    private Date statDate;

    /** 科室代码 */
    @TableField("dept_code")
    private String deptCode;

    /** 出诊单元标识(clinic_label|yyyymmdd|time_desc) */
    @TableField("schedule_id")
    private String scheduleId;

    /** 出诊医生工号或科室 */
    @TableField("clinic_name")
    private String clinicName;

    /** 专家类别 */
    @TableField("category_mark")
    private String categoryMark;

    /** 门诊量 */
    @TableField("total_visits")
    private Integer totalVisits;

    /** 退号数 */
    @TableField("return_visits")
    private Integer returnVisits;

    /** 预约挂号数(预约挂号率分子) */
    @TableField("appoint_count")
    private Integer appointCount;

    /** 非窗口挂号数(预约诊疗率分子基数) */
    @TableField("no_window_count")
    private Integer treatCount;

    /** 自助缴费总数(智慧结算率分母, 日粒度) */
    @TableField("self_pay_total")
    private Integer selfPayTotal;

    /** 自助结算数(智慧结算率分子, 日粒度) */
    @TableField("self_settle_count")
    private Integer selfSettleCount;

    /** 出诊人次-名医专家 */
    @TableField("famous_expert")
    private Integer famousExpert;

    /** 出诊人次-特需专家 */
    @TableField("special_expert")
    private Integer specialExpert;

    /** 出诊人次-知名专家 */
    @TableField("known_expert")
    private Integer knownExpert;

    /** 出诊人次-专家A */
    @TableField("expert_a")
    private Integer expertA;

    /** 出诊人次-专家B */
    @TableField("expert_b")
    private Integer expertB;

    /** 出诊人次-普通门诊 */
    @TableField("ordinary")
    private Integer ordinary;

    /** 有效出诊单元-名医 */
    @TableField("unit_famous_effective")
    private Integer unitFamousEffective;

    /** 出诊单元-名医 */
    @TableField("unit_famous_total")
    private Integer unitFamousTotal;

    /** 有效出诊单元-特需 */
    @TableField("unit_special_effective")
    private Integer unitSpecialEffective;

    /** 出诊单元-特需 */
    @TableField("unit_special_total")
    private Integer unitSpecialTotal;

    /** 有效出诊单元-知名专家 */
    @TableField("unit_known_effective")
    private Integer unitKnownEffective;

    /** 出诊单元-知名专家 */
    @TableField("unit_known_total")
    private Integer unitKnownTotal;

    /** 有效出诊单元-专家A */
    @TableField("unit_a_effective")
    private Integer unitAEffective;

    /** 出诊单元-专家A */
    @TableField("unit_a_total")
    private Integer unitATotal;

    /** 有效出诊单元-专家B */
    @TableField("unit_b_effective")
    private Integer unitBEffective;

    /** 出诊单元-专家B */
    @TableField("unit_b_total")
    private Integer unitBTotal;

    /** 有效出诊单元-普通 */
    @TableField("unit_ordinary_effective")
    private Integer unitOrdinaryEffective;

    /** 出诊单元-普通 */
    @TableField("unit_ordinary_total")
    private Integer unitOrdinaryTotal;

    @TableField("create_time")
    private Date createTime;

    @TableField("update_time")
    private Date updateTime;

    /** 科室名称(关联TR_DEPT_DICT) */
    @TableField(exist = false)
    private String deptName;

    /** 平均等候时长 */
    @TableField(exist = false)
    private Double efficiency;

    /** 出诊人次(按clinic_name去重) */
    @TableField(exist = false)
    private Integer visitCount;

    /** 总号数(预约挂号率分母=total_visits合计) */
    @TableField(exist = false)
    private Integer totalRegCount;

    /** 总就诊人次(未扣退号) */
    @TableField(exist = false)
    private Integer grossVisits;

}
