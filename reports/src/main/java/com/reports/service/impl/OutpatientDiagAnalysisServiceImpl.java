package com.reports.service.impl;

import com.reports.config.ReportDataConfig;
import com.reports.dto.common.PageResult;
import com.reports.dto.request.OutpatientDiagAnalysisRequest;
import com.reports.dto.response.outpatient.diag.DiagAnalysisOverview;
import com.reports.dto.response.outpatient.diag.DiagRankItem;
import com.reports.dto.response.outpatient.diag.OutpatientDiagAnalysisResponse;
import com.reports.mapper.OutpatientDiagAnalysisMapper;
import com.reports.service.OutpatientDiagAnalysisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 门诊诊断分析服务实现
 */
@Slf4j
@Service
public class OutpatientDiagAnalysisServiceImpl implements OutpatientDiagAnalysisService {

    private final ReportDataConfig dataConfig;
    private final OutpatientDiagAnalysisMapper diagAnalysisMapper;

    @Autowired
    public OutpatientDiagAnalysisServiceImpl(ReportDataConfig dataConfig,
                                             OutpatientDiagAnalysisMapper diagAnalysisMapper) {
        this.dataConfig = dataConfig;
        this.diagAnalysisMapper = diagAnalysisMapper;
    }

    @Override
    public OutpatientDiagAnalysisResponse queryReport(OutpatientDiagAnalysisRequest request) {
        log.info("[门诊诊断分析] {} ~ {}, diagName={}",
                request.getStartDate(), request.getEndDate(), request.getDiagName());
        if (dataConfig.isMock()) {
            return mockReport(request);
        }
        OutpatientDiagAnalysisResponse resp = new OutpatientDiagAnalysisResponse();
        try {
            java.sql.Date start = sqlDay(rangeStart(request));
            java.sql.Date end = sqlDay(rangeEnd(request));
            String diagName = trimToNull(request.getDiagName());

            DiagAnalysisOverview overview = diagAnalysisMapper.queryOverview(start, end, diagName);
            resp.setOverview(overview != null ? overview : new DiagAnalysisOverview());

            List<String> names = diagAnalysisMapper.queryDiagNameOptions(start, end);
            resp.setDiagNameOptions(names != null ? names : new ArrayList<>());

            int topN = request.getTopN() == null ? 10 : (request.getTopN() <= 0 ? 10000 : Math.min(request.getTopN(), 10000));
            List<DiagRankItem> topList = diagAnalysisMapper.queryTopDiag(start, end, diagName, topN);
            resp.setTopList(topList != null ? topList : new ArrayList<>());

            List<DiagRankItem> all = diagAnalysisMapper.queryDailyDiag(start, end, diagName);
            if (all == null) {
                all = new ArrayList<>();
            }
            int page = request.getPage() == null || request.getPage() < 1 ? 1 : request.getPage();
            int size = request.getPageSize() == null || request.getPageSize() < 1 ? 10 : Math.min(request.getPageSize(), 500);
            int total = all.size();
            int from = Math.min((page - 1) * size, total);
            int to = Math.min(from + size, total);
            resp.setTable(PageResult.of(new ArrayList<>(all.subList(from, to)), (long) total, page, size));
        } catch (Exception e) {
            log.warn("[门诊诊断分析] 查询失败", e);
            resp.setTable(PageResult.of(new ArrayList<>(), 0L, 1, 10));
        }
        return resp;
    }

    private Date rangeStart(OutpatientDiagAnalysisRequest request) {
        return request.getStartDate() != null ? request.getStartDate()
                : (request.getEndDate() != null ? request.getEndDate() : new Date());
    }

    private Date rangeEnd(OutpatientDiagAnalysisRequest request) {
        return request.getEndDate() != null ? request.getEndDate() : new Date();
    }

    private static java.sql.Date sqlDay(Date d) {
        return d == null ? null : new java.sql.Date(d.getTime());
    }

    private static String trimToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }

    private OutpatientDiagAnalysisResponse mockReport(OutpatientDiagAnalysisRequest request) {
        OutpatientDiagAnalysisResponse resp = new OutpatientDiagAnalysisResponse();
        String[][] seed = {
                {"2026-12-14", "高血压", "320"},
                {"2026-12-14", "急性上呼吸道感染", "286"},
                {"2026-12-14", "2型糖尿病", "215"},
                {"2026-12-13", "高血压", "298"},
                {"2026-12-13", "慢性胃炎", "178"},
                {"2026-12-13", "急性上呼吸道感染", "265"},
                {"2026-12-12", "2型糖尿病", "198"},
                {"2026-12-12", "高血压", "305"},
                {"2026-12-12", "眩晕病", "152"},
                {"2026-12-11", "腰痛", "136"},
                {"2026-12-11", "高血压", "312"},
                {"2026-12-11", "心绞痛", "118"}
        };
        String diagName = trimToNull(request.getDiagName());
        List<DiagRankItem> all = new ArrayList<>();
        for (String[] s : seed) {
            if (diagName != null && !diagName.equals(s[1])) continue;
            DiagRankItem item = new DiagRankItem();
            item.setStatDate(s[0]);
            item.setDiagName(s[1]);
            item.setDiagCount(Long.parseLong(s[2]));
            all.add(item);
        }
        int topLimit = request.getTopN() == null ? 10 : (request.getTopN() <= 0 ? Integer.MAX_VALUE : request.getTopN());
        List<DiagRankItem> topList = all.stream()
                .collect(Collectors.groupingBy(DiagRankItem::getDiagName, Collectors.summingLong(DiagRankItem::getDiagCount)))
                .entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(topLimit)
                .map(e -> {
                    DiagRankItem item = new DiagRankItem();
                    item.setDiagName(e.getKey());
                    item.setDiagCount(e.getValue());
                    return item;
                }).collect(Collectors.toList());
        resp.setTopList(topList);
        resp.setDiagNameOptions(Arrays.asList("高血压", "急性上呼吸道感染", "2型糖尿病", "慢性胃炎", "眩晕病", "腰痛", "心绞痛"));

        DiagAnalysisOverview ov = new DiagAnalysisOverview();
        ov.setTotalCount(all.stream().mapToLong(DiagRankItem::getDiagCount).sum());
        ov.setVisitCount((long) (ov.getTotalCount() * 0.92));
        ov.setDistinctDiagCount((long) topList.size());
        ov.setTopDiagName(topList.isEmpty() ? "-" : topList.get(0).getDiagName());
        ov.setTopDiagCount(topList.isEmpty() ? 0L : topList.get(0).getDiagCount());
        resp.setOverview(ov);

        int page = request.getPage() == null ? 1 : request.getPage();
        int size = request.getPageSize() == null ? 10 : request.getPageSize();
        int from = Math.min((page - 1) * size, all.size());
        int to = Math.min(from + size, all.size());
        resp.setTable(PageResult.of(new ArrayList<>(all.subList(from, to)), (long) all.size(), page, size));
        return resp;
    }

}
