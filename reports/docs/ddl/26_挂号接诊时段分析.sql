-- ============================================================
-- 26_挂号接诊时段分析
-- 报表直读中间表 TR_OUTP_REG_RECEPT_DTL(订单明细级, 数据由抽数侧按STAT_DATE先删后插)
-- 粒度: 一笔有效挂号订单一行; 挂号/接诊/结束时间原样落库, 时段切分由报表SQL完成
-- ============================================================

-- 1. 建表(幂等)
DECLARE
  n NUMBER;
BEGIN
  SELECT COUNT(1) INTO n FROM user_tables WHERE table_name = 'TR_OUTP_REG_RECEPT_DTL';
  IF n = 0 THEN
    EXECUTE IMMEDIATE q'[CREATE TABLE TR_OUTP_REG_RECEPT_DTL (
      STAT_DATE     DATE           NOT NULL, -- 统计日期(就诊日期out_date, 截断到日)
      ORDER_ID      VARCHAR2(50)   NOT NULL, -- 挂号单ID(源表order_id)
      DEPT_CODE     VARCHAR2(50),            -- 科室代码
      DEPT_NAME     VARCHAR2(100),           -- 科室名称
      DOCTOR_CODE   VARCHAR2(50),            -- 医生工号
      DOCTOR_NAME   VARCHAR2(100),           -- 医生姓名
      REG_TIME      DATE           NOT NULL, -- 挂号时间(源表create_time)
      RECEPT_TIME   DATE,                    -- 接诊时间(源表reception_time, 未接诊为NULL)
      FINISH_TIME   DATE,                    -- 结束接诊时间(NVL(reply_date, valid_time), 未结束为NULL)
      ORDER_STATUS  VARCHAR2(10),            -- 订单状态(源表原值)
      CREATE_TIME   DATE           DEFAULT SYSDATE, -- 创建时间
      UPDATE_TIME   DATE           DEFAULT SYSDATE, -- 更新时间
      CONSTRAINT PK_TR_OUTP_REG_RECEPT PRIMARY KEY (STAT_DATE, ORDER_ID)
    )]';
  END IF;
END;
/

-- 2. 索引(幂等)
DECLARE
  n NUMBER;
BEGIN
  SELECT COUNT(1) INTO n FROM user_indexes WHERE index_name = 'IDX_TR_OUTP_REG_RECEPT_DEPT';
  IF n = 0 THEN
    EXECUTE IMMEDIATE 'CREATE INDEX IDX_TR_OUTP_REG_RECEPT_DEPT ON TR_OUTP_REG_RECEPT_DTL(STAT_DATE, DEPT_CODE)';
  END IF;
  SELECT COUNT(1) INTO n FROM user_indexes WHERE index_name = 'IDX_TR_OUTP_REG_RECEPT_DOC';
  IF n = 0 THEN
    EXECUTE IMMEDIATE 'CREATE INDEX IDX_TR_OUTP_REG_RECEPT_DOC ON TR_OUTP_REG_RECEPT_DTL(STAT_DATE, DOCTOR_CODE)';
  END IF;
END;
/

-- 3. 表与字段注释(可重复执行)
COMMENT ON TABLE TR_OUTP_REG_RECEPT_DTL IS '挂号接诊时段分析-订单明细中间表(按STAT_DATE每日抽取)';
COMMENT ON COLUMN TR_OUTP_REG_RECEPT_DTL.STAT_DATE IS '统计日期(就诊日期out_date,截断到日)';
COMMENT ON COLUMN TR_OUTP_REG_RECEPT_DTL.ORDER_ID IS '挂号单ID(源表order_id)';
COMMENT ON COLUMN TR_OUTP_REG_RECEPT_DTL.DEPT_CODE IS '科室代码';
COMMENT ON COLUMN TR_OUTP_REG_RECEPT_DTL.DEPT_NAME IS '科室名称';
COMMENT ON COLUMN TR_OUTP_REG_RECEPT_DTL.DOCTOR_CODE IS '医生工号';
COMMENT ON COLUMN TR_OUTP_REG_RECEPT_DTL.DOCTOR_NAME IS '医生姓名';
COMMENT ON COLUMN TR_OUTP_REG_RECEPT_DTL.REG_TIME IS '挂号时间(源表create_time)';
COMMENT ON COLUMN TR_OUTP_REG_RECEPT_DTL.RECEPT_TIME IS '接诊时间(源表reception_time,未接诊为NULL)';
COMMENT ON COLUMN TR_OUTP_REG_RECEPT_DTL.FINISH_TIME IS '结束接诊时间(NVL(reply_date,valid_time),未结束为NULL)';
COMMENT ON COLUMN TR_OUTP_REG_RECEPT_DTL.ORDER_STATUS IS '订单状态(源表原值)';
COMMENT ON COLUMN TR_OUTP_REG_RECEPT_DTL.CREATE_TIME IS '创建时间';
COMMENT ON COLUMN TR_OUTP_REG_RECEPT_DTL.UPDATE_TIME IS '更新时间';

-- ============================================================
-- 4. 抽数参考(仅需抽有效挂号单, 退号/取消单不要入库; 按就诊日先删后插)
-- ============================================================
-- DELETE FROM TR_OUTP_REG_RECEPT_DTL WHERE STAT_DATE = DATE '2026-12-14';
-- INSERT INTO TR_OUTP_REG_RECEPT_DTL (
--     STAT_DATE, ORDER_ID, DEPT_CODE, DEPT_NAME, DOCTOR_CODE, DOCTOR_NAME,
--     REG_TIME, RECEPT_TIME, FINISH_TIME, ORDER_STATUS
-- )
-- SELECT TRUNC(ro.out_date),
--        ro.order_id,
--        ro.dept_code,
--        ro.dept_name,
--        ro.doctor_code,
--        ro.doctor_name,
--        ro.create_time,
--        ro.reception_time,
--        NVL(ro.reply_date, ro.valid_time),
--        ro.order_status
-- FROM powerihsp_register_order ro
-- WHERE ro.out_date >= DATE '2026-12-14'
--   AND ro.out_date <  DATE '2026-12-14' + 1
--   AND ro.create_time IS NOT NULL;
-- COMMIT;

-- 5. 验证
SELECT table_name, column_name, data_type, nullable, comments
FROM user_col_comments c JOIN user_tab_cols t ON t.table_name = c.table_name AND t.column_name = c.column_name
WHERE c.table_name = 'TR_OUTP_REG_RECEPT_DTL'
ORDER BY t.column_id;

-- ============================================================
-- 2026-12-15 对齐实际表结构(主键 VISIT_NO, 患者信息, RETURNED_DATE退号过滤)
-- 报表SQL统一按 RETURNED_DATE IS NULL 过滤有效挂号单(退号单不计入挂号/接诊及趋势)
-- 已按新结构建表则自动跳过; 旧结构空表可补齐列并切换主键
-- ============================================================
DECLARE
  v_cnt NUMBER;
BEGIN
  SELECT COUNT(1) INTO v_cnt FROM user_tables WHERE table_name = 'TR_OUTP_REG_RECEPT_DTL';
  IF v_cnt > 0 THEN
    SELECT COUNT(1) INTO v_cnt FROM user_tab_cols WHERE table_name = 'TR_OUTP_REG_RECEPT_DTL' AND column_name = 'VISIT_NO';
    IF v_cnt = 0 THEN
      EXECUTE IMMEDIATE 'ALTER TABLE TR_OUTP_REG_RECEPT_DTL ADD (VISIT_NO NUMBER(10), PATIENT_ID VARCHAR2(50), PATIENT_NAME VARCHAR2(50), RETURNED_DATE DATE)';
    END IF;

    SELECT COUNT(1) INTO v_cnt FROM user_tab_cols WHERE table_name = 'TR_OUTP_REG_RECEPT_DTL' AND column_name = 'ORDER_STATUS';
    IF v_cnt > 0 THEN
      EXECUTE IMMEDIATE 'ALTER TABLE TR_OUTP_REG_RECEPT_DTL DROP COLUMN ORDER_STATUS';
    END IF;

    SELECT COUNT(1) INTO v_cnt FROM user_tab_cols WHERE table_name = 'TR_OUTP_REG_RECEPT_DTL' AND column_name = 'ORDER_ID';
    IF v_cnt > 0 THEN
      SELECT COUNT(1) INTO v_cnt FROM user_cons_columns WHERE table_name = 'TR_OUTP_REG_RECEPT_DTL' AND constraint_name = 'PK_TR_OUTP_REG_RECEPT';
      IF v_cnt > 0 THEN
        EXECUTE IMMEDIATE 'ALTER TABLE TR_OUTP_REG_RECEPT_DTL DROP CONSTRAINT PK_TR_OUTP_REG_RECEPT';
      END IF;
      EXECUTE IMMEDIATE 'ALTER TABLE TR_OUTP_REG_RECEPT_DTL DROP COLUMN ORDER_ID';
      EXECUTE IMMEDIATE 'DELETE FROM TR_OUTP_REG_RECEPT_DTL WHERE VISIT_NO IS NULL';
      EXECUTE IMMEDIATE 'ALTER TABLE TR_OUTP_REG_RECEPT_DTL MODIFY (VISIT_NO NOT NULL)';
      EXECUTE IMMEDIATE 'ALTER TABLE TR_OUTP_REG_RECEPT_DTL ADD CONSTRAINT PK_TR_OUTP_REG_RECEPT PRIMARY KEY (STAT_DATE, VISIT_NO)';
    END IF;
  END IF;
END;
/

COMMENT ON COLUMN TR_OUTP_REG_RECEPT_DTL.VISIT_NO IS '就诊序号';
COMMENT ON COLUMN TR_OUTP_REG_RECEPT_DTL.PATIENT_ID IS '病人id';
COMMENT ON COLUMN TR_OUTP_REG_RECEPT_DTL.PATIENT_NAME IS '病人姓名';
COMMENT ON COLUMN TR_OUTP_REG_RECEPT_DTL.RETURNED_DATE IS '退号时间(非空视为退号,报表不计入)';

-- 抽数参考(新结构, 源表就诊序号/退号时间字段按抽数侧映射):
-- DELETE FROM TR_OUTP_REG_RECEPT_DTL WHERE STAT_DATE = DATE '2026-12-15';
-- INSERT INTO TR_OUTP_REG_RECEPT_DTL (
--     STAT_DATE, VISIT_NO, PATIENT_ID, PATIENT_NAME, DEPT_CODE, DEPT_NAME,
--     DOCTOR_CODE, DOCTOR_NAME, REG_TIME, RETURNED_DATE, RECEPT_TIME, FINISH_TIME
-- )
-- SELECT TRUNC(ro.out_date), ro.visit_no, ro.patient_id, ro.patient_name,
--        ro.dept_code, ro.dept_name, ro.doctor_code, ro.doctor_name,
--        ro.create_time, ro.returned_date, ro.reception_time, NVL(ro.reply_date, ro.valid_time)
-- FROM powerihsp_register_order ro
-- WHERE ro.out_date >= DATE '2026-12-15'
--   AND ro.out_date <  DATE '2026-12-15' + 1
--   AND ro.create_time IS NOT NULL;

-- 验证: 应包含 VISIT_NO / PATIENT_ID / PATIENT_NAME / RETURNED_DATE, 无 ORDER_ID / ORDER_STATUS
SELECT column_name, data_type, nullable FROM user_tab_cols
WHERE table_name = 'TR_OUTP_REG_RECEPT_DTL' ORDER BY column_id;
