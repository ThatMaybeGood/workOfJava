-- ============================================================
-- 门诊运行数据统计（最新基线结构 2026-12-15）
-- 1. TR_OUTP_OP 门诊运行源表：对齐 HIS 存储过程 SP_OutpDailyStats_1012 输出列，按日先删后插
-- 2. TR_HRAP_OPD_OVERVIEW / TR_HRAP_OPD_WAITING_TIME：候诊时长与等候人数源表
-- ============================================================

-- 1. 门诊运行源表
CREATE TABLE TR_OUTP_OP (
    stat_date               DATE            NOT NULL,   -- 日期
    dept_code               VARCHAR2(50),               -- 科室编码(visit_dept)
    total_visits            NUMBER(10)      DEFAULT 0,  -- 总号数/总就诊人次(含退号, 预约挂号率分母)
    return_visits           NUMBER(10)      DEFAULT 0,  -- 退号量
    appoint_count           NUMBER(10)      DEFAULT 0,  -- 预约挂号数(预约挂号率分子)
    no_window_count         NUMBER(10)      DEFAULT 0,  -- 非窗口挂号数(OPERATOR_NO=9101且未退号)
    self_pay_total          NUMBER(10)      DEFAULT 0,  -- 自助缴费总数(全院日粒度, 每行重复, 报表按日去重)
    self_settle_count       NUMBER(10)      DEFAULT 0,  -- 自助结算数(全院日粒度, 每行重复, 报表按日去重)
    schedule_id             VARCHAR2(200),              -- 出诊单元(clinic_label|yyyymmdd|time_desc)
    clinic_name             VARCHAR2(50),               -- 出诊人(DOCTOR_NO, 空取CLINIC_DEPT; 出诊人次按此列去重)
    unit_famous_effective   NUMBER(10)      DEFAULT 0,  -- 有效-名医专家(>=15人)
    unit_famous_total       NUMBER(10)      DEFAULT 0,  -- 出诊-名医专家总数
    unit_special_effective  NUMBER(10)      DEFAULT 0,  -- 有效-特需专家(>=15人)
    unit_special_total      NUMBER(10)      DEFAULT 0,  -- 出诊-特需专家总数
    unit_known_effective    NUMBER(10)      DEFAULT 0,  -- 有效-知名专家(>=15人)
    unit_known_total        NUMBER(10)      DEFAULT 0,  -- 出诊-知名专家总数
    unit_a_effective        NUMBER(10)      DEFAULT 0,  -- 有效-专家A类(>=15人)
    unit_a_total            NUMBER(10)      DEFAULT 0,  -- 出诊-专家A类总数
    unit_b_effective        NUMBER(10)      DEFAULT 0,  -- 有效-专家B类(>=15人)
    unit_b_total            NUMBER(10)      DEFAULT 0,  -- 出诊-专家B类总数
    unit_ordinary_effective NUMBER(10)      DEFAULT 0,  -- 有效-普通门诊(>=15人)
    unit_ordinary_total     NUMBER(10)      DEFAULT 0,  -- 出诊-普通门诊总数
    famous_expert           NUMBER(10)      DEFAULT 0,  -- 名医专家单元标记
    special_expert          NUMBER(10)      DEFAULT 0,  -- 特需专家单元标记
    known_expert            NUMBER(10)      DEFAULT 0,  -- 知名专家单元标记
    expert_a                NUMBER(10)      DEFAULT 0,  -- 专家A类单元标记
    expert_b                NUMBER(10)      DEFAULT 0,  -- 专家B类单元标记
    ordinary                NUMBER(10)      DEFAULT 0,  -- 普通门诊单元标记
    category_mark           VARCHAR2(20),               -- 专家类别(名医专家/特需专家/知名专家/专家A类/专家B类/普通门诊)
    create_time             DATE            DEFAULT SYSDATE,
    update_time             DATE            DEFAULT SYSDATE
);
CREATE INDEX idx_tr_outp_op_date ON TR_OUTP_OP(stat_date);
CREATE INDEX idx_tr_outp_op_dept ON TR_OUTP_OP(dept_code);
CREATE INDEX idx_tr_outp_op_sched ON TR_OUTP_OP(stat_date, schedule_id);

COMMENT ON TABLE TR_OUTP_OP IS '门诊运行源表(SP_OutpDailyStats_1012每日抽取)';

-- 2. 门诊候诊概览源表(每日一条)
CREATE TABLE TR_HRAP_OPD_OVERVIEW (
    stat_date            DATE           NOT NULL,       -- 统计日期
    avg_waiting_time_new NUMBER(10,2)   DEFAULT 0,      -- 平均等候时长
    waiting_count_new    NUMBER(10)     DEFAULT 0       -- 等候人数
);

COMMENT ON TABLE TR_HRAP_OPD_OVERVIEW IS '门诊候诊概览源表(每日一条)';

-- 3. 门诊候诊时长源表(按科室)
CREATE TABLE TR_HRAP_OPD_WAITING_TIME (
    stat_date    DATE           NOT NULL,               -- 统计日期
    dept_code    VARCHAR2(50),                          -- 科室编码
    dept_name    VARCHAR2(100),                         -- 科室名称
    waiting_time NUMBER(10,2)   DEFAULT 0,              -- 等候时长
    waiting_count NUMBER(10)    DEFAULT 0               -- 等候人数
);
CREATE INDEX idx_tr_hrap_wait_date_dept ON TR_HRAP_OPD_WAITING_TIME(stat_date, dept_code);

COMMENT ON TABLE TR_HRAP_OPD_WAITING_TIME IS '门诊候诊时长源表(按科室)';
