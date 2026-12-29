package com.reports.service.impl;

import com.reports.dto.common.ApiRequest;
import com.reports.dto.common.ApiResponse;
import com.reports.enums.ResultCode;
import com.reports.exception.BusinessException;
import com.reports.service.GatewayService;
import com.reports.service.handler.ReportHandler;
import com.reports.service.handler.ReportHandlerFactory;
import com.reports.util.SeqUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Map;

/**
 * 网关服务实现
 */
@Slf4j
@Service
public class GatewayServiceImpl implements GatewayService {

    private final ReportHandlerFactory handlerFactory;

    @Autowired
    public GatewayServiceImpl(ReportHandlerFactory handlerFactory) {
        this.handlerFactory = handlerFactory;
    }

    @Override
    @SuppressWarnings("unchecked")
    public ApiResponse<?> process(ApiRequest request) {
        // 验证 method
        if (request == null || request.getHead() == null || !StringUtils.hasText(request.getMethod())) {
            throw new BusinessException(ResultCode.PARAM_MISSING, "请求报文或 method 不能为空");
        }

        String method = request.getMethod();
        SeqUtil.next();
        log.info("开始处理请求，method=[{}]", method);

        // 获取处理器
        ReportHandler handler = handlerFactory.getHandler(method);
        if (handler == null) {
            throw new BusinessException(ResultCode.METHOD_NOT_FOUND, "method=" + method);
        }

        // 查询跨度兜底: 日期范围超一年直接拒绝, 防几年跨度全表扫描拖垮共享库(按月控件上限12个月, 留余量)
        validateDateSpan(request.getBody());

        // 执行处理
        return handler.handle(request);
    }

    private void validateDateSpan(Object body) {
        if (!(body instanceof Map)) {
            return;
        }
        Map<?, ?> map = (Map<?, ?>) body;
        boolean dayGrain = "day".equals(map.get("timeDimension")) || "day".equals(map.get("dimension"))
                || isTimeTypeDay(map.get("timeType"));
        checkSpan(map.get("startDate"), map.get("endDate"), dayGrain);
        checkSpan(map.get("lastStartDate"), map.get("lastEndDate"), dayGrain);
    }

    private boolean isTimeTypeDay(Object timeType) {
        if (timeType instanceof Number) {
            return ((Number) timeType).intValue() == 2;
        }
        return "2".equals(timeType);
    }

    private void checkSpan(Object startObj, Object endObj, boolean dayGrain) {
        LocalDate start = parseDate(startObj);
        LocalDate end = parseDate(endObj);
        if (start == null || end == null) {
            return;
        }
        long days = ChronoUnit.DAYS.between(start, end);
        if (days < 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "开始日期不能大于结束日期");
        }
        if (dayGrain && days > 31) {
            throw new BusinessException(ResultCode.PARAM_ERROR,
                    String.format("按天查询不能超过1个月（当前：%s 至 %s）", startObj, endObj));
        }
        if (days > 370) {
            throw new BusinessException(ResultCode.PARAM_ERROR,
                    String.format("查询时间跨度不能超过一年（当前：%s 至 %s）", startObj, endObj));
        }
    }

    private LocalDate parseDate(Object obj) {
        if (obj instanceof java.util.Date) {
            return new java.sql.Date(((java.util.Date) obj).getTime()).toLocalDate();
        }
        if (!(obj instanceof String)) {
            return null;
        }
        String s = ((String) obj).trim().replace('/', '-');
        if (s.isEmpty()) {
            return null;
        }
        try {
            if (s.length() == 7) {
                return java.time.YearMonth.parse(s).atDay(1);
            }
            return LocalDate.parse(s.length() > 10 ? s.substring(0, 10) : s);
        } catch (DateTimeParseException e) {
            // 格式不对交给后续参数校验报错
            return null;
        }
    }

}
