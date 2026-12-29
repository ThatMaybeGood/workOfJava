package com.reports.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;

/**
 * 报表模块枚举
 * 统一管理所有报表界面的中文名称、方法名和对应的服务接口
 */
@Getter
@AllArgsConstructor
public enum ReportModule {

    // ==================== 门诊类报表 ====================

    /**
     * 门诊运行数据统计
     */
    OUTPATIENT_OPERATION("门诊运行数据统计",
            "com.reports.service.OutpatientOperationService",
            Arrays.asList(
                    new ReportMethod("queryOverview", "查询概览数据"),
                    new ReportMethod("queryTable", "查询表格数据")
            )),

    /**
     * 门诊预警统计
     */
    OUTPATIENT_ALERT("门诊预警统计",
            "com.reports.service.OutpatientAlertService",
            Arrays.asList(
                    new ReportMethod("queryOverview", "查询概览数据"),
                    new ReportMethod("queryDeptTable", "查询科室预警表格"),
                    new ReportMethod("queryDoctorTable", "查询医生预警表格")
            )),

    /**
     * 预测门诊量报表
     */
    OUTPATIENT_FORECAST("预测门诊量报表",
            "com.reports.service.OutpatientForecastService",
            Arrays.asList(
                    new ReportMethod("queryOverview", "查询概览数据"),
                    new ReportMethod("queryMonthForecast", "查询未来30天预测"),
                    new ReportMethod("queryYearForecast", "查询未来12个月预测")
            )),

    /**
     * 互医质控运营月报
     */
    OUTPATIENT_INTERNET_HOSPITAL("互医质控运营月报",
            "com.reports.service.OutpatientInternetHospitalService",
            Arrays.asList(
                    new ReportMethod("queryOverview", "查询概览数据"),
                    new ReportMethod("queryOperationTable", "查询运行情况表"),
                    new ReportMethod("queryBusinessChart", "查询业务分析图表"),
                    new ReportMethod("queryDeptRanking", "查询科室排行"),
                    new ReportMethod("queryDoctorRanking", "查询医生排行"),
                    new ReportMethod("queryGrowthChart", "查询增长趋势图表")
            )),

    /**
     * 检验统计
     */
    OUTPATIENT_LAB_STATS("检验统计",
            "com.reports.service.OutpatientLabStatsService",
            Arrays.asList(
                    new ReportMethod("queryOverview", "查询概览数据")
            )),

    /**
     * 医技统计
     */
    OUTPATIENT_MED_TECH("医技统计",
            "com.reports.service.OutpatientMedTechService",
            Arrays.asList(
                    new ReportMethod("queryOverview", "查询概览数据"),
                    new ReportMethod("queryTable", "查询表格数据")
            )),

    /**
     * 爽约退号分析
     */
    OUTPATIENT_NO_SHOW("爽约退号分析",
            "com.reports.service.OutpatientNoShowService",
            Arrays.asList(
                    new ReportMethod("queryOverview", "查询概览数据"),
                    new ReportMethod("queryRefundOrigin", "查询退号来源分析"),
                    new ReportMethod("queryRefundChannel", "查询退号渠道分析"),
                    new ReportMethod("queryAgeAnalysis", "查询年龄分析数据"),
                    new ReportMethod("queryTable", "查询明细表格")
            )),

    /**
     * 患者画像
     */
    OUTPATIENT_PATIENT_PORTRAIT("患者画像",
            "com.reports.service.OutpatientPatientPortraitService",
            Arrays.asList(
                    new ReportMethod("querySummary", "查询建档量与门诊量汇总"),
                    new ReportMethod("queryAgeAnalysis", "查询年龄分析"),
                    new ReportMethod("queryInsuranceAnalysis", "查询医保分析"),
                    new ReportMethod("queryIdentityAnalysis", "查询身份分析"),
                    new ReportMethod("queryRegisterOriginAnalysis", "查询挂号来源分析"),
                    new ReportMethod("queryArchiveOriginAnalysis", "查询建档来源分析")
            )),

    /**
     * 门诊管理质量控制
     */
    OUTPATIENT_QUALITY_CONTROL("门诊管理质量控制",
            "com.reports.service.OutpatientQualityControlService",
            Arrays.asList(
                    new ReportMethod("queryOverview", "查询概览数据"),
                    new ReportMethod("queryTable", "查询表格数据")
            )),

    /**
     * 门诊管理质量控制数据维护
     */
    OUTPATIENT_QUALITY_CONTROL_MAINTAIN("门诊管理质量控制数据维护",
            "com.reports.service.OutpatientQualityControlService",
            Arrays.asList(
                    new ReportMethod("queryMaintainList", "查询维护明细"),
                    new ReportMethod("saveMaintain", "保存维护明细")
            )),

    /**
     * 候诊排行分析
     */
    OUTPATIENT_WAITING_RANK("候诊排行分析",
            "com.reports.service.OutpatientWaitingRankService",
            Arrays.asList(
                    new ReportMethod("queryOverview", "查询候诊概览"),
                    new ReportMethod("queryDeptRank", "查询科室候诊排行")
            )),

    /**
     * 挂号接诊时段分析
     */
    OUTPATIENT_RECEPT_SLOT("挂号接诊时段分析",
            "com.reports.service.OutpatientReceptSlotService",
            Arrays.asList(
                    new ReportMethod("queryReport", "查询时段趋势与医生矩阵")
            )),

    /**
     * 门诊诊断分析
     */
    OUTPATIENT_DIAG_ANALYSIS("门诊诊断分析",
            "com.reports.service.OutpatientDiagAnalysisService",
            Arrays.asList(
                    new ReportMethod("queryReport", "查询诊断分布与汇总排行")
            )),

    /**
     * 门诊收入分析
     */
    OUTPATIENT_REVENUE("门诊收入分析",
            "com.reports.service.OutpatientRevenueService",
            Arrays.asList(
                    new ReportMethod("queryOverview", "查询概览数据"),
                    new ReportMethod("queryDeptTable", "查询科室收入表格"),
                    new ReportMethod("queryDoctorTable", "查询医生收入表格")
            )),

    /**
     * 诊室使用率分析
     */
    OUTPATIENT_ROOM_USAGE("诊室使用率分析",
            "com.reports.service.OutpatientRoomUsageService",
            Arrays.asList(
                    new ReportMethod("queryOverview", "查询概览数据"),
                    new ReportMethod("queryTable", "查询表格数据")
            )),

    /**
     * 门诊服务质量分析
     */
    OUTPATIENT_SERVICE_QUALITY("门诊服务质量分析",
            "com.reports.service.OutpatientServiceQualityService",
            Arrays.asList(
                    new ReportMethod("queryOverview", "查询概览数据"),
                    new ReportMethod("queryComplaintList", "查询投诉明细"),
                    new ReportMethod("queryPraiseList", "查询表扬明细")
            )),

    /**
     * 门诊服务质量数据维护
     */
    OUTPATIENT_SERVICE_QUALITY_MAINTAIN("门诊服务质量数据维护",
            "com.reports.service.OutpatientServiceQualityService",
            Arrays.asList(
                    new ReportMethod("queryMaintainList", "查询维护明细"),
                    new ReportMethod("saveMaintain", "保存维护明细"),
                    new ReportMethod("deleteMaintain", "删除维护明细")
            )),

    /**
     * 专科治疗量统计
     */
    OUTPATIENT_SPECIALTY_TREATMENT("专科治疗量统计",
            "com.reports.service.OutpatientSpecialtyTreatmentService",
            Arrays.asList(
                    new ReportMethod("queryOverview", "查询概览数据"),
                    new ReportMethod("queryTable", "查询表格数据")
            )),

    /**
     * 人工窗口统计
     */
    OUTPATIENT_WINDOW_STATS("人工窗口统计",
            "com.reports.service.OutpatientWindowStatsService",
            Arrays.asList(
                    new ReportMethod("queryOverview", "查询概览数据"),
                    new ReportMethod("queryAgeAnalysis", "查询年龄分析"),
                    new ReportMethod("queryTimeAnalysis", "查询时段分析"),
                    new ReportMethod("querySourceAnalysis", "查询来源分析"),
                    new ReportMethod("queryWorkloadTable", "查询工作量表格")
            )),

    // ==================== 通用类 ====================

    /**
     * 通用字典
     */
    COMMON_DATA_DICT("通用字典",
            "com.reports.service.CommonDictService",
            Arrays.asList(
                    new ReportMethod("queryDictList", "查询字典列表"),
                    new ReportMethod("addDict", "新增字典项"),
                    new ReportMethod("deleteDict", "删除字典项")
            )),

    /**
     * 人员字典
     */
    COMMON_STAFF_DICT("人员字典",
            "com.reports.service.StaffDictService",
            Arrays.asList(
                    new ReportMethod("queryStaffList", "查询人员列表")
            )),

    // ==================== 收费类报表 ====================

    /**
     * 收费员结账统计
     */
    CASH_CASHIER_SETTLEMENT("收费员结账统计",
            "com.reports.service.CashCashierSettlementService",
            Arrays.asList(
                    new ReportMethod("queryOverview", "查询概览数据"),
                    new ReportMethod("queryTable", "查询表格数据"),
                    new ReportMethod("queryChart", "查询图表数据")
            )),

    /**
     * 出院结算报表
     */
    CASH_DISCHARGE_SETTLEMENT("出院结算报表",
            "com.reports.service.CashDischargeSettlementService",
            Arrays.asList(
                    new ReportMethod("queryOverview", "查询概览数据"),
                    new ReportMethod("queryCharts", "查询图表分析数据"),
                    new ReportMethod("queryTable", "查询表格数据")
            )),

    /**
     * 门诊财务报表
     */
    CASH_OUTPATIENT_FINANCE("门诊财务报表",
            "com.reports.service.OutpatientFinanceService",
            Arrays.asList(
                    new ReportMethod("queryIndicator", "查询指标卡片数据"),
                    new ReportMethod("queryDetailList", "查询明细列表数据"),
                    new ReportMethod("queryBarList", "查询柱状图数据"),
                    new ReportMethod("queryPieList", "查询饼状图数据")
            )),

    /**
     * 出院结算人次统计
     */
    CASH_DISCH_SETTLE_CNT("出院结算人次统计",
            "com.reports.service.DischSettleCntService",
            Arrays.asList(
                    new ReportMethod("queryByFeeChannel", "按费别汇总查询"),
                    new ReportMethod("queryByOperator", "按操作员查询"),
                    new ReportMethod("queryByPayType", "按支付类别查询")
            )),

    /**
     * 院前转住院统计
     */
    PRE_HOSP_TRANS("院前转住院统计",
            "com.reports.service.PreHospTransService",
            Arrays.asList(
                    new ReportMethod("queryStats", "查询统计")
            )),

    /**
     * 院前操作员维护
     */
    PRE_HOSP_OPER("院前操作员维护",
            "com.reports.service.PreHospOperService",
            Arrays.asList(
                    new ReportMethod("queryList", "查询维护列表"),
                    new ReportMethod("searchStaff", "候选人员搜索"),
                    new ReportMethod("addOper", "添加操作员"),
                    new ReportMethod("removeOper", "删除操作员"),
                    new ReportMethod("setValid", "设置是否有效")
            )),

    /**
     * 收据量明细
     */
    CASH_RECEIPT_DETAIL("收据量明细",
            "com.reports.service.ReceiptDetailService",
            Arrays.asList(
                    new ReportMethod("queryStats", "查询统计")
            )),

    /**
     * 医保对账每日对比
     */
    MI_RECON("医保对账每日对比",
            "com.reports.service.MiReconService",
            Arrays.asList(
                    new ReportMethod("queryCompare", "查询对账对比"),
                    new ReportMethod("queryRecords", "查询上传记录"),
                    new ReportMethod("updateType", "修改上传类型")
            )),

    // ==================== 数据统计类 ====================

    /**
     * 运营数据统计
     */
    STAT_DATA_SUMMARY("运营数据统计",
            "com.reports.service.StatDataSummaryService",
            Arrays.asList(
                    new ReportMethod("query", "按页签查询统计数据")
            ));

    /**
     * 报表中文名称
     */
    private final String chineseName;

    /**
     * 对应服务接口全限定名
     */
    private final String serviceClassName;

    /**
     * 该报表包含的方法列表
     */
    private final List<ReportMethod> methods;

    /**
     * 根据中文名称查找报表模块
     */
    public static ReportModule getByChineseName(String chineseName) {
        for (ReportModule module : values()) {
            if (module.getChineseName().equals(chineseName)) {
                return module;
            }
        }
        return null;
    }

    /**
     * 根据服务类名查找报表模块
     */
    public static ReportModule getByServiceClassName(String serviceClassName) {
        for (ReportModule module : values()) {
            if (module.getServiceClassName().equals(serviceClassName)) {
                return module;
            }
        }
        return null;
    }

    /**
     * 报表方法信息
     */
    @Getter
    @AllArgsConstructor
    public static class ReportMethod {
        /**
         * 方法名
         */
        private final String methodName;

        /**
         * 方法中文描述
         */
        private final String methodDesc;
    }

}
