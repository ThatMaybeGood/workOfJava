package com.reports.service.impl;

import com.reports.config.ReportDataConfig;
import com.reports.dto.request.OutpatientReceptSlotRequest;
import com.reports.dto.response.common.DeptDictItem;
import com.reports.dto.response.outpatient.recept.OutpatientReceptSlotResponse;
import com.reports.dto.response.outpatient.recept.ReceptSlotOverview;
import com.reports.entity.ReceptSlotHourRow;
import com.reports.mapper.OutpatientReceptSlotMapper;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 挂号接诊时段分析固定24小时整点映射、补零与概览逻辑测试
 */
class OutpatientReceptSlotServiceImplTest {

    private static ReceptSlotHourRow hour(int h, long reg, long recept) {
        ReceptSlotHourRow r = new ReceptSlotHourRow();
        r.setHourNo(h);
        r.setRegCount(reg);
        r.setReceptCount(recept);
        return r;
    }

    private static List<String> allDaySlots() {
        return IntStream.range(0, 24).mapToObj(h -> String.format("%02d:00", h)).collect(Collectors.toList());
    }

    @Test
    void shouldOutputFixed24SlotsAndFillZeroForMissingHours() {
        ReportDataConfig config = new ReportDataConfig();
        config.setMode("mybatis-plus");
        OutpatientReceptSlotMapper mapper = mock(OutpatientReceptSlotMapper.class);
        when(mapper.queryTimeSlotChart(any(Date.class), any(Date.class), any(), any()))
                .thenReturn(Arrays.asList(hour(23, 12, 9), hour(0, 5, 0), hour(10, 50, 45)));
        DeptDictItem dept = new DeptDictItem();
        dept.setDeptCode("1001");
        dept.setDeptName("心血管内科");
        when(mapper.queryDeptOptions(any(Date.class), any(Date.class)))
                .thenReturn(Collections.singletonList(dept));

        OutpatientReceptSlotServiceImpl service = new OutpatientReceptSlotServiceImpl(config, mapper);
        OutpatientReceptSlotResponse resp = service.queryReport(new OutpatientReceptSlotRequest());

        assertEquals(allDaySlots(), resp.getChart().getSlots());
        assertEquals(5L, resp.getChart().getRegCounts().get(0));
        assertEquals(50L, resp.getChart().getRegCounts().get(10));
        assertEquals(12L, resp.getChart().getRegCounts().get(23));
        assertEquals(0L, resp.getChart().getRegCounts().get(1));
        assertEquals(45L, resp.getChart().getReceptCounts().get(10));
        assertEquals(1, resp.getDepts().size());
        assertEquals("心血管内科", resp.getDepts().get(0).getDeptName());
    }

    @Test
    void shouldReturnAllZeroSlotsWhenNoData() {
        ReportDataConfig config = new ReportDataConfig();
        config.setMode("mybatis-plus");
        OutpatientReceptSlotMapper mapper = mock(OutpatientReceptSlotMapper.class);
        when(mapper.queryTimeSlotChart(any(Date.class), any(Date.class), any(), any()))
                .thenReturn(Collections.emptyList());
        when(mapper.queryDeptOptions(any(Date.class), any(Date.class)))
                .thenReturn(Collections.emptyList());

        OutpatientReceptSlotServiceImpl service = new OutpatientReceptSlotServiceImpl(config, mapper);
        OutpatientReceptSlotResponse resp = service.queryReport(new OutpatientReceptSlotRequest());

        assertEquals(24, resp.getChart().getSlots().size());
        assertEquals(24, resp.getChart().getRegCounts().size());
        assertEquals(0L, resp.getChart().getRegCounts().get(0));
        assertEquals(0L, resp.getChart().getReceptCounts().get(23));
        assertEquals(0L, resp.getOverview().getRegCount());
        assertTrue(resp.getDepts().isEmpty());
    }

    @Test
    void shouldFillOverviewFromMapperAndNormalizeNulls() {
        ReportDataConfig config = new ReportDataConfig();
        config.setMode("mybatis-plus");
        OutpatientReceptSlotMapper mapper = mock(OutpatientReceptSlotMapper.class);
        ReceptSlotOverview overview = new ReceptSlotOverview();
        overview.setRegCount(100L);
        overview.setReceptCount(null);
        when(mapper.queryOverview(any(Date.class), any(Date.class), any(), any())).thenReturn(overview);

        OutpatientReceptSlotServiceImpl service = new OutpatientReceptSlotServiceImpl(config, mapper);
        OutpatientReceptSlotResponse resp = service.queryReport(new OutpatientReceptSlotRequest());

        assertNotNull(resp.getOverview());
        assertEquals(100L, resp.getOverview().getRegCount());
        assertEquals(0L, resp.getOverview().getReceptCount());
    }

    @Test
    void shouldBuildMockOverviewFromMockHourRows() {
        ReportDataConfig config = new ReportDataConfig();
        config.setMode("mock");
        OutpatientReceptSlotMapper mapper = mock(OutpatientReceptSlotMapper.class);

        OutpatientReceptSlotServiceImpl service = new OutpatientReceptSlotServiceImpl(config, mapper);
        OutpatientReceptSlotResponse resp = service.queryReport(new OutpatientReceptSlotRequest());

        assertNotNull(resp.getOverview());
        assertEquals(resp.getChart().getRegCounts().stream().mapToLong(Long::longValue).sum(),
                resp.getOverview().getRegCount());
        assertEquals(resp.getChart().getReceptCounts().stream().mapToLong(Long::longValue).sum(),
                resp.getOverview().getReceptCount());
        assertEquals(24, resp.getChart().getSlots().size());
        assertEquals("00:00", resp.getChart().getSlots().get(0));
        assertEquals("23:00", resp.getChart().getSlots().get(23));
        assertTrue(!resp.getDepts().isEmpty());
    }

}
