-- ============================================================
-- 27_门诊诊断分析
-- 报表直读中间表 TR_OUTP_DIAG_DTL(诊断明细级, 数据由抽数侧按STAT_DATE先删后插)
-- 粒度: 一条诊断记录一行; 报表按 DIAG_TYPE / DIAG_NAME 汇总诊断人次
-- ============================================================

-- 1. 建表(幂等)
DECLARE
  n NUMBER;
BEGIN
  SELECT COUNT(1) INTO n FROM user_tables WHERE table_name = 'TR_OUTP_DIAG_DTL';
  IF n = 0 THEN
    EXECUTE IMMEDIATE q'[CREATE TABLE TR_OUTP_DIAG_DTL (
      STAT_DATE    DATE           NOT NULL, -- 统计日期(就诊日期, 截断到日)
      DIAG_ID      VARCHAR2(50)   NOT NULL, -- 诊断记录ID(源表诊断主键或唯一流水)
      ORDER_ID     VARCHAR2(50),            -- 挂号单ID
      VISIT_NO     VARCHAR2(50),            -- 就诊流水号(用于去重就诊人数, 可空)
      DEPT_CODE    VARCHAR2(50),            -- 科室代码
      DEPT_NAME    VARCHAR2(100),           -- 科室名称
      DOCTOR_CODE  VARCHAR2(50),            -- 医生工号
      DOCTOR_NAME  VARCHAR2(100),           -- 医生姓名
      DIAG_TYPE    VARCHAR2(50),            -- 诊断类型(如 初步诊断/确定诊断/中医诊断/西医诊断)
      DIAG_CODE    VARCHAR2(50),            -- 诊断编码(ICD-10等)
      DIAG_NAME    VARCHAR2(200)  NOT NULL, -- 诊断名称
      IS_MAIN_DIAG VARCHAR2(2),             -- 是否主诊断(1=是, 0=否, 可空)
      CREATE_TIME  DATE           DEFAULT SYSDATE, -- 创建时间
      UPDATE_TIME  DATE           DEFAULT SYSDATE, -- 更新时间
      CONSTRAINT PK_TR_OUTP_DIAG_DTL PRIMARY KEY (STAT_DATE, DIAG_ID)
    )]';
  END IF;
END;
/

-- 2. 索引(幂等)
DECLARE
  n NUMBER;
BEGIN
  SELECT COUNT(1) INTO n FROM user_indexes WHERE index_name = 'IDX_TR_OUTP_DIAG_TYPE';
  IF n = 0 THEN
    EXECUTE IMMEDIATE 'CREATE INDEX IDX_TR_OUTP_DIAG_TYPE ON TR_OUTP_DIAG_DTL(STAT_DATE, DIAG_TYPE)';
  END IF;
  SELECT COUNT(1) INTO n FROM user_indexes WHERE index_name = 'IDX_TR_OUTP_DIAG_DEPT';
  IF n = 0 THEN
    EXECUTE IMMEDIATE 'CREATE INDEX IDX_TR_OUTP_DIAG_DEPT ON TR_OUTP_DIAG_DTL(STAT_DATE, DEPT_CODE)';
  END IF;
END;
/

-- 3. 表与字段注释(可重复执行)
COMMENT ON TABLE TR_OUTP_DIAG_DTL IS '门诊诊断分析-诊断明细中间表(按STAT_DATE每日抽取)';
COMMENT ON COLUMN TR_OUTP_DIAG_DTL.STAT_DATE IS '统计日期(就诊日期,截断到日)';
COMMENT ON COLUMN TR_OUTP_DIAG_DTL.DIAG_ID IS '诊断记录ID(源表诊断主键或唯一流水)';
COMMENT ON COLUMN TR_OUTP_DIAG_DTL.ORDER_ID IS '挂号单ID';
COMMENT ON COLUMN TR_OUTP_DIAG_DTL.VISIT_NO IS '就诊流水号(用于去重就诊人数,可空)';
COMMENT ON COLUMN TR_OUTP_DIAG_DTL.DEPT_CODE IS '科室代码';
COMMENT ON COLUMN TR_OUTP_DIAG_DTL.DEPT_NAME IS '科室名称';
COMMENT ON COLUMN TR_OUTP_DIAG_DTL.DOCTOR_CODE IS '医生工号';
COMMENT ON COLUMN TR_OUTP_DIAG_DTL.DOCTOR_NAME IS '医生姓名';
COMMENT ON COLUMN TR_OUTP_DIAG_DTL.DIAG_TYPE IS '诊断类型(如 初步诊断/确定诊断/中医诊断/西医诊断)';
COMMENT ON COLUMN TR_OUTP_DIAG_DTL.DIAG_CODE IS '诊断编码(ICD-10等)';
COMMENT ON COLUMN TR_OUTP_DIAG_DTL.DIAG_NAME IS '诊断名称';
COMMENT ON COLUMN TR_OUTP_DIAG_DTL.IS_MAIN_DIAG IS '是否主诊断(1=是,0=否,可空)';
COMMENT ON COLUMN TR_OUTP_DIAG_DTL.CREATE_TIME IS '创建时间';
COMMENT ON COLUMN TR_OUTP_DIAG_DTL.UPDATE_TIME IS '更新时间';

-- ============================================================
-- 4. 抽数参考(按就诊日先删后插; 若从HIS US7ASCII库抽中文列需RAWTOHEX传回解码GBK)
-- ============================================================
-- DELETE FROM TR_OUTP_DIAG_DTL WHERE STAT_DATE = DATE '2026-12-14';
-- INSERT INTO TR_OUTP_DIAG_DTL (
--     STAT_DATE, DIAG_ID, ORDER_ID, VISIT_NO, DEPT_CODE, DEPT_NAME,
--     DOCTOR_CODE, DOCTOR_NAME, DIAG_TYPE, DIAG_CODE, DIAG_NAME, IS_MAIN_DIAG
-- )
-- SELECT TRUNC(d.visit_date),
--        d.diag_id,
--        d.order_id,
--        d.visit_no,
--        d.dept_code,
--        d.dept_name,
--        d.doctor_code,
--        d.doctor_name,
--        d.diag_type,   -- 诊断类型(源表无类型列时可用常量, 如 '门诊诊断')
--        d.diag_code,
--        d.diag_name,
--        d.is_main_diag
-- FROM 诊断源表 d
-- WHERE d.visit_date >= DATE '2026-12-14'
--   AND d.visit_date <  DATE '2026-12-14' + 1;
-- COMMIT;

-- 5. 验证
SELECT column_name, data_type, nullable, comments
FROM user_col_comments c JOIN user_tab_cols t ON t.table_name = c.table_name AND t.column_name = c.column_name
WHERE c.table_name = 'TR_OUTP_DIAG_DTL'
ORDER BY t.column_id;

-- ============================================================
-- 2026-12-14 版本块：改为默认数据源(master)直查 poweretl_ods.bi_diagnose，不再新建中间表
-- ============================================================
-- 1) 上方 TR_OUTP_DIAG_DTL 建表步骤已废弃，未执行过可直接跳过；若已建表且确认无其他用途可手动清理：
-- DROP TABLE TR_OUTP_DIAG_DTL;
-- 2) 若默认数据源账号(powerihsp)查询提示表或视图不存在(ORA-00942)，需由DBA授权：
-- GRANT SELECT ON poweretl_ods.bi_diagnose TO powerihsp;

-- 3) 验证：字段结构与门诊诊断汇总抽样(近7天)
SELECT column_name, data_type FROM all_tab_cols
WHERE owner = 'POWERETL_ODS' AND table_name = 'BI_DIAGNOSE'
ORDER BY column_id;

SELECT stat_date, diag_name, diag_count FROM (
  SELECT TO_CHAR(trade_date, 'YYYY-MM-DD') AS stat_date,
         diag_name,
         SUM(NVL(diag_total, 0)) AS diag_count
  FROM poweretl_ods.bi_diagnose
  WHERE trade_date >= TRUNC(SYSDATE) - 6
    AND trade_date <  TRUNC(SYSDATE) + 1
  GROUP BY trade_date, diag_name
  ORDER BY trade_date DESC, diag_count DESC
) WHERE ROWNUM <= 20;
