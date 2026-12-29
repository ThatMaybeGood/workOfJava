/**
 * 报表系统首页 - 主导航逻辑
 */

// ==================== 菜单配置 ====================
// 菜单项加 hidden: true 即隐藏入口(页面文件保留, 直接输地址仍可访问)
const menuConfig = [
    {
        group: '门诊报表',
        icon: 'bi-hospital-fill',
        items: [
            { label: '门诊运行数据统计', file: 'outpatient/outpatient-operation.html', icon: 'bi-graph-up' },
            { label: '候诊排行分析',     file: 'outpatient/outpatient-waiting-rank.html', icon: 'bi-hourglass-split' },
            { label: '挂号接诊时段分析', file: 'outpatient/outpatient-recept-slot.html', icon: 'bi-activity' },
            { label: '门诊诊断分析',     file: 'outpatient/outpatient-diag-analysis.html', icon: 'bi-clipboard2-pulse' },
            { label: '门诊收入分析',     file: 'outpatient/outpatient-revenue.html',     icon: 'bi-currency-yen' },
            { label: '患者画像分析',     file: 'outpatient/outpatient-patient-portrait.html', icon: 'bi-person-badge' },
            { label: '人工窗口统计',     file: 'outpatient/outpatient-window-stats.html',   icon: 'bi-shop' },
            { label: '检验统计',         file: 'outpatient/outpatient-lab-stats.html',      icon: 'bi-beaker', hidden: true },
            { label: '医技统计',         file: 'outpatient/outpatient-med-tech.html',       icon: 'bi-mortarboard' , hidden: true},
            { label: '门诊服务质量分析', file: 'outpatient/outpatient-service-quality.html', icon: 'bi-award' },
            { label: '门诊管理质量控制', file: 'outpatient/outpatient-quality-control.html', icon: 'bi-clipboard-check' },
            { label: '互医质控运营月报', file: 'outpatient/outpatient-internet-hospital.html', icon: 'bi-clipboard-data' },
            { label: '门诊预警统计',     file: 'outpatient/outpatient-alert.html',          icon: 'bi-bell-fill' , hidden: true},
            { label: '诊室使用率',       file: 'outpatient/outpatient-room-usage.html',     icon: 'bi-door-open', hidden: true },
            { label: '专科治疗量',       file: 'outpatient/outpatient-specialty-treatment.html', icon: 'bi-activity' },
            { label: '治疗统计报表',     file: 'outpatient/outpatient-treatment-stats.html', icon: 'bi-clipboard2-pulse', hidden: true },
            { label: '预测门诊量',       file: 'outpatient/outpatient-forecast.html',       icon: 'bi-graph-down' },
            { label: '爽约退号分析',     file: 'outpatient/outpatient-no-show.html',        icon: 'bi-x-circle-fill' },
        ]
    },
    {
        group: '住院报表',
        icon: 'bi-hospital',
        items: [
            { label: '出院结算报表',     file: 'cash/cash-discharge-settlement.html',     icon: 'bi-file-medical' },
            { label: '出院结算人次统计', file: 'cash/cash-discharge-person-count.html',   icon: 'bi-person-lines-fill' },
            { label: '收费员结账统计',   file: 'cash/cash-cashier-settlement.html',       icon: 'bi-cash-stack' },
            { label: '住院预交金统计',   file: 'cash/cash-inpatient-prepayment.html',     icon: 'bi-wallet2' },
            { label: '门诊财务报表',     file: 'cash/cash-outpatient-finance.html',       icon: 'bi-file-earmark-bar-graph' },
            { label: '院前转住院统计',   file: 'cash/cash-prehosp-trans.html',            icon: 'bi-hospital' },
            { label: '收据量明细',       file: 'cash/cash-receipt-detail.html',           icon: 'bi-receipt' },
            { label: '医保对账每日对比', file: 'cash/cash-mi-recon.html',                 icon: 'bi-shield-check' },
        ]
    },
    {
        group: '数据统计',
        icon: 'bi-bar-chart-steps',
        items: [
            { label: '运营数据统计', file: 'stat/stat-data-summary.html', icon: 'bi-clipboard2-data' },
        ]
    }
];

// ==================== 渲染菜单 ====================
function visibleItems(group) {
    return (group.items || []).filter(item => !item.hidden);
}

function renderMenu() {
    const nav = document.getElementById('sidebarNav');
    let html = '';
    menuConfig.forEach(group => {
        const items = visibleItems(group);
        if (items.length === 0) return;
        html += `<div class="menu-group">
            <div class="menu-group-title"><i class="bi ${group.icon}"></i> ${group.group}</div>`;
        items.forEach(item => {
            html += `<div class="menu-item" data-file="${item.file}" data-label="${item.label}">
                <i class="bi ${item.icon}"></i>
                <span class="menu-text">${item.label}</span>
            </div>`;
        });
        html += `</div>`;
    });
    nav.innerHTML = html;

    nav.querySelectorAll('.menu-item').forEach(el => {
        el.addEventListener('click', () => openPage(el.dataset.file, el.dataset.label));
    });
}

// ==================== 切换页面 ====================
function openPage(file, label) {
    // 更新标题
    document.getElementById('pageTitle').textContent = label;

    // 更新高亮
    document.querySelectorAll('.menu-item').forEach(el => el.classList.remove('active'));
    document.querySelector(`.menu-item[data-file="${file}"]`)?.classList.add('active');

    // 记住当前报表页，壳顶栏的 Mock 开关要按它同步
    currentFile = file;

    // 切换 iframe
    const iframe = document.getElementById('contentFrame');
    iframe.src = file;

    syncShellMock();

    // 移动端自动收起侧边栏
    if (window.innerWidth <= 768) {
        document.getElementById('sidebar').classList.add('collapsed');
    }
}

// ==================== Mock / 接口切换（壳顶栏） ====================
// 报表页在 iframe 中打开时，api-config.js 会把它那条标题栏整个隐藏掉
// （标题和页内 mock 开关在同一个 .page-title 容器里），所以壳顶栏必须提供同样的开关，
// 否则从 index.html 进入的报表就没法在 Mock / 真实接口之间切换。
//
// 状态按「报表页文件名」存 localStorage，与页内开关共用同一套 key
// （见 api-config.js 的 mockStorageKey），两边互相认。
let currentFile = '';

function mockKeyFor(file) {
    return 'reports_use_mock_' + (file.split('/').pop() || 'index');
}

function syncShellMock() {
    const toggle = document.getElementById('shellMockToggle');
    const status = document.getElementById('shellMockStatus');
    if (!toggle || !currentFile) {
        return;
    }
    const saved = localStorage.getItem(mockKeyFor(currentFile));
    // 该报表没记忆过就沿用全局默认值（api-config.js 里的 useMock）
    const enabled = saved === null ? API_CONFIG.useMock : saved === '1';
    toggle.checked = enabled;
    status.textContent = enabled ? 'Mock' : '接口';
    status.classList.toggle('off', !enabled);
}

document.getElementById('shellMockToggle').addEventListener('change', function () {
    const enabled = this.checked;
    localStorage.setItem(mockKeyFor(currentFile), enabled ? '1' : '0');
    document.getElementById('shellMockStatus').textContent = enabled ? 'Mock' : '接口';
    document.getElementById('shellMockStatus').classList.toggle('off', !enabled);
    // 重载当前报表页，让它按新开关重新取数
    // （不能改 src 加参数绕缓存：页内按 location.pathname 存 mock 记忆，加了 query 就换 key 了）
    const iframe = document.getElementById('contentFrame');
    try {
        iframe.contentWindow.location.reload();
    } catch (e) {
        iframe.src = currentFile;
    }
});

// ==================== 侧边栏折叠 ====================
document.getElementById('sidebarToggle').addEventListener('click', () => {
    document.getElementById('sidebar').classList.toggle('collapsed');
});

// ==================== 初始化 ====================
document.addEventListener('DOMContentLoaded', () => {
    renderMenu();

    // 默认打开第一个可见页面(hidden 的跳过)
    const firstGroup = menuConfig.find(group => visibleItems(group).length > 0);
    if (firstGroup) {
        const first = visibleItems(firstGroup)[0];
        openPage(first.file, first.label);
    }
});
