/**
 * 统一 API 配置与路由中心
 * 集中管理所有报表接口地址、mock 开关、请求封装
 */

const API_CONFIG = {
    // ==================== 全局开关 ====================
    // 是否使用 Mock 数据（true = 走 MockService，false = 请求真实接口）
    // 已切到测试库：后端用 spring.profiles.active=test（见 application-test.yml），
    // 前端关掉 mock 才能真正走通 reports/gateway。要回退 mock 改回 true 即可。
    useMock: false,

    // 真实接口基础地址(内网后端服务器, 上传地址在文件底部由baseUrl自动派生)
    baseUrl: 'http://168.168.235.209:18089/reports/gateway',

    // 医保对账文件上传(multipart, 不走JSON网关)——地址在文件底部由baseUrl派生, 无需单独配置

    // ==================== 接口方法名映射 ====================
    // 每个 key 对应 API 文档中的 method 字段
    methods: {
        // 门诊运行数据统计（门诊量统计）
        'reports.outp.outpatient-operation': {
            overview: '/api/outpatient/overview',
            departmentStats: '/api/outpatient/department-stats',
            export: '/api/outpatient/export'
        },
        // 候诊排行分析
        'reports.outp.outpatient-waiting-rank': {
            endpoint: '/api/outpatient/waiting-rank'
        },
        // 挂号接诊时段分析
        'reports.outp.outpatient-recept-slot': {
            endpoint: '/api/outpatient/recept-slot'
        },
        // 门诊诊断分析
        'reports.outp.outpatient-diag-analysis': {
            endpoint: '/api/outpatient/diag-analysis'
        },
        // 门诊收入分析
        'reports.outp.outpatient-revenue': {
            endpoint: '/api/outpatient/revenue-overview',
            deptRevenue: '/api/outpatient/dept-revenue',
            doctorRevenue: '/api/outpatient/doctor-revenue'
        },
        // 患者画像
        'reports.outp.outpatient-patient-portrait': {
            endpoint: '/api/outpatient/patient-portrait'
        },
        // 人工窗口统计
        'reports.outp.outpatient-window-stats': {
            endpoint: '/api/outpatient/window-stats'
        },
        // 检验统计
        'reports.outp.outpatient-lab-stats': {
            endpoint: '/api/outpatient/lab-stats'
        },
        // 医技统计
        'reports.outp.outpatient-med-tech': {
            endpoint: '/api/outpatient/med-tech-stats'
        },
        // 爽约退号分析
        'reports.outp.outpatient-no-show': {
            endpoint: '/api/outpatient/no-show-stats'
        },
        // 门诊预警统计
        'reports.outp.outpatient-alert': {
            endpoint: '/api/outpatient/alert-stats'
        },
        // 诊室使用率分析
        'reports.outp.outpatient-room-usage': {
            endpoint: '/api/outpatient/room-usage-stats'
        },
        // 专科治疗量统计
        'reports.outp.outpatient-specialty-treatment': {
            endpoint: '/api/outpatient/specialty-treatment-stats'
        },
        // 治疗统计报表（treatment-stats）
        'reports.outp.outpatient-treatment-stats': {
            endpoint: '/api/outpatient/treatment-stats'
        },
        // 预测门诊量报表
        'reports.outp.outpatient-forecast': {
            endpoint: '/api/outpatient/forecast-stats'
        },
        // 门诊服务质量分析
        'reports.outp.outpatient-service-quality': {
            endpoint: '/api/outpatient/service-quality-stats'
        },
        // 门诊管理质量控制
        'reports.outp.outpatient-quality-control': {
            endpoint: '/api/outpatient/quality-control-stats'
        },
        // 互医质控运营月报
        'reports.outp.outpatient-internet-hospital': {
            endpoint: '/api/outpatient/internet-hospital-stats'
        },
        // 科室字典
        'reports.common.dept-dict': {
            endpoint: '/api/common/dept-dict'
        },
        // 通用字典
        'reports.common.data-dict': {
            endpoint: '/api/common/data-dict'
        },
        // 人员字典
        'reports.common.staff-dict': {
            endpoint: '/api/common/staff-dict'
        },
        // 门诊服务质量数据维护
        'reports.outp.service-quality-maintain': {
            endpoint: '/api/outpatient/service-quality-maintain'
        },
        // 门诊管理质量控制数据维护
        'reports.outp.quality-control-maintain': {
            endpoint: '/api/outpatient/quality-control-maintain'
        },
        // 出院结算报表
        'reports.cash.cash-discharge-settlement': {
            overview: '/api/cash/discharge-settlement/overview',
            charts: '/api/cash/discharge-settlement/charts',
            chartDetail: '/api/cash/discharge-settlement/chart-detail',
            table: '/api/cash/discharge-settlement/table',
            export: '/api/cash/discharge-settlement/export'
        },
        // 收费员结账统计
        'reports.cash.cash-cashier-settlement': {
            overview: '/api/cash/cashier-settlement/overview',
            table: '/api/cash/cashier-settlement/table',
            chart: '/api/cash/cashier-settlement/chart',
            export: '/api/cash/cashier-settlement/export'
        },
        // 住院预交金统计
        'reports.cash.cash-inpatient-prepayment': {
            overview: '/api/cash/inpatient-prepayment/overview',
            summaryTable: '/api/cash/inpatient-prepayment/summary-table',
            incomeTable: '/api/cash/inpatient-prepayment/income-table',
            refundTable: '/api/cash/inpatient-prepayment/refund-table',
            trendChart: '/api/cash/inpatient-prepayment/trend-chart',
            channelChart: '/api/cash/inpatient-prepayment/channel-chart',
            payTypeChart: '/api/cash/inpatient-prepayment/pay-type-chart',
            export: '/api/cash/inpatient-prepayment/export'
        },
        // 门诊财务报表
        'reports.cash.outpatient-finance': {
            endpoint: '/api/cash/outpatient-finance'
        },
        // 出院结算人次统计
        'reports.cash.disch-settle-cnt': {
            endpoint: '/api/cash/disch-settle-cnt'
        },
        // 院前转住院统计
        'reports.cash.pre-hosp-trans': {
            endpoint: '/api/cash/pre-hosp-trans'
        },
        // 院前操作员维护
        'reports.cash.pre-hosp-oper': {
            endpoint: '/api/cash/pre-hosp-oper'
        },
        // 收据量明细
        'reports.cash.receipt-detail': {
            endpoint: '/api/cash/receipt-detail'
        },
        // 医保对账每日对比
        'reports.cash.mi-recon': {
            endpoint: '/api/cash/mi-recon'
        },
        // 运营数据统计
        'reports.stat.data-summary': {
            endpoint: '/api/stat/data-summary'
        }
    }
};

// 医保对账文件上传(multipart, 不走JSON网关): 地址跟随baseUrl(同一台后端服务),
// 前后端不同机部署时只需改上面baseUrl的IP, 上传自动走同一地址
// 本机localhost访问时指向同源后端，避免误请求内网固定IP
if (/^(localhost|127\.0\.0\.1)$/.test(location.hostname) && API_CONFIG.baseUrl.indexOf(location.origin) !== 0) {
    API_CONFIG.baseUrl = location.origin + '/reports/gateway';
}
API_CONFIG.miReconUploadUrl = API_CONFIG.baseUrl.replace(/\/gateway$/, '/mi-recon/upload');

/**
 * 统一请求封装
 * 根据 useMock 开关决定走 Mock 还是真实接口
 * 后端统一 POST 接口规范：请求格式 {head: {method: 'xxx'}, body: {...}}，响应格式 {result: {...}, body: {...}}
 * @param {string} methodKey - API_CONFIG.methods 中的 key
 * @param {string} endpointKey - 接口子路径 key（Mock 路由用）
 * @param {Object} requestBody - 业务请求体（body 部分）
 * @returns {Promise}
 */
async function apiRequest(methodKey, endpointKey, requestBody = null) {
    // 按天查询跨度限制(1个月/31天): 防日期框选几年把共享库打满, 按月不受限(月份控件本身限12个月)
    const spanErr = daySpanError(requestBody);
    if (spanErr) {
        GlobalErrorDialog.error(spanErr, '提示');
        throw new Error(spanErr);
    }

    // 如果开启 Mock，直接返回 MockService 数据
    if (API_CONFIG.useMock) {
        const response = await callMockService(methodKey, endpointKey, requestBody);
        return response.data || response;
    }

    // 真实接口请求：统一 POST 到 baseUrl，构建 head + body 格式
    const payload = {
        head: {
            charset: 'utf-8',
            encrypt_type: 'AES',
            language: 'zh_CN',
            method: methodKey,
            // 同一个 method 下有多个子接口的页面（如住院预交金的 overview / summaryTable /
            // trendChart …）需要靠它让后端区分返回哪种结构；单接口的页面后端忽略即可
            endpoint: endpointKey
        },
        body: requestBody || {}
    };

    const options = {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(payload)
    };

    const response = await fetchData(API_CONFIG.baseUrl, options);

    // 解析后端响应格式 {result: {...}, body: {...}}
    if (response.result && response.result.code === '10000' && response.result.success) {
        return response.body;
    }

    // 业务错误(标记businessError由页面决定弹窗, 避免与网络错误的GlobalErrorDialog重复弹)
    const errorMsg = response.result ? (response.result.sub_msg || response.result.msg || '请求失败') : '未知错误';
    const bizErr = new Error(errorMsg);
    bizErr.businessError = true;
    throw bizErr;
}

// 接口超时（毫秒）。后端连不上库时请求会长时间挂起（Oracle 建连重试），
// 没有这个超时前端会一直转圈、弹层一片空白，看不出是"加载中"还是"没数据"。
// 设为 0 表示不超时。5min: 与后端 socket-timeout 2min 对齐留余量, 大跨度查询不再被前端误杀
const API_TIMEOUT_MS = 300000;

/* ==================== 全局加载中遮罩 ====================
 * 所有报表页共用：请求发出即显示转圈，全部响应后消失。
 * 页面多接口并发时用计数器保证最后一个请求结束才关闭。 */
const GlobalLoading = (() => {
    let count = 0;
    let maskEl = null;

    function ensureMask() {
        if (maskEl) return maskEl;
        const style = document.createElement('style');
        style.textContent = `
            #globalLoadingMask{position:fixed;top:0;left:0;right:0;bottom:0;background:rgba(255,255,255,0.72);z-index:99999;display:none;align-items:center;justify-content:center}
            #globalLoadingMask.show{display:flex}
            .global-loading-box{text-align:center;padding:22px 36px;background:#fff;border-radius:14px;box-shadow:0 6px 24px rgba(11,94,126,0.15)}
            .global-loading-spinner{width:42px;height:42px;margin:0 auto 10px;border:4px solid #d6e4ec;border-top-color:#0b5e7e;border-radius:50%;animation:globalLoadingSpin .8s linear infinite}
            @keyframes globalLoadingSpin{to{transform:rotate(360deg)}}
            .global-loading-text{font-size:14px;font-weight:600;color:#0b5e7e;letter-spacing:1px}`;
        document.head.appendChild(style);
        maskEl = document.createElement('div');
        maskEl.id = 'globalLoadingMask';
        maskEl.innerHTML = '<div class="global-loading-box"><div class="global-loading-spinner"></div><div class="global-loading-text">数据加载中...</div></div>';
        (document.body || document.documentElement).appendChild(maskEl);
        return maskEl;
    }

    return {
        show() { count++; ensureMask().classList.add('show'); },
        hide() { count = Math.max(0, count - 1); if (count === 0 && maskEl) maskEl.classList.remove('show'); }
    };
})();

/* ==================== 全局错误弹窗 ====================
 * 请求失败/超时时常驻弹窗，手动关闭才消失；多条错误叠加显示带时间，
 * 人离开回来后仍能看到本次查询的失败情况 */
const GlobalErrorDialog = (() => {
    const css = `
        #globalErrorMask{position:fixed;top:0;left:0;right:0;bottom:0;background:rgba(15,32,42,0.38);z-index:100001;display:none;align-items:center;justify-content:center}
        #globalErrorMask.show{display:flex}
        .global-error-box{width:520px;max-width:92vw;max-height:76vh;background:#fff;border-radius:14px;box-shadow:0 12px 40px rgba(0,0,0,0.25);display:flex;flex-direction:column;overflow:hidden;animation:globalErrIn .18s ease-out}
        @keyframes globalErrIn{from{opacity:0;transform:translateY(10px)}to{opacity:1;transform:translateY(0)}}
        .global-error-head{display:flex;align-items:center;gap:10px;padding:16px 20px 12px;border-bottom:1px solid #f0e3e3}
        .global-error-icon{width:24px;height:24px;border-radius:50%;background:#c62828;color:#fff;display:flex;align-items:center;justify-content:center;font-size:15px;font-weight:700;flex-shrink:0}
        .global-error-title{font-size:16px;font-weight:700;color:#8e1c1c}
        .global-error-body{flex:1;overflow-y:auto;padding:16px 20px;display:flex;flex-direction:column;gap:8px;min-height:64px}
        .global-error-item{display:flex;gap:10px;align-items:baseline;font-size:15px;font-weight:600;line-height:1.6;color:#263238;background:#fff5f5;border-radius:8px;padding:12px 14px;border-left:4px solid #c62828}
        .global-error-time{color:#78909c;font-size:13px;font-weight:600;white-space:nowrap;flex-shrink:0}
        .global-error-foot{padding:12px 20px 16px;display:flex;justify-content:flex-end;border-top:1px solid #eef2f5}
        .global-error-close{border:none;padding:8px 26px;border-radius:8px;background:#0b5e7e;color:#fff;font-size:13px;font-weight:600;cursor:pointer}
        .global-error-close:hover{background:#08475f}`;
    const style = document.createElement('style');
    style.textContent = css;
    document.head.appendChild(style);

    const mask = document.createElement('div');
    mask.id = 'globalErrorMask';
    mask.innerHTML = `<div class="global-error-box">
            <div class="global-error-head">
                <div class="global-error-icon">!</div>
                <div class="global-error-title">请求失败</div>
            </div>
            <div class="global-error-body" id="globalErrorBody"></div>
            <div class="global-error-foot">
                <button class="global-error-close" id="globalErrorClose">关闭</button>
            </div>
        </div>`;
    (document.body || document.documentElement).appendChild(mask);
    mask.querySelector('#globalErrorClose').addEventListener('click', () => {
        mask.classList.remove('show');
        document.getElementById('globalErrorBody').innerHTML = '';
    });

    return {
        error(message, title) {
            mask.querySelector('.global-error-title').textContent = title || '请求失败';
            const body = document.getElementById('globalErrorBody');
            const item = document.createElement('div');
            item.className = 'global-error-item';
            const timeText = new Date().toLocaleTimeString('zh-CN', { hour12: false });
            const tSpan = document.createElement('span');
            tSpan.className = 'global-error-time';
            tSpan.textContent = timeText;
            const mSpan = document.createElement('span');
            mSpan.textContent = message || '请求失败，请稍后重试';
            item.appendChild(tSpan);
            item.appendChild(mSpan);
            body.appendChild(item);
            body.scrollTop = body.scrollHeight;
            mask.classList.add('show');
        }
    };
})();

/**
 * 通用 fetch 封装
 */
async function fetchData(url, options = {}) {
    const controller = new AbortController();
    const timer = API_TIMEOUT_MS > 0
        ? setTimeout(() => controller.abort(), API_TIMEOUT_MS)
        : null;

    GlobalLoading.show();
    try {
        const response = await fetch(url, {
            headers: {
                'Content-Type': 'application/json',
            },
            ...options,
            signal: controller.signal
        });

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }

        return await response.json();
    } catch (error) {
        if (error.name === 'AbortError') {
            console.error(`Fetch timeout(${API_TIMEOUT_MS}ms):`, url);
            GlobalErrorDialog.error('请求超时，请稍后重试或联系系统管理员');
            throw new Error('请求超时，请稍后重试或联系系统管理员');
        }
        // 服务未启动/网络不通时 fetch 抛 TypeError(如 Failed to fetch), 换成业务能看懂的中文
        if (error instanceof TypeError) {
            const netErrMsg = '无法连接报表服务，请联系管理员确认服务是否正常运行';
            console.error('Fetch error:', error);
            GlobalErrorDialog.error(netErrMsg);
            throw new Error(netErrMsg);
        }
        console.error('Fetch error:', error);
        GlobalErrorDialog.error(error.message || '请求失败，请检查网络或联系系统管理员');
        throw error;
    } finally {
        if (timer) clearTimeout(timer);
        GlobalLoading.hide();
    }
}

/**
 * 根据 methodKey 和 endpointKey 路由到对应的 MockService 方法
 */
function callMockService(methodKey, endpointKey, params) {
    const mockRouter = {
        // 门诊运行数据统计
        'reports.outp.outpatient-operation': {
            operationStats: (p) => MockService.getOperationStats(p),
            export: (p) => MockService.exportExcel(p)
        },
        // 候诊排行分析
        'reports.outp.outpatient-waiting-rank': {
            endpoint: (p) => MockService.getWaitingRankStats(p)
        },
        // 挂号接诊时段分析
        'reports.outp.outpatient-recept-slot': {
            endpoint: (p) => MockService.getReceptSlotStats(p)
        },
        // 门诊诊断分析
        'reports.outp.outpatient-diag-analysis': {
            endpoint: (p) => MockService.getDiagAnalysisStats(p)
        },
        // 门诊收入分析
        'reports.outp.outpatient-revenue': {
            endpoint: (p) => MockService.getRevenueStats(p)
        },
        // 患者画像
        'reports.outp.outpatient-patient-portrait': {
            endpoint: (p) => MockService.getPatientPortraitData(p)
        },
        // 人工窗口统计
        'reports.outp.outpatient-window-stats': {
            endpoint: (p) => MockService.getWindowStatsData(p)
        },
        // 检验统计
        'reports.outp.outpatient-lab-stats': {
            endpoint: (p) => MockService.getLabStatsData(p)
        },
        // 医技统计
        'reports.outp.outpatient-med-tech': {
            endpoint: (p) => MockService.getMedTechStatsData(p)
        },
        // 爽约退号分析
        'reports.outp.outpatient-no-show': {
            endpoint: (p) => MockService.getNoShowStatsData(p)
        },
        // 门诊预警统计
        'reports.outp.outpatient-alert': {
            endpoint: (p) => MockService.getAlertStatsData(p)
        },
        // 诊室使用率分析
        'reports.outp.outpatient-room-usage': {
            endpoint: (p) => MockService.getRoomUsageStatsData(p)
        },
        // 专科治疗量统计
        'reports.outp.outpatient-specialty-treatment': {
            endpoint: (p) => MockService.getSpecialtyTreatmentStatsData(p)
        },
        // 治疗统计报表
        'reports.outp.outpatient-treatment-stats': {
            endpoint: (p) => MockService.getTreatmentStatsData(p)
        },
        // 预测门诊量报表
        'reports.outp.outpatient-forecast': {
            endpoint: (p) => MockService.getForecastStatsData(p)
        },
        // 门诊服务质量分析
        'reports.outp.outpatient-service-quality': {
            endpoint: (p) => MockService.getServiceQualityStatsData(p)
        },
        // 门诊管理质量控制
        'reports.outp.outpatient-quality-control': {
            endpoint: (p) => MockService.getQualityControlStatsData(p)
        },
        // 互医质控运营月报
        'reports.outp.outpatient-internet-hospital': {
            endpoint: (p) => MockService.getInternetHospitalStatsData(p)
        },
        // 科室字典
        'reports.common.dept-dict': {
            endpoint: (p) => MockService.getDeptDict(p)
        },
        // 通用字典
        'reports.common.data-dict': {
            endpoint: (p) => MockService.getDataDict(p)
        },
        // 人员字典
        'reports.common.staff-dict': {
            endpoint: (p) => MockService.getStaffDict(p)
        },
        // 门诊服务质量数据维护
        'reports.outp.service-quality-maintain': {
            endpoint: (p) => MockService.getServiceQualityMaintainData(p)
        },
        // 门诊管理质量控制数据维护
        'reports.outp.quality-control-maintain': {
            endpoint: (p) => MockService.getQcMaintainData(p)
        },
        // 出院结算报表
        'reports.cash.cash-discharge-settlement': {
            overview: () => MockService.getDischargeSettlementOverview(),
            charts: () => MockService.getDischargeSettlementCharts(),
            chartDetail: (p) => MockService.getDischargeSettlementChartDetail(p),
            table: (p) => MockService.getDischargeSettlementTable(p),
            export: (p) => MockService.exportDischargeSettlement(p)
        },
        // 收费员结账统计
        'reports.cash.cash-cashier-settlement': {
            overview: () => MockService.getCashierSettlementOverview(),
            table: (p) => MockService.getCashierSettlementTable(p),
            chart: (p) => MockService.getCashierSettlementChart(p),
            export: (p) => MockService.exportCashierSettlement(p)
        },
        // 住院预交金统计
        'reports.cash.cash-inpatient-prepayment': {
            overview: () => MockService.getInpatientPrepaymentOverview(),
            summaryTable: (p) => MockService.getInpatientPrepaymentSummaryTable(p),
            incomeTable: (p) => MockService.getInpatientPrepaymentIncomeTable(p),
            refundTable: (p) => MockService.getInpatientPrepaymentRefundTable(p),
            trendChart: (p) => MockService.getInpatientPrepaymentTrendChart(p),
            channelChart: (p) => MockService.getInpatientPrepaymentChannelChart(p),
            payTypeChart: (p) => MockService.getInpatientPrepaymentPayTypeChart(p),
            export: (p) => MockService.exportInpatientPrepayment(p)
        },
        // 门诊财务报表
        'reports.cash.outpatient-finance': {
            endpoint: (p) => MockService.getOutpatientFinance(p)
        },
        // 出院结算人次统计
        'reports.cash.disch-settle-cnt': {
            endpoint: (p) => MockService.getDischSettlePersonCountData(p)
        },
        // 院前转住院统计
        'reports.cash.pre-hosp-trans': {
            endpoint: (p) => MockService.getPreHospTransData(p)
        },
        // 院前操作员维护
        'reports.cash.pre-hosp-oper': {
            endpoint: (p) => MockService.getPreHospOperData(p)
        },
        // 收据量明细
        'reports.cash.receipt-detail': {
            endpoint: (p) => MockService.getReceiptDetailData(p)
        },
        // 医保对账每日对比
        'reports.cash.mi-recon': {
            endpoint: (p) => MockService.getMiReconData(p)
        },
        // 运营数据统计(mock结构: 空表)
        'reports.stat.data-summary': {
            endpoint: () => Promise.resolve({ cards: [], columns: [], list: [], total: 0, paged: false })
        }
    };

    const methodRouter = mockRouter[methodKey];
    if (!methodRouter) {
        throw new Error(`No mock router for method: ${methodKey}`);
    }

    const handler = methodRouter[endpointKey] || methodRouter.endpoint;
    if (!handler) {
        throw new Error(`No mock handler for endpoint: ${endpointKey} in method: ${methodKey}`);
    }

    return handler(params);
}

/**
 * 按报表区分的 mock 存储 key，各报表独立记忆开关状态
 */
function mockStorageKey() {
    return 'reports_use_mock_' + (location.pathname.split('/').pop() || 'index');
}

/** HTML转义(防存储型XSS): 数据库字段经innerHTML拼进页面前必须转义, 只影响<>&"'五个字符的显示, 中文数字正常 */
function escHtml(v) {
    if (v == null) return '';
    return String(v)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

/** 按天查询起始~结束跨度校验: 超1个月(31天)返回错误文案, 否则null。timeDimension优先于dimension(出院结算人次的dimension是统计维度非时间维度)，门诊财务按天传timeType=2 */
function daySpanError(body) {
    if (!body || typeof body !== 'object') return null;
    const dim = body.timeDimension || body.dimension;
    const isDay = dim === 'day' || body.timeType === 2 || body.timeType === '2';
    if (!isDay) return null;
    const s = body.startDate, e = body.endDate;
    if (!s || !e) return null;
    const span = Math.round((new Date(e) - new Date(s)) / 86400000);
    return span > 31 ? `按天查询不能超过1个月（当前：${s} 至 ${e}）` : null;
}

/**
 * onclick等内联JS属性里的字符串参数转义。
 * 单独用escHtml不够: HTML会先解码实体再执行JS, &#39;解码成'照样跳出JS字符串。
 * 这里引号转成\x27/\x22(属性里不出现引号字符, HTML层破不出去), 反斜杠翻倍, 实体注入先杀&。
 */
function escAttrJs(v) {
    if (v == null) return '';
    return String(v)
        .replace(/&/g, '&amp;')
        .replace(/\\/g, '\\\\')
        .replace(/'/g, '\\x27')
        .replace(/"/g, '\\x22')
        .replace(/\n/g, '\\n')
        .replace(/\r/g, '\\r');
}

/**
 * 切换 Mock / 真实接口模式
 * @param {boolean} enabled - true 使用 Mock，false 使用真实接口
 */
function setMockMode(enabled) {
    API_CONFIG.useMock = enabled;
    console.log(`[API] Mock mode ${enabled ? 'enabled' : 'disabled'}`);
    localStorage.setItem(mockStorageKey(), enabled ? '1' : '0');
}

/**
 * 初始化 Mock 模式（读取本报表的记忆值，无记忆则默认 Mock）
 */
function initMockMode() {
    const saved = localStorage.getItem(mockStorageKey());
    if (saved !== null) {
        API_CONFIG.useMock = saved === '1';
    }
}

// 页面加载时初始化
initMockMode();

// 在报表壳（iframe）中打开时隐藏页内标题与 mock 开关，避免与壳顶栏重复；
// 单独打开（顶层页面）时保留页内开关——不走进面就没有 Mock/接口切换入口，页面会因连不上后端而空白
if (window.top !== window.self) {
    document.addEventListener('DOMContentLoaded', () => {
        document.querySelectorAll('.page-title').forEach(el => el.style.display = 'none');
    });
}
