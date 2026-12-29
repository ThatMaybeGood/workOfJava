package com.reports.dto.response.cash;

import lombok.Data;

import java.io.Serializable;

/**
 * 收据量明细行
 */
@Data
public class ReceiptDetailItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 日期(按天yyyy-MM-dd/按月yyyy-MM) */
    private String itemDate;

    /** 操作员工号 */
    private String operNo;

    /** 姓名(按staff_code/login_account/xq_id匹配人员字典, 未匹配回退工号) */
    private String operName;

    /** 挂号量(IS_RETURN_TYPE=1) */
    private Long regCnt = 0L;

    /** 收据张数(SUM RCPTS_NUM) */
    private Long rcptCnt = 0L;

    /** 有效挂号量(IS_RETURN_TYPE=1且REGIST_FEE>0) */
    private Long validRegCnt = 0L;

    /** 小计(挂号量+收据张数-有效挂号量) */
    private Long subtotal = 0L;

    /** 退费张数(SUM REFUND_NUM) */
    private Long refundCnt = 0L;

    /** 自助结算发票打印(暂固定0) */
    private Long selfPrintCnt = 0L;

    /** 合计(小计+退费张数+自助结算发票打印) */
    private Long total = 0L;
}
