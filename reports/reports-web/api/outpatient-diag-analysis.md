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
        "diagType": "",
        "topN": 20,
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
| diagType | string | 否 | 诊断类型（如 门诊诊断/初步诊断/中医诊断），空为全部 |
| topN | int | 否 | 柱状图返回前 N 名，默认 20 |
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
            "visitCount": 2760,
            "distinctDiagCount": 8,
            "topDiagName": "高血压",
            "topDiagCount": 1235
        },
        "typeOptions": ["门诊诊断", "初步诊断", "中医诊断"],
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

## 中间表与取数说明

- **中间表**：`TR_OUTP_DIAG_DTL`（DDL 见 `docs/ddl/27_门诊诊断分析.sql`），一条诊断记录一行，按 `STAT_DATE`（就诊日期）先删后插。
- **柱状图**：周期内按 `DIAG_NAME` 分组统计 `COUNT(1)` 取 TOP N。
- **表格**：按 `STAT_DATE + DIAG_NAME` 分组统计 `COUNT(1)` 为诊断人次，按日期倒序、人次倒序排列。
