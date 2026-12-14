package com.reports.service.impl;

import com.reports.config.ReportDataConfig;
import com.reports.dto.request.OutpatientReceptSlotRequest;
import com.reports.dto.response.outpatient.recept.OutpatientReceptSlotResponse;
import com.reports.dto.response.outpatient.recept.ReceptSlotChart;
import com.reports.entity.ReceptSlotHourRow;
import com.reports.mapper.OutpatientReceptSlotMapper;
import com.reports.service.OutpatientReceptSlotService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

    private static final int START_HOUR = 8;
    private static final int END_HOUR = 18;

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
            List<ReceptSlotHourRow> hourRows = dataConfig.isMock()
                    ? mockHourRows()
                    : receptSlotMapper.queryTimeSlotChart(
                            sqlDay(rangeStart(request)), sqlDay(rangeEnd(request)),
                            trimToNull(request.getDeptCode()), null);
            resp.setChart(buildChart(hourRows));
        } catch (Exception e) {
            log.warn("[挂号接诊时段分析] 查询失败", e);
        }
        return resp;
    }

    /** 固定输出 08:00 ~ 18:00 每小时一个点，无数据时段补 0 */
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
        for (int h = START_HOUR; h <= END_HOUR; h++) {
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
        long[] regMock = {180, 260, 230, 150, 60, 140, 190, 170, 110, 65, 20};
        long[] recMock = {90, 170, 240, 210, 120, 110, 160, 185, 135, 70, 10};
        List<ReceptSlotHourRow> rows = new java.util.ArrayList<>();
        for (int h = START_HOUR; h <= END_HOUR; h++) {
            ReceptSlotHourRow r = new ReceptSlotHourRow();
            r.setHourNo(h);
            r.setRegCount(regMock[h - START_HOUR]);
            r.setReceptCount(recMock[h - START_HOUR]);
            rows.add(r);
        }
        return rows;
    }

}
