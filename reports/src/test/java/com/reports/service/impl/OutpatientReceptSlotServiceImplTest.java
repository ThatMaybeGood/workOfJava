package com.reports.service.impl;

import com.reports.config.ReportDataConfig;
import com.reports.dto.request.OutpatientReceptSlotRequest;
import com.reports.dto.response.outpatient.recept.OutpatientReceptSlotResponse;
import com.reports.entity.ReceptSlotHourRow;
import com.reports.mapper.OutpatientReceptSlotMapper;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 挂号接诊时段分析固定08:00~18:00整点映射与补零逻辑测试
 */
class OutpatientReceptSlotServiceImplTest {

    private static ReceptSlotHourRow hour(int h, long reg, long recept) {
        ReceptSlotHourRow r = new ReceptSlotHourRow();
        r.setHourNo(h);
        r.setRegCount(reg);
        r.setReceptCount(recept);
        return r;
    }

    @Test
    void shouldFillFixed11SlotsInOrderAndZeroMissingHours() {
        ReportDataConfig config = new ReportDataConfig();
        config.setMode("mybatis-plus");
        OutpatientReceptSlotMapper mapper = mock(OutpatientReceptSlotMapper.class);
        // 模拟Oracle按结束整点分组后的乱序返回：08:00(含07:00前兜底)、10:00(09~10点)、18:00(含17~18点及更晚)
        when(mapper.queryTimeSlotChart(any(Date.class), any(Date.class), any(), any()))
                .thenReturn(Arrays.asList(hour(18, 12, 9), hour(8, 30, 10), hour(10, 50, 45)));

        OutpatientReceptSlotServiceImpl service = new OutpatientReceptSlotServiceImpl(config, mapper);
        OutpatientReceptSlotResponse resp = service.queryReport(new OutpatientReceptSlotRequest());

        assertEquals(Arrays.asList("08:00", "09:00", "10:00", "11:00", "12:00", "13:00",
                        "14:00", "15:00", "16:00", "17:00", "18:00"),
                resp.getChart().getSlots());
        assertEquals(Arrays.asList(30L, 0L, 50L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 12L),
                resp.getChart().getRegCounts());
        assertEquals(Arrays.asList(10L, 0L, 45L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 9L),
                resp.getChart().getReceptCounts());
    }

    @Test
    void shouldReturnAllZeroSlotsWhenNoData() {
        ReportDataConfig config = new ReportDataConfig();
        config.setMode("mybatis-plus");
        OutpatientReceptSlotMapper mapper = mock(OutpatientReceptSlotMapper.class);
        when(mapper.queryTimeSlotChart(any(Date.class), any(Date.class), any(), any()))
                .thenReturn(Collections.emptyList());

        OutpatientReceptSlotServiceImpl service = new OutpatientReceptSlotServiceImpl(config, mapper);
        OutpatientReceptSlotResponse resp = service.queryReport(new OutpatientReceptSlotRequest());

        assertEquals(11, resp.getChart().getSlots().size());
        assertEquals(11, resp.getChart().getRegCounts().size());
        assertEquals(0L, resp.getChart().getRegCounts().get(0));
        assertEquals(0L, resp.getChart().getReceptCounts().get(10));
    }

}
