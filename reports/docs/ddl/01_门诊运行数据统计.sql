-- ============================================================
-- 门诊运行数据统计（当前最终结构, 2026-11-27 收敛）
-- 历史已废弃: tr_outp_op_dtl科室明细表、treat_count列, 不再保留
-- ============================================================

-- 1. 门诊运行源表(HIS每日抽取, 报表直接查询)
CREATE TABLE TR_OUTP_OP (
    stat_date               DATE            NOT NULL,   -- 统计日期
    dept_code               VARCHAR2(50),               -- 科室编码(关联TR_DEPT_DICT)
    dept_name               VARCHAR2(100),              -- 科室名称
    total_visits            NUMBER(10)      DEFAULT 0,  -- 总就诊人次(门诊量=本列-return_visits)
    famous_expert           NUMBER(10)      DEFAULT 0,  -- 名医出诊人次
    special_expert          NUMBER(10)      DEFAULT 0,  -- 特需专家出诊人次
    known_expert            NUMBER(10)      DEFAULT 0,  -- 知名专家出诊人次
    expert_a                NUMBER(10)      DEFAULT 0,  -- 专家A出诊人次
    expert_b                NUMBER(10)      DEFAULT 0,  -- 专家B出诊人次
    ordinary                NUMBER(10)      DEFAULT 0,  -- 普通门诊出诊人次
    unit_famous_effective   NUMBER(10)      DEFAULT 0,  -- 名医有效出诊单元
    unit_famous_total       NUMBER(10)      DEFAULT 0,  -- 名医出诊单元总数
    unit_special_effective  NUMBER(10)      DEFAULT 0,  -- 特需有效出诊单元
    unit_special_total      NUMBER(10)      DEFAULT 0,  -- 特需出诊单元总数
    unit_known_effective    NUMBER(10)      DEFAULT 0,  -- 知名专家有效出诊单元
    unit_known_total        NUMBER(10)      DEFAULT 0,  -- 知名专家出诊单元总数
    unit_a_effective        NUMBER(10)      DEFAULT 0,  -- 专家A有效出诊单元
    unit_a_total            NUMBER(10)      DEFAULT 0,  -- 专家A出诊单元总数
    unit_b_effective        NUMBER(10)      DEFAULT 0,  -- 专家B有效出诊单元
    unit_b_total            NUMBER(10)      DEFAULT 0,  -- 专家B出诊单元总数
    unit_ordinary_effective NUMBER(10)      DEFAULT 0,  -- 普通有效出诊单元
    unit_ordinary_total     NUMBER(10)      DEFAULT 0,  -- 普通出诊单元总数
    appointment_total       NUMBER(10)      DEFAULT 0,  -- 预约总数
    appointment_count       NUMBER(10)      DEFAULT 0,  -- 预约数
    return_visits           NUMBER(10)      DEFAULT 0,  -- 退号数
    no_window_count         NUMBER(10)      DEFAULT 0,  -- 非窗口挂号数(预约诊疗率=(本列-return_visits)/(total_visits-return_visits))
    self_pay_total          NUMBER(10)      DEFAULT 0,  -- 自助缴费总数(智慧结算率分母)
    self_settle_count       NUMBER(10)      DEFAULT 0,  -- 自助结算数(智慧结算率分子)
    unit                    VARCHAR2(20),               -- 出诊单元
    create_time             DATE            DEFAULT SYSDATE, -- 创建时间
    update_time             DATE            DEFAULT SYSDATE  -- 更新时间
);
CREATE INDEX idx_tr_outp_op_date ON TR_OUTP_OP(stat_date);
CREATE INDEX idx_tr_outp_op_dept ON TR_OUTP_OP(dept_code);

COMMENT ON TABLE TR_OUTP_OP IS '门诊运行源表(HIS每日抽取,门诊运行数据统计直接查询)';

-- 2. 门诊候诊概览源表(抽数侧建, 每日一条; 概览卡平均等候时长=AVG(avg_waiting_time_new))
CREATE TABLE tr_hrap_opd_overview (
    stat_date            DATE           NOT NULL,       -- 统计日期
    avg_waiting_time_new NUMBER(10,2)   DEFAULT 0       -- 平均等候时长
);

COMMENT ON TABLE tr_hrap_opd_overview IS '门诊候诊概览源表(每日一条, 概览卡平均等候时长取数)';

-- 3. 门诊候诊时长源表(抽数侧建; 科室表格平均等候时长按stat_date+dept_code左连取waiting_time, 空取0)
CREATE TABLE tr_hrap_opd_waiting_time (
    stat_date    DATE           NOT NULL,               -- 统计日期
    dept_code    VARCHAR2(50),                          -- 科室编码
    waiting_time NUMBER(10,2)   DEFAULT 0               -- 等候时长
);

COMMENT ON TABLE tr_hrap_opd_waiting_time IS '门诊候诊时长源表(按科室, 表格平均等候时长取数)';

-- ============================================================
-- 2026-12-10 出诊单元两列注释校准(仅注释, 无结构变更)
-- 抽数侧两列写反: unit_*_effective 实际存的是出诊单元总数, unit_*_total 实际存的是有效出诊单元。
-- 报表侧(OutpatientOperationMapper / 服务JDBC直查)已按实际语义互换读取, 列名保持不变;
-- 若抽数侧将来改正, 需同步去掉报表侧的互换。
-- ============================================================
COMMENT ON COLUMN TR_OUTP_OP.unit_famous_effective   IS '名医出诊单元总数(抽数侧写反)';
COMMENT ON COLUMN TR_OUTP_OP.unit_famous_total       IS '名医有效出诊单元(抽数侧写反)';
COMMENT ON COLUMN TR_OUTP_OP.unit_special_effective  IS '特需出诊单元总数(抽数侧写反)';
COMMENT ON COLUMN TR_OUTP_OP.unit_special_total      IS '特需有效出诊单元(抽数侧写反)';
COMMENT ON COLUMN TR_OUTP_OP.unit_known_effective    IS '知名专家出诊单元总数(抽数侧写反)';
COMMENT ON COLUMN TR_OUTP_OP.unit_known_total        IS '知名专家有效出诊单元(抽数侧写反)';
COMMENT ON COLUMN TR_OUTP_OP.unit_a_effective        IS '专家A出诊单元总数(抽数侧写反)';
COMMENT ON COLUMN TR_OUTP_OP.unit_a_total            IS '专家A有效出诊单元(抽数侧写反)';
COMMENT ON COLUMN TR_OUTP_OP.unit_b_effective        IS '专家B出诊单元总数(抽数侧写反)';
COMMENT ON COLUMN TR_OUTP_OP.unit_b_total            IS '专家B有效出诊单元(抽数侧写反)';
COMMENT ON COLUMN TR_OUTP_OP.unit_ordinary_effective IS '普通出诊单元总数(抽数侧写反)';
COMMENT ON COLUMN TR_OUTP_OP.unit_ordinary_total     IS '普通有效出诊单元(抽数侧写反)';

-- 验证: EFFECTIVE 列注释应为"总数", TOTAL 列注释应为"有效"
SELECT column_name, comments FROM user_col_comments
WHERE table_name = 'TR_OUTP_OP' AND column_name LIKE 'UNIT_%' ORDER BY column_name;

-- ============================================================
-- 2026-12-14 候诊排行分析取数列补齐
-- TR_HRAP_OPD_OVERVIEW 增加 WAITING_COUNT_NEW(等候人数, 顶部卡片取 AVG)
-- TR_HRAP_OPD_WAITING_TIME 增加 WAITING_COUNT(科室等候人数, 表格取 AVG, 空默认0)
-- 幂等: 已存在则跳过, 可重复执行
-- ============================================================
DECLARE
    v_cnt NUMBER;
BEGIN
    SELECT COUNT(1) INTO v_cnt FROM user_tab_cols
    WHERE table_name = 'TR_HRAP_OPD_OVERVIEW' AND column_name = 'WAITING_COUNT_NEW';
    IF v_cnt = 0 THEN
        EXECUTE IMMEDIATE 'ALTER TABLE tr_hrap_opd_overview ADD waiting_count_new NUMBER(10) DEFAULT 0';
        EXECUTE IMMEDIATE 'COMMENT ON COLUMN tr_hrap_opd_overview.waiting_count_new IS ''等候人数(跨天取AVG)''';
    END IF;

    SELECT COUNT(1) INTO v_cnt FROM user_tab_cols
    WHERE table_name = 'TR_HRAP_OPD_WAITING_TIME' AND column_name = 'WAITING_COUNT';
    IF v_cnt = 0 THEN
        EXECUTE IMMEDIATE 'ALTER TABLE tr_hrap_opd_waiting_time ADD waiting_count NUMBER(10) DEFAULT 0';
        EXECUTE IMMEDIATE 'COMMENT ON COLUMN tr_hrap_opd_waiting_time.waiting_count IS ''等候人数(跨天取AVG,空默认0)''';
    END IF;
END;
/

-- 验证: 两表应各返回新增的人数列
SELECT table_name, column_name, data_type, data_default, comments
FROM user_col_comments c JOIN user_tab_cols t ON t.table_name = c.table_name AND t.column_name = c.column_name
WHERE c.table_name IN ('TR_HRAP_OPD_OVERVIEW', 'TR_HRAP_OPD_WAITING_TIME')
  AND c.column_name IN ('WAITING_COUNT_NEW', 'WAITING_COUNT');

-- ============================================================
-- 2026-12-14 门诊运行数据统计新增「预约挂号率」取数列
-- 预约挂号率 = SUM(APPT_REG_COUNT) / SUM(TOTAL_REG_COUNT)
-- 幂等: 已存在则跳过, 可重复执行
-- ============================================================
DECLARE
    v_cnt NUMBER;
BEGIN
    SELECT COUNT(1) INTO v_cnt FROM user_tab_cols
    WHERE table_name = 'TR_OUTP_OP' AND column_name = 'APPT_REG_COUNT';
    IF v_cnt = 0 THEN
        EXECUTE IMMEDIATE 'ALTER TABLE TR_OUTP_OP ADD appt_reg_count NUMBER(10) DEFAULT 0';
        EXECUTE IMMEDIATE 'COMMENT ON COLUMN TR_OUTP_OP.appt_reg_count IS ''预约挂号数(预约挂号率分子)''';
    END IF;

    SELECT COUNT(1) INTO v_cnt FROM user_tab_cols
    WHERE table_name = 'TR_OUTP_OP' AND column_name = 'TOTAL_REG_COUNT';
    IF v_cnt = 0 THEN
        EXECUTE IMMEDIATE 'ALTER TABLE TR_OUTP_OP ADD total_reg_count NUMBER(10) DEFAULT 0';
        EXECUTE IMMEDIATE 'COMMENT ON COLUMN TR_OUTP_OP.total_reg_count IS ''总号数(预约挂号率分母)''';
    END IF;
END;
/

-- 验证: 应返回 APPT_REG_COUNT 和 TOTAL_REG_COUNT 两列
SELECT column_name, data_type, data_default, comments
FROM user_col_comments c JOIN user_tab_cols t ON t.table_name = c.table_name AND t.column_name = c.column_name
WHERE c.table_name = 'TR_OUTP_OP' AND c.column_name IN ('APPT_REG_COUNT', 'TOTAL_REG_COUNT');

-- ============================================================
-- 2026-12-15 中间表 TR_OUTP_OP 按 HIS 存储过程 SP_OutpDailyStats_1012 输出列重建
-- 旧结构(含 dept_name / appointment_* / appt_reg_count / total_reg_count / unit)废弃，重建后由存储过程重新抽取
-- 口径说明:
--   1) unit_*_effective = 有效出诊单元(挂号+预约>=15), unit_*_total = 出诊单元总数(语义已纠正, 报表不再互换)
--   2) 预约挂号率 = SUM(appoint_count) / SUM(total_visits)
--   3) 门诊量 = SUM(total_visits) - SUM(return_visits)
--   4) 出诊人次 = COUNT(DISTINCT clinic_name), 六类专家按 category_mark + clinic_name 去重
--   5) self_pay_total / self_settle_count 为全院日粒度(每行重复), 报表按 stat_date 去重后汇总
--   6) 平均等候时长仍由 TR_HRAP_OPD_OVERVIEW / TR_HRAP_OPD_WAITING_TIME 提供
-- ============================================================
DECLARE
    v_cnt NUMBER;
BEGIN
    SELECT COUNT(1) INTO v_cnt FROM user_tab_cols
    WHERE table_name = 'TR_OUTP_OP' AND column_name = 'SCHEDULE_ID';
    IF v_cnt = 0 THEN
        EXECUTE IMMEDIATE 'DROP TABLE TR_OUTP_OP CASCADE CONSTRAINTS';
        EXECUTE IMMEDIATE q'[CREATE TABLE TR_OUTP_OP (
            STAT_DATE               DATE            NOT NULL,   -- 日期
            DEPT_CODE               VARCHAR2(50),               -- 科室编码(visit_dept)
            TOTAL_VISITS            NUMBER(10)      DEFAULT 0,  -- 总号数/总就诊人次(含退号)
            RETURN_VISITS           NUMBER(10)      DEFAULT 0,  -- 退号量
            APPOINT_COUNT           NUMBER(10)      DEFAULT 0,  -- 预约挂号数(预约挂号率分子)
            NO_WINDOW_COUNT         NUMBER(10)      DEFAULT 0,  -- 非窗口挂号数(OPERATOR_NO=9101且未退号)
            SELF_PAY_TOTAL          NUMBER(10)      DEFAULT 0,  -- 自助缴费总数(全院日粒度)
            SELF_SETTLE_COUNT       NUMBER(10)      DEFAULT 0,  -- 自助结算数(全院日粒度)
            SCHEDULE_ID             VARCHAR2(200),              -- 出诊单元(clinic_label|yyyymmdd|time_desc)
            CLINIC_NAME             VARCHAR2(50),               -- 出诊人(DOCTOR_NO, 空取CLINIC_DEPT)
            UNIT_FAMOUS_EFFECTIVE   NUMBER(10)      DEFAULT 0,  -- 有效-名医专家
            UNIT_FAMOUS_TOTAL       NUMBER(10)      DEFAULT 0,  -- 出诊-名医专家
            UNIT_SPECIAL_EFFECTIVE  NUMBER(10)      DEFAULT 0,  -- 有效-特需专家
            UNIT_SPECIAL_TOTAL      NUMBER(10)      DEFAULT 0,  -- 出诊-特需专家
            UNIT_KNOWN_EFFECTIVE    NUMBER(10)      DEFAULT 0,  -- 有效-知名专家
            UNIT_KNOWN_TOTAL        NUMBER(10)      DEFAULT 0,  -- 出诊-知名专家
            UNIT_A_EFFECTIVE        NUMBER(10)      DEFAULT 0,  -- 有效-专家A类
            UNIT_A_TOTAL            NUMBER(10)      DEFAULT 0,  -- 出诊-专家A类
            UNIT_B_EFFECTIVE        NUMBER(10)      DEFAULT 0,  -- 有效-专家B类
            UNIT_B_TOTAL            NUMBER(10)      DEFAULT 0,  -- 出诊-专家B类
            UNIT_ORDINARY_EFFECTIVE NUMBER(10)      DEFAULT 0,  -- 有效-普通门诊
            UNIT_ORDINARY_TOTAL     NUMBER(10)      DEFAULT 0,  -- 出诊-普通门诊
            FAMOUS_EXPERT           NUMBER(10)      DEFAULT 0,  -- 名医专家单元标记(报表出诊人次改按CLINIC_NAME去重)
            SPECIAL_EXPERT          NUMBER(10)      DEFAULT 0,  -- 特需专家单元标记
            KNOWN_EXPERT            NUMBER(10)      DEFAULT 0,  -- 知名专家单元标记
            EXPERT_A                NUMBER(10)      DEFAULT 0,  -- 专家A类单元标记
            EXPERT_B                NUMBER(10)      DEFAULT 0,  -- 专家B类单元标记
            ORDINARY                NUMBER(10)      DEFAULT 0,  -- 普通门诊单元标记
            CATEGORY_MARK           VARCHAR2(20),               -- 专家类别(名医专家/特需专家/知名专家/专家A类/专家B类/普通门诊)
            CREATE_TIME             DATE            DEFAULT SYSDATE,
            UPDATE_TIME             DATE            DEFAULT SYSDATE
        )]';
        EXECUTE IMMEDIATE 'CREATE INDEX IDX_TR_OUTP_OP_DATE ON TR_OUTP_OP(STAT_DATE)';
        EXECUTE IMMEDIATE 'CREATE INDEX IDX_TR_OUTP_OP_DEPT ON TR_OUTP_OP(DEPT_CODE)';
        EXECUTE IMMEDIATE 'CREATE INDEX IDX_TR_OUTP_OP_SCHED ON TR_OUTP_OP(STAT_DATE, SCHEDULE_ID)';
        EXECUTE IMMEDIATE 'COMMENT ON TABLE TR_OUTP_OP IS ''门诊运行源表(SP_OutpDailyStats_1012每日抽取)''';
        EXECUTE IMMEDIATE 'COMMENT ON COLUMN TR_OUTP_OP.APPOINT_COUNT IS ''预约挂号数(预约挂号率分子)''';
        EXECUTE IMMEDIATE 'COMMENT ON COLUMN TR_OUTP_OP.TOTAL_VISITS IS ''总号数/总就诊人次(含退号, 预约挂号率分母)''';
        EXECUTE IMMEDIATE 'COMMENT ON COLUMN TR_OUTP_OP.CLINIC_NAME IS ''出诊人(DOCTOR_NO, 空取CLINIC_DEPT; 出诊人次按此列去重)''';
        EXECUTE IMMEDIATE 'COMMENT ON COLUMN TR_OUTP_OP.UNIT_FAMOUS_EFFECTIVE IS ''有效-名医专家(>=15人)''';
        EXECUTE IMMEDIATE 'COMMENT ON COLUMN TR_OUTP_OP.UNIT_FAMOUS_TOTAL IS ''出诊-名医专家总数''';
        EXECUTE IMMEDIATE 'COMMENT ON COLUMN TR_OUTP_OP.SELF_PAY_TOTAL IS ''自助缴费总数(全院日粒度, 每行重复, 报表按日去重)''';
        EXECUTE IMMEDIATE 'COMMENT ON COLUMN TR_OUTP_OP.SELF_SETTLE_COUNT IS ''自助结算数(全院日粒度, 每行重复, 报表按日去重)''';
    END IF;
END;
/

-- 验证: 应包含 SCHEDULE_ID / CLINIC_NAME / CATEGORY_MARK / APPOINT_COUNT, 无旧列 UNIT / DEPT_NAME / APPT_REG_COUNT
SELECT column_name, data_type, comments
FROM user_col_comments c JOIN user_tab_cols t ON t.table_name = c.table_name AND t.column_name = c.column_name
WHERE c.table_name = 'TR_OUTP_OP' ORDER BY t.column_id;
