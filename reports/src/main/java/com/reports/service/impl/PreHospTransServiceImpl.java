package com.reports.service.impl;

import com.reports.config.HisMidTableSwitchConfig;
import com.reports.config.ReportDataConfig;
import com.reports.dto.request.PreHospTransRequest;
import com.reports.dto.response.cash.prehosp.PreHospTransItem;
import com.reports.entity.PreHospOperEntity;
import com.reports.enums.ResultCode;
import com.reports.exception.BusinessException;
import com.reports.mapper.PreHospOperMapper;
import com.reports.mapper.PreHospTransMidMapper;
import com.reports.service.PreHospTransHisService;
import com.reports.service.PreHospTransService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 院前转住院统计服务实现(报表库侧)
 * 维护表/人员字典在报表库, 统计在HIS(经PreHospTransHisService切换), 只统计维护的有效操作员
 * 开关 reports.his-mid-table.pre-hosp-trans=true 时统计改查报表库中间表tr_prehosp_trans_d
 */
@Slf4j
@Service
public class PreHospTransServiceImpl implements PreHospTransService {

    private final ReportDataConfig dataConfig;
    private final HisMidTableSwitchConfig midTableSwitch;
    private final PreHospOperMapper preHospOperMapper;
    private final PreHospTransMidMapper preHospTransMidMapper;
    private final PreHospTransHisService preHospTransHisService;

    @Autowired
    public PreHospTransServiceImpl(ReportDataConfig dataConfig, HisMidTableSwitchConfig midTableSwitch,
                                   PreHospOperMapper preHospOperMapper,
                                   PreHospTransMidMapper preHospTransMidMapper,
                                   PreHospTransHisService preHospTransHisService) {
        this.dataConfig = dataConfig;
        this.midTableSwitch = midTableSwitch;
        this.preHospOperMapper = preHospOperMapper;
        this.preHospTransMidMapper = preHospTransMidMapper;
        this.preHospTransHisService = preHospTransHisService;
    }

    @Override
    public List<PreHospTransItem> queryStats(PreHospTransRequest request) {
        log.info("查询院前转住院统计，mode={}，midTable={}", dataConfig.getMode(), midTableSwitch.isPreHospTrans());
        if (request.getStartDate() == null || request.getEndDate() == null) {
            return new ArrayList<>();
        }
        try {
            List<String> operatorNos = preHospOperMapper.queryValidOperNos();
            String operatorNo = request.getOperatorNo() == null ? "" : request.getOperatorNo().trim();
            if (operatorNos.isEmpty() || (!operatorNo.isEmpty() && !operatorNos.contains(operatorNo))) {
                return new ArrayList<>();
            }
            String timeDimension = request.getTimeDimension() == null ? "day" : request.getTimeDimension();
            List<PreHospTransItem> rows;
            if (midTableSwitch.isPreHospTrans()) {
                // 中间表模式: 查报表库 tr_prehosp_trans_d(口径同直查HIS)
                rows = preHospTransMidMapper.queryStats(
                        sqlDay(request.getStartDate()), sqlDay(request.getEndDate()),
                        timeDimension, operatorNos, operatorNo);
            } else {
                rows = preHospTransHisService.queryStats(
                        sqlDay(request.getStartDate()), sqlDay(request.getEndDate()),
                        timeDimension, operatorNos, operatorNo);
            }
            fillOperName(rows);
            return rows;
        } catch (Exception e) {
            log.error("查询院前转住院统计失败", e);
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "院前转住院统计查询失败，请稍后重试");
        }
    }

    /** 操作员姓名直读维护表(添加时已落库), 不再回HIS users查询, 空值回退工号 */
    private void fillOperName(List<PreHospTransItem> rows) {
        if (rows.isEmpty()) {
            return;
        }
        Map<String, String> names = new HashMap<>();
        try {
            for (PreHospOperEntity o : preHospOperMapper.queryValidOpers()) {
                if (o.getOperNo() != null && o.getOperName() != null && !o.getOperName().trim().isEmpty()) {
                    names.putIfAbsent(o.getOperNo(), o.getOperName());
                }
            }
        } catch (Exception e) {
            log.warn("读取维护表操作员姓名失败", e);
        }
        for (PreHospTransItem r : rows) {
            r.setOperName(names.getOrDefault(r.getOperNo(), r.getOperNo()));
        }
    }

    /** java.util.Date→java.sql.Date：绑定按DATE类型发送， 避免TIMESTAMP绑定触发的列隐式转换致索引失效 */
    private static java.sql.Date sqlDay(java.util.Date d) {
        return d == null ? null : new java.sql.Date(d.getTime());
    }
}
