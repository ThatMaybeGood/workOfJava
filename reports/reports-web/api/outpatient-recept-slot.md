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
        "deptCode": "",
        "doctorCode": ""
    }
}
```

### 请求参数说明

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| startDate | string | 是 | 开始日期，格式 yyyy-MM-dd；为空默认当天 |
| endDate | string | 是 | 结束日期，格式 yyyy-MM-dd；为空默认当天。跨天时同一时段汇总多天数据 |
| deptCode | string | 否 | 科室编码，空为全部 |
| doctorCode | string | 否 | 医生工号，空为全部 |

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
        "chart": {
            "slots": ["08:00", "09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00", "17:00", "18:00"],
            "regCounts": [180, 260, 230, 150, 60, 140, 190, 170, 110, 65, 20],
            "receptCounts": [90, 170, 240, 210, 120, 110, 160, 185, 135, 70, 10]
        }
    }
}
```

## 中间表与取数说明

- **中间表**：`TR_OUTP_REG_RECEPT_DTL`（DDL 见 `docs/ddl/26_挂号接诊时段分析.sql`），订单明细级，一笔有效挂号单一行，按 `STAT_DATE`（就诊日期）先删后插。
- **分时段趋势图**：固定输出 `08:00` ~ `18:00` 共 11 个整点（早于 08:00 并入 08:00，晚于 18:00 并入 18:00）；`挂号人次` 按 `REG_TIME` 小时归段，`接诊人次` 按 `RECEPT_TIME` 小时归段。
