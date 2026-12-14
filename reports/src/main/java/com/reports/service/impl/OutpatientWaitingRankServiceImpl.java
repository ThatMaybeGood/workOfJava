package com.reports.service.impl;

import com.reports.config.ReportDataConfig;
import com.reports.dto.common.PageResult;
import com.reports.dto.request.OutpatientWaitingRankRequest;
import com.reports.dto.response.outpatient.waiting.WaitingRankItem;
import com.reports.dto.response.outpatient.waiting.WaitingRankOverview;
import com.reports.mapper.OutpatientWaitingRankMapper;
import com.reports.service.OutpatientWaitingRankService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 候诊排行分析服务实现
 */
@Slf4j
@Service
public class OutpatientWaitingRankServiceImpl implements OutpatientWaitingRankService {

    private final ReportDataConfig dataConfig;
    private final OutpatientWaitingRankMapper waitingRankMapper;

    @Autowired
    public OutpatientWaitingRankServiceImpl(ReportDataConfig dataConfig,
                                            OutpatientWaitingRankMapper waitingRankMapper) {
        this.dataConfig = dataConfig;
        this.waitingRankMapper = waitingRankMapper;
    }

    @Override
    public WaitingRankOverview queryOverview(OutpatientWaitingRankRequest request) {
        if (dataConfig.isMock()) {
            return mockOverview();
        }
        try {
            WaitingRankOverview overview = waitingRankMapper.queryOverview(
                    sqlDay(rangeStart(request)), sqlDay(rangeEnd(request)));
            return overview != null ? overview : new WaitingRankOverview();
        } catch (Exception e) {
            log.warn("[候诊排行分析] 查询概览失败", e);
            return new WaitingRankOverview();
        }
    }

    @Override
    public PageResult<WaitingRankItem> queryDeptRank(OutpatientWaitingRankRequest request, Integer page, Integer pageSize) {
        int currentPage = page == null || page < 1 ? 1 : page;
        int size = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 500);
        if (dataConfig.isMock()) {
            return mockTable(currentPage, size);
        }
        try {
            List<WaitingRankItem> all = waitingRankMapper.queryDeptRank(
                    sqlDay(rangeStart(request)), sqlDay(rangeEnd(request)),
                    trimToNull(request.getDeptCode()), trimToNull(request.getDeptName()),
                    request.getSortField(), request.getSortDir());
            if (all == null) {
                all = new ArrayList<>();
            }
            int total = all.size();
            int start = Math.min((currentPage - 1) * size, total);
            int end = Math.min(start + size, total);
            return PageResult.of(new ArrayList<>(all.subList(start, end)), (long) total, currentPage, size);
        } catch (Exception e) {
            log.warn("[候诊排行分析] 查询科室排行失败", e);
            return PageResult.of(new ArrayList<>(), 0L, currentPage, size);
        }
    }

    private Date rangeStart(OutpatientWaitingRankRequest request) {
        if (request.getStartDate() != null) {
            return request.getStartDate();
        }
        Date now = new Date();
        return request.getEndDate() != null ? request.getEndDate() : now;
    }

    private Date rangeEnd(OutpatientWaitingRankRequest request) {
        return request.getEndDate() != null ? request.getEndDate() : new Date();
    }

    /** Date→java.sql.Date：按DATE类型绑定，避免TIMESTAMP绑定导致stat_date列隐式转换走不了索引 */
    private static java.sql.Date sqlDay(Date d) {
        return d == null ? null : new java.sql.Date(d.getTime());
    }

    private static String trimToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }

    private WaitingRankOverview mockOverview() {
        WaitingRankOverview overview = new WaitingRankOverview();
        overview.setAvgWaitingTime(26.80);
        overview.setWaitingCount(142L);
        return overview;
    }

    private PageResult<WaitingRankItem> mockTable(int page, int pageSize) {
        String[][] depts = {
                {"0501", "眼科门诊"}, {"0401", "儿科门诊"}, {"0301", "妇科门诊"},
                {"0205", "肝胆胰外科门诊"}, {"0204", "心脏血管外科门诊"}, {"0203", "神经外科门诊"},
                {"0202", "泌尿外科门诊"}, {"0201", "骨科门诊"}, {"0105", "内分泌科门诊"},
                {"0104", "神经内科门诊"}, {"0103", "消化内科门诊"}, {"0101", "心血管内科门诊"}
        };
        List<WaitingRankItem> all = new ArrayList<>();
        for (int i = 0; i < depts.length; i++) {
            WaitingRankItem item = new WaitingRankItem();
            item.setRankNum(i + 1);
            item.setDeptCode(depts[i][0]);
            item.setDeptName(depts[i][1]);
            item.setAvgWaitingTime(Math.round((18.5 + i * 2.3) * 100.0) / 100.0);
            item.setWaitingCount(12L + i);
            all.add(item);
        }
        int total = all.size();
        int start = Math.min((page - 1) * pageSize, total);
        int end = Math.min(start + pageSize, total);
        return PageResult.of(new ArrayList<>(all.subList(start, end)), (long) total, page, pageSize);
    }

}
