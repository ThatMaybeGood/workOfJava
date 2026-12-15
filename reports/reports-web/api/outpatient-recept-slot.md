# 挂号接诊时段分析接口文档

## 接口基本信息

- **接口地址**：`http://localhost:18089/reports/gateway`
- **请求方式**：POST
- **Content-Type**：`application/json`
- **接口名称**：挂号接诊时段分析

## 请求报文

```json
{
    "head": {
        "charset": "utf-8",
        "encrypt_type": "AES",
        "language": "zh_CN",
        "method": "reports.outp.outpatient-recept-slot"
    },
    "body": {
        "startDate": "2026-12-14",
        "endDate": "2026-12-14",
        "deptCode": ""
    }
}
```

### 请求参数说明

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| startDate | string | 是 | 开始日期，格式 yyyy-MM-dd；为空默认当天 |
| endDate | string | 是 | 结束日期，格式 yyyy-MM-dd；为空默认当天。跨天时同一时段汇总多天数据 |
| deptCode | string | 否 | 科室编码，空为全部 |

## 响应报文

```json
{
    "result": {
        "code": "10000",
        "sub_code": "success",
        "sub_msg": "挂号接诊时段分析查询成功！",
        "success": true
    },
    "body": {
        "overview": {
            "regCount": 1595,
            "receptCount": 1500
        },
        "depts": [
            { "deptCode": "1001", "deptName": "心血管内科" },
            { "deptCode": "1002", "deptName": "呼吸内科" },
            { "deptCode": "1003", "deptName": "消化内科" }
        ],
        "chart": {
            "slots": ["00:00", "01:00", "...", "09:00", "...", "23:00"],
            "regCounts": [0, 0, 260, 0],
            "receptCounts": [0, 0, 170, 0]
        }
    }
}
```

### 返回字段说明

| 字段 | 类型 | 说明 |
|------|------|------|
| overview.regCount | number | 挂号人次：所选日期与科室范围内的有效挂号单总数 |
| overview.receptCount | number | 接诊人次：其中 `RECEPT_TIME` 非空的人次 |
| depts | array | 所选日期范围内有效挂号数据中去重提取的科室（`deptCode` / `deptName`），供前端下拉筛选 |
| chart.slots | array | 固定 `00:00` ~ `23:00` 共 24 个整点，每个整点代表该小时（如 `09:00` = `09:00~10:00`） |
| chart.regCounts | array | 各小时挂号人次，按 `REG_TIME` 所属小时归段，无数据补 0 |
| chart.receptCounts | array | 各小时接诊人次，按 `RECEPT_TIME` 所属小时归段，无数据补 0 |

## 中间表与取数说明

- **中间表**：`TR_OUTP_REG_RECEPT_DTL`（DDL 见 `docs/ddl/26_挂号接诊时段分析.sql`），明细级，一笔挂号单一行（主键 `STAT_DATE + VISIT_NO`），按 `STAT_DATE`（就诊日期）先删后插。
- **有效单过滤**：统一只过滤 `RETURNED_DATE IS NULL`（不含已退号订单），不再做其他状态排除。
- **科室筛选**：页面科室下拉框直接取接口返回的 `depts`（从 `TR_OUTP_REG_RECEPT_DTL` 去重提取），不再查询 `TR_DEPT_DICT`。
- **分时段趋势图**：固定输出 24 小时（`00:00` ~ `23:00`）全部节点，不做时段截断，无数据小时补 0。
