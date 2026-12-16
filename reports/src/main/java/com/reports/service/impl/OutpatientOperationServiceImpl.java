package com.reports.service.impl;

import com.reports.config.PageConfig;
import com.reports.config.ReportDataConfig;
import com.reports.dto.common.PageResult;
import com.reports.dto.request.OutpatientOperationRequest;
import com.reports.dto.response.outpatient.operation.OverviewData;
import com.reports.dto.response.outpatient.operation.TableItem;
import com.reports.entity.OutpatientOperationEntity;
import com.reports.mapper.OutpatientOperationMapper;
import com.reports.service.OutpatientOperationService;
import com.reports.util.OraclePageUtil;
import com.reports.util.SeqUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 门诊运行数据统计服务实现
 */
@Slf4j
@Service
public class OutpatientOperationServiceImpl implements OutpatientOperationService {

    private final ReportDataConfig dataConfig;
    private final JdbcTemplate jdbcTemplate;

    @Autowired
    OutpatientOperationMapper operationMapper;

    @Autowired
    public OutpatientOperationServiceImpl(ReportDataConfig dataConfig, JdbcTemplate jdbcTemplate) {
        this.dataConfig = dataConfig;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public OverviewData queryOverview(OutpatientOperationRequest request) {
        log.info("查询门诊运行概览数据，mode={}, startDate={}, endDate={}",
                dataConfig.getMode(), request.getStartDate(), request.getEndDate());

        if (dataConfig.isMock()) {
            return queryOverviewMock(request);
        } else if (dataConfig.isJdbc()) {
            return queryOverviewByJdbc(request);
        } else {
            return queryOverviewByMybatisPlus(request);
        }
    }

    @Override
    public PageResult<TableItem> queryTable(OutpatientOperationRequest request, Integer page, Integer pageSize) {
        log.info("查询门诊运行表格数据，mode={}, page={}, pageSize={}",
                dataConfig.getMode(), page, pageSize);

        if (dataConfig.isMock()) {
            return queryTableMock(request, page, pageSize);
        } else if (dataConfig.isJdbc()) {
            return queryTableByJdbc(request, page, pageSize);
        } else {
            return queryTableByMybatisPlus(request, page, pageSize);
        }
    }

    // ==================== Mock 模式 ====================

    private OverviewData queryOverviewMock(OutpatientOperationRequest request) {
        SeqUtil.next();
        log.info("使用 Mock 数据返回概览");

        OverviewData overview = new OverviewData();
        overview.setTotalVisits(12536);
        overview.setAppointmentRate("83.10%");
        overview.setApptRegRate("75.00%");
        overview.setApptRegCount(4200);
        overview.setTotalRegCount(5600);
        overview.setGrossVisits(13236);
        overview.setReturnVisits(700);
        overview.setTreatCount(11200);
        overview.setSelfSettleCount(6319);
        overview.setSelfPayTotal(11200);
        overview.setVisitCount(112);
        overview.setExamRate("56.50%");
        overview.setEfficiency(27.5);
        overview.setEffectiveUnits(112);
        overview.setTotalUnits(251);
        overview.setFamousExpert(112);
        overview.setSpecialExpert(112);
        overview.setKnownExpert(112);
        overview.setExpertA(112);
        overview.setExpertB(112);
        overview.setOrdinary(112);
        overview.setUnitFamousEffective(52);
        overview.setUnitFamousTotal(112);
        overview.setUnitSpecialEffective(52);
        overview.setUnitSpecialTotal(112);
        overview.setUnitKnownEffective(52);
        overview.setUnitKnownTotal(112);
        overview.setUnitAEffective(52);
        overview.setUnitATotal(112);
        overview.setUnitBEffective(52);
        overview.setUnitBTotal(112);
        overview.setUnitOrdinaryEffective(52);
        overview.setUnitOrdinaryTotal(112);
        return overview;
    }

    private PageResult<TableItem> queryTableMock(OutpatientOperationRequest request, Integer page, Integer pageSize) {
        SeqUtil.next();
        log.info("使用 Mock 数据返回表格");

        List<TableItem> list = new ArrayList<>();
        for (int i = 0; i < pageSize; i++) {
            TableItem item = new TableItem();
            item.setDeptName("心血管内科门诊" + (i + 1));
            item.setTotalVisits(350 + i * 10);
            item.setAppointmentRate("70.00%");
            item.setApptRegRate("72.00%");
            item.setApptRegCount(120 + i * 5);
            item.setTotalRegCount(167 + i * 5);
            item.setVisitCount(30 + i);
            item.setEfficiency(25.00 + i);
            item.setEffectiveUnits(45 + i);
            item.setTotalUnits(50 + i);
            item.setFamousExpert(2 + i);
            item.setSpecialExpert(3 + i);
            item.setKnownExpert(2 + i);
            item.setExpertA(5 + i);
            item.setExpertB(4 + i);
            item.setOrdinary(2 + i);
            item.setUnitFamousEffective(2 + i);
            item.setUnitFamousTotal(4 + i);
            item.setUnitSpecialEffective(2 + i);
            item.setUnitSpecialTotal(4 + i);
            item.setUnitKnownEffective(2 + i);
            item.setUnitKnownTotal(4 + i);
            item.setUnitAEffective(2 + i);
            item.setUnitATotal(4 + i);
            item.setUnitBEffective(2 + i);
            item.setUnitBTotal(4 + i);
            item.setUnitOrdinaryEffective(2 + i);
            item.setUnitOrdinaryTotal(4 + i);
            list.add(item);
        }

        return PageResult.of(list, 55L, page, pageSize);
    }

    // ==================== JdbcTemplate 模式 ====================

    private OverviewData queryOverviewByJdbc(OutpatientOperationRequest request) {
        log.info("使用 JdbcTemplate 查询概览数据");

        String sql = "SELECT " +
                "SUM(NVL(a.total_visits, 0)) AS grossVisits, " +
                "SUM(NVL(a.total_visits, 0)) - SUM(NVL(a.return_visits, 0)) AS totalVisits, " +
                "COUNT(DISTINCT a.clinic_name) AS visitCount, " +
                "COUNT(DISTINCT CASE WHEN a.category_mark = '名医专家' THEN a.clinic_name END) AS famousExpert, " +
                "COUNT(DISTINCT CASE WHEN a.category_mark = '特需专家' THEN a.clinic_name END) AS specialExpert, " +
                "COUNT(DISTINCT CASE WHEN a.category_mark = '知名专家' THEN a.clinic_name END) AS knownExpert, " +
                "COUNT(DISTINCT CASE WHEN a.category_mark = '专家A类' THEN a.clinic_name END) AS expertA, " +
                "COUNT(DISTINCT CASE WHEN a.category_mark = '专家B类' THEN a.clinic_name END) AS expertB, " +
                "COUNT(DISTINCT CASE WHEN a.category_mark = '普通门诊' THEN a.clinic_name END) AS ordinary, " +
                "SUM(NVL(a.unit_famous_effective, 0)) AS unitFamousEffective, " +
                "SUM(NVL(a.unit_famous_total, 0)) AS unitFamousTotal, " +
                "SUM(NVL(a.unit_special_effective, 0)) AS unitSpecialEffective, " +
                "SUM(NVL(a.unit_special_total, 0)) AS unitSpecialTotal, " +
                "SUM(NVL(a.unit_known_effective, 0)) AS unitKnownEffective, " +
                "SUM(NVL(a.unit_known_total, 0)) AS unitKnownTotal, " +
                "SUM(NVL(a.unit_a_effective, 0)) AS unitAEffective, " +
                "SUM(NVL(a.unit_a_total, 0)) AS unitATotal, " +
                "SUM(NVL(a.unit_b_effective, 0)) AS unitBEffective, " +
                "SUM(NVL(a.unit_b_total, 0)) AS unitBTotal, " +
                "SUM(NVL(a.unit_ordinary_effective, 0)) AS unitOrdinaryEffective, " +
                "SUM(NVL(a.unit_ordinary_total, 0)) AS unitOrdinaryTotal, " +
                "SUM(NVL(a.appoint_count, 0)) AS appointCount, " +
                "SUM(NVL(a.total_visits, 0)) AS totalRegCount, " +
                "SUM(NVL(a.return_visits, 0)) AS returnVisits, " +
                "SUM(NVL(a.no_window_count, 0)) AS treatCount " +
                "FROM TR_OUTP_OP a " +
                "WHERE a.stat_date BETWEEN ? AND ? ";

        List<Object> params = new ArrayList<>();
        params.add(request.getStartDate());
        params.add(request.getEndDate());
        if (request.getDeptCode() != null && !request.getDeptCode().isEmpty()) {
            sql += "AND a.dept_code = ? ";
            params.add(request.getDeptCode());
        }

        try {
            Map<String, Object> result = jdbcTemplate.queryForMap(sql, params.toArray());
            OverviewData overview = buildOverviewData(result);
            fillSelfPayAndWaitingTime(overview, request);
            return overview;
        } catch (Exception e) {
            log.warn("JdbcTemplate 查询失败，回退到 Mock 数据", e);
            return queryOverviewMock(request);
        }
    }

    /** 智慧结算率与平均等候时长独立查询，单表异常不影响其他概览指标 */
    private void fillSelfPayAndWaitingTime(OverviewData overview, OutpatientOperationRequest request) {
        try {
            Map<String, Object> selfPay = operationMapper.queryDailySelfPay(
                    sqlDay(request.getStartDate()), sqlDay(request.getEndDate()));
            int selfPayTotal = selfPay != null ? getInt(selfPay, "selfPayTotal") : 0;
            int selfSettleCount = selfPay != null ? getInt(selfPay, "selfSettleCount") : 0;
            overview.setSelfPayTotal(selfPayTotal);
            overview.setSelfSettleCount(selfSettleCount);
            overview.setExamRate(calcRate(selfSettleCount, selfPayTotal));
        } catch (Exception e) {
            log.warn("查询智慧结算率失败", e);
        }
        try {
            Double avgWait = operationMapper.queryAvgWaitingTime(
                    sqlDay(request.getStartDate()), sqlDay(request.getEndDate()));
            overview.setEfficiency(avgWait != null ? avgWait : 0.0);
        } catch (Exception e) {
            log.warn("查询平均等候时长失败(检查TR_HRAP_OPD_OVERVIEW是否存在)", e);
        }
    }

    private PageResult<TableItem> queryTableByJdbc(OutpatientOperationRequest request, Integer page, Integer pageSize) {
        log.info("使用 JdbcTemplate 查询表格数据");

        String baseSql = "SELECT d.dept_code AS deptCode, d.dept_name AS deptName, " +
                "SUM(NVL(a.total_visits, 0)) - SUM(NVL(a.return_visits, 0)) AS totalVisits, " +
                "COUNT(DISTINCT a.clinic_name) AS visitCount, " +
                "COUNT(DISTINCT CASE WHEN a.category_mark = '名医专家' THEN a.clinic_name END) AS famousExpert, " +
                "COUNT(DISTINCT CASE WHEN a.category_mark = '特需专家' THEN a.clinic_name END) AS specialExpert, " +
                "COUNT(DISTINCT CASE WHEN a.category_mark = '知名专家' THEN a.clinic_name END) AS knownExpert, " +
                "COUNT(DISTINCT CASE WHEN a.category_mark = '专家A类' THEN a.clinic_name END) AS expertA, " +
                "COUNT(DISTINCT CASE WHEN a.category_mark = '专家B类' THEN a.clinic_name END) AS expertB, " +
                "COUNT(DISTINCT CASE WHEN a.category_mark = '普通门诊' THEN a.clinic_name END) AS ordinary, " +
                "SUM(NVL(a.unit_famous_effective, 0)) AS unitFamousEffective, " +
                "SUM(NVL(a.unit_famous_total, 0)) AS unitFamousTotal, " +
                "SUM(NVL(a.unit_special_effective, 0)) AS unitSpecialEffective, " +
                "SUM(NVL(a.unit_special_total, 0)) AS unitSpecialTotal, " +
                "SUM(NVL(a.unit_known_effective, 0)) AS unitKnownEffective, " +
                "SUM(NVL(a.unit_known_total, 0)) AS unitKnownTotal, " +
                "SUM(NVL(a.unit_a_effective, 0)) AS unitAEffective, " +
                "SUM(NVL(a.unit_a_total, 0)) AS unitATotal, " +
                "SUM(NVL(a.unit_b_effective, 0)) AS unitBEffective, " +
                "SUM(NVL(a.unit_b_total, 0)) AS unitBTotal, " +
                "SUM(NVL(a.unit_ordinary_effective, 0)) AS unitOrdinaryEffective, " +
                "SUM(NVL(a.unit_ordinary_total, 0)) AS unitOrdinaryTotal, " +
                "SUM(NVL(a.appoint_count, 0)) AS appointCount, " +
                "SUM(NVL(a.total_visits, 0)) AS totalRegCount, " +
                "SUM(NVL(a.return_visits, 0)) AS returnVisits, " +
                "SUM(NVL(a.no_window_count, 0)) AS treatCount, " +
                // 平均等候时长: tr_hrap_opd_waiting_time.waiting_time按stat_date+dept_code关联,空取0
                "ROUND(AVG(NVL(w.waiting_time, 0)), 1) AS efficiency " +
                "FROM TR_OUTP_OP a " +
                "LEFT JOIN TR_DEPT_DICT d ON a.dept_code = d.dept_code " +
                "LEFT JOIN tr_hrap_opd_waiting_time w ON w.stat_date = a.stat_date AND w.dept_code = a.dept_code " +
                "WHERE a.stat_date BETWEEN ? AND ? ";

        List<Object> params = new ArrayList<>();
        params.add(request.getStartDate());
        params.add(request.getEndDate());
        if (request.getDeptCode() != null && !request.getDeptCode().isEmpty()) {
            baseSql += "AND a.dept_code = ? ";
            params.add(request.getDeptCode());
        }
        if (request.getDeptName() != null && !request.getDeptName().isEmpty()) {
            baseSql += "AND d.dept_name LIKE '%' || ? || '%' ";
            params.add(request.getDeptName());
        }
        baseSql += "GROUP BY d.dept_code, d.dept_name ORDER BY totalVisits DESC";

        String pageSql = OraclePageUtil.wrapOffsetFetchPage(baseSql, page, pageSize);

        try {
            List<TableItem> list = jdbcTemplate.query(pageSql, new RowMapper<TableItem>() {
                @Override
                public TableItem mapRow(ResultSet rs, int rowNum) throws SQLException {
                    return mapResultSetToTableItem(rs);
                }
            }, params.toArray());

            String countSql = "SELECT COUNT(DISTINCT dept_code) FROM TR_OUTP_OP WHERE stat_date BETWEEN ? AND ? ";
            List<Object> countParams = new ArrayList<>();
            countParams.add(request.getStartDate());
            countParams.add(request.getEndDate());
            if (request.getDeptCode() != null && !request.getDeptCode().isEmpty()) {
                countSql += "AND dept_code = ? ";
                countParams.add(request.getDeptCode());
            }
            Long total = jdbcTemplate.queryForObject(countSql, Long.class, countParams.toArray());

            return PageResult.of(list, total != null ? total : 0L, page, pageSize);
        } catch (Exception e) {
            log.warn("查询失败", e);
            return queryTableMock(request, page, pageSize);
        }
    }

    // ==================== MyBatis-Plus 模式 ====================

    private OverviewData queryOverviewByMybatisPlus(OutpatientOperationRequest request) {
        try {
            OutpatientOperationEntity entity = operationMapper.querySummaryByDateAndDept(
                    sqlDay(request.getStartDate()),
                    sqlDay(request.getEndDate()),
                    request.getDeptCode());
            OverviewData overview = buildOverviewData(entity);
            fillSelfPayAndWaitingTime(overview, request);
            return overview;
        } catch (Exception e) {
            log.warn("查询概览数据失败", e);
            return buildOverviewData(new OutpatientOperationEntity());
        }
    }

    private PageResult<TableItem> queryTableByMybatisPlus(OutpatientOperationRequest request, Integer page, Integer pageSize) {
        try {
            List<OutpatientOperationEntity> rows = operationMapper.queryGroupByDept(
                    sqlDay(request.getStartDate()),
                    sqlDay(request.getEndDate()),
                    request.getDeptCode(),
                    request.getDeptName());

            List<TableItem> allItems = new ArrayList<>();
            for (OutpatientOperationEntity row : rows) {
                allItems.add(buildTableItem(row));
            }

            int total = allItems.size();
            int start = (page - 1) * pageSize;
            int end = Math.min(start + pageSize, total);
            List<TableItem> pageList = start < total ? allItems.subList(start, end) : new ArrayList<>();

            return PageResult.of(pageList, (long) total, page, pageSize);
        } catch (Exception e) {
            log.warn("查询表格数据失败", e);
            return PageResult.of(new ArrayList<>(), 0L, page, pageSize);
        }
    }

    // ==================== 工具方法 ====================

    /** 从 Map（JDBC 模式）构建 OverviewData */
    private OverviewData buildOverviewData(Map<String, Object> map) {
        if (map == null) {
            map = new java.util.HashMap<>();
        }
        int totalVisits = getInt(map, "totalVisits");
        int famousExpert = getInt(map, "famousExpert");
        int specialExpert = getInt(map, "specialExpert");
        int knownExpert = getInt(map, "knownExpert");
        int expertA = getInt(map, "expertA");
        int expertB = getInt(map, "expertB");
        int ordinary = getInt(map, "ordinary");
        int treatCount = getInt(map, "treatCount");
        int returnVisits = getInt(map, "returnVisits");
        int grossVisits = getInt(map, "grossVisits");
        int visitCount = getInt(map, "visitCount");

        // 有效出诊单元 = 所有 unit_??_effective 之和
        int effectiveUnits = getInt(map, "unitFamousEffective")
                + getInt(map, "unitSpecialEffective")
                + getInt(map, "unitKnownEffective")
                + getInt(map, "unitAEffective")
                + getInt(map, "unitBEffective")
                + getInt(map, "unitOrdinaryEffective");
        // 出诊单元总数 = 所有 unit_??_total 之和
        int totalUnits = getInt(map, "unitFamousTotal")
                + getInt(map, "unitSpecialTotal")
                + getInt(map, "unitKnownTotal")
                + getInt(map, "unitATotal")
                + getInt(map, "unitBTotal")
                + getInt(map, "unitOrdinaryTotal");

        OverviewData overview = new OverviewData();
        overview.setTotalVisits(totalVisits);
        // 预约诊疗率 = 非窗口挂号数(已排除退号)/门诊量
        overview.setAppointmentRate(calcRate(treatCount, totalVisits - returnVisits));
        int apptRegCount = getInt(map, "appointCount");
        int totalRegCount = getInt(map, "totalRegCount");
        overview.setApptRegRate(calcRate(apptRegCount, totalRegCount));
        overview.setApptRegCount(apptRegCount);
        overview.setTotalRegCount(totalRegCount);
        overview.setGrossVisits(grossVisits);
        overview.setReturnVisits(returnVisits);
        overview.setTreatCount(treatCount);
        overview.setSelfSettleCount(getInt(map, "selfSettleCount"));
        overview.setSelfPayTotal(getInt(map, "selfPayTotal"));
        overview.setVisitCount(visitCount);
        overview.setExamRate(calcRate(getInt(map, "selfSettleCount"), getInt(map, "selfPayTotal")));
        overview.setEfficiency(getDbl(map, "efficiency"));
        overview.setEffectiveUnits(effectiveUnits);
        overview.setTotalUnits(totalUnits);
        overview.setFamousExpert(famousExpert);
        overview.setSpecialExpert(specialExpert);
        overview.setKnownExpert(knownExpert);
        overview.setExpertA(expertA);
        overview.setExpertB(expertB);
        overview.setOrdinary(ordinary);
        overview.setUnitFamousEffective(getInt(map, "unitFamousEffective"));
        overview.setUnitFamousTotal(getInt(map, "unitFamousTotal"));
        overview.setUnitSpecialEffective(getInt(map, "unitSpecialEffective"));
        overview.setUnitSpecialTotal(getInt(map, "unitSpecialTotal"));
        overview.setUnitKnownEffective(getInt(map, "unitKnownEffective"));
        overview.setUnitKnownTotal(getInt(map, "unitKnownTotal"));
        overview.setUnitAEffective(getInt(map, "unitAEffective"));
        overview.setUnitATotal(getInt(map, "unitATotal"));
        overview.setUnitBEffective(getInt(map, "unitBEffective"));
        overview.setUnitBTotal(getInt(map, "unitBTotal"));
        overview.setUnitOrdinaryEffective(getInt(map, "unitOrdinaryEffective"));
        overview.setUnitOrdinaryTotal(getInt(map, "unitOrdinaryTotal"));
        return overview;
    }

    /** 从 Entity（MyBatis 模式）构建 OverviewData */
    private OverviewData buildOverviewData(OutpatientOperationEntity entity) {
        if (entity == null) {
            return new OverviewData();
        }
        int totalVisits = entity.getTotalVisits() != null ? entity.getTotalVisits() : 0;
        int famousExpert = entity.getFamousExpert() != null ? entity.getFamousExpert() : 0;
        int specialExpert = entity.getSpecialExpert() != null ? entity.getSpecialExpert() : 0;
        int knownExpert = entity.getKnownExpert() != null ? entity.getKnownExpert() : 0;
        int expertA = entity.getExpertA() != null ? entity.getExpertA() : 0;
        int expertB = entity.getExpertB() != null ? entity.getExpertB() : 0;
        int ordinary = entity.getOrdinary() != null ? entity.getOrdinary() : 0;
        int returnVisits = entity.getReturnVisits() != null ? entity.getReturnVisits() : 0;
        int treatCount = entity.getTreatCount() != null ? entity.getTreatCount() : 0;
        int grossVisits = entity.getGrossVisits() != null ? entity.getGrossVisits() : totalVisits + returnVisits;
        int visitCount = entity.getVisitCount() != null ? entity.getVisitCount() : 0;

        int effectiveUnits = sumNonNull(
                entity.getUnitFamousEffective(), entity.getUnitSpecialEffective(),
                entity.getUnitKnownEffective(), entity.getUnitAEffective(),
                entity.getUnitBEffective(), entity.getUnitOrdinaryEffective());
        int totalUnits = sumNonNull(
                entity.getUnitFamousTotal(), entity.getUnitSpecialTotal(),
                entity.getUnitKnownTotal(), entity.getUnitATotal(),
                entity.getUnitBTotal(), entity.getUnitOrdinaryTotal());

        OverviewData overview = new OverviewData();
        overview.setTotalVisits(totalVisits);
        // 预约诊疗率 = 非窗口挂号数(已排除退号)/门诊量(totalVisits在SQL已=total_visits-return_visits)
        overview.setAppointmentRate(calcRate(treatCount, totalVisits));
        int apptRegCount = entity.getAppointCount() != null ? entity.getAppointCount() : 0;
        int totalRegCount = entity.getTotalRegCount() != null ? entity.getTotalRegCount() : 0;
        overview.setApptRegRate(calcRate(apptRegCount, totalRegCount));
        overview.setApptRegCount(apptRegCount);
        overview.setTotalRegCount(totalRegCount);
        overview.setGrossVisits(grossVisits);
        overview.setReturnVisits(returnVisits);
        overview.setTreatCount(treatCount);
        overview.setVisitCount(visitCount);
        // 智慧结算率 = 自助结算数/自助缴费总数
        int selfSettleCount = entity.getSelfSettleCount() != null ? entity.getSelfSettleCount() : 0;
        int selfPayTotal = entity.getSelfPayTotal() != null ? entity.getSelfPayTotal() : 0;
        overview.setExamRate(calcRate(selfSettleCount, selfPayTotal));
        overview.setEfficiency(entity.getEfficiency() != null ? entity.getEfficiency() : 0.0);
        overview.setEffectiveUnits(effectiveUnits);
        overview.setTotalUnits(totalUnits);
        overview.setFamousExpert(famousExpert);
        overview.setSpecialExpert(specialExpert);
        overview.setKnownExpert(knownExpert);
        overview.setExpertA(expertA);
        overview.setExpertB(expertB);
        overview.setOrdinary(ordinary);
        overview.setUnitFamousEffective(entity.getUnitFamousEffective() != null ? entity.getUnitFamousEffective() : 0);
        overview.setUnitFamousTotal(entity.getUnitFamousTotal() != null ? entity.getUnitFamousTotal() : 0);
        overview.setUnitSpecialEffective(entity.getUnitSpecialEffective() != null ? entity.getUnitSpecialEffective() : 0);
        overview.setUnitSpecialTotal(entity.getUnitSpecialTotal() != null ? entity.getUnitSpecialTotal() : 0);
        overview.setUnitKnownEffective(entity.getUnitKnownEffective() != null ? entity.getUnitKnownEffective() : 0);
        overview.setUnitKnownTotal(entity.getUnitKnownTotal() != null ? entity.getUnitKnownTotal() : 0);
        overview.setUnitAEffective(entity.getUnitAEffective() != null ? entity.getUnitAEffective() : 0);
        overview.setUnitATotal(entity.getUnitATotal() != null ? entity.getUnitATotal() : 0);
        overview.setUnitBEffective(entity.getUnitBEffective() != null ? entity.getUnitBEffective() : 0);
        overview.setUnitBTotal(entity.getUnitBTotal() != null ? entity.getUnitBTotal() : 0);
        overview.setUnitOrdinaryEffective(entity.getUnitOrdinaryEffective() != null ? entity.getUnitOrdinaryEffective() : 0);
        overview.setUnitOrdinaryTotal(entity.getUnitOrdinaryTotal() != null ? entity.getUnitOrdinaryTotal() : 0);
        return overview;
    }

    private TableItem buildTableItem(OutpatientOperationEntity entity) {
        if (entity == null) {
            return new TableItem();
        }
        int famousExpert = entity.getFamousExpert() != null ? entity.getFamousExpert() : 0;
        int specialExpert = entity.getSpecialExpert() != null ? entity.getSpecialExpert() : 0;
        int knownExpert = entity.getKnownExpert() != null ? entity.getKnownExpert() : 0;
        int expertA = entity.getExpertA() != null ? entity.getExpertA() : 0;
        int expertB = entity.getExpertB() != null ? entity.getExpertB() : 0;
        int ordinary = entity.getOrdinary() != null ? entity.getOrdinary() : 0;
        int treatCount = entity.getTreatCount() != null ? entity.getTreatCount() : 0;
        int returnVisits = entity.getReturnVisits() != null ? entity.getReturnVisits() : 0;
        int visitCount = entity.getVisitCount() != null ? entity.getVisitCount() : 0;

        int effectiveUnits = sumNonNull(
                entity.getUnitFamousEffective(), entity.getUnitSpecialEffective(),
                entity.getUnitKnownEffective(), entity.getUnitAEffective(),
                entity.getUnitBEffective(), entity.getUnitOrdinaryEffective());
        int totalUnits = sumNonNull(
                entity.getUnitFamousTotal(), entity.getUnitSpecialTotal(),
                entity.getUnitKnownTotal(), entity.getUnitATotal(),
                entity.getUnitBTotal(), entity.getUnitOrdinaryTotal());

        TableItem item = new TableItem();
        item.setDeptCode(entity.getDeptCode());
        item.setDeptName(entity.getDeptName());
        item.setTotalVisits(entity.getTotalVisits() != null ? entity.getTotalVisits() : 0);
        item.setAppointmentRate(calcRate(treatCount, item.getTotalVisits()));
        int apptRegCount = entity.getAppointCount() != null ? entity.getAppointCount() : 0;
        int totalRegCount = entity.getTotalRegCount() != null ? entity.getTotalRegCount() : 0;
        item.setApptRegRate(calcRate(apptRegCount, totalRegCount));
        item.setApptRegCount(apptRegCount);
        item.setTotalRegCount(totalRegCount);
        item.setVisitCount(visitCount);
        item.setEfficiency(entity.getEfficiency() != null ? entity.getEfficiency() : 0.0);
        item.setEffectiveUnits(effectiveUnits);
        item.setTotalUnits(totalUnits);
        item.setFamousExpert(famousExpert);
        item.setSpecialExpert(specialExpert);
        item.setKnownExpert(knownExpert);
        item.setExpertA(expertA);
        item.setExpertB(expertB);
        item.setOrdinary(ordinary);
        item.setUnitFamousEffective(entity.getUnitFamousEffective() != null ? entity.getUnitFamousEffective() : 0);
        item.setUnitFamousTotal(entity.getUnitFamousTotal() != null ? entity.getUnitFamousTotal() : 0);
        item.setUnitSpecialEffective(entity.getUnitSpecialEffective() != null ? entity.getUnitSpecialEffective() : 0);
        item.setUnitSpecialTotal(entity.getUnitSpecialTotal() != null ? entity.getUnitSpecialTotal() : 0);
        item.setUnitKnownEffective(entity.getUnitKnownEffective() != null ? entity.getUnitKnownEffective() : 0);
        item.setUnitKnownTotal(entity.getUnitKnownTotal() != null ? entity.getUnitKnownTotal() : 0);
        item.setUnitAEffective(entity.getUnitAEffective() != null ? entity.getUnitAEffective() : 0);
        item.setUnitATotal(entity.getUnitATotal() != null ? entity.getUnitATotal() : 0);
        item.setUnitBEffective(entity.getUnitBEffective() != null ? entity.getUnitBEffective() : 0);
        item.setUnitBTotal(entity.getUnitBTotal() != null ? entity.getUnitBTotal() : 0);
        item.setUnitOrdinaryEffective(entity.getUnitOrdinaryEffective() != null ? entity.getUnitOrdinaryEffective() : 0);
        item.setUnitOrdinaryTotal(entity.getUnitOrdinaryTotal() != null ? entity.getUnitOrdinaryTotal() : 0);
        return item;
    }

    private TableItem mapResultSetToTableItem(ResultSet rs) throws SQLException {
        int famousExpert = rs.getInt("FAMOUSEXPERT");
        int specialExpert = rs.getInt("SPECIALEXPERT");
        int knownExpert = rs.getInt("KNOWNEXPERT");
        int expertA = rs.getInt("EXPERTA");
        int expertB = rs.getInt("EXPERTB");
        int ordinary = rs.getInt("ORDINARY");
        int treatCount = rs.getInt("TREATCOUNT");
        int returnVisits = rs.getInt("RETURNVISITS");
        int visitCount = rs.getInt("VISITCOUNT");

        int effectiveUnits = rs.getInt("UNITFAMOUSEFFECTIVE")
                + rs.getInt("UNITSPECIALEFFECTIVE")
                + rs.getInt("UNITKNOWNEFFECTIVE")
                + rs.getInt("UNITAEFFECTIVE")
                + rs.getInt("UNITBEFFECTIVE")
                + rs.getInt("UNITORDINARYEFFECTIVE");
        int totalUnits = rs.getInt("UNITFAMOUSTOTAL")
                + rs.getInt("UNITSPECIALTOTAL")
                + rs.getInt("UNITKNOWNTOTAL")
                + rs.getInt("UNITATOTAL")
                + rs.getInt("UNITBTOTAL")
                + rs.getInt("UNITORDINARYTOTAL");

        TableItem item = new TableItem();
        item.setDeptCode(rs.getString("DEPTCODE"));
        item.setDeptName(rs.getString("DEPTNAME"));
        item.setTotalVisits(rs.getInt("TOTALVISITS"));
        item.setAppointmentRate(calcRate(treatCount, item.getTotalVisits()));
        int apptRegCount = rs.getInt("APPOINTCOUNT");
        int totalRegCount = rs.getInt("TOTALREGCOUNT");
        item.setApptRegRate(calcRate(apptRegCount, totalRegCount));
        item.setApptRegCount(apptRegCount);
        item.setTotalRegCount(totalRegCount);
        item.setVisitCount(visitCount);
        item.setEfficiency(rs.getDouble("EFFICIENCY"));
        item.setEffectiveUnits(effectiveUnits);
        item.setTotalUnits(totalUnits);
        item.setFamousExpert(famousExpert);
        item.setSpecialExpert(specialExpert);
        item.setKnownExpert(knownExpert);
        item.setExpertA(expertA);
        item.setExpertB(expertB);
        item.setOrdinary(ordinary);
        item.setUnitFamousEffective(rs.getInt("UNITFAMOUSEFFECTIVE"));
        item.setUnitFamousTotal(rs.getInt("UNITFAMOUSTOTAL"));
        item.setUnitSpecialEffective(rs.getInt("UNITSPECIALEFFECTIVE"));
        item.setUnitSpecialTotal(rs.getInt("UNITSPECIALTOTAL"));
        item.setUnitKnownEffective(rs.getInt("UNITKNOWNEFFECTIVE"));
        item.setUnitKnownTotal(rs.getInt("UNITKNOWNTOTAL"));
        item.setUnitAEffective(rs.getInt("UNITAEFFECTIVE"));
        item.setUnitATotal(rs.getInt("UNITATOTAL"));
        item.setUnitBEffective(rs.getInt("UNITBEFFECTIVE"));
        item.setUnitBTotal(rs.getInt("UNITBTOTAL"));
        item.setUnitOrdinaryEffective(rs.getInt("UNITORDINARYEFFECTIVE"));
        item.setUnitOrdinaryTotal(rs.getInt("UNITORDINARYTOTAL"));
        return item;
    }

    /** 计算百分比字符串，如 "83.10%" */
    private String calcRate(int numerator, int denominator) {
        if (denominator == 0) return "0.00%";
        return String.format("%.2f%%", (numerator * 100.0) / denominator);
    }

    private int sumNonNull(Integer... values) {
        int sum = 0;
        for (Integer v : values) {
            if (v != null) sum += v;
        }
        return sum;
    }

    private Integer getInt(Map<String, Object> map, String key) {
        Object val = map.get(key);
        if (val == null) val = map.get(key.toUpperCase());
        if (val == null) val = map.get(key.toLowerCase());
        if (val == null) return 0;
        if (val instanceof Number) return ((Number) val).intValue();
        try {
            return Integer.parseInt(val.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private Double getDbl(Map<String, Object> map, String key) {
        Object val = map.get(key);
        if (val == null) val = map.get(key.toUpperCase());
        if (val == null) val = map.get(key.toLowerCase());
        if (val == null) return 0.0;
        if (val instanceof Number) return ((Number) val).doubleValue();
        try {
            return Double.parseDouble(val.toString());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }


    /** java.util.Date→java.sql.Date：绑定按DATE类型发送， 避免TIMESTAMP绑定触发的列隐式转换致索引失效 */
    private static java.sql.Date sqlDay(java.util.Date d) {
        return d == null ? null : new java.sql.Date(d.getTime());
    }
}
