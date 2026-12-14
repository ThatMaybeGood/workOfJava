# 候诊排行分析接口文档

## 接口基本信息

- **接口地址**：`http://localhost:18089/reports/gateway`
- **请求方式**：POST
- **Content-Type**：`application/json`
- **接口名称**：候诊排行分析

## 请求报文

```json
{
    "head": {
        "charset": "utf-8",
        "encrypt_type": "AES",
        "language": "zh_CN",
        "method": "reports.outp.outpatient-waiting-rank"
    },
    "body": {
        "dimension": "day",
        "startDate": "2026-12-14",
        "endDate": "2026-12-14",
        "deptCode": "",
        "sortField": "avgWaitingTime",
        "sortDir": "desc",
        "page": 1,
        "pageSize": 10
    }
}
```

### 请求参数说明

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dimension | string | 否 | 时间维度：month(按月)、week(按周)、day(按日)，仅前端控件与跨度校验用 |
| startDate | string | 是 | 开始日期，格式 yyyy-MM-dd；为空默认当天 |
| endDate | string | 是 | 结束日期，格式 yyyy-MM-dd；为空默认当天 |
| deptCode | string | 否 | 科室编码，仅过滤下方表格，不影响顶部全院卡片及科室名次 |
| deptName | string | 否 | 科室名称模糊筛选，仅过滤下方表格 |
| sortField | string | 否 | 排序字段：avgWaitingTime(默认) / waitingCount / deptName |
| sortDir | string | 否 | 排序方向：asc(默认，等候时长最短排第1) / desc |
| page | int | 否 | 页码，默认 1 |
| pageSize | int | 否 | 每页条数，默认 10 |

## 响应报文

```json
{
    "result": {
        "code": "10000",
        "sub_code": "success",
        "sub_msg": "候诊排行分析查询成功！",
        "success": true
    },
    "body": {
        "overview": {
            "avgWaitingTime": 26.80,
            "waitingCount": 142
        },
        "table": {
            "list": [
                {
                    "rankNum": 1,
                    "deptCode": "0101",
                    "deptName": "心血管内科门诊",
                    "avgWaitingTime": 45.50,
                    "waitingCount": 28
                }
            ],
            "total": 12,
            "page": 1,
            "pageSize": 10
        }
    }
}
```

### 取数说明

- 顶部「平均等候时长 / 等候人数」：`TR_HRAP_OPD_OVERVIEW`，按 `stat_date` 圈定日期范围，分别取 `AVG(AVG_WAITING_TIME_NEW)`、`AVG(WAITING_COUNT_NEW)`。
- 下方科室排行：`TR_HRAP_OPD_WAITING_TIME` 按 `DEPT_CODE, DEPT_NAME` 分组，取 `AVG(WAITING_TIME)`、`AVG(NVL(WAITING_COUNT, 0))`，名次按全院候诊时长升序 `RANK()` 计算（等候时间最短排第 1）。
