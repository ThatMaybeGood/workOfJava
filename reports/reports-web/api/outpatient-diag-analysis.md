# 门诊诊断分析接口文档

## 接口基本信息

- **接口地址**：`http://localhost:18089/reports/gateway`
- **请求方式**：POST
- **Content-Type**：`application/json`
- **接口名称**：门诊诊断分析

## 请求报文

```json
{
    "head": {
        "charset": "utf-8",
        "encrypt_type": "AES",
        "language": "zh_CN",
        "method": "reports.outp.outpatient-diag-analysis"
    },
    "body": {
        "startDate": "2026-12-14",
        "endDate": "2026-12-14",
        "diagName": "",
        "topN": 10,
        "page": 1,
        "pageSize": 10
    }
}
```

### 请求参数说明

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| startDate | string | 是 | 开始日期，格式 yyyy-MM-dd；为空默认当天 |
| endDate | string | 是 | 结束日期，格式 yyyy-MM-dd；为空默认当天 |
| diagName | string | 否 | 诊断名称（精确匹配），空为全部 |
| topN | int | 否 | 柱状图返回前 N 名，默认 10；<=0 表示全部 |
| page | int | 否 | 页码，默认 1 |
| pageSize | int | 否 | 每页条数，默认 10 |

## 响应报文

```json
{
    "result": {
        "code": "10000",
        "sub_code": "success",
        "sub_msg": "门诊诊断分析查询成功！",
        "success": true
    },
    "body": {
        "overview": {
            "totalCount": 2993,
            "distinctDiagCount": 8
        },
        "diagNameOptions": ["高血压", "急性上呼吸道感染", "2型糖尿病", "慢性胃炎"],
        "topList": [
            { "diagName": "高血压", "diagCount": 1235 }
        ],
        "table": {
            "list": [
                { "statDate": "2026-12-14", "diagName": "高血压", "diagCount": 320 }
            ],
            "total": 12,
            "page": 1,
            "pageSize": 10
        }
    }
}
```

## 数据源与取数说明

- **数据源**：默认数据源（`master`）直查 `poweretl_ods.bi_diagnose`，无需新建中间表。
- **时间过滤**：`trade_date >= startDate AND trade_date < endDate + 1`（`trade_date` 为截断到日的 DATE，直接走日期索引）。
- **就诊人次**：`SUM(NVL(diag_total, 0))`。
- **诊断种类数**：`COUNT(DISTINCT diag_name)`。
- **柱状图**：周期内按 `diag_name` 分组汇总 `diag_total`，按人次倒序取 TOP N。
- **表格**：按 `trade_date(日) + diag_name` 分组汇总 `diag_total` 为诊断人次，按日期倒序、人次倒序排列。
- **诊断名称下拉**：查询日期范围内全部诊断名称（按人次倒序），不受当前诊断名称筛选影响。
- **权限**：若默认账号 `powerihsp` 报 `ORA-00942`，需执行 `GRANT SELECT ON poweretl_ods.bi_diagnose TO powerihsp;`。
