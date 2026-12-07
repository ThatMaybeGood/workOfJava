package com.mergedata.server.impl;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.toolkit.Db;
import com.mergedata.constants.Constant;
import com.mergedata.exception.BusinessException;
import com.mergedata.model.dto.InpAuditRequestBody;
import com.mergedata.model.dto.InpReportRequestBody;
import com.mergedata.model.dto.OutpReportRequestBody;
import com.mergedata.model.dto.external.HisInpIncomeResponseDTO;
import com.mergedata.model.dto.external.HisOutpIncomeResponseDTO;
import com.mergedata.model.entity.*;
import com.mergedata.model.vo.OutpReportMainVO;
import com.mergedata.model.vo.OutpReportSubVO;
import com.mergedata.server.*;
import com.mergedata.util.PrimaryKeyGenerator;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ReportServiceImpl implements ReportService {

    @Autowired
    HisDataService hisdata;

    @Autowired
    YQCashService cashService;


    @Autowired
    OutpReportService outpReportService;


    @Autowired
    YQHolidayService holidayService;

    @Autowired
    YQOperatorService operatorService;

    @Autowired
    private TransactionTemplate transactionTemplate;

    /** 住院保存是否保留作废历史: true=旧版本置valid_flag=0保留(排查期), false=物理删除只留一份 */
    @Value("${app.cash.inp-keep-history:false}")
    private boolean inpKeepHistory;

    /**
     * 获取门诊报表数据
     *
     * @param body 门诊报表请求体
     * @return 门诊报表数据列表
     */
    @Override
    public OutpReportMainVO getOutpReport(OutpReportRequestBody body) {

        log.info("{} {} 查询请求, 汇总标志{}", Constant.REPORT_NAME_OUTP, body.getReportDate(), body.getTotalFlag());

        try {
            //查询数据库是否有数据
            OutpCashMainEntity main = new OutpCashMainEntity();

            Long count = outpReportService.countByDate(body.getReportDate(), body.getTotalFlag());


            int type = holidayService.isSpecialHolidaySum(body.getReportDate(), body.getTotalFlag());


            List<OutpReportSubVO> subList = new ArrayList<>();

            //接收ExtendParams1为true时，即初始化报表
            Boolean isInitFlag = "true".equalsIgnoreCase(body.getExtendParams1());

            /*
            当表中存在报表，需要对初始化的只获取his更新 其余的不改变
            */
            if (isInitFlag && count > 0 && !Constant.MONTH_FIRST.equals(body.getTotalFlag())) {

                main = isInitOutpReportData(body, type);

                if (main == null) {
                    return null;
                }

                outpReportService.insertOrUpdate(main);
            }

            // 判断结果集，判断是否平台有无数据，有则查询出返回，无则调用接口获取数据并返回
            if (count == 0) {
                if (Constant.MONTH_FIRST.equals(body.getTotalFlag())) {   //判断是否月初数据并不报存到数据库
                    main = getOutpReportMonthStartData(body);
                } else {
                    main = getOutpReportData(body, type);
                    //无效查询，返回空列表
                    if (main == null) {
                        return null;
                    }
                    outpReportService.insertOrUpdate(main);
                }
            } else {
                main = outpReportService.findByDate(body.getReportDate(), body.getTotalFlag());
            }

            OutpReportMainVO mainVO = outpExchangeDbToView(main);
            mainVO.setTotalFlag(body.getTotalFlag());

            if (main.getSubs() == null || main.getSubs().isEmpty()) {
                return mainVO;
            }

            subList = mainVO.getSubList().stream()
                    .sorted(Comparator.comparing(OutpReportSubVO::getRowNum, Comparator.nullsLast(Comparator.naturalOrder()))
                            .thenComparing(OutpReportSubVO::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                    .filter(r -> (body.getInpWindow() == null || !body.getInpWindow().equals(1) || "1".equals(r.getInpWindow())))
                    .filter(r -> (body.getAtm() == null || !body.getAtm().equals(1) || "1".equals(r.getAtm())))
                    .collect(Collectors.toList());
            // bt24 是否可输入以操作员维护表当前值为准: 明细行上的input_flag是写库时快照, 历史报表查询会拿到旧值
            Map<String, Integer> curInputFlagMap = operatorService.findByCategory(Constant.TYPE_OUTP).stream()
                    .filter(op -> op.getInputFlag() != null)
                    .collect(Collectors.toMap(YQOperatorEntity::getDbUser, YQOperatorEntity::getInputFlag, (v1, v2) -> v1));
            for (OutpReportSubVO sub : subList) {
                Integer curInputFlag = curInputFlagMap.get(sub.getDbUser());
                if (curInputFlag != null) {
                    sub.setInputFlag(curInputFlag);
                }
            }
            mainVO.setSubList(subList);

            // 进行筛选
            return mainVO;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("获取报表数据异常", e);
            throw new RuntimeException("获取报表数据异常");
        }
    }

    /*
     * 是否初始化查询报表，如果是有对应数据，则只刷新his获取数据源
     */
    private OutpCashMainEntity isInitOutpReportData(OutpReportRequestBody body, int calculationType) {
        try {

            LocalDate currtDate = body.getReportDate();


            String pk = PrimaryKeyGenerator.generateKey();
            //查询出具体的类型
            String type = holidayService.queryDateType(body.getReportDate(), Constant.TYPE_OUTP);
            List<YQOperatorEntity> operators = operatorService.findByCategory(Constant.TYPE_OUTP);

            //提取当前已经有的报表数据
            OutpCashMainEntity main = outpReportService.findByDate(body.getReportDate(), body.getTotalFlag());

            main.setSerialNo(pk);


            //构建特殊情况，返回子对象展示单个列表
            OutpCashSubEntity sub = new OutpCashSubEntity();
            sub.setSerialNo(pk);
            sub.setSerialSubNo(PrimaryKeyGenerator.generateKey());
            sub.setOperatorName("当日暂收款");
            sub.setOperatorNo("当日暂收款");
            //如果是汇总查询，但是日期不符合特殊日期情况，直接返回空
            if (calculationType == 2) {
                String s = "初始化查询汇总，单对应的日期 [" + currtDate.toString() + "] 不符合特殊日期情况";
                sub.setRemarks(s);
                main.setSubs(Collections.singletonList(sub));
                main.setRemark(s);
                return main;
            }

//                List<YQOperatorEntity> operators = operatorService.findByCategory(Constant.TYPE_OUTP);

            // 只构建 inputFlag 为 "0" 的 operatorMap
            Map<String, YQOperatorEntity> operatorMap = operatorService.findByCategory(Constant.TYPE_OUTP).stream()
                    .filter(op -> op.getInputFlag()==0)
                    .collect(Collectors.toMap(YQOperatorEntity::getDbUser, Function.identity(), (v1, v2) -> v1));


            // 将 reportDate 转换为当天起始时间的 LocalDateTime
            LocalDateTime reportDateTime = body.getReportDate().atStartOfDay();
            // 只构建提取his标志的操作员键值对  reportDate <= updateTime 等价于 updateTime 大于等于 reportDateTime
            Map<String, YQOperatorEntity> operatorExtractHisMap = operatorService.findByCategory(Constant.TYPE_OUTP).stream()
                    .filter(op -> "1".equals(op.getExtractHisFlag())
                            || ("0".equals(op.getExtractHisFlag())
                            && op.getUpdateTime() != null
                            && op.getUpdateTime().compareTo(reportDateTime) >= 0))
                    .collect(Collectors.toMap(YQOperatorEntity::getDbUser, Function.identity(), (v1, v2) -> v1));

            List<OutpCashSubEntity> subsUp = splitDetailData(main.getSubs(), "1");
            Map<String, OutpCashSubEntity> subsMap = subsUp.stream()
                    .collect(Collectors.toMap(OutpCashSubEntity::getDbUser, Function.identity(), (v1, v2) -> v1));

            // 预加载 HIS 数据和现金记录
            Map<String, HisOutpIncomeResponseDTO> hisDataMap = hisdata.findByDateOutp(currtDate.toString()).stream()
                    .collect(Collectors.toMap(HisOutpIncomeResponseDTO::getDbUser, Function.identity(), (v1, v2) -> v1));

            // bt10 HIS有数据但账号完全匹配不上操作员: 生成必为全0, 阻止不落库; HIS返回空=真零业务量仍生成(空列表已有warn留痕)
            warnUnknownHisOperators(Constant.REPORT_NAME_OUTP, currtDate, hisDataMap.keySet(), operatorMap.keySet());
            if (hisAllUnknown(hisDataMap.keySet(), operatorMap.keySet())) {
                log.warn("{} {} HIS收入数据完全无法匹配操作员, 阻止生成报表", Constant.REPORT_NAME_OUTP, currtDate);
                throw new BusinessException(currtDate + " 无效数据来源，报表生成失败！");
            }

            LocalDate cashDate = currtDate;
            if(calculationType == 1){
                cashDate =  currtDate.minusDays(1);
            }
            Map<String, YQCashRegRecordEntity> cashMap = cashService.findByDate(cashDate).stream()
                    .collect(Collectors.toMap(YQCashRegRecordEntity::getDbUser, Function.identity(), (v1, v2) -> v1));

            // 获取历史数据（昨日）
            Map<String, OutpCashSubEntity> yesterdayMap = new HashMap<>();
            OutpCashMainEntity yesterdayMain = new OutpCashMainEntity();

            if (currtDate.getDayOfMonth() == 1) {
                yesterdayMain = outpReportService.findByDateExclude(currtDate, Constant.MONTH_FIRST);   //月初情况，查询当月的当天数据
            } else if (calculationType == 0 && holidayService.isSpecialHolidaySum(currtDate, Constant.TOTAL) == 1) {
                //判断是否周二，周二情况不能取值周一的正常的前日暂收款，应该取其汇总的站收款
                yesterdayMain = outpReportService.findByDateExclude(currtDate, Constant.TOTAL);
            } else {
                yesterdayMain = outpReportService.findByDateExclude(currtDate.minusDays(1), body.getTotalFlag());
            }

            if (yesterdayMain == null || yesterdayMain.getSubs() == null || yesterdayMain.getSubs().isEmpty()) {
                yesterdayMap = Collections.emptyMap();
            } else {
                // 只有确定不为空时，才进行 stream 操作
                yesterdayMap = yesterdayMain.getSubs().stream()
                        .collect(Collectors.toMap(
                                OutpCashSubEntity::getDbUser,
                                Function.identity(),
                                (v1, v2) -> v1
                        ));
            }


            LocalDate minDate = LocalDate.of(1900, 1, 1);
            Map<LocalDate, OutpCashMainEntity> historyMap = new HashMap<>();
            if (calculationType == 1) {
                // 获取昨日数据对象
                // 定位回溯的最远日期
                minDate = holidayService.findMinBacktrackDate(currtDate, body.getTotalFlag());

                List<OutpCashMainEntity> historyMains = outpReportService.findBatchByDateRange(minDate, currtDate.minusDays(1), "0");
                if (Constant.HOLIDAY_MONTH_LASTDAY.equals(type)) {
                    historyMains = outpReportService.findBatchByDateRange(minDate, currtDate, "0");
                }

                historyMap = historyMains.stream()
                        .collect(Collectors.toMap(OutpCashMainEntity::getReportDate, Function.identity()));

                long totalDays = ChronoUnit.DAYS.between(minDate, currtDate);

                if (historyMap.size() < totalDays) {
                    // 找出第一个缺失的日期，
                    for (LocalDate d = minDate; d.isBefore(currtDate); d = d.plusDays(1)) {
                        if (!historyMap.containsKey(d)) {
                            String s = "回溯数据不完整：报表日期 [" + d.toString() + "] 数据缺失，无法进行回溯计算。";
                            sub.setRemarks(s);

                            main.setRemark(s);
                            main.setSubs(Collections.singletonList(sub));
                            return main;
                        }
                    }
                }

            }


            //查询当前已有报表数据
            List<OutpCashSubEntity> resultList = new ArrayList<>();

            for (YQOperatorEntity operator : operators) {
                //标识判断是否新增的操作员
                String addFlag = "0";

                OutpCashSubEntity dto = subsMap.get(operator.getDbUser());

                if (dto == null) {
                    addFlag = "1";
                    dto = new OutpCashSubEntity();
                }


                dto.setOperatorNo(operator.getDbUser());
                dto.setOperatorName(operator.getOperatorName());
                dto.setDbUser(operator.getDbUser());
                dto.setRowNum(operator.getRowNum());
                dto.setPettyCash(operator.getPettyCash());
                dto.setInputFlag(operator.getInputFlag());

                dto.setSerialNo(pk);
                dto.setSerialSubNo(PrimaryKeyGenerator.generateKey());

                //添加对有his标志的人进行赋值
                if (operatorMap.containsKey(operator.getDbUser()) && operatorExtractHisMap.containsKey(operator.getDbUser())) {
                    // 1. 基础 HIS 收入赋值
                    HisOutpIncomeResponseDTO hisDto = hisDataMap.get(operator.getDbUser());
                    if (hisDto != null) {
                        dto.setHisAdvancePayment(getSafeBigDecimal(hisDto.getHisAdvancePayment()));
                        dto.setHisMedicalIncome(getSafeBigDecimal(hisDto.getHisMedicalIncome()));
                        dto.setReportAmount(dto.getHisAdvancePayment().add(dto.getHisMedicalIncome()));
                        dto.setAcctNo(null);
                        dto.setAcctDate(null);
                        if (calculationType == 0) {
                            dto.setAcctNo(hisDto.getAcctNo());
                            dto.setAcctDate(hisDto.getAcctDate());
                        }

                    }
                }

                // 5. 设置留存现金
                YQCashRegRecordEntity cashRec = cashMap.get(dto.getDbUser());
                dto.setRetainedCash(cashRec != null ? getSafeBigDecimal(cashRec.getRetainedCash()) : BigDecimal.ZERO);

                    /*
                    1、判断是否汇总
                        1.1、是汇总 ，且对应日期 是节假日 且是月末最后一天
                        1.2、是汇总，且对应日期 是节假日后工作日第一天
                    */
                if (calculationType == 1 && addFlag.equals("0")) {
                    /**
                     需要完善独立的方法，首先去判断找到回溯截止的日期，且回溯期间是否有日期中无数据的，那就回溯截止日期到对应无数据为准
                     */
                    handleOutpBacktrackLogic(dto, currtDate, minDate, historyMap, type);
                }

                if (calculationType == 0) {
                    //前日暂收款  =  前一天的 当日 暂收款
                    OutpCashSubEntity yest = yesterdayMap.get(operator.getDbUser());
                    dto.setPreviousTemporaryReceipt(yest != null ? getSafeBigDecimal(yest.getCurrentTemporaryReceipt()) : BigDecimal.ZERO);
                }

                //应交报表数  =  his预交金 + his医疗收入
                dto.setReportAmount(dto.getHisAdvancePayment().add(dto.getHisMedicalIncome()));

                //汇总情况下，对应公式应该是  月末最后一天且非节假日也是如此
//                    if (calculationType == 1 || Constant.HOLIDAY_NOT_MONTH_LASTDAY.equals(type)) {
//                        // 实交报表数据 = 应交报表数 - 前日暂收款 - 节假日暂收款
//                        dto.setActualReportAmount(dto.getReportAmount().subtract(dto.getPreviousTemporaryReceipt()).subtract(dto.getHolidayTemporaryReceipt()));
//                    } else {
//                        // 实交报表数据 = 应交报表数 - 前日暂收款
//                        dto.setActualReportAmount(dto.getReportAmount().subtract(dto.getPreviousTemporaryReceipt()));
//                    }

                //2026.04.23 要求修改 实交报表数据 = 应交报表数 - 前日暂收款 - 节假日暂收款
                dto.setActualReportAmount(dto.getReportAmount()
                        .subtract(dto.getPreviousTemporaryReceipt())
                        .subtract(dto.getHolidayTemporaryReceipt()));

                // 5.实收现金数 = 实收报表数 + 当日暂收款
                dto.setActualCashAmount(getSafeBigDecimal(dto.getActualReportAmount()).add(getSafeBigDecimal(dto.getCurrentTemporaryReceipt())));

                // 6.留存数差额 = 留存现金 - 备用金 - 实收报表数
                dto.setRetainedDifference(getSafeBigDecimal(dto.getRetainedCash())
                        .subtract(getSafeBigDecimal(dto.getPettyCash()))
                        .subtract(getSafeBigDecimal(dto.getActualReportAmount())));

                resultList.add(dto);

            }

            List<OutpCashSubEntity> subsDown = splitDetailData(main.getSubs(), "2");

            //避免数据缺失但是明细中又必须留一条无效明细影响
            if( subsDown.size() <= 1) {
                subsDown= new ArrayList<>();
            }
            //判断是否合计后金额替换组装
            setSpecialRowsValues(main, resultList, subsDown,body.getTotalFlag(),type);

            log.info("{} {} 初始化生成完成, 共{}行, HIS账号命中{}个", Constant.REPORT_NAME_OUTP, currtDate,
                    main.getSubs().size(), hisDataMap.keySet().stream().filter(operatorMap::containsKey).count());

            return main;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("门诊报表初始化生成失败", e);
            return null;
        }
    }


    /**
     * 批量插入门诊报表数据
     *
     * @param mainVO 门诊报表数据列表
     * @return 是否成功
     */
    @Override
    public Integer insertOutpReport(OutpReportMainVO mainVO) {

        // ----- 参数校验（无事务）-----
        if (mainVO.getSubList().size() == 0 || mainVO.getSubList().isEmpty()) {
            return Constant.FAILURE;
        }

        LocalDate reportDate = mainVO.getSubList().get(0).getReportDate();
        if (reportDate == null) {
            reportDate = LocalDate.now();
        }

        log.info("{} {} 保存请求, 汇总标志{}, 明细{}行", Constant.REPORT_NAME_OUTP, reportDate, mainVO.getTotalFlag(), mainVO.getSubList().size());

        //查询出具体的类型
        String type = holidayService.queryDateType(reportDate, Constant.TYPE_OUTP);

        String remark = "";
        for (OutpReportSubVO sub : mainVO.getSubList()) {
            if ("当日暂收款".equals(sub.getOperatorName())) {
                remark = sub.getRemarks();
            }
        }


        //计算合计
//        OutpReportSubVO calculateTotal = calculateTotal(mainVO.getSubList(), reportDate, Constant.EXCLUDE_OPERATOR_NAMES);


        OutpCashMainEntity main = outpExchangeViewToDb(reportDate, mainVO, remark);

        // 剔除合计以后得sub明细
        //拆分明细数据
        List<OutpCashSubEntity> subsUp = splitDetailData(main.getSubs(), "1");
        List<OutpCashSubEntity> subsDown = splitDetailData(main.getSubs(), "2");


        if (!(Constant.MONTH_FIRST.equals(mainVO.getTotalFlag()) && reportDate.getDayOfMonth() == 1)) {  //非月初报表数据需要校验转换
            //转换为实体类的数据值需要验证，防止写入的数据有非修改的 而改动 校验方法
            //明细数据校验方法
            //判断是否符合特殊节假日需要进行回溯汇总计算
            int calculationType = holidayService.isSpecialHolidaySum(reportDate, mainVO.getTotalFlag());
            //如果是汇总查询，但是日期不符合特殊日期情况，不处理校验
            if (calculationType != 2) {
                //用于校验对应数据修改的
                ouptInsertVerityDetailData(reportDate, calculationType, main.getTotalFlag(), subsUp);

                //判断是否合计后金额替换组装
                setSpecialRowsValues(main, subsUp, subsDown,mainVO.getTotalFlag(),type);
            }
        } else {
            // bt18 月初保存不走校验: 不可输入操作员HIS两列恢复库中现值, 手工改动/公式不落库
            restoreHisColumnsForMonthFirst(reportDate, main.getTotalFlag(), subsUp);
        }

        // 旧前端保存不带公式字段, 落库前回补库中已有公式避免被覆盖清空
        fillBlankCellFormula(main, reportDate, mainVO.getTotalFlag());

        try {
            outpReportService.insertOrUpdate(main);
            log.info("{} {} 保存成功", Constant.REPORT_NAME_OUTP, reportDate);
        } catch (Exception e) {
            log.error("保存门诊报表数据异常", e);
            throw new RuntimeException("保存门诊报表数据异常", e);
        }
        return Constant.SUCCESS;
    }

    // 按操作员回补空值的cell_formula（旧版前端无此字段）
    private void fillBlankCellFormula(OutpCashMainEntity main, LocalDate reportDate, String totalFlag) {
        if (CollectionUtils.isEmpty(main.getSubs())) return;
        OutpCashMainEntity oldMain = outpReportService.findByDate(reportDate, totalFlag);
        if (oldMain == null || CollectionUtils.isEmpty(oldMain.getSubs())) return;
        Map<String, String> formulaMap = new HashMap<>();
        oldMain.getSubs().forEach(s -> {
            if (s.getCellFormula() != null) formulaMap.putIfAbsent(s.getOperatorNo(), s.getCellFormula());
        });
        main.getSubs().forEach(s -> {
            if (s.getCellFormula() == null) s.setCellFormula(formulaMap.get(s.getOperatorNo()));
        });
    }

    /*
     * 拆分明细数据
     * @param subs 门诊报表明细数据
     * @param upOrDown 1:上 2:下
     * @return 分明细数据
     */
    private List<OutpCashSubEntity> splitDetailData(List<OutpCashSubEntity> subs, String upOrDown) {

        Map<String, YQOperatorEntity> operatorMap = operatorService.findByCategory(Constant.TYPE_OUTP).stream()
                .collect(Collectors.toMap(YQOperatorEntity::getDbUser, Function.identity(), (v1, v2) -> v1));

        if (upOrDown.equals("1")) {
            return subs.stream()
                    .filter(dto -> dto.getOperatorName() != null)
                    .filter(dto -> !Constant.EXCLUDE_OPERATOR_NAMES.contains(dto.getOperatorName()))
                    .filter(dto -> operatorMap.containsKey(dto.getDbUser()))   //增加对前端多传入不存在的操作员过滤
                    .collect(Collectors.toList());
        } else {
            return subs.stream()
                    .filter(dto -> dto.getOperatorName() != null)
                    .filter(dto -> Constant.EXCLUDE_OPERATOR_NAMES.contains(dto.getOperatorName()))
                    .collect(Collectors.toList());
        }
    }

    /*
     * EXCLUDE_OPERATOR_NAMES 构建空的合计数据
     */
    private List<OutpCashSubEntity> buildTotalData(String pk) {
        List<OutpCashSubEntity> resultList = new ArrayList<>();
        for (String name : Constant.EXCLUDE_OPERATOR_NAMES) {
            OutpCashSubEntity dto = new OutpCashSubEntity();
            dto.setSerialNo(pk);
            dto.setOperatorNo(name);
            dto.setOperatorName(name);
            resultList.add(dto);
        }
        return resultList;
    }


    /*
     * 用于门诊插入数据时候 合计之后的数据需要填写组装
     *
     */
    private void setSpecialRowsValues(OutpCashMainEntity main, List<OutpCashSubEntity> subsUpList, List<OutpCashSubEntity> subsDownList,String totalFlag,String type) {


        OutpCashSubEntity calc = calculateTotal(subsUpList);


        // 先获取公式需要的原始值
        BigDecimal 原当日暂收款 = calc.getCurrentTemporaryReceipt(); //获取当日暂收款合计
        BigDecimal 原日报表数 = calc.getActualReportAmount();  //获取实交报表数合计
        BigDecimal 原合计存款金额 = getHisAdvancePaymentByName(subsDownList, "合计存款金额");
        BigDecimal 原住院部当日回款 = getHisAdvancePaymentByName(subsDownList, "住院部当日回款");
        BigDecimal 原门诊当日回款 = getHisAdvancePaymentByName(subsDownList, "门诊当日回款");
        BigDecimal 原门诊当日借款 = getHisAdvancePaymentByName(subsDownList, "门诊当日借款");
        BigDecimal 原住院部当日借款 = getHisAdvancePaymentByName(subsDownList, "住院部当日借款");

        //非汇总且是节假日数据，周五、周六、周日
        if (Constant.NOT_TOTAL.equals(totalFlag)) {
            if (Constant.HOLIDAY_IS.equals(type) || Constant.HOLIDAY_PRE.equals(type) || Constant.HOLIDAY_MONTH_LASTDAY.equals(type)) {
                原当日暂收款 = calc.getHolidayTemporaryReceipt(); //获取节假日暂收款合计
                原日报表数 = BigDecimal.ZERO;  //获取实交报表数合计
            }if (Constant.HOLIDAY_NOT_MONTH_LASTDAY.equals(type)) {
                原当日暂收款 = calc.getHolidayTemporaryReceipt(); //获取节假日暂收款合计
                原日报表数 = calc.getActualReportAmount();  //获取实交报表数合计
            }
        }


        // 计算公式值    门诊当日实存金额=当日暂收款+日报表数+住院部当日回款+门诊当日回款-门诊当日借款-住院部当日借款
        //  注意: 合计存款金额=当日暂收款+日报表数(下方第566行), 不能再加, 否则重复计
        BigDecimal 门诊当日实存金额 = 原当日暂收款.add(原日报表数)
//                .add(原合计存款金额)
                .add(原住院部当日回款)
                .add(原门诊当日回款)
                .subtract(原门诊当日借款)
                .subtract(原住院部当日借款);

        BigDecimal 合计存款金额 = 原当日暂收款.add(原日报表数);
        // 设置新值
        for (OutpCashSubEntity dto : subsDownList) {
            String name = dto.getOperatorName();
            if (name == null) continue;

            dto.setSerialSubNo(PrimaryKeyGenerator.generateKey());
            dto.setSerialNo(main.getSerialNo());

            switch (name) {
                case "合计":
                    dto.resetAllAmountsToZero(); //初始化为0 为了合计重新使用计算的

                    dto.setHisAdvancePayment(calc.getHisAdvancePayment());
                    dto.setHisMedicalIncome(calc.getHisMedicalIncome());
                    dto.setHisRegistrationIncome(calc.getHisRegistrationIncome());
                    dto.setReportAmount(calc.getReportAmount());

                    dto.setPreviousTemporaryReceipt(calc.getPreviousTemporaryReceipt());
                    dto.setHolidayTemporaryReceipt(calc.getHolidayTemporaryReceipt());
                    dto.setActualReportAmount(calc.getActualReportAmount());
                    dto.setCurrentTemporaryReceipt(calc.getCurrentTemporaryReceipt());
                    dto.setActualCashAmount(calc.getActualCashAmount());
                    dto.setRetainedDifference(calc.getRetainedDifference());
                    dto.setRetainedCash(calc.getRetainedCash());
                    dto.setPettyCash(calc.getPettyCash());

                    break;
                case "当日暂收款":
                    dto.setHisAdvancePayment(原当日暂收款);
                    break;
                case "日报表数":
                    dto.setHisAdvancePayment(原日报表数);
                    break;
                case "门诊当日实存金额":
                    dto.setHisAdvancePayment(门诊当日实存金额);
                    break;
                case "合计存款金额":
                    dto.setHisAdvancePayment(合计存款金额);
                    break;
            }
        }
        List<OutpCashSubEntity> mergedList = new ArrayList<>();
        mergedList.addAll(subsUpList);
        mergedList.addAll(subsDownList);
        main.setSubs(mergedList);
    }

    private BigDecimal getHisAdvancePaymentByName(List<OutpCashSubEntity> dtoList, String name) {
        return dtoList.stream()
                .filter(dto -> name.equals(dto.getOperatorName()))
                .findFirst()
                .map(OutpCashSubEntity::getHisAdvancePayment)
                .filter(Objects::nonNull)
                .orElse(BigDecimal.ZERO);
    }


    /**
     * 门诊明细数据写入前校验方法,确保有些不能修改的字段值，修改后保存
     */

    private void ouptInsertVerityDetailData(LocalDate currtDate, int calculationType, String totalFlag, List<OutpCashSubEntity> subList) {
        try {
            Map<String, YQOperatorEntity> operatorMap = operatorService.findByCategory(Constant.TYPE_OUTP).stream()
                    .collect(Collectors.toMap(YQOperatorEntity::getDbUser, Function.identity(), (v1, v2) -> v1));

            // 预加载 HIS 数据和现金记录
            Map<String, HisOutpIncomeResponseDTO> hisDataMap = hisdata.findByDateOutp(currtDate.toString()).stream()
                    .collect(Collectors.toMap(HisOutpIncomeResponseDTO::getDbUser, Function.identity(), (v1, v2) -> v1));

            LocalDate cashDate = currtDate;
            if("1".equals(totalFlag)){
                cashDate = currtDate.minusDays(1);
            }
            Map<String, YQCashRegRecordEntity> cashMap = cashService.findByDate(cashDate).stream()
                    .collect(Collectors.toMap(YQCashRegRecordEntity::getDbUser, Function.identity(), (v1, v2) -> v1));

            //查询出具体的类型
            String type = holidayService.queryDateType(currtDate, Constant.TYPE_OUTP);

            //获取当前数据库中
            List<OutpCashSubEntity> curSubs = outpReportService.findByDateExclude(currtDate, totalFlag).getSubs();
            Map<String,OutpCashSubEntity> curSubsMap = curSubs.stream().
                   collect(Collectors.toMap(OutpCashSubEntity::getDbUser, Function.identity(), (v1, v2) -> v1));

            // 获取历史数据（昨日）
            Map<String, OutpCashSubEntity> yesterdayMap = new HashMap<>();

            OutpCashMainEntity yesterdayMain = new OutpCashMainEntity();
            // ⚠️ BUG: new空对象导致下方的null判断(第569行)永远不会为true，findByDateExclude返回null时会被空对象替代
            // 建议：初始化为null，让后续逻辑统一处理null情况
            if (currtDate.getDayOfMonth() == 1 && !Constant.TOTAL.equals(totalFlag)) {
                yesterdayMain = outpReportService.findByDateExclude(currtDate, Constant.MONTH_FIRST);
            }else if (calculationType == 0 && holidayService.isSpecialHolidaySum(currtDate, Constant.TOTAL) == 1) {
                //判断是否周二，周二情况不能取值周一的正常的前日暂收款，应该取其汇总的站收款
                yesterdayMain = outpReportService.findByDateExclude(currtDate, Constant.TOTAL);
            } else {
                yesterdayMain = outpReportService.findByDateExclude(currtDate.minusDays(1), totalFlag);
            }

            if (yesterdayMain == null || yesterdayMain.getSubs() == null || yesterdayMain.getSubs().isEmpty()) {
                yesterdayMap = Collections.emptyMap();
            } else {
                yesterdayMap = yesterdayMain.getSubs().stream()
                        .collect(Collectors.toMap(
                                OutpCashSubEntity::getDbUser,
                                Function.identity(),
                                (v1, v2) -> v1
                        ));
            }

            LocalDate minDate = LocalDate.of(1900, 1, 1);
            Map<LocalDate, OutpCashMainEntity> historyMap = new HashMap<>();
            if (calculationType == 1) {
                minDate = holidayService.findMinBacktrackDate(currtDate, totalFlag);
                List<OutpCashMainEntity> historyMains = outpReportService.findBatchByDateRange(minDate, currtDate.minusDays(1), "0");
                if (Constant.HOLIDAY_MONTH_LASTDAY.equals(type)) {
                    historyMains = outpReportService.findBatchByDateRange(minDate, currtDate, "0");
                }
                historyMap = historyMains.stream()
                        .collect(Collectors.toMap(OutpCashMainEntity::getReportDate, Function.identity()));
            }

            List<OutpCashSubEntity> validSubList = subList.stream()
                    .filter(dto -> operatorMap.containsKey(dto.getDbUser()))
                    .collect(Collectors.toList());

            for (OutpCashSubEntity dto : validSubList) {
                YQOperatorEntity operator = operatorMap.get(dto.getDbUser());

                OutpCashSubEntity curSub = curSubsMap.get(dto.getDbUser());
                dto.setInputFlag(operator.getInputFlag()==1 ? 1 : curSub.getInputFlag());

                if (operator == null) {
                    log.error("操作员不存在, dbUser: {}", dto.getDbUser());
                    dto.setPettyCash(BigDecimal.ZERO);  // 设置默认值
                } else {
                    dto.setPettyCash(operator.getPettyCash());
                    // bt18 不可输入操作员(维护表与库行均inputFlag=0): HIS列公式文本不落库, 防前端查询时重算回显绕过HIS覆盖
                    if (curSub.getInputFlag() == 0 && operator.getInputFlag() == 0) {
                        dto.setCellFormula(removeCellFormulaFields(dto.getCellFormula(), "his_advance_payment", "his_medical_income"));
                    }
                    //增加合计情况不
                    if (calculationType != 1) {
                        // 如果是不可以输入的人或者前一天也是非人工录入的  需要提取 his 数据
                        if (curSub.getInputFlag()==0 && operator.getInputFlag()==0) {
                            HisOutpIncomeResponseDTO hisDto = hisDataMap.get(dto.getDbUser());
                            if (hisDto != null) {
                                dto.setHisAdvancePayment(getSafeBigDecimal(hisDto.getHisAdvancePayment()));
                                dto.setHisMedicalIncome(getSafeBigDecimal(hisDto.getHisMedicalIncome()));
                                dto.setAcctNo(hisDto.getAcctNo());
                                dto.setAcctDate(hisDto.getAcctDate());
                            } else {
                                dto.setHisAdvancePayment(BigDecimal.ZERO);
                                dto.setHisMedicalIncome(BigDecimal.ZERO);
                                dto.setAcctNo(null);
                                dto.setAcctDate(null);
                            }
                        }
                    } else if (curSub != null && curSub.getInputFlag() == 0 && operator.getInputFlag() == 0) {
                        // bt18 汇总保存: HIS接口仅当日数据不能覆盖期间加总值, 不可输入操作员恢复库中现值, 手工改动不落库
                        restoreHisColumns(dto, curSub);
                    }
                }

                // 4. 计算 reportAmount
                dto.setReportAmount(dto.getHisAdvancePayment().add(dto.getHisMedicalIncome()));

                // 5. 设置留存现金
                YQCashRegRecordEntity cashRec = cashMap.get(dto.getDbUser());
                dto.setRetainedCash(cashRec != null ? getSafeBigDecimal(cashRec.getRetainedCash()) : BigDecimal.ZERO);

                //保存数据时候取消汇总 2025。05.07
//                // 6. 汇总回溯处理
//                if (calculationType == 1) {
//                    handleOutpBacktrackLogic(dto, currtDate, minDate, historyMap, type);
//                }

                // 7. 非汇总处理
                if (calculationType == 0) {
                    dto.setReportAmount(dto.getHisAdvancePayment().add(dto.getHisMedicalIncome()));
                    OutpCashSubEntity yest = yesterdayMap.get(dto.getDbUser());
                    dto.setPreviousTemporaryReceipt(yest != null ? getSafeBigDecimal(yest.getCurrentTemporaryReceipt()) : BigDecimal.ZERO);
                }

//                // 8. 实交报表数据计算
//                if (calculationType == 1 || Constant.HOLIDAY_NOT_MONTH_LASTDAY.equals(type)) {
//                    dto.setActualReportAmount(dto.getReportAmount()
//                            .subtract(dto.getPreviousTemporaryReceipt())
//                            .subtract(dto.getHolidayTemporaryReceipt()));
//                } else {
//                    dto.setActualReportAmount(dto.getReportAmount()
//                            .subtract(dto.getPreviousTemporaryReceipt()));
//                }
                //2026.04.23 要求修改 实交报表数据 = 应交报表数 - 前日暂收款 - 节假日暂收款
                dto.setActualReportAmount(dto.getReportAmount()
                        .subtract(dto.getPreviousTemporaryReceipt())
                        .subtract(dto.getHolidayTemporaryReceipt()));

                // 9. 实收现金数
                dto.setActualCashAmount(getSafeBigDecimal(dto.getActualReportAmount())
                        .add(getSafeBigDecimal(dto.getCurrentTemporaryReceipt())));

                // 10. 留存数差额
                dto.setRetainedDifference(getSafeBigDecimal(dto.getRetainedCash())
                        .subtract(getSafeBigDecimal(dto.getPettyCash()))
                        .subtract(getSafeBigDecimal(dto.getActualReportAmount())));
            }

        } catch (Exception e) {
            log.error("门诊报表保存时，对于不需要修改的数据校验失败", e);
            throw new BusinessException("数据校验失败：" + e.getMessage(), e);
        }
    }

    /**
     * 门诊报表数据实体转换视图
     */
    private OutpReportMainVO outpExchangeDbToView(OutpCashMainEntity mainEntity) {

        OutpReportMainVO mainVO = new OutpReportMainVO();
        mainVO.setTotalFlag(mainEntity.getTotalFlag());

        // 转换 List
        if (CollectionUtils.isNotEmpty(mainEntity.getSubs())) {
            List<OutpReportSubVO> subList = mainEntity.getSubs().stream().map(subEntity -> {
                OutpReportSubVO subVO = new OutpReportSubVO();
                // 复制除 acctDate 外的所有字段
                String[] ignoreProperties = {"acctDate"};
                BeanUtils.copyProperties(subEntity, subVO, ignoreProperties);

                // 手动处理 LocalDateTime 到 LocalDate 的转换
                if (subEntity.getAcctDate() != null) {
                    subVO.setAcctDate(subEntity.getAcctDate().toLocalDate());
                }

                subVO.setReportDate(mainEntity.getReportDate());
                subVO.setReportYear(mainEntity.getReportYear());
                subVO.setCreateTime(mainEntity.getCreateTime());

                return subVO;
            }).collect(Collectors.toList());

            mainVO.setSubList(subList);
        }
        return mainVO;
    }


    /**
     * 门诊报表数据视图转换实体类
     */
    private OutpCashMainEntity outpExchangeViewToDb(LocalDate reportDate, OutpReportMainVO mainVO, String remark) {

        OutpCashMainEntity mainEntity = new OutpCashMainEntity();
        String pk = PrimaryKeyGenerator.generateKey();
        mainEntity.setSerialNo(pk);
        mainEntity.setReportDate(reportDate);
        mainEntity.setReportYear(reportDate.getYear());
        mainEntity.setTotalFlag(mainVO.getTotalFlag());
        mainEntity.setValidFlag(Constant.YES);
        mainEntity.setRemark(remark);
        mainEntity.setCreateTime(LocalDateTime.now());

        // 转换 List
        if (CollectionUtils.isNotEmpty(mainVO.getSubList())) {
            List<OutpCashSubEntity> subList = mainVO.getSubList().stream().map(subVO -> {
                OutpCashSubEntity subEntity = new OutpCashSubEntity();

                // 复制除 acctDate 外的所有字段
                String[] ignoreProperties = {"acctDate"};
                BeanUtils.copyProperties(subVO, subEntity, ignoreProperties);
                // 手动处理 LocalDateTime 到 LocalDate 的转换
                if (subEntity.getAcctDate() != null) {
                    subEntity.setAcctDate(subVO.getAcctDate().atStartOfDay());
                }

                subEntity.setSerialNo(pk);
                subEntity.setSerialSubNo(PrimaryKeyGenerator.generateKey());

                return subEntity;
            }).collect(Collectors.toList());

            mainEntity.setSubs(subList);
        }

        return mainEntity;
    }


    /**
     * 获取住院报表数据
     *
     * @param body 住院报表请求体
     * @return 住院报表数据
     */
    @Override
    public InpCashMainEntity getInpReport(InpReportRequestBody body) {

        LocalDate currentDate = body.getReportDate();
        String totalFlag = body.getTotalFlag();
        //接收initFlag为1时，即初始化报表
        String initFlag = body.getInitFlag();
        Boolean isInitFlag = (initFlag != null && "1".equalsIgnoreCase(initFlag));
        //生成来源缺省为报表界面
        String genSource = body.getGenSource();
        if (genSource == null || genSource.trim().isEmpty()) {
            genSource = Constant.INP_GEN_SOURCE_REPORT;
        }

        InpCashMainEntity inpResult = new InpCashMainEntity();

        log.info("{} {} 查询请求, 汇总标志{}, 初始化标志{}, 来源{}", Constant.REPORT_NAME_INP, currentDate, totalFlag, initFlag, genSource);

        try {
            //查询日期类型
            String holidayType = holidayService.queryDateType(currentDate, Constant.TYPE_INP);

            //是否节假日汇总
            if (totalFlag.equals(Constant.YES)) {
                //已有汇总数据直接返回，不重复生成，避免覆盖审核状态
                InpCashMainEntity existTotal = queryInpReportByDate(currentDate, Constant.YES);
                if (existTotal != null && !isInitFlag) {
                    log.info("{} {} 汇总已存在, 直接返回不重复生成", Constant.REPORT_NAME_INP, currentDate);
                    fillHolidayRange(existTotal);
                    return existTotal;
                }

                //已审核通过的汇总封存，不允许初始化覆盖
                if (isInitFlag && existTotal != null && Constant.YES.equals(existTotal.getAuditStatus())) {
                    throw new BusinessException("该报表已审核通过，已封存不能初始化");
                }

                //2026-10-12 节假日汇总口径: 汇总范围=连续节假日+放假前一天(前一天须非节假日且与该段同月, 跨月舍弃;
                //  如10.01-10.07放假不含9.30、11.01-11.02放假不含10.31、6.10-6.12放假含6.09);
                //  连续节假日跨月按月份切段, 每段一条汇总行: 最后一段在节后首个工作日查询, 前月段在对应月末日期查询
                //  (如8.31-9.02放假: 8.31查[8.30-8.31]段, 9.03查[9.01-9.02]段)
                //定位连续节假日块: 当天是节假日(月末汇总日)取所在块; 当天是节后首个工作日取前一天往回那块
                LocalDate blockEnd;
                if (!holidayService.findByDate(currentDate).isEmpty()) {
                    blockEnd = currentDate;
                    while (!holidayService.findByDate(blockEnd.plusDays(1)).isEmpty()) {
                        blockEnd = blockEnd.plusDays(1);
                        // 防止无限循环
                        if (blockEnd.toEpochDay() - currentDate.toEpochDay() > 30) {
                            log.warn("连续节假日超过30天，从{}往后查找中断", currentDate);
                            break;
                        }
                    }
                } else if (Constant.HOLIDAY_AFTER.equals(holidayType)) {
                    blockEnd = currentDate.minusDays(1);
                } else {
                    throw new BusinessException("该日期不是汇总日，无汇总数据；请在月末汇总日或节后第一个工作日查询汇总");
                }

                // 生成各段汇总并返回查询日期对应的那段(各段落库前已合并旧汇总行手工列, bt8)
                inpResult = generateInpHolidayTotals(blockEnd, currentDate, genSource);
                fillHolidayRange(inpResult);
            } else {
                //查询数据库是否有相关数据
                inpResult = queryInpReportByDate(currentDate, Constant.NOT_TOTAL);

                //已审核通过的报表封存，不允许初始化覆盖
                if (isInitFlag && inpResult != null && Constant.YES.equals(inpResult.getAuditStatus())) {
                    throw new BusinessException("该报表已审核通过，已封存不能初始化");
                }

                // 1. 查主表单条 是否存在
                if (inpResult == null) {
                    log.info("{} {} 库中无数据, 自动补生成", Constant.REPORT_NAME_INP, currentDate);
                    //获取初始化的数据
                    inpResult = getInpReportData(currentDate, holidayType, Constant.NOT_TOTAL, false);
                    inpResult.setGenSource(genSource);
                    //查询时候数据库没有相关的数据，插入数据库，此处调用插入数据
                    isInitInsertInp(inpResult, Constant.YES);

                } else if (isInitFlag) {
                    log.info("{} {} 重新初始化, 保留手工录入列", Constant.REPORT_NAME_INP, currentDate);
                    //重新初始化: 提取列(HIS收入/前日暂收款/前日欠条)重新获取, 手工录入列保留原值, 公式列按新值动态重算
                    InpCashMainEntity existMain = inpResult;
                    inpResult = getInpReportData(currentDate, holidayType, Constant.NOT_TOTAL, false);
                    inpResult.setGenSource(genSource);
                    mergeManualInpColumns(inpResult, existMain);
                    isInitInsertInp(inpResult, Constant.YES);
                }
            }
        } catch (Exception e) {
            log.error("获取住院报表数据异常", e);
            if (e instanceof BusinessException) {
                throw (BusinessException) e;
            }
            throw new RuntimeException("获取住院报表数据异常");
        }

        return inpResult;
    }

    /**
     * 插入住院现金表数据
     */
    @Override
    public Integer insertInpReport(InpCashMainEntity main) {
        return isInitInsertInp(main, Constant.NO);
    }

    /**
     * 查询住院审核报表数据，附带审核日志；库中无该日期报表时自动补生成（来源记为审核界面）
     */
    @Override
    public InpCashMainEntity getInpAuditReport(InpReportRequestBody body) {
        String holidayTotalFlag = Constant.YES.equals(body.getTotalFlag()) ? Constant.YES : Constant.NOT_TOTAL;
        InpCashMainEntity main = queryInpReportByDate(body.getReportDate(), holidayTotalFlag);

        //库中无数据才补生成，已有报表（含已审核封存）不动
        if (main == null) {
            InpReportRequestBody genBody = new InpReportRequestBody();
            genBody.setReportDate(body.getReportDate());
            genBody.setTotalFlag(body.getTotalFlag());
            genBody.setGenSource(Constant.INP_GEN_SOURCE_AUDIT);
            getInpReport(genBody);
            main = queryInpReportByDate(body.getReportDate(), holidayTotalFlag);
            if (main != null) {
                main.setGeneratedNow(true);
            }
        }

        //查询历史审核记录，最近的在前
        List<InpAuditLogEntity> auditLogs = Db.lambdaQuery(InpAuditLogEntity.class)
                .eq(InpAuditLogEntity::getReportDate, body.getReportDate())
                .eq(InpAuditLogEntity::getHolidayTotalFlag, holidayTotalFlag)
                .orderByDesc(InpAuditLogEntity::getAuditTime)
                .page(new Page<>(1, 20))
                .getRecords();
        if (main == null) {
            main = new InpCashMainEntity();
        } else if (Constant.YES.equals(holidayTotalFlag)) {
            //汇总区间: 优先汇总行落库值, 历史行回算连续节假日区间(审核页标题展示用); 仅汇总行回算, 正常日回算会把标题带成汇总
            fillHolidayRange(main);
        }
        main.setAuditLogs(auditLogs);
        return main;
    }

    /**
     * 保存住院报表审核结果（1通过 2不通过 0取消审核），每次动作记审核日志
     */
    @Override
    public Integer saveInpAuditReport(InpAuditRequestBody body) {
        String holidayTotalFlag = Constant.YES.equals(body.getTotalFlag()) ? Constant.YES : Constant.NOT_TOTAL;
        InpCashMainEntity main = queryInpReportByDate(body.getReportDate(), holidayTotalFlag);
        if (main == null) {
            throw new BusinessException("对应日期的住院报表不存在，无法审核");
        }

        //审核不通过必须填写审核意见
        if ("2".equals(body.getAuditStatus()) && (body.getAuditRemark() == null || body.getAuditRemark().trim().isEmpty())) {
            throw new BusinessException("审核不通过时必须填写审核意见");
        }

        boolean audited = Constant.YES.equals(body.getAuditStatus()) || "2".equals(body.getAuditStatus());
        boolean updated = Db.lambdaUpdate(InpCashMainEntity.class)
                .eq(InpCashMainEntity::getSerialNo, main.getSerialNo())
                .set(InpCashMainEntity::getAuditStatus, body.getAuditStatus())
                .set(InpCashMainEntity::getAuditBy, audited ? body.getAuditBy() : null)
                .set(InpCashMainEntity::getAuditTime, audited ? LocalDateTime.now() : null)
                .set(InpCashMainEntity::getAuditRemark, audited ? body.getAuditRemark() : null)
                .update();

        if (!updated) {
            throw new BusinessException("审核保存失败");
        }

        //记录审核日志
        InpAuditLogEntity auditLog = new InpAuditLogEntity();
        auditLog.setSerialNo(PrimaryKeyGenerator.generateKey());
        auditLog.setReportDate(body.getReportDate());
        auditLog.setHolidayTotalFlag(holidayTotalFlag);
        auditLog.setAuditStatus(body.getAuditStatus());
        auditLog.setAuditBy(body.getAuditBy());
        auditLog.setAuditTime(LocalDateTime.now());
        auditLog.setAuditRemark(body.getAuditRemark());
        Db.save(auditLog);

        log.info("{} {} 审核状态更新为 {}", Constant.REPORT_NAME_INP, body.getReportDate(), body.getAuditStatus());
        return Constant.SUCCESS;
    }


    /**
     * 2026-10-12 住院节假日汇总生成: 连续节假日按月份切段，每段=段内节假日+放假前一天(前一天非节假日且同月才加, 跨月舍弃)；
     * 最后一段展示在节后首个工作日，跨月时的前月段展示在对应月末日期；
     * 汇总区间(holiday_start_date/holiday_end_date)随汇总行落库, 跨月两段靠(report_date+汇总标志)区分, 审核/保存互不影响
     *
     * @param blockEnd  连续节假日块最后一天
     * @param queryDate 查询日期(节后首个工作日或月末汇总日)
     * @param genSource 生成来源(日报/汇总行落库标记)
     * @return 查询日期对应的那一段汇总
     */
    private InpCashMainEntity generateInpHolidayTotals(LocalDate blockEnd, LocalDate queryDate, String genSource) {
        //块起点: 从块尾回溯到第一个非节假日前一天
        LocalDate blockStart = blockEnd;
        while (!holidayService.findByDate(blockStart.minusDays(1)).isEmpty()) {
            blockStart = blockStart.minusDays(1);
            // 防止无限循环
            if (blockEnd.toEpochDay() - blockStart.toEpochDay() > 30) {
                log.warn("回溯查找失败，连续节假日超过30天，块尾{}，块头{}", blockEnd, blockStart);
                break;
            }
        }

        //按月份切段
        List<LocalDate[]> monthSegs = new ArrayList<>();
        LocalDate segStart = blockStart;
        LocalDate day = blockStart;
        while (!day.isAfter(blockEnd)) {
            LocalDate next = day.plusDays(1);
            if (day.isEqual(blockEnd) || !YearMonth.from(next).equals(YearMonth.from(day))) {
                monthSegs.add(new LocalDate[]{segStart, day});
                segStart = next;
            }
            day = next;
        }

        //每段汇总范围与展示日期: 最后一段=节后首个工作日, 其余段=该段最后一天(月末)
        List<LocalDate[]> ranges = new ArrayList<>();
        List<LocalDate> displayDates = new ArrayList<>();
        for (int i = 0; i < monthSegs.size(); i++) {
            LocalDate start = monthSegs.get(i)[0];
            LocalDate end = monthSegs.get(i)[1];
            //2026-10-12 放假前一天: 非节假日且与该段同月才并入, 跨月舍弃
            LocalDate pre = start.minusDays(1);
            if (holidayService.findByDate(pre).isEmpty() && YearMonth.from(pre).equals(YearMonth.from(start))) {
                start = pre;
            }
            ranges.add(new LocalDate[]{start, end});
            displayDates.add(i == monthSegs.size() - 1 ? blockEnd.plusDays(1) : end);
        }

        //查询日期必须命中某一段的展示日期
        int target = displayDates.indexOf(queryDate);
        if (target < 0) {
            throw new BusinessException("该日期无对应汇总段，请在月末汇总日或节后第一个工作日查询汇总");
        }

        //已审核封存的段不允许重建
        for (LocalDate displayDate : displayDates) {
            InpCashMainEntity exist = queryInpReportByDate(displayDate, Constant.YES);
            if (exist != null && Constant.YES.equals(exist.getAuditStatus())) {
                throw new BusinessException(displayDate + " 汇总已审核通过，已封存不能初始化");
            }
        }

        //2026-10-12 两段式生成: 先收集全部日报行(逐日查库, 缺则生成落库), 再逐段汇总写入, 避免段间前日取值互相干扰(如9.01的前日应取8.31日报而非上月段汇总)
        Map<LocalDate, InpCashMainEntity> dailyMap = new LinkedHashMap<>();
        for (LocalDate[] range : ranges) {
            LocalDate d = range[0];
            while (!d.isAfter(range[1])) {
                if (!dailyMap.containsKey(d)) {
                    InpCashMainEntity daily = queryInpReportByDate(d, Constant.NOT_TOTAL);
                    if (daily == null) {
                        daily = getInpReportData(d, holidayService.queryDateType(d, Constant.TYPE_INP), Constant.NOT_TOTAL, true);
                        if (daily == null) {
                            throw new RuntimeException(d + " 住院日报生成失败");
                        }
                        daily.setGenSource(genSource);
                        isInitInsertInp(daily, Constant.YES);
                    }
                    dailyMap.put(d, daily);
                }
                d = d.plusDays(1);
            }
        }

        InpCashMainEntity result = null;
        for (int i = 0; i < ranges.size(); i++) {
            List<InpCashMainEntity> segRows = new ArrayList<>();
            LocalDate d = ranges.get(i)[0];
            while (!d.isAfter(ranges.get(i)[1])) {
                segRows.add(dailyMap.get(d));
                d = d.plusDays(1);
            }
            InpCashMainEntity summary = inpHolidayTotal(segRows, displayDates.get(i));
            summary.setHolidayStartDate(ranges.get(i)[0]);
            summary.setHolidayEndDate(ranges.get(i)[1]);
            summary.setGenSource(genSource);
            //bt8 落库前合并该段已存在汇总行的手工列(11)(12)(15), 初始化/重复生成不丢手工值
            InpCashMainEntity existSeg = queryInpReportByDate(displayDates.get(i), Constant.YES);
            if (existSeg != null) {
                mergeSummaryManualColumns(summary, existSeg);
            }
            isInitInsertInp(summary, Constant.YES);
            if (i == target) {
                result = summary;
            }
        }
        log.info("住院现金统计-节假日汇总写入成功，报表日期{}", queryDate);
        return result;
    }

    /**
     * 对住院现金统计主表实体类进行节假日汇总
     *
     * @param allMains   所有住院现金统计主表实体类列表
     * @param reportDate 报表日期
     * @return 汇总后的住院现金统计主表实体类
     */
    public InpCashMainEntity inpHolidayTotal(List<InpCashMainEntity> allMains, LocalDate reportDate) {
        InpCashMainEntity summary = new InpCashMainEntity();

        if (allMains == null || allMains.isEmpty()) {
            return summary;
        }

        List<InpCashSubEntity> allSubs = allMains.stream()
                .flatMap(m -> m.getSubs().stream()).collect(Collectors.toList());

        //bt9 前账(1)前日暂收款/(8)前日欠条: 仅段含放假前一天(段第一天非节假日)时取段前一天日报的(11)/(16); 跨月后段(段第一天为节假日, 前账已被前月段拿走)置0
        Map<String, InpCashSubEntity> preSegMap = new HashMap<>();
        LocalDate segStart = allMains.get(0).getReportDate();
        if (holidayService.findByDate(segStart).isEmpty()) {
            LocalDate preSegDate = segStart.minusDays(1);
            InpCashMainEntity preSegMain = queryInpReportByDate(preSegDate, Constant.NOT_TOTAL);
            if (preSegMain != null) {
                for (InpCashSubEntity s : preSegMain.getSubs()) {
                    String k = s.getDbUser() != null ? s.getDbUser() : s.getOperatorNo();
                    if (k != null) {
                        preSegMap.putIfAbsent(k, s);
                    }
                }
            } else {
                //段前一天日报缺失才提醒(该日不在自动补生成范围内)
                summary.setWarnMsg("汇总区间前一天 " + preSegDate + " 的日报尚未生成，汇总的前日暂收款/前日欠条暂按0处理"
                        + "；请先查询 " + preSegDate + " 的正常日报表生成后，再「初始化」本汇总");
            }
        }

        // 按收费员逐行汇总: 各列=期间每天对应列合计(公式列同样直接加总), 收费员顺序以最近一天报表为准
        Map<String, InpCashSubEntity> grouped = new LinkedHashMap<>();
        for (InpCashSubEntity item : allSubs) {
            // 按db_user分组(各版本数据都有, 稳定唯一), 避免emp_id新老数据混合把人拆成两行
            String key = item.getDbUser() != null ? item.getDbUser() : item.getOperatorNo();
            if (key == null) {
                continue;
            }
            InpCashSubEntity totalSub = grouped.get(key);
            if (totalSub == null) {
                totalSub = new InpCashSubEntity();
                totalSub.setDbUser(item.getDbUser());
                totalSub.setOperatorNo(item.getOperatorNo());
                totalSub.setOperatorName(item.getOperatorName());
                totalSub.setCreatedTime(LocalDateTime.now());
                grouped.put(key, totalSub);
            }
            // 上午部分: (1)(8)取段前一日对应值(同人重复赋值结果一致), 其余列段内加总
            InpCashSubEntity preSegSub = preSegMap.get(key);
            totalSub.setPreviousDayAdvanceReceipt(preSegSub != null ? getSafeBigDecimal(preSegSub.getTodayAdvanceReceipt()) : BigDecimal.ZERO);
            totalSub.setTodayAdvancePayment(totalSub.getTodayAdvancePayment().add(item.getTodayAdvancePayment()));
            totalSub.setTodaySettlementIncome(totalSub.getTodaySettlementIncome().add(item.getTodaySettlementIncome()));
            totalSub.setTodayPreHospitalIncome(totalSub.getTodayPreHospitalIncome().add(item.getTodayPreHospitalIncome()));
            totalSub.setOtherIncome(totalSub.getOtherIncome().add(item.getOtherIncome()));
            totalSub.setPreviousDayIOU(preSegSub != null ? getSafeBigDecimal(preSegSub.getTodayIOU()) : BigDecimal.ZERO);
            totalSub.setTodayOutpatientIOU(totalSub.getTodayOutpatientIOU().add(item.getTodayOutpatientIOU()));

            // (11)(12)(15)汇总界面手工录入, 不加总; (17)(18)取各天登记表加总
            totalSub.setHolidayPayment(totalSub.getHolidayPayment().add(item.getHolidayPayment()));

            // 收费员留存部分
            totalSub.setCashOnHand(totalSub.getCashOnHand().add(item.getCashOnHand()));

            // 备注(6)汇集期间非空值, 换行展示
            if (item.getSubRemark() != null && !item.getSubRemark().trim().isEmpty()) {
                totalSub.setSubRemark(totalSub.getSubRemark() == null || totalSub.getSubRemark().isEmpty()
                        ? item.getSubRemark()
                        : totalSub.getSubRemark() + "\n" + item.getSubRemark());
            }
        }

        //公式列(7)(10)(13)(14)(16)(19)按汇总后各列重算
        grouped.values().forEach(this::calculateInpSubEntityFields);

        summary.setHolidayTotalFlag(Constant.YES);
        summary.setReportDate(reportDate);
        summary.setReportYear(reportDate.getYear());
        summary.setSubs(new ArrayList<>(grouped.values())); // 按收费员一行行的汇总结果

        log.info("住院现金统计-节假日汇总计算，报表日期：{}", reportDate);

        return summary;
    }

    /**
     * 2026-10-12 汇总区间: 优先取汇总行落库的起止日期；历史汇总行(区间未落库)回算连续节假日区间+放假前一天(非节假日且同月, 与生成口径一致)
     */
    private void fillHolidayRange(InpCashMainEntity main) {
        if (main == null || main.getReportDate() == null) {
            return;
        }
        if (main.getHolidayStartDate() != null && main.getHolidayEndDate() != null) {
            return;
        }
        LocalDate end = main.getReportDate().minusDays(1);
        if (holidayService.findByDate(end).isEmpty()) {
            return;
        }
        LocalDate start = end;
        while (!holidayService.findByDate(start.minusDays(1)).isEmpty()) {
            start = start.minusDays(1);
        }
        // 放假前一天并入(非节假日且同月), 与generateInpHolidayTotals口径一致
        LocalDate pre = start.minusDays(1);
        if (holidayService.findByDate(pre).isEmpty() && YearMonth.from(pre).equals(YearMonth.from(start))) {
            start = pre;
        }
        main.setHolidayStartDate(start);
        main.setHolidayEndDate(end);
    }

    /**
     * 根据日期查询住院现金统计主表
     *
     * @param date             日期
     * @param holidayTotalFlag 节假日汇总标志 0：非节假日汇总 1：节假日汇总
     * @return 住院现金统计主表
     */
    public InpCashMainEntity queryInpReportByDate(LocalDate date, String holidayTotalFlag) {
        // 1. 查主表单条
        InpCashMainEntity main = Db.lambdaQuery(InpCashMainEntity.class)
                .eq(InpCashMainEntity::getReportDate, date)
                .eq(InpCashMainEntity::getValidFlag, Constant.YES)
                .eq(InpCashMainEntity::getHolidayTotalFlag, holidayTotalFlag)
                .one();

        if (main == null) {
            return null;
        }

        // 2. 查从表列表
        List<InpCashSubEntity> subs = Db.lambdaQuery(InpCashSubEntity.class)
                .eq(InpCashSubEntity::getSerialNo, main.getSerialNo())
                .list();
        //bt7 行序按操作员表序号(即生成顺序), 防止物理删插后顺序漂移
        sortInpSubsByOperator(subs);
        // 4. 设置子表列表
        main.setSubs(subs != null ? subs : new ArrayList<>());

        return main;
    }

    /**
     * bt7 住院子表按操作员表序号排序(未匹配到操作员的行置后, 保持原相对顺序)
     */
    private void sortInpSubsByOperator(List<InpCashSubEntity> subs) {
        if (subs == null || subs.size() < 2) {
            return;
        }
        Map<String, Integer> orderMap = new HashMap<>();
        for (YQOperatorEntity op : operatorService.findByCategory(Constant.TYPE_INP)) {
            if (op.getRowNum() == null) {
                continue;
            }
            if (op.getDbUser() != null) {
                orderMap.putIfAbsent(op.getDbUser(), op.getRowNum());
            }
            if (op.getOperatorNo() != null) {
                orderMap.putIfAbsent(op.getOperatorNo(), op.getRowNum());
            }
        }
        subs.sort(Comparator.comparingInt(s -> {
            Integer n = s.getDbUser() != null ? orderMap.get(s.getDbUser()) : null;
            if (n == null && s.getOperatorNo() != null) {
                n = orderMap.get(s.getOperatorNo());
            }
            return n != null ? n : Integer.MAX_VALUE;
        }));
    }


    /**
     * 1. 从各数据源获取数据。
     * 2. 以操作员为基准进行匹配和计算。
     * 3. 各种公式的计算和 暂收款的取值
     *
     * @param currtDate        报表日期
     * @param holidayType      节假日类型
     * @param holidayTotalFlag 节假日汇总标志 0：非节假日汇总 1：节假日汇总
     * @param allowEmptyHis    true=HIS返回空仍生成(节假日汇总内部补生成用); false=HIS空也阻止(报表/初始化查询路径)
     * @return 住院现金统计
     */
    public InpCashMainEntity getInpReportData(LocalDate currtDate, String holidayType, String holidayTotalFlag, boolean allowEmptyHis) {
        try {
            LocalDate preDate = currtDate.minusDays(1);

            // 1. 获取所有必需的原始数据
            List<YQHolidayEntity> holidays = holidayService.findByYear(currtDate.getYear());
            List<YQOperatorEntity> operators = operatorService.findByCategory(Constant.TYPE_INP);
            List<InpCashRegRecordEntity> inpRegList = cashService.findInpByDate(currtDate);

            // 假设 HIS 接口需要 String，则转换
            List<HisInpIncomeResponseDTO> hisInpIncomeResponseDTOList = hisdata.findByDateInp(currtDate.toString());

            //2026-10-19 节假日当天与节假日前一天不提取前日暂收款/前日欠条(置0), 节假日汇总行的这两个值由inpHolidayTotal另取
            //非节假日: 当天是汇总展示日时提当天汇总行(当天一次结清), 否则提前一天日报
            boolean holidayNoExtract = !holidayService.findByDate(currtDate).isEmpty()
                    || !holidayService.findByDate(currtDate.plusDays(1)).isEmpty();
            InpCashMainEntity preInpResult = null;
            //汇总展示日缺汇总行才提醒(不判断汇总值是否为0)
            boolean totalMissing = Constant.HOLIDAY_AFTER.equals(holidayType)
                    && !holidayNoExtract
                    && queryInpReportByDate(currtDate, Constant.YES) == null;
            if (!holidayNoExtract) {
                preInpResult = queryInpReportByDate(currtDate, Constant.YES);
                if (preInpResult == null) {
                    preInpResult = queryInpReportByDate(preDate, Constant.NOT_TOTAL);
                }
            }
            List<InpCashSubEntity> preInpReportSub;
            if (preInpResult != null) {
                // 2. 如果存在，正常取子表
                preInpReportSub = preInpResult.getSubs();
            } else {
                log.warn("前一天 {} 的数据不存在，初始化为空列表", preDate);
                preInpReportSub = new ArrayList<>();
            }


            // 2. 数据预处理：转换为 Map/Set (保持不变)
            Map<String, HisInpIncomeResponseDTO> hisDataMap = hisInpIncomeResponseDTOList.stream()
                    .collect(Collectors.toMap(HisInpIncomeResponseDTO::getDbUser, Function.identity(), (v1, v2) -> v1));

            Map<String, InpCashRegRecordEntity> inpRegMap = inpRegList.stream()
                    .filter(r -> r.getOperatorNo() != null)
                    .collect(Collectors.toMap(InpCashRegRecordEntity::getOperatorNo, Function.identity(), (v1, v2) -> v1));


            // 3. 构建结果集
            InpCashMainEntity resultVo = new InpCashMainEntity();
            //缺汇总/前日报时才提醒, 提醒目的是让操作员去生成对应日期报表
            if (totalMissing) {
                resultVo.setWarnMsg(currtDate + " 为节假日汇总展示日，对应汇总尚未生成，前日暂收款/前日欠条"
                        + (preInpResult == null ? "暂按0处理" : "暂按前一日日报取值")
                        + "；请先用「汇总」查询该日期生成汇总，再点「初始化」刷新本日报表");
            } else if (preInpResult == null) {
                resultVo.setWarnMsg("前一天 " + preDate + " 的日报尚未生成，前日暂收款/前日欠条暂按0处理"
                        + "；请先查询 " + preDate + " 的正常日报表生成后，再点「初始化」刷新本日报表");
            }
            List<InpCashSubEntity> inpCashSubList = new ArrayList<>();

             String pk = PrimaryKeyGenerator.generateKey();

            int count = 0;
            // bt10 HIS命中数: 完成日志展示用
            int hisMatched = 0;
            Set<String> operatorDbUsers = operators.stream().map(YQOperatorEntity::getDbUser).collect(Collectors.toSet());
            // 4. 以操作员为主，遍历构建报表数据
            for (YQOperatorEntity operator : operators) {
                InpCashSubEntity inpCashSub = new InpCashSubEntity();

                count++;

                inpCashSub.setSerialNo(pk);
                inpCashSub.setDbUser(operator.getDbUser());
                inpCashSub.setOperatorNo(operator.getOperatorNo());
                inpCashSub.setOperatorName(operator.getOperatorName());
                inpCashSub.setCreatedTime(LocalDateTime.now());

                // =========================================================================
                // 基础信息赋值区域
                // =========================================================================

                // 1. 获取当前操作员的 HIS 收入数据 (保持不变)
                HisInpIncomeResponseDTO hisInpIncomeResponseDTO = hisDataMap.get(operator.getDbUser());

                // 2. 从昨日数据 (preReport) 查找操作员的记录 (保持不变)
                InpCashSubEntity yesterdayOutpReportVO = preInpReportSub.stream()
                        .filter(r -> operator.getDbUser().equals(r.getDbUser()))
                        .findFirst()
                        .orElse(null);

                // --- 填充 HIS 收入和 ReportAmount (保持不变) ---
                if (hisInpIncomeResponseDTO != null) {
                    hisMatched++;
                    inpCashSub.setTodayAdvancePayment(getSafeBigDecimal(hisInpIncomeResponseDTO.getHisAdvancePayment()));
                    inpCashSub.setTodaySettlementIncome(getSafeBigDecimal(hisInpIncomeResponseDTO.getHisSettlementIncome()));
                    inpCashSub.setTodayPreHospitalIncome(getSafeBigDecimal(hisInpIncomeResponseDTO.getHisPreHospitalIncome()));
                }

                // --- 提取前日暂收款（前一天报表同一收费员的今日暂收款，无则默认0）
                if (yesterdayOutpReportVO != null) {
                    inpCashSub.setPreviousDayAdvanceReceipt(getSafeBigDecimal(yesterdayOutpReportVO.getTodayAdvanceReceipt()));
                }

                // --- 提取前日欠条（前一天报表同一收费员的今日欠条，无则默认0）
                if (yesterdayOutpReportVO != null) {
                    inpCashSub.setPreviousDayIOU(getSafeBigDecimal(yesterdayOutpReportVO.getTodayIOU()));
                }

                // 库存现金/节假日交款取住院现金登记表(手机端登记), 按操作员编号匹配, 无登记默认0
                InpCashRegRecordEntity regRecord = inpRegMap.get(operator.getOperatorNo());
                inpCashSub.setCashOnHand(regRecord != null ? getSafeBigDecimal(regRecord.getPettyAmount()) : BigDecimal.ZERO);
                inpCashSub.setHolidayPayment(regRecord != null ? getSafeBigDecimal(regRecord.getHolidayPayment()) : BigDecimal.ZERO);

                // 对其他计算公式的计算(差额=(18)-(10)-(17))
                calculateInpSubEntityFields(inpCashSub);

                // 加入结果集
                inpCashSubList.add(inpCashSub);
            }

            // bt10 HIS无有效数据(空返回/完全匹配不上操作员): 全0报表无意义, 阻止不落库; 汇总补生成路径(allowEmptyHis=true)放行
            warnUnknownHisOperators(Constant.REPORT_NAME_INP, currtDate, hisDataMap.keySet(), operatorDbUsers);
            if (!operators.isEmpty() && (hisAllUnknown(hisDataMap.keySet(), operatorDbUsers) || (!allowEmptyHis && hisDataMap.isEmpty()))) {
                log.warn("{} {} 无有效HIS来源数据(HIS返回{}条), 阻止生成报表", Constant.REPORT_NAME_INP, currtDate, hisDataMap.size());
                throw new BusinessException(currtDate + " 无效数据来源，报表生成失败！");
            }

            resultVo.setReportDate(currtDate);
            resultVo.setReportYear(currtDate.getYear());
            resultVo.setSubs(inpCashSubList);

            log.info("{}生成住院报表完成，共处理 {} 个操作员, HIS命中 {} 人", currtDate.toString(), inpCashSubList.size(), hisMatched);
            return resultVo;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("住院报表生成失败", e);
            return null;
        }
    }

    /** bt10 HIS返回账号是否完全无法匹配操作员维护表(HIS有数据但零交集才true, 返回空不算) */
    private boolean hisAllUnknown(Set<String> hisDbUsers, Set<String> operatorDbUsers) {
        return !hisDbUsers.isEmpty() && hisDbUsers.stream().noneMatch(operatorDbUsers::contains);
    }

    /** bt10 HIS返回账号漂移告警: 部分账号不在操作员维护表时列出(最多10个), 不阻断 */
    private void warnUnknownHisOperators(String reportName, LocalDate date, Set<String> hisDbUsers, Set<String> operatorDbUsers) {
        List<String> unknown = hisDbUsers.stream().filter(u -> !operatorDbUsers.contains(u)).collect(Collectors.toList());
        if (unknown.isEmpty()) {
            return;
        }
        log.warn("{} {} HIS返回的{}个账号未匹配操作员维护表: {}", reportName, date, unknown.size(),
                unknown.size() <= 10 ? unknown : unknown.subList(0, 10));
    }

    /**
     * 重新初始化合并已存手工列: 提取列(HIS收入/前日暂收款/前日欠条)用新获取值, 手工录入列保留旧值, 公式列重算
     */
    private void mergeManualInpColumns(InpCashMainEntity fresh, InpCashMainEntity exist) {
        fresh.setTotalRemark(exist.getTotalRemark());
        if (exist.getSubs() == null || exist.getSubs().isEmpty()) {
            return;
        }
        Map<String, InpCashSubEntity> existByDbUser = exist.getSubs().stream()
                .filter(s -> s.getDbUser() != null)
                .collect(Collectors.toMap(InpCashSubEntity::getDbUser, Function.identity(), (v1, v2) -> v1));
        for (InpCashSubEntity sub : fresh.getSubs()) {
            InpCashSubEntity old = existByDbUser.get(sub.getDbUser());
            if (old == null) {
                continue;
            }
            sub.setOtherIncome(old.getOtherIncome());
            sub.setSubRemark(old.getSubRemark());
            sub.setTodayOutpatientIOU(old.getTodayOutpatientIOU());
            sub.setTodayAdvanceReceipt(old.getTodayAdvanceReceipt());
            sub.setTodayReportCashReceived(old.getTodayReportCashReceived());
            sub.setAdjustment(old.getAdjustment());
            sub.setRemarks(old.getRemarks());
            sub.setCellFormula(old.getCellFormula());
            //按新提取值+保留的手工值重算公式列
            calculateInpSubEntityFields(sub);
        }
    }

    /**
     * 2026-10-13 汇总初始化合并手工列: (11)(12)(15)及收费员备注保留旧汇总行录入值(不随区间重新加总也不置0), (5)(9)/(6)取新区间加总/汇集, 公式列重算
     */
    private void mergeSummaryManualColumns(InpCashMainEntity fresh, InpCashMainEntity exist) {
        fresh.setTotalRemark(exist.getTotalRemark());
        if (exist.getSubs() == null || exist.getSubs().isEmpty()) {
            return;
        }
        Map<String, InpCashSubEntity> existByDbUser = exist.getSubs().stream()
                .filter(s -> s.getDbUser() != null)
                .collect(Collectors.toMap(InpCashSubEntity::getDbUser, Function.identity(), (v1, v2) -> v1));
        for (InpCashSubEntity sub : fresh.getSubs()) {
            InpCashSubEntity old = existByDbUser.get(sub.getDbUser());
            if (old == null) {
                continue;
            }
            sub.setTodayAdvanceReceipt(old.getTodayAdvanceReceipt());
            sub.setTodayReportCashReceived(old.getTodayReportCashReceived());
            sub.setAdjustment(old.getAdjustment());
            sub.setRemarks(old.getRemarks());
            //公式文本仅保留(11)(12)(15), (5)(9)重新加总后旧公式已失效
            sub.setCellFormula(filterCellFormula(old.getCellFormula(),
                    Arrays.asList("today_advance_receipt", "today_report_cash_received", "adjustment")));
            //按新提取值+保留的手工值重算公式列
            calculateInpSubEntityFields(sub);
        }
    }

    private static final ObjectMapper CELL_FORMULA_MAPPER = new ObjectMapper();

    /**
     * 过滤公式JSON仅保留指定字段, 解析失败原样保留
     */
    private String filterCellFormula(String cellFormula, List<String> keepFields) {
        if (cellFormula == null || cellFormula.isEmpty()) {
            return null;
        }
        try {
            Map<String, Object> formulaMap = CELL_FORMULA_MAPPER.readValue(cellFormula, Map.class);
            formulaMap.keySet().retainAll(keepFields);
            return formulaMap.isEmpty() ? null : CELL_FORMULA_MAPPER.writeValueAsString(formulaMap);
        } catch (Exception e) {
            log.warn("公式JSON解析失败, 原样保留: {}", cellFormula);
            return cellFormula;
        }
    }

    /** bt18 从公式JSON移除指定字段, 解析失败原样保留 */
    private String removeCellFormulaFields(String cellFormula, String... removeFields) {
        if (cellFormula == null || cellFormula.isEmpty()) {
            return cellFormula;
        }
        try {
            Map<String, Object> formulaMap = CELL_FORMULA_MAPPER.readValue(cellFormula, Map.class);
            for (String f : removeFields) {
                formulaMap.remove(f);
            }
            return formulaMap.isEmpty() ? null : CELL_FORMULA_MAPPER.writeValueAsString(formulaMap);
        } catch (Exception e) {
            log.warn("公式JSON解析失败, 原样保留: {}", cellFormula);
            return cellFormula;
        }
    }

    /** bt21 住院HIS三列兜底: 手工保存时强制为系统值(日报=HIS实时, 汇总=库中现值, 不能用单日值冲期间加总)并剔除三列公式 */
    private void enforceInpHisColumns(InpCashMainEntity main) {
        if (main.getSubs() == null || main.getSubs().isEmpty()) {
            return;
        }
        boolean isTotal = Constant.YES.equals(main.getHolidayTotalFlag());
        Map<String, HisInpIncomeResponseDTO> hisDataMap = Collections.emptyMap();
        Map<String, InpCashSubEntity> curSubMap = Collections.emptyMap();
        if (!isTotal) {
            hisDataMap = hisdata.findByDateInp(main.getReportDate().toString()).stream()
                    .collect(Collectors.toMap(HisInpIncomeResponseDTO::getDbUser, Function.identity(), (v1, v2) -> v1));
        } else {
            InpCashMainEntity cur = queryInpReportByDate(main.getReportDate(), Constant.YES);
            if (cur != null && cur.getSubs() != null) {
                curSubMap = cur.getSubs().stream()
                        .collect(Collectors.toMap(InpCashSubEntity::getDbUser, Function.identity(), (v1, v2) -> v1));
            }
        }
        for (InpCashSubEntity sub : main.getSubs()) {
            if (!isTotal) {
                HisInpIncomeResponseDTO his = hisDataMap.get(sub.getDbUser());
                sub.setTodayAdvancePayment(his != null ? getSafeBigDecimal(his.getHisAdvancePayment()) : BigDecimal.ZERO);
                sub.setTodaySettlementIncome(his != null ? getSafeBigDecimal(his.getHisSettlementIncome()) : BigDecimal.ZERO);
                sub.setTodayPreHospitalIncome(his != null ? getSafeBigDecimal(his.getHisPreHospitalIncome()) : BigDecimal.ZERO);
            } else {
                InpCashSubEntity cur = curSubMap.get(sub.getDbUser());
                if (cur != null) {
                    sub.setTodayAdvancePayment(cur.getTodayAdvancePayment());
                    sub.setTodaySettlementIncome(cur.getTodaySettlementIncome());
                    sub.setTodayPreHospitalIncome(cur.getTodayPreHospitalIncome());
                }
            }
            sub.setCellFormula(removeCellFormulaFields(sub.getCellFormula(),
                    "today_advance_payment", "today_settlement_income", "today_pre_hospital_income"));
        }
    }

    /** bt18 不可输入操作员HIS两列恢复库中现值(汇总/月初不能取HIS单日覆盖期间/月初值)并剔除两列公式 */
    private void restoreHisColumns(OutpCashSubEntity dto, OutpCashSubEntity curSub) {
        dto.setHisAdvancePayment(curSub.getHisAdvancePayment());
        dto.setHisMedicalIncome(curSub.getHisMedicalIncome());
        dto.setAcctNo(curSub.getAcctNo());
        dto.setAcctDate(curSub.getAcctDate());
        dto.setCellFormula(removeCellFormulaFields(dto.getCellFormula(), "his_advance_payment", "his_medical_income"));
    }

    /** bt18 月初保存(不走校验): 不可输入操作员HIS两列恢复库中现值防手工改动落库 */
    private void restoreHisColumnsForMonthFirst(LocalDate reportDate, String totalFlag, List<OutpCashSubEntity> subs) {
        Map<String, YQOperatorEntity> operatorMap = operatorService.findByCategory(Constant.TYPE_OUTP).stream()
                .collect(Collectors.toMap(YQOperatorEntity::getDbUser, Function.identity(), (v1, v2) -> v1));
        OutpCashMainEntity curMain = outpReportService.findByDateExclude(reportDate, totalFlag);
        Map<String, OutpCashSubEntity> curSubsMap = (curMain == null || curMain.getSubs() == null) ? Collections.emptyMap()
                : curMain.getSubs().stream().collect(Collectors.toMap(OutpCashSubEntity::getDbUser, Function.identity(), (v1, v2) -> v1));
        for (OutpCashSubEntity dto : subs) {
            YQOperatorEntity operator = operatorMap.get(dto.getDbUser());
            OutpCashSubEntity curSub = curSubsMap.get(dto.getDbUser());
            if (operator == null || curSub == null) {
                continue;
            }
            if (curSub.getInputFlag() == 0 && operator.getInputFlag() == 0) {
                restoreHisColumns(dto, curSub);
            }
        }
    }

    /**
     * 初始化插入住院现金主表数据
     *
     * @param main       住院现金主表实体
     * @param isInitFlag 是否初次写入标志 ，默认值为"1"，表示初次写入
     * @return 插入成功的记录数
     */
    public Integer isInitInsertInp(InpCashMainEntity main, String isInitFlag) {
         String pk = PrimaryKeyGenerator.generateKey();

        log.info("{} {} 保存请求, 汇总标志{}, 明细{}行, 初始化标志{}", Constant.REPORT_NAME_INP, main.getReportDate(),
                main.getHolidayTotalFlag(), main.getSubs() == null ? 0 : main.getSubs().size(), isInitFlag);

        //已审核通过的报表封存，禁止保存修改
        InpCashMainEntity existMain = Db.lambdaQuery(InpCashMainEntity.class)
                .eq(InpCashMainEntity::getReportDate, main.getReportDate())
                .eq(InpCashMainEntity::getValidFlag, Constant.YES)
                .eq(InpCashMainEntity::getHolidayTotalFlag, main.getHolidayTotalFlag())
                .one();
        if (existMain != null && Constant.YES.equals(existMain.getAuditStatus())) {
            throw new BusinessException("该报表已审核通过，已封存不能修改");
        }

        //库存现金/节假日交款以住院现金登记表为准(默认0), 先回填再算公式; 节假日汇总行已是期间合计, 不回填
        if (Constant.NOT_TOTAL.equals(main.getHolidayTotalFlag())) {
            applyInpRegRecords(main.getSubs(), main.getReportDate());
        }

        //界面手工录入修改时候，保存数据重新计算明细的公式
        if (isInitFlag.equals(Constant.NO)) {
            // bt21 HIS三列兜底: 手工保存强制为系统值(日报=HIS实时, 汇总=库中现值), 三列公式不落库, 防伪造请求改HIS列
            enforceInpHisColumns(main);
            main.setSubs(exchangeInpReportData(main.getSubs()));
        }

        //保存生成新版本，审核状态重置为未审核
        main.setAuditStatus(Constant.NO);
        main.setAuditBy(null);
        main.setAuditTime(null);
        main.setAuditRemark(null);


        // 通用设置这些公共属性
        main.setValidFlag(Constant.YES);
        main.setCreateTime(LocalDateTime.now());
        main.setSerialNo(pk); // 唯一主键

        //开启显式事务 不用注解事务
        return transactionTemplate.execute(status -> {
            try {
                /*
                 * 旧数据处理: 默认物理删除只留一份; keep-history=true时改逻辑作废保留历史(排查期用)
                 */
                if (inpKeepHistory) {
                    Db.lambdaUpdate(InpCashMainEntity.class)
                            .eq(InpCashMainEntity::getReportDate, main.getReportDate())
                            .eq(InpCashMainEntity::getHolidayTotalFlag, main.getHolidayTotalFlag())
                            .eq(InpCashMainEntity::getValidFlag, Constant.YES)
                            .set(InpCashMainEntity::getValidFlag, Constant.NO)
                            .update();
                    log.info("{} {}  旧版本已逻辑作废保留历史(keep-history=true)", Constant.REPORT_NAME_INP, main.getReportDate());
                } else {
                    /*
                     * 删除旧数据(物理删除, 同一日期+类型只保留一条): 先按旧主表serial_no删子表, 再删主表
                     */
                    List<String> oldSerialNos = Db.lambdaQuery(InpCashMainEntity.class)
                            .select(InpCashMainEntity::getSerialNo)
                            .eq(InpCashMainEntity::getReportDate, main.getReportDate())
                            .eq(InpCashMainEntity::getHolidayTotalFlag, main.getHolidayTotalFlag())
                            .list()
                            .stream()
                            .map(InpCashMainEntity::getSerialNo)
                            .collect(Collectors.toList());
                    if (!oldSerialNos.isEmpty()) {
                        Db.lambdaUpdate(InpCashSubEntity.class)
                                .in(InpCashSubEntity::getSerialNo, oldSerialNos)
                                .remove();
                        Db.lambdaUpdate(InpCashMainEntity.class)
                                .in(InpCashMainEntity::getSerialNo, oldSerialNos)
                                .remove();
                    }

                    log.info("{} {}  历史报表数据删除完成, 共{}个旧版本", Constant.REPORT_NAME_INP, main.getReportDate(), oldSerialNos.size());
                }

                if (main.getSubs().isEmpty()) {
                    log.warn("{} {}  保存明细为空, 主从表均未落库但返回成功, 需人工核对", Constant.REPORT_NAME_INP, main.getReportDate());
                }

                if (!main.getSubs().isEmpty()) {
                    /*
                     * 插入子表数据
                     */
                    // 确保子表的关联字段和主表一致
                    main.getSubs().forEach(sub -> {
                        sub.setSerialNo(main.getSerialNo());
                    });

                    //不能用savedBatch 作为判断情况
                    boolean savedBatch = Db.saveBatch(main.getSubs());

                    /*
                     * 插入主表数据
                     */
                    boolean saveMain = Db.save(main);

                }
                log.info("{} {}  报表数据保存成功！", Constant.REPORT_NAME_INP, main.getReportDate());
                return Constant.SUCCESS;

            } catch (Exception e) {
                log.error("插入住院报表数据失败，日期：{}", main.getReportDate(), e);
                throw new RuntimeException("插入住院报表数据失败,已回滚" + e.getMessage());
            }
        });
    }

    /*
     * 用于计算写入时候的操作员的数据合计
     */
    private OutpCashSubEntity calculateTotal(List<OutpCashSubEntity> dtoList) {
        final BigDecimal ZERO = BigDecimal.ZERO;
        BinaryOperator<BigDecimal> sumOperator = BigDecimal::add;


        // 创建新的合计对象
        OutpCashSubEntity total = new OutpCashSubEntity();
        total.setOperatorNo(null);
        total.setOperatorName("合计");

        // 定义求和函数
        Function<Function<OutpCashSubEntity, BigDecimal>, BigDecimal> sumByField =
                getter -> dtoList.stream()
                        .map(getter)
                        .filter(Objects::nonNull)
                        .reduce(ZERO, sumOperator);

        // 更新合计行的各个金额字段
        total.setHisAdvancePayment(sumByField.apply(OutpCashSubEntity::getHisAdvancePayment));
        total.setHisMedicalIncome(sumByField.apply(OutpCashSubEntity::getHisMedicalIncome));
        total.setHisRegistrationIncome(sumByField.apply(OutpCashSubEntity::getHisRegistrationIncome));

        total.setReportAmount(sumByField.apply(OutpCashSubEntity::getReportAmount));
        total.setPreviousTemporaryReceipt(sumByField.apply(OutpCashSubEntity::getPreviousTemporaryReceipt));
        total.setHolidayTemporaryReceipt(sumByField.apply(OutpCashSubEntity::getHolidayTemporaryReceipt));
        total.setActualReportAmount(sumByField.apply(OutpCashSubEntity::getActualReportAmount));
        total.setCurrentTemporaryReceipt(sumByField.apply(OutpCashSubEntity::getCurrentTemporaryReceipt));
        total.setActualCashAmount(sumByField.apply(OutpCashSubEntity::getActualCashAmount));
        total.setRetainedDifference(sumByField.apply(OutpCashSubEntity::getRetainedDifference));
        total.setRetainedCash(sumByField.apply(OutpCashSubEntity::getRetainedCash));
        total.setPettyCash(sumByField.apply(OutpCashSubEntity::getPettyCash));

        total.setRemarks("合计行，不展示在报表中");
//        total.setReportDate(reportdate);
//        total.setCreateTime(LocalDateTime.now());

        return total;
    }

    /**
     * 住院前端界面保存数据时候，也需要做对应计算
     *
     * @param allSubs 所有子表数据
     * @return 处理后的住院子表数据列表
     */
    public List<InpCashSubEntity> exchangeInpReportData(List<InpCashSubEntity> allSubs) {
        try {
            if (allSubs == null || allSubs.isEmpty()) return new ArrayList<>();

            allSubs.forEach(this::calculateInpSubEntityFields);
            return allSubs;

        } catch (Exception e) {
            log.error("住院现金报表转换保存失败!", e);
            return Collections.emptyList();
        }
    }


    /**
     * 按登记表回填库存现金/节假日交款: 主键operator_no匹配, 兼容旧数据(无operator_no)按db_user匹配, 无登记默认0
     * 跳过无operator_no和db_user的行(节假日汇总行), 保持汇总值不被清零
     */
    private void applyInpRegRecords(List<InpCashSubEntity> subs, LocalDate reportDate) {
        if (subs == null || subs.isEmpty()) {
            return;
        }
        List<InpCashRegRecordEntity> regList = cashService.findInpByDate(reportDate);
        Map<String, InpCashRegRecordEntity> byOperatorNo = regList.stream()
                .filter(r -> r.getOperatorNo() != null)
                .collect(Collectors.toMap(InpCashRegRecordEntity::getOperatorNo, Function.identity(), (v1, v2) -> v1));
        Map<String, InpCashRegRecordEntity> byDbUser = regList.stream()
                .filter(r -> r.getDbUser() != null)
                .collect(Collectors.toMap(InpCashRegRecordEntity::getDbUser, Function.identity(), (v1, v2) -> v1));
        for (InpCashSubEntity sub : subs) {
            if (sub.getOperatorNo() == null && sub.getDbUser() == null) {
                continue;
            }
            InpCashRegRecordEntity reg = sub.getOperatorNo() != null ? byOperatorNo.get(sub.getOperatorNo()) : null;
            if (reg == null && sub.getDbUser() != null) {
                reg = byDbUser.get(sub.getDbUser());
            }
            sub.setCashOnHand(reg != null ? getSafeBigDecimal(reg.getPettyAmount()) : BigDecimal.ZERO);
            sub.setHolidayPayment(reg != null ? getSafeBigDecimal(reg.getHolidayPayment()) : BigDecimal.ZERO);
        }
    }


    // 示例：为住院子表提取一个计算方法
    private void calculateInpSubEntityFields(InpCashSubEntity inpCashSub) {

        // 7 =（2）-（1）+（3）+（4）+（5） 今日报表数合计
        inpCashSub.setTodayReportTotal(
                inpCashSub.getTodayAdvancePayment()
                        .subtract(inpCashSub.getPreviousDayAdvanceReceipt())
                        .add(inpCashSub.getTodaySettlementIncome())
                        .add(inpCashSub.getTodayPreHospitalIncome())
                        .add(inpCashSub.getOtherIncome()));

        //（10）=（7）+（8）+（9）-（17） 今日应收合计
        inpCashSub.setTodayReportReceivablePayable(
                inpCashSub.getTodayReportTotal()
                        .add(inpCashSub.getPreviousDayIOU()
                                .add(inpCashSub.getTodayOutpatientIOU())
                                .subtract(inpCashSub.getHolidayPayment())));

        //（13）=（11）+（12） 今日实收现金合计
        inpCashSub.setTodayCashReceivedTotal(
                inpCashSub.getTodayAdvanceReceipt()
                        .add(inpCashSub.getTodayReportCashReceived()));

        //（14）=（12）-（10）余额
        inpCashSub.setBalance(
                inpCashSub.getTodayReportCashReceived()
                        .subtract(inpCashSub.getTodayReportReceivablePayable()));

        //（16）=（15）-（14）今日欠条
        inpCashSub.setTodayIOU(
                inpCashSub.getAdjustment()
                        .subtract(inpCashSub.getBalance()));

        //（19）=（18）-（10）-（17） 差额
        inpCashSub.setDifference(
                inpCashSub.getCashOnHand()
                        .subtract(inpCashSub.getTodayReportReceivablePayable())
                        .subtract(inpCashSub.getHolidayPayment()));

    }

    //  结果类来封装回溯计算的结果
    private static class BacktrackResult {
        BigDecimal backHisAdvancePayment = BigDecimal.ZERO; //his预交金
        BigDecimal backHisMedicalIncome = BigDecimal.ZERO; //his医疗收入
        BigDecimal backReportAmount = BigDecimal.ZERO;  // 应交报表数
        BigDecimal backPreviousTemporaryReceipt = BigDecimal.ZERO;   // 前日暂收款
        BigDecimal backHolidayTemporaryReceipt = BigDecimal.ZERO; // 节假日暂收款
    }

    /**
     * 获取门诊报表---优化了回溯查询
     * 1. 从各数据源获取数据。
     * 2. 以操作员为基准进行匹配和计算。
     * 3. 对周一进行特殊的回溯计算 (A = B - Sum(C) - D)。
     * 4. 对其他工作日进行正常计算 (A = B - C - D)。
     *
     * @param body            日期
     * @param calculationType 计算类型 0：正常计算 1：特殊回溯计算 ,2 直接明细设空
     * @return 包含所有操作员计算结果的 ReportDTO 列表
     */
    public OutpCashMainEntity getOutpReportData(OutpReportRequestBody body, int calculationType) {
        try {
            LocalDate currtDate = body.getReportDate();

            String pk = PrimaryKeyGenerator.generateKey();
            //查询出具体的类型
            String type = holidayService.queryDateType(body.getReportDate(), Constant.TYPE_OUTP);


            OutpCashMainEntity main = new OutpCashMainEntity();
            main.setSerialNo(pk);
            main.setReportDate(currtDate);
            main.setReportYear(body.getReportDate().getYear());
            main.setTotalFlag(body.getTotalFlag());
            main.setValidFlag("1");
            main.setCreateTime(LocalDateTime.now());

            //构建特殊情况，返回子对象展示单个列表
            OutpCashSubEntity sub = new OutpCashSubEntity();
            sub.setSerialNo(pk);
            sub.setSerialSubNo(PrimaryKeyGenerator.generateKey());
            sub.setOperatorName("当日暂收款");
            sub.setOperatorNo("当日暂收款");


            //如果是汇总查询，但是日期不符合特殊日期情况，直接返回空
            if (calculationType == 2) {
                String s = "查询汇总，单对应的日期 [" + currtDate.toString() + "] 不符合特殊日期情况";
                sub.setRemarks(s);
                main.setSubs(Collections.singletonList(sub));
                main.setRemark(s);
                return main;
            }

            List<YQOperatorEntity> operators = operatorService.findByCategory(Constant.TYPE_OUTP);

            // 将 reportDate 转换为当天起始时间的 LocalDateTime
            LocalDateTime reportDateTime = body.getReportDate().atStartOfDay();
            // 只构建提取his标志的操作员键值对  reportDate <= updateTime 等价于 updateTime 大于等于 reportDateTime
            Map<String, YQOperatorEntity> operatorExtractHisMap = operatorService.findByCategory(Constant.TYPE_OUTP).stream()
                    .filter(op -> "1".equals(op.getExtractHisFlag())
                            || ("0".equals(op.getExtractHisFlag())
                            && op.getUpdateTime() != null
                            && op.getUpdateTime().compareTo(reportDateTime) >= 0))
                    .collect(Collectors.toMap(YQOperatorEntity::getDbUser, Function.identity(), (v1, v2) -> v1));


            // 预加载 HIS 数据和现金记录
            Map<String, HisOutpIncomeResponseDTO> hisDataMap = hisdata.findByDateOutp(currtDate.toString()).stream()
                    .collect(Collectors.toMap(HisOutpIncomeResponseDTO::getDbUser, Function.identity(), (v1, v2) -> v1));

            // bt10 HIS有数据但账号完全匹配不上操作员: 生成必为全0, 阻止不落库; HIS返回空=真零业务量仍生成(空列表已有warn留痕)
            Set<String> operatorDbUsers = operators.stream().map(YQOperatorEntity::getDbUser).collect(Collectors.toSet());
            warnUnknownHisOperators(Constant.REPORT_NAME_OUTP, currtDate, hisDataMap.keySet(), operatorDbUsers);
            if (hisAllUnknown(hisDataMap.keySet(), operatorDbUsers)) {
                log.warn("{} {} HIS收入数据完全无法匹配操作员, 阻止生成报表", Constant.REPORT_NAME_OUTP, currtDate);
                throw new BusinessException(currtDate + " 无效数据来源，报表生成失败！");
            }

            LocalDate cashDate = currtDate ;
            if (calculationType == 1) {
                cashDate = currtDate.minusDays(1);
            }
            Map<String, YQCashRegRecordEntity> cashMap = cashService.findByDate(cashDate).stream()
                    .collect(Collectors.toMap(YQCashRegRecordEntity::getDbUser, Function.identity(), (v1, v2) -> v1));

            // 获取历史数据（昨日）
            Map<String, OutpCashSubEntity> yesterdayMap = new HashMap<>();
            OutpCashMainEntity yesterdayMain = new OutpCashMainEntity();

            if (currtDate.getDayOfMonth() == 1) {
                yesterdayMain = outpReportService.findByDateExclude(currtDate, Constant.MONTH_FIRST);   //月初情况，查询当月的当天数据
            } else if (calculationType == 0 && holidayService.isSpecialHolidaySum(currtDate, Constant.TOTAL) == 1) {
                //判断是否周二，周二情况不能取值周一的正常的前日暂收款，应该取其汇总的站收款
                yesterdayMain = outpReportService.findByDateExclude(currtDate, Constant.TOTAL);
            } else {
                yesterdayMain = outpReportService.findByDateExclude(currtDate.minusDays(1), body.getTotalFlag());
            }

            //  先判断 main 是否为 null
            if (yesterdayMain == null || yesterdayMain.getSubs() == null || yesterdayMain.getSubs().isEmpty()) {
                yesterdayMap = Collections.emptyMap();
            } else {
                // 只有确定不为空时，才进行 stream 操作
                yesterdayMap = yesterdayMain.getSubs().stream()
                        .collect(Collectors.toMap(
                                OutpCashSubEntity::getDbUser,
                                Function.identity(),
                                (v1, v2) -> v1
                        ));
            }


            LocalDate minDate = LocalDate.of(1900, 1, 1);
            Map<LocalDate, OutpCashMainEntity> historyMap = new HashMap<>();
            if (calculationType == 1) {
                // 获取昨日数据对象
                // 定位回溯的最远日期
                minDate = holidayService.findMinBacktrackDate(currtDate, body.getTotalFlag());
                //一次性查询范围内的所有报表（包含 Subs 明细）
                // WHERE report_date >= minDate AND report_date < currtDate
                List<OutpCashMainEntity> historyMains = outpReportService.findBatchByDateRange(minDate, currtDate.minusDays(1), "0");
                //月末情况需要包含当天的数据
                if (Constant.HOLIDAY_MONTH_LASTDAY.equals(type)) {
                    historyMains = outpReportService.findBatchByDateRange(minDate, currtDate, "0");
                }
                //转换为 Map 以便内存快速回溯
                historyMap = historyMains.stream()
                        .collect(Collectors.toMap(OutpCashMainEntity::getReportDate, Function.identity()));

                // 1. 计算需要校验的日期范围 ,首先判断数据是否连贯性完整，如果不完整就抛出对应异常或者设置为空
                long totalDays = ChronoUnit.DAYS.between(minDate, currtDate); // 不包含 currtDate
                // 2. 验证 Map 大小与天数是否一致
                if (historyMap.size() < totalDays) {
                    // 找出第一个缺失的日期，
                    for (LocalDate d = minDate; d.isBefore(currtDate); d = d.plusDays(1)) {
                        if (!historyMap.containsKey(d)) {
                            String s = "回溯数据不完整：报表日期 [" + d.toString() + "] 数据缺失，无法进行回溯计算。";
                            sub.setRemarks(s);

                            main.setRemark(s);
                            main.setSubs(Collections.singletonList(sub));
                            return main;
//                            throw new RuntimeException("数据不完整：报表日期 " + d + " 数据缺失，无法进行回溯计算。");
                        }
                    }
                }

            }


            // 增加历史日期查询缓存，避免 N+1 问题 ---
            List<OutpCashSubEntity> resultList = new ArrayList<>();

            for (YQOperatorEntity operator : operators) {
                OutpCashSubEntity dto = new OutpCashSubEntity();
                dto.setSerialNo(pk);
                dto.setSerialSubNo(PrimaryKeyGenerator.generateKey());  //每一条生成唯一的编号
                dto.setOperatorNo(operator.getOperatorNo());
                dto.setDbUser(operator.getDbUser());
                dto.setOperatorName(operator.getOperatorName());
                dto.setPettyCash(operator.getPettyCash());
                dto.setInpWindow(operator.getInpWindow());
                dto.setAtm(operator.getAtm());
                dto.setRowNum(operator.getRowNum());
                dto.setInputFlag(operator.getInputFlag());

                //添加05.08  添加对应his标志且修改之前的数据可以提取his数据
                if (operatorExtractHisMap.containsKey(operator.getDbUser())) {
                    // 1. 基础 HIS 收入赋值
                    HisOutpIncomeResponseDTO hisDto = hisDataMap.get(operator.getDbUser());
                    if (hisDto != null) {
                        dto.setHisAdvancePayment(getSafeBigDecimal(hisDto.getHisAdvancePayment()));
                        dto.setHisMedicalIncome(getSafeBigDecimal(hisDto.getHisMedicalIncome()));
                        dto.setReportAmount(dto.getHisAdvancePayment().add(dto.getHisMedicalIncome()));
                        dto.setAcctNo(null);
                        dto.setAcctDate(null);
                        if (calculationType == 0) {
                            dto.setAcctNo(hisDto.getAcctNo());
                            dto.setAcctDate(hisDto.getAcctDate());
                        }
                    } else {
                        dto.setReportAmount(BigDecimal.ZERO);
                    }
                }

                YQCashRegRecordEntity cashRec = cashMap.get(operator.getDbUser());
                dto.setRetainedCash(cashRec != null ? getSafeBigDecimal(cashRec.getRetainedCash()) : BigDecimal.ZERO);


                /*
                1、判断是否汇总
                    1.1、是汇总 ，且对应日期 是节假日 且是月末最后一天
                    1.2、是汇总，且对应日期 是节假日后工作日第一天
                */
                if (calculationType == 1) {
                    /**
                     需要完善独立的方法，首先去判断找到回溯截止的日期，且回溯期间是否有日期中无数据的，那就回溯截止日期到对应无数据为准
                     */
                    handleOutpBacktrackLogic(dto, currtDate.minusDays(1), minDate, historyMap, type);
                }

                if (calculationType == 0) {
                    //前日暂收款  =  前一天的 当日 暂收款
                    OutpCashSubEntity yest = yesterdayMap.get(operator.getDbUser());
                    dto.setPreviousTemporaryReceipt(yest != null ? getSafeBigDecimal(yest.getCurrentTemporaryReceipt()) : BigDecimal.ZERO);
                }

                //应交报表数  =  his预交金 + his医疗收入
                dto.setReportAmount(dto.getHisAdvancePayment().add(dto.getHisMedicalIncome()));

                //汇总情况下，对应公式应该是  月末最后一天且非节假日也是如此
//                if (calculationType == 1 || Constant.HOLIDAY_NOT_MONTH_LASTDAY.equals(type)) {
//                    // 实交报表数据 = 应交报表数 - 前日暂收款 - 节假日暂收款
//                    dto.setActualReportAmount(dto.getReportAmount().subtract(dto.getPreviousTemporaryReceipt()).subtract(dto.getHolidayTemporaryReceipt()));
//                } else {
//                    // 实交报表数据 = 应交报表数 - 前日暂收款
//                    dto.setActualReportAmount(dto.getReportAmount().subtract(dto.getPreviousTemporaryReceipt()));
//                }

                //2026.04.23 要求修改 实交报表数据 = 应交报表数 - 前日暂收款 - 节假日暂收款
                dto.setActualReportAmount(dto.getReportAmount()
                        .subtract(dto.getPreviousTemporaryReceipt())
                        .subtract(dto.getHolidayTemporaryReceipt()));

                // 5.实收现金数 = 实收报表数 + 当日暂收款
                dto.setActualCashAmount(getSafeBigDecimal(dto.getActualReportAmount()).add(getSafeBigDecimal(dto.getCurrentTemporaryReceipt())));

                // 6.留存数差额 = 留存现金 - 备用金 - 实收报表数
                dto.setRetainedDifference(getSafeBigDecimal(dto.getRetainedCash())
                        .subtract(getSafeBigDecimal(dto.getPettyCash()))
                        .subtract(getSafeBigDecimal(dto.getActualReportAmount())));


                resultList.add(dto);
            }


            main.setSubs(resultList);

            log.info("{} {} 生成完成, 共{}行, HIS账号命中{}个", Constant.REPORT_NAME_OUTP, currtDate,
                    resultList.size(), hisDataMap.keySet().stream().filter(operatorDbUsers::contains).count());

            return main;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("门诊报表生成失败", e);
            return null;
        }
    }

    /**
     * 获取月初月初数据
     *
     * @param body 报表请求体
     * @return 包含所有操作员计算结果的 ReportDTO 列表
     */
    public OutpCashMainEntity getOutpReportMonthStartData(OutpReportRequestBody body) {

        try {
            LocalDate currtDate = body.getReportDate();
            String pk = PrimaryKeyGenerator.generateKey();
            OutpCashMainEntity main = new OutpCashMainEntity();
            main.setSerialNo(pk);
            main.setReportDate(currtDate);
            main.setReportYear(body.getReportDate().getYear());
            main.setTotalFlag(Constant.MONTH_FIRST);
            main.setValidFlag("1");
            main.setCreateTime(LocalDateTime.now());
            List<YQOperatorEntity> operators = operatorService.findByCategory(Constant.TYPE_OUTP);
            // 增加历史日期查询缓存，避免 N+1 问题 ---
            List<OutpCashSubEntity> resultList = new ArrayList<>();

            //判断是否是月初统计报表
            if (body.getReportDate().getDayOfMonth() != 1) {
                //构建特殊情况，返回子对象展示单个列表
                OutpCashSubEntity sub = new OutpCashSubEntity();
                sub.setSerialNo(pk);
                sub.setSerialSubNo(PrimaryKeyGenerator.generateKey());
                sub.setOperatorName("当日暂收款");
                sub.setOperatorNo("当日暂收款");
                sub.setRemarks("查询月初统计报表，对应的日期 [" + currtDate.toString() + "] 不符合月初条件");
                resultList.add(sub);
            } else {
                for (YQOperatorEntity operator : operators) {
                    OutpCashSubEntity dto = new OutpCashSubEntity();
                    dto.setSerialNo(pk);
                    dto.setSerialSubNo(PrimaryKeyGenerator.generateKey());  //每一条生成唯一的编号
                    dto.setOperatorNo(operator.getOperatorNo());
                    dto.setDbUser(operator.getDbUser());
                    dto.setOperatorName(operator.getOperatorName());
                    dto.setPettyCash(operator.getPettyCash());
                    dto.setInpWindow(operator.getInpWindow());
                    dto.setAtm(operator.getAtm());
                    dto.setRowNum(operator.getRowNum());
                    dto.setInputFlag(operator.getInputFlag());
                    resultList.add(dto);
                }
            }
            main.setSubs(resultList);
            return main;
        } catch (Exception e) {
            log.error("月初门诊报表生成失败", e);
            return null;
        }
    }


    /**
     * 封装回溯逻辑，缓存减少数据库IO
     */
    private void handleOutpBacktrackLogic(OutpCashSubEntity dto, LocalDate targetDate,
                                          LocalDate minDate, Map<LocalDate, OutpCashMainEntity> historyMap, String type) {

        BacktrackResult res = executeBacktrack(dto.getDbUser(), targetDate, minDate, historyMap, type);


        // 应交报表数  =  回溯结果的 周五+周六+周末 应交报表数
        dto.setHisAdvancePayment(res.backHisAdvancePayment);
        dto.setHisMedicalIncome(res.backHisMedicalIncome);

//        dto.setReportAmount(res.backReportAmount);
        // 前日暂收款  =  回溯结果的 周五的当日暂收款
        dto.setPreviousTemporaryReceipt(res.backPreviousTemporaryReceipt);
        // 节假日暂收款  =  回溯结果的 周六+周末 的 节假日暂收款录入
        dto.setHolidayTemporaryReceipt(res.backHolidayTemporaryReceipt);
    }


    private BacktrackResult executeBacktrack(String opNo, LocalDate targetDate, LocalDate minDate,
                                             Map<LocalDate, OutpCashMainEntity> historyMap, String type) {
        BacktrackResult result = new BacktrackResult();
        LocalDate current = targetDate.minusDays(1);

        //如果是月末最后一天回溯，需要包含当日的数据
        if (Constant.HOLIDAY_MONTH_LASTDAY.equals(type)) {
            current = targetDate;
        }

        // 没到 minDate 且 historyMap 有数据，就继续回溯
        while (!current.isBefore(minDate)) {


            OutpCashMainEntity dayMain = historyMap.get(current);

            if (dayMain == null) {
                log.error("回溯在 {} 发生数据断档: dayMain is null", current);
                break;
            }

            List<OutpCashSubEntity> subs = dayMain.getSubs();
            if (subs == null || subs.isEmpty()) {
                log.error("回溯在 {} 发生数据断档: subs is null or empty", current);
                break;
            }

            OutpCashSubEntity hist = subs.stream()
                    .filter(s -> opNo.equals(s.getDbUser()))
                    .findFirst()
                    .orElse(null);

            // 累加计算
            BigDecimal c1 = hist != null ? getSafeBigDecimal(hist.getHisAdvancePayment()) : BigDecimal.ZERO;
            BigDecimal c2 = hist != null ? getSafeBigDecimal(hist.getHisMedicalIncome()) : BigDecimal.ZERO;

            //节假日暂收款 = 周六+周末 节假日暂收款录入
            BigDecimal b = hist != null ? getSafeBigDecimal(hist.getHolidayTemporaryReceipt()) : BigDecimal.ZERO;


            // 2. 边界判定：如果这就是我们定位到的最小日期
            if (current.isEqual(minDate)) {
                // --- 边界特殊处理 ---   取值周五的当日暂收款（4）
                result.backPreviousTemporaryReceipt = hist != null ?
                        getSafeBigDecimal(hist.getCurrentTemporaryReceipt()) : BigDecimal.ZERO;

                //如果最小日期不是月初第一天，则需要对应节假日暂收款置为0
                if (minDate.getDayOfMonth() != 1) {
                    b = BigDecimal.ZERO;
                } else {
                    result.backHisAdvancePayment = result.backHisAdvancePayment.add(c1);
                    result.backHisMedicalIncome = result.backHisMedicalIncome.add(c2);
                    result.backHolidayTemporaryReceipt = result.backHolidayTemporaryReceipt.add(b);
                }

            } else {
                    result.backHisAdvancePayment = result.backHisAdvancePayment.add(c1);
                    result.backHisMedicalIncome = result.backHisMedicalIncome.add(c2);
                    result.backHolidayTemporaryReceipt = result.backHolidayTemporaryReceipt.add(b);
            }


            current = current.minusDays(1);

        }
        return result;
    }


    /**
     * 安全获取 BigDecimal 值，如果为 null 则返回 BigDecimal.ZERO
     */
    private BigDecimal getSafeBigDecimal(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }


}