-- ============================================================
-- 爽约退号分析
-- 报表直读中间表 TR_OUTP_NO_SHOW_REFUND_DAY; 数据由HIS存储过程 sp_Outpatient_stats_1016 抽取(ETL按STAT_DATE范围先删后插)
-- DEPT_CODE='#' 为无科室爽约兜底行(clinic_index匹配不上/CLINIC_DEPT为空), 报表读回转NULL: 只进合计不进科室表
-- ============================================================

-- 1. 建表(幂等)
DECLARE
  n NUMBER;
BEGIN
  SELECT COUNT(1) INTO n FROM user_tables WHERE table_name = 'TR_OUTP_NO_SHOW_REFUND_DAY';
  IF n = 0 THEN
    EXECUTE IMMEDIATE q'[CREATE TABLE TR_OUTP_NO_SHOW_REFUND_DAY (
      STAT_DATE            DATE            NOT NULL, -- 统计日期(就诊日)
      DEPT_CODE            VARCHAR2(100)   DEFAULT '#' NOT NULL, -- 科室代码(=HIS VISIT_DEPT值, 同TR_DEPT_DICT.DEPT_CODE; '#'为无科室兜底行)
      DEPT_NAME            VARCHAR2(200), -- 科室名称(SP关联comm.dept_dict补入; '#'行NULL)
      TOTAL_GUAHAO         NUMBER(10)      DEFAULT 0 NOT NULL, -- 总挂号量(分母)
      TUI_HAO_SHU          NUMBER(10)      DEFAULT 0 NOT NULL, -- 退号数
      TUI_HAO_ZI_ZHU_JI    NUMBER(10)      DEFAULT 0 NOT NULL, -- 退号-自助机
      TUI_HAO_CHUANG_KOU   NUMBER(10)      DEFAULT 0 NOT NULL, -- 退号-窗口
      TUI_HAO_CHONG_QING   NUMBER(10)      DEFAULT 0 NOT NULL, -- 退号-重庆
      TUI_HAO_SI_CHUAN     NUMBER(10)      DEFAULT 0 NOT NULL, -- 退号-四川
      TUI_HAO_GUI_ZHOU     NUMBER(10)      DEFAULT 0 NOT NULL, -- 退号-贵州
      TUI_HAO_YUN_NAN      NUMBER(10)      DEFAULT 0 NOT NULL, -- 退号-云南
      TUI_HAO_QI_TA        NUMBER(10)      DEFAULT 0 NOT NULL, -- 退号-其他
      TUI_HAO_AGE_0_14     NUMBER(10)      DEFAULT 0 NOT NULL, -- 退号-0至14岁
      TUI_HAO_AGE_15_19    NUMBER(10)      DEFAULT 0 NOT NULL, -- 退号-15至19岁
      TUI_HAO_AGE_20_29    NUMBER(10)      DEFAULT 0 NOT NULL, -- 退号-20至29岁
      TUI_HAO_AGE_30_39    NUMBER(10)      DEFAULT 0 NOT NULL, -- 退号-30至39岁
      TUI_HAO_AGE_40_49    NUMBER(10)      DEFAULT 0 NOT NULL, -- 退号-40至49岁
      TUI_HAO_AGE_50_59    NUMBER(10)      DEFAULT 0 NOT NULL, -- 退号-50至59岁
      TUI_HAO_AGE_60_69    NUMBER(10)      DEFAULT 0 NOT NULL, -- 退号-60至69岁
      TUI_HAO_AGE_70_79    NUMBER(10)      DEFAULT 0 NOT NULL, -- 退号-70至79岁
      TUI_HAO_AGE_80_89    NUMBER(10)      DEFAULT 0 NOT NULL, -- 退号-80至89岁
      TUI_HAO_AGE_90_UP    NUMBER(10)      DEFAULT 0 NOT NULL, -- 退号-90岁及以上
      SHUANG_YUE_SHU       NUMBER(10)      DEFAULT 0 NOT NULL, -- 爽约数
      SHUANG_YUE_CHONG_QING NUMBER(10)     DEFAULT 0 NOT NULL, -- 爽约-重庆
      SHUANG_YUE_SI_CHUAN  NUMBER(10)      DEFAULT 0 NOT NULL, -- 爽约-四川
      SHUANG_YUE_GUI_ZHOU  NUMBER(10)      DEFAULT 0 NOT NULL, -- 爽约-贵州
      SHUANG_YUE_YUN_NAN   NUMBER(10)      DEFAULT 0 NOT NULL, -- 爽约-云南
      SHUANG_YUE_QI_TA     NUMBER(10)      DEFAULT 0 NOT NULL, -- 爽约-其他
      SHUANG_YUE_AGE_0_14  NUMBER(10)      DEFAULT 0 NOT NULL, -- 爽约-0至14岁
      SHUANG_YUE_AGE_15_19 NUMBER(10)      DEFAULT 0 NOT NULL, -- 爽约-15至19岁
      SHUANG_YUE_AGE_20_29 NUMBER(10)      DEFAULT 0 NOT NULL, -- 爽约-20至29岁
      SHUANG_YUE_AGE_30_39 NUMBER(10)      DEFAULT 0 NOT NULL, -- 爽约-30至39岁
      SHUANG_YUE_AGE_40_49 NUMBER(10)      DEFAULT 0 NOT NULL, -- 爽约-40至49岁
      SHUANG_YUE_AGE_50_59 NUMBER(10)      DEFAULT 0 NOT NULL, -- 爽约-50至59岁
      SHUANG_YUE_AGE_60_69 NUMBER(10)      DEFAULT 0 NOT NULL, -- 爽约-60至69岁
      SHUANG_YUE_AGE_70_79 NUMBER(10)      DEFAULT 0 NOT NULL, -- 爽约-70至79岁
      SHUANG_YUE_AGE_80_89 NUMBER(10)      DEFAULT 0 NOT NULL, -- 爽约-80至89岁
      SHUANG_YUE_AGE_90_UP NUMBER(10)      DEFAULT 0 NOT NULL, -- 爽约-90岁及以上
      LOAD_TIME            DATE, -- 抽取时间
      CONSTRAINT PK_TR_OUTP_NO_SHOW_DAY PRIMARY KEY (STAT_DATE, DEPT_CODE)
    )]';
  END IF;
END;
/

-- 2. 表与字段注释(可重复执行)
COMMENT ON TABLE TR_OUTP_NO_SHOW_REFUND_DAY IS '爽约退号日汇总中间表(HIS存储过程sp_Outpatient_stats_1016每日抽取, 报表07爽约退号分析直读)';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.STAT_DATE IS '统计日期(就诊日)';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.DEPT_CODE IS '科室代码(=HIS VISIT_DEPT值, 同TR_DEPT_DICT.DEPT_CODE; #为无科室兜底行)';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.DEPT_NAME IS '科室名称(SP关联comm.dept_dict补入; #行NULL)';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.TOTAL_GUAHAO IS '总挂号量(所有率的分母)';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.TUI_HAO_SHU IS '退号数(按就诊日归期)';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.TUI_HAO_ZI_ZHU_JI IS '退号-自助机渠道';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.TUI_HAO_CHUANG_KOU IS '退号-窗口渠道';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.TUI_HAO_CHONG_QING IS '退号-重庆(身份证50/5122)';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.TUI_HAO_SI_CHUAN IS '退号-四川(身份证51非5122)';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.TUI_HAO_GUI_ZHOU IS '退号-贵州(身份证52)';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.TUI_HAO_YUN_NAN IS '退号-云南(身份证53)';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.TUI_HAO_QI_TA IS '退号-其他属地(含无身份证)';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.TUI_HAO_AGE_0_14 IS '退号-0至14岁';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.TUI_HAO_AGE_15_19 IS '退号-15至19岁';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.TUI_HAO_AGE_20_29 IS '退号-20至29岁';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.TUI_HAO_AGE_30_39 IS '退号-30至39岁';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.TUI_HAO_AGE_40_49 IS '退号-40至49岁';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.TUI_HAO_AGE_50_59 IS '退号-50至59岁';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.TUI_HAO_AGE_60_69 IS '退号-60至69岁';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.TUI_HAO_AGE_70_79 IS '退号-70至79岁';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.TUI_HAO_AGE_80_89 IS '退号-80至89岁';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.TUI_HAO_AGE_90_UP IS '退号-90岁及以上';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.SHUANG_YUE_SHU IS '爽约数(情况一预约未到诊+情况二挂号未就诊, 各自按身份证去重)';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.SHUANG_YUE_CHONG_QING IS '爽约-重庆(身份证50/5122)';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.SHUANG_YUE_SI_CHUAN IS '爽约-四川(身份证51非5122)';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.SHUANG_YUE_GUI_ZHOU IS '爽约-贵州(身份证52)';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.SHUANG_YUE_YUN_NAN IS '爽约-云南(身份证53)';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.SHUANG_YUE_QI_TA IS '爽约-其他属地(含无身份证)';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.SHUANG_YUE_AGE_0_14 IS '爽约-0至14岁';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.SHUANG_YUE_AGE_15_19 IS '爽约-15至19岁';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.SHUANG_YUE_AGE_20_29 IS '爽约-20至29岁';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.SHUANG_YUE_AGE_30_39 IS '爽约-30至39岁';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.SHUANG_YUE_AGE_40_49 IS '爽约-40至49岁';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.SHUANG_YUE_AGE_50_59 IS '爽约-50至59岁';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.SHUANG_YUE_AGE_60_69 IS '爽约-60至69岁';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.SHUANG_YUE_AGE_70_79 IS '爽约-70至79岁';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.SHUANG_YUE_AGE_80_89 IS '爽约-80至89岁';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.SHUANG_YUE_AGE_90_UP IS '爽约-90岁及以上';
COMMENT ON COLUMN TR_OUTP_NO_SHOW_REFUND_DAY.LOAD_TIME IS '抽取时间';

-- 3. HIS侧抽取存储过程(2026-12-01定稿, 日期范围版: 单日=起止同天, 区间上限366天)
-- 依赖HIS的 types_auto.cursorType; 年龄取PAT_MASTER_INDEX.DATE_OF_BIRTH(不解析身份证);
-- 情况一LEFT JOIN clinic_index挂真实科室, 匹配不上落'#'行; 无身份证按dedup_key兜底去重
CREATE OR REPLACE PROCEDURE sp_Outpatient_stats_1016(a_START_DATE in date,
                                                     a_END_DATE   in date,
                                                     a_OUT_CURSOR out types_auto.cursorType,
                                                     a_OUT_CODE   out integer,
                                                     a_OUT_MSG    out varchar2) AS
    V_START_DATE DATE;
    V_END_DATE   DATE;
BEGIN
    IF a_START_DATE IS NULL OR a_END_DATE IS NULL THEN
        a_OUT_CODE := -1;
        a_OUT_MSG  := ' a_START_DATE/a_END_DATE不能为空.';
        RETURN;
    END IF;

    V_START_DATE := TRUNC(a_START_DATE);
    V_END_DATE   := TRUNC(a_END_DATE);

    IF V_END_DATE < V_START_DATE THEN
        a_OUT_CODE := -1;
        a_OUT_MSG  := ' 结束日期不能早于开始日期.';
        RETURN;
    END IF;

    IF V_END_DATE - V_START_DATE > 366 THEN
        a_OUT_CODE := -1;
        a_OUT_MSG  := ' 日期区间超过366天, 请分段抽取.';
        RETURN;
    END IF;

    OPEN a_out_cursor FOR
    WITH CM_RAW AS (
        /* 区间挂号行一次扫描: 按日×科室, 属地/年龄/退号标记只在这里算一次 */
        SELECT TRUNC(CM.VISIT_DATE) AS stat_day,
               CM.VISIT_DEPT AS dept_code,
               CASE WHEN CM.RETURNED_DATE IS NOT NULL THEN 1 ELSE 0 END AS is_return,
               CASE WHEN CM.RETURNED_OPERATOR = '自助机' THEN 1 ELSE 0 END AS ret_machine,
               CASE WHEN SUBSTR(PMI.ID_NO,1,2) = '50' OR SUBSTR(PMI.ID_NO,1,4) = '5122' THEN '重庆'
                    WHEN SUBSTR(PMI.ID_NO,1,2) = '51' AND SUBSTR(PMI.ID_NO,1,4) != '5122' THEN '四川'
                    WHEN SUBSTR(PMI.ID_NO,1,2) = '52' THEN '贵州'
                    WHEN SUBSTR(PMI.ID_NO,1,2) = '53' THEN '云南'
                    ELSE '其他' END AS region,
               /* 年龄=就诊日年-户籍出生年(DATE_OF_BIRTH), 1900~就诊日年守卫防占位脏值 */
               CASE WHEN PMI.DATE_OF_BIRTH IS NOT NULL
                         AND EXTRACT(YEAR FROM PMI.DATE_OF_BIRTH) BETWEEN 1900 AND EXTRACT(YEAR FROM CM.VISIT_DATE)
                    THEN EXTRACT(YEAR FROM CM.VISIT_DATE) - EXTRACT(YEAR FROM PMI.DATE_OF_BIRTH)
               END AS age
        FROM OUTPADM.CLINIC_MASTER CM
        LEFT JOIN MEDREC.PAT_MASTER_INDEX PMI ON CM.PATIENT_ID = PMI.PATIENT_ID
        WHERE CM.VISIT_DATE BETWEEN V_START_DATE AND V_END_DATE
    ),
    VISIT_STATS AS (
        /* 总挂号(分母) + 退号全维度: 按日×科室聚合 */
        SELECT stat_day,
               dept_code,
               COUNT(1)    AS total_guahao,
               SUM(is_return) AS tui_hao_shu,
               SUM(CASE WHEN is_return = 1 AND region = '重庆' THEN 1 ELSE 0 END) AS tui_hao_chong_qing,
               SUM(CASE WHEN is_return = 1 AND region = '四川' THEN 1 ELSE 0 END) AS tui_hao_si_chuan,
               SUM(CASE WHEN is_return = 1 AND region = '贵州' THEN 1 ELSE 0 END) AS tui_hao_gui_zhou,
               SUM(CASE WHEN is_return = 1 AND region = '云南' THEN 1 ELSE 0 END) AS tui_hao_yun_nan,
               SUM(CASE WHEN is_return = 1 AND region = '其他' THEN 1 ELSE 0 END) AS tui_hao_qi_ta,
               SUM(CASE WHEN is_return = 1 AND ret_machine = 0 THEN 1 ELSE 0 END) AS tui_hao_chuang_kou,
               SUM(CASE WHEN is_return = 1 AND ret_machine = 1 THEN 1 ELSE 0 END) AS tui_hao_zi_zhu_ji,
               SUM(CASE WHEN is_return = 1 AND age < 15 THEN 1 ELSE 0 END)          AS tui_hao_age_0_14,
               SUM(CASE WHEN is_return = 1 AND age BETWEEN 15 AND 19 THEN 1 ELSE 0 END) AS tui_hao_age_15_19,
               SUM(CASE WHEN is_return = 1 AND age BETWEEN 20 AND 29 THEN 1 ELSE 0 END) AS tui_hao_age_20_29,
               SUM(CASE WHEN is_return = 1 AND age BETWEEN 30 AND 39 THEN 1 ELSE 0 END) AS tui_hao_age_30_39,
               SUM(CASE WHEN is_return = 1 AND age BETWEEN 40 AND 49 THEN 1 ELSE 0 END) AS tui_hao_age_40_49,
               SUM(CASE WHEN is_return = 1 AND age BETWEEN 50 AND 59 THEN 1 ELSE 0 END) AS tui_hao_age_50_59,
               SUM(CASE WHEN is_return = 1 AND age BETWEEN 60 AND 69 THEN 1 ELSE 0 END) AS tui_hao_age_60_69,
               SUM(CASE WHEN is_return = 1 AND age BETWEEN 70 AND 79 THEN 1 ELSE 0 END) AS tui_hao_age_70_79,
               SUM(CASE WHEN is_return = 1 AND age BETWEEN 80 AND 89 THEN 1 ELSE 0 END) AS tui_hao_age_80_89,
               SUM(CASE WHEN is_return = 1 AND age >= 90 THEN 1 ELSE 0 END)         AS tui_hao_age_90_up
        FROM CM_RAW
        GROUP BY stat_day, dept_code
    ),
    NS_RAW AS (
        /* 爽约明细(未去重): 情况一=预约未到诊(挂clinic_index真实科室); 情况二=挂号状态爽约; dedup_key兜底无身份证 */
        SELECT TRUNC(TS.OUT_CALL_DATE) AS stat_day,
               Ci.CLINIC_DEPT AS dept_code,
               NVL(TO_CHAR(PMI.ID_NO), 'Q'||Q.SCHEDULE_ID||'_'||Q.TIME_ID||'_'||Q.QUEUE_NUM) AS dedup_key,
               TO_CHAR(PMI.ID_NO) AS id_no,
               PMI.DATE_OF_BIRTH AS birth_date
        FROM CQ_CARD.MOP_TIMESCHEDULE TS
        JOIN CQ_CARD.MOP_TIMESCHEDULE_QUEUE Q
          ON TS.SCHEDULE_ID = Q.SCHEDULE_ID AND TS.TIME_ID = Q.TIME_ID
        LEFT JOIN OUTPADM.CLINIC_MASTER CM
          ON Q.PATIENT_ID = CM.PATIENT_ID AND Q.QUEUE_NUM = CM.SERIAL_NO
         AND CM.VISIT_DATE = TRUNC(TS.OUT_CALL_DATE) -- 与排班同日才算已就诊
        LEFT JOIN clinic_index ci ON SUBSTR(Q.SCHEDULE_ID,1,INSTR(Q.SCHEDULE_ID,'|')-1) = ci.CLINIC_LABEL
        LEFT JOIN MEDREC.PAT_MASTER_INDEX PMI ON Q.PATIENT_ID = PMI.PATIENT_ID
        WHERE TS.OUT_CALL_DATE BETWEEN V_START_DATE AND V_END_DATE
          AND IS_USED = 'used'
          AND CM.PATIENT_ID IS NULL -- 关联不上挂号记录 = 人没来
        UNION ALL
        SELECT TRUNC(CM.VISIT_DATE),
               CM.VISIT_DEPT,
               NVL(TO_CHAR(PMI.ID_NO), 'V'||CM.PATIENT_ID||'_'||CM.SERIAL_NO),
               TO_CHAR(PMI.ID_NO),
               PMI.DATE_OF_BIRTH
        FROM OUTPADM.CLINIC_MASTER CM
        LEFT JOIN MEDREC.PAT_MASTER_INDEX PMI ON CM.PATIENT_ID = PMI.PATIENT_ID
        WHERE CM.REGISTRATION_STATUS <= 1
          AND CM.VISIT_DATE BETWEEN V_START_DATE AND V_END_DATE
    ),
    NO_SHOW_STATS AS (
        /* 爽约聚合: 先按(日,科室,身份证)去重, 再数属地/年龄(年龄=当日年-出生年) */
        SELECT stat_day,
               dept_code,
               COUNT(1) AS shuang_yue_shu,
               SUM(CASE WHEN region = '重庆' THEN 1 ELSE 0 END) AS shuang_yue_chong_qing,
               SUM(CASE WHEN region = '四川' THEN 1 ELSE 0 END) AS shuang_yue_si_chuan,
               SUM(CASE WHEN region = '贵州' THEN 1 ELSE 0 END) AS shuang_yue_gui_zhou,
               SUM(CASE WHEN region = '云南' THEN 1 ELSE 0 END) AS shuang_yue_yun_nan,
               SUM(CASE WHEN region = '其他' THEN 1 ELSE 0 END) AS shuang_yue_qi_ta,
               SUM(CASE WHEN age < 15 THEN 1 ELSE 0 END)          AS shuang_yue_age_0_14,
               SUM(CASE WHEN age BETWEEN 15 AND 19 THEN 1 ELSE 0 END) AS shuang_yue_age_15_19,
               SUM(CASE WHEN age BETWEEN 20 AND 29 THEN 1 ELSE 0 END) AS shuang_yue_age_20_29,
               SUM(CASE WHEN age BETWEEN 30 AND 39 THEN 1 ELSE 0 END) AS shuang_yue_age_30_39,
               SUM(CASE WHEN age BETWEEN 40 AND 49 THEN 1 ELSE 0 END) AS shuang_yue_age_40_49,
               SUM(CASE WHEN age BETWEEN 50 AND 59 THEN 1 ELSE 0 END) AS shuang_yue_age_50_59,
               SUM(CASE WHEN age BETWEEN 60 AND 69 THEN 1 ELSE 0 END) AS shuang_yue_age_60_69,
               SUM(CASE WHEN age BETWEEN 70 AND 79 THEN 1 ELSE 0 END) AS shuang_yue_age_70_79,
               SUM(CASE WHEN age BETWEEN 80 AND 89 THEN 1 ELSE 0 END) AS shuang_yue_age_80_89,
               SUM(CASE WHEN age >= 90 THEN 1 ELSE 0 END)         AS shuang_yue_age_90_up
        FROM (
            SELECT DISTINCT stat_day, dept_code, dedup_key, id_no,
                   CASE WHEN SUBSTR(id_no,1,2) = '50' OR SUBSTR(id_no,1,4) = '5122' THEN '重庆'
                        WHEN SUBSTR(id_no,1,2) = '51' AND SUBSTR(id_no,1,4) != '5122' THEN '四川'
                        WHEN SUBSTR(id_no,1,2) = '52' THEN '贵州'
                        WHEN SUBSTR(id_no,1,2) = '53' THEN '云南'
                        ELSE '其他' END AS region,
                   CASE WHEN birth_date IS NOT NULL
                             AND EXTRACT(YEAR FROM birth_date) BETWEEN 1900 AND EXTRACT(YEAR FROM stat_day)
                        THEN EXTRACT(YEAR FROM stat_day) - EXTRACT(YEAR FROM birth_date)
                   END AS age
            FROM NS_RAW
        )
        GROUP BY stat_day, dept_code
    )
    -- 主输出: 日×科室行(总挂号/退号/爽约)
    SELECT V.stat_day AS STAT_DATE,
           d.dept_name AS "dept_name",
           V.dept_code AS "dept_code",
           V.total_guahao AS "total_guahao",
           V.tui_hao_shu AS "tui_hao_shu",
           V.tui_hao_chong_qing AS "tui_hao_chong_qing",
           V.tui_hao_si_chuan AS "tui_hao_si_chuan",
           V.tui_hao_gui_zhou AS "tui_hao_gui_zhou",
           V.tui_hao_yun_nan AS "tui_hao_yun_nan",
           V.tui_hao_qi_ta AS "tui_hao_qi_ta",
           V.tui_hao_chuang_kou AS "tui_hao_chuang_kou",
           V.tui_hao_zi_zhu_ji AS "tui_hao_zi_zhu_ji",
           V.tui_hao_age_0_14 AS "tui_hao_age_0_14",
           V.tui_hao_age_15_19 AS "tui_hao_age_15_19",
           V.tui_hao_age_20_29 AS "tui_hao_age_20_29",
           V.tui_hao_age_30_39 AS "tui_hao_age_30_39",
           V.tui_hao_age_40_49 AS "tui_hao_age_40_49",
           V.tui_hao_age_50_59 AS "tui_hao_age_50_59",
           V.tui_hao_age_60_69 AS "tui_hao_age_60_69",
           V.tui_hao_age_70_79 AS "tui_hao_age_70_79",
           V.tui_hao_age_80_89 AS "tui_hao_age_80_89",
           V.tui_hao_age_90_up AS "tui_hao_age_90_up",
           NVL(N.shuang_yue_shu, 0) AS "shuang_yue_shu",
           NVL(N.shuang_yue_chong_qing, 0) AS "shuang_yue_chong_qing",
           NVL(N.shuang_yue_si_chuan, 0) AS "shuang_yue_si_chuan",
           NVL(N.shuang_yue_gui_zhou, 0) AS "shuang_yue_gui_zhou",
           NVL(N.shuang_yue_yun_nan, 0) AS "shuang_yue_yun_nan",
           NVL(N.shuang_yue_qi_ta, 0) AS "shuang_yue_qi_ta",
           NVL(N.shuang_yue_age_0_14, 0) AS "shuang_yue_age_0_14",
           NVL(N.shuang_yue_age_15_19, 0) AS "shuang_yue_age_15_19",
           NVL(N.shuang_yue_age_20_29, 0) AS "shuang_yue_age_20_29",
           NVL(N.shuang_yue_age_30_39, 0) AS "shuang_yue_age_30_39",
           NVL(N.shuang_yue_age_40_49, 0) AS "shuang_yue_age_40_49",
           NVL(N.shuang_yue_age_50_59, 0) AS "shuang_yue_age_50_59",
           NVL(N.shuang_yue_age_60_69, 0) AS "shuang_yue_age_60_69",
           NVL(N.shuang_yue_age_70_79, 0) AS "shuang_yue_age_70_79",
           NVL(N.shuang_yue_age_80_89, 0) AS "shuang_yue_age_80_89",
           NVL(N.shuang_yue_age_90_up, 0) AS "shuang_yue_age_90_up"
    FROM VISIT_STATS V
    LEFT JOIN NO_SHOW_STATS N ON V.stat_day = N.stat_day AND V.dept_code = N.dept_code
    LEFT JOIN comm.dept_dict d ON V.dept_code = d.dept_code

    UNION ALL

    -- 无科室兜底行: clinic_index匹配不上/CLINIC_DEPT为空的爽约(dept_code='#'由中间表转NULL, 只进合计不进科室表)
    SELECT N.stat_day, NULL, '#', 0,
           0, 0, 0, 0, 0, 0,
           0, 0,
           0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
           N.shuang_yue_shu,
           N.shuang_yue_chong_qing, N.shuang_yue_si_chuan, N.shuang_yue_gui_zhou,
           N.shuang_yue_yun_nan, N.shuang_yue_qi_ta,
           N.shuang_yue_age_0_14, N.shuang_yue_age_15_19, N.shuang_yue_age_20_29,
           N.shuang_yue_age_30_39, N.shuang_yue_age_40_49, N.shuang_yue_age_50_59,
           N.shuang_yue_age_60_69, N.shuang_yue_age_70_79, N.shuang_yue_age_80_89,
           N.shuang_yue_age_90_up
    FROM NO_SHOW_STATS N
    WHERE N.dept_code IS NULL

    ORDER BY 1, 3; -- 按日期, 科室

    a_OUT_CODE := 1;
    a_OUT_MSG  := 'Success';

EXCEPTION
    WHEN OTHERS THEN
        IF a_OUT_CURSOR%ISOPEN THEN
            CLOSE a_OUT_CURSOR;
        END IF;
        a_OUT_CODE := -1;
        a_OUT_MSG  := 'Exception: ' || SQLERRM || DBMS_UTILITY.FORMAT_ERROR_BACKTRACE();
END;
/
