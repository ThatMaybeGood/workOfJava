package com.reports.service.impl;

import com.reports.config.ReportDataConfig;
import com.reports.dto.request.OutpatientReceptSlotRequest;
import com.reports.dto.response.common.DeptDictItem;
import com.reports.dto.response.outpatient.recept.OutpatientReceptSlotResponse;
import com.reports.dto.response.outpatient.recept.ReceptSlotChart;
import com.reports.dto.response.outpatient.recept.ReceptSlotOverview;
import com.reports.entity.ReceptSlotHourRow;
import com.reports.mapper.OutpatientReceptSlotMapper;
import com.reports.service.OutpatientReceptSlotService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 挂号接诊时段分析服务实现
 */
@Slf4j
@Service
public class OutpatientReceptSlotServiceImpl implements OutpatientReceptSlotService {

    private static final int HOURS_PER_DAY = 24;

    private final ReportDataConfig dataConfig;
    private final OutpatientReceptSlotMapper receptSlotMapper;

    @Autowired
    public OutpatientReceptSlotServiceImpl(ReportDataConfig dataConfig,
                                           OutpatientReceptSlotMapper receptSlotMapper) {
        this.dataConfig = dataConfig;
        this.receptSlotMapper = receptSlotMapper;
    }

    @Override
    public OutpatientReceptSlotResponse queryReport(OutpatientReceptSlotRequest request) {
        log.info("[挂号接诊时段分析] {} ~ {}, dept={}",
                request.getStartDate(), request.getEndDate(), request.getDeptCode());
        OutpatientReceptSlotResponse resp = new OutpatientReceptSlotResponse();
        try {
            boolean mock = dataConfig.isMock();
            java.sql.Date start = sqlDay(rangeStart(request));
            java.sql.Date end = sqlDay(rangeEnd(request));
            String deptCode = trimToNull(request.getDeptCode());
            List<ReceptSlotHourRow> hourRows = mock
                    ? mockHourRows()
                    : receptSlotMapper.queryTimeSlotChart(start, end, deptCode, null);
            resp.setChart(buildChart(hourRows));
            resp.setOverview(normalizeOverview(mock
                    ? buildMockOverview(hourRows)
                    : receptSlotMapper.queryOverview(start, end, deptCode, null)));
            resp.setDepts(mock ? mockDepts() : receptSlotMapper.queryDeptOptions(start, end));
        } catch (Exception e) {
            log.warn("[挂号接诊时段分析] 查询失败", e);
        }
        return resp;
    }

    /** 空值兜底为0 */
    private ReceptSlotOverview normalizeOverview(ReceptSlotOverview o) {
        if (o == null) {
            return new ReceptSlotOverview();
        }
        if (o.getRegCount() == null) {
            o.setRegCount(0L);
        }
        if (o.getReceptCount() == null) {
            o.setReceptCount(0L);
        }
        return o;
    }

    /** Mock概览：人次由趋势数据汇总 */
    private ReceptSlotOverview buildMockOverview(List<ReceptSlotHourRow> rows) {
        ReceptSlotOverview o = new ReceptSlotOverview();
        long reg = 0L;
        long recept = 0L;
        for (ReceptSlotHourRow r : rows) {
            reg += r.getRegCount() != null ? r.getRegCount() : 0L;
            recept += r.getReceptCount() != null ? r.getReceptCount() : 0L;
        }
        o.setRegCount(reg);
        o.setReceptCount(recept);
        return o;
    }

    /** 固定输出 00:00 ~ 23:00 共24个整点，无数据时段补 0 */
    private ReceptSlotChart buildChart(List<ReceptSlotHourRow> rows) {
        Map<Integer, ReceptSlotHourRow> byHour = new HashMap<>();
        if (rows != null) {
            for (ReceptSlotHourRow r : rows) {
                if (r.getHourNo() != null) {
                    byHour.put(r.getHourNo(), r);
                }
            }
        }
        ReceptSlotChart chart = new ReceptSlotChart();
        for (int h = 0; h < HOURS_PER_DAY; h++) {
            ReceptSlotHourRow r = byHour.get(h);
            chart.getSlots().add(String.format("%02d:00", h));
            chart.getRegCounts().add(r != null && r.getRegCount() != null ? r.getRegCount() : 0L);
            chart.getReceptCounts().add(r != null && r.getReceptCount() != null ? r.getReceptCount() : 0L);
        }
        return chart;
    }

    private Date rangeStart(OutpatientReceptSlotRequest request) {
        return request.getStartDate() != null ? request.getStartDate()
                : (request.getEndDate() != null ? request.getEndDate() : new Date());
    }

    private Date rangeEnd(OutpatientReceptSlotRequest request) {
        return request.getEndDate() != null ? request.getEndDate() : new Date();
    }

    private static java.sql.Date sqlDay(Date d) {
        return d == null ? null : new java.sql.Date(d.getTime());
    }

    private static String trimToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }

    private List<ReceptSlotHourRow> mockHourRows() {
        int[] hours = {7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19};
        long[] regMock = {12, 180, 260, 230, 150, 60, 140, 190, 170, 110, 65, 20, 8};
        long[] recMock = {0, 90, 170, 240, 210, 120, 110, 160, 185, 135, 70, 10, 0};
        List<ReceptSlotHourRow> rows = new ArrayList<>();
        for (int i = 0; i < hours.length; i++) {
            ReceptSlotHourRow r = new ReceptSlotHourRow();
            r.setHourNo(hours[i]);
            r.setRegCount(regMock[i]);
            r.setReceptCount(recMock[i]);
            rows.add(r);
        }
        return rows;
    }

    private List<DeptDictItem> mockDepts() {
        return Arrays.asList(dept("1001", "心血管内科"), dept("1002", "呼吸内科"), dept("1003", "消化内科"));
    }

    private static DeptDictItem dept(String code, String name) {
        DeptDictItem d = new DeptDictItem();
        d.setDeptCode(code);
        d.setDeptName(name);
        return d;
    }

}
