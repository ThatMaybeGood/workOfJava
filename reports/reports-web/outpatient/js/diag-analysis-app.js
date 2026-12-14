/**
 * 门诊诊断分析页面主逻辑
 * 时间 + 诊断名称模糊搜索下拉 + 就诊人次/诊断种类数卡片 + TOP N柱状图 + 三列表格
 */
class DiagAnalysisController {
    constructor() {
        const today = new Date();
        this.state = {
            startDate: this.formatDate(today),
            endDate: this.formatDate(today),
            diagName: '',
            topN: 10,
            currentPage: 1,
            pageSize: 10,
            total: 0,
            data: []
        };
        this.chart = null;
        this.diagPicker = null;
        this.init();
    }

    formatDate(date) {
        const y = date.getFullYear();
        const m = String(date.getMonth() + 1).padStart(2, '0');
        const d = String(date.getDate()).padStart(2, '0');
        return `${y}-${m}-${d}`;
    }

    async init() {
        this.bindEvents();
        this.initDatePicker();
        this.chart = echarts.init(document.getElementById('diagChart'));
        window.addEventListener('resize', () => this.chart && this.chart.resize());
        this.initDiagNamePicker([]);
        this.loadData();
    }

    bindEvents() {
        document.querySelectorAll('#timeFilter .filter-btn').forEach(btn => {
            btn.addEventListener('click', () => {
                document.querySelectorAll('#timeFilter .filter-btn').forEach(b => b.classList.remove('active'));
                btn.classList.add('active');
                const range = getDateRangeByTimeRange(btn.dataset.value);
                this.state.startDate = range.startDate;
                this.state.endDate = range.endDate;
                if (this.datePicker) {
                    this.datePicker.setDate([toFlatpickrDate(range.startDate), toFlatpickrDate(range.endDate)], false);
                }
                this.state.currentPage = 1;
                this.loadData();
            });
        });
        document.getElementById('topNSelect').addEventListener('change', (e) => {
            this.state.topN = e.target.value === 'all' ? 0 : parseInt(e.target.value, 10);
            this.loadData();
        });
        document.getElementById('pageSizeSelect').addEventListener('change', (e) => {
            this.state.pageSize = parseInt(e.target.value, 10);
            this.state.currentPage = 1;
            this.loadData();
        });
        document.getElementById('refreshBtn').addEventListener('click', () => this.loadData());
        document.getElementById('jumpPage').addEventListener('keydown', (e) => {
            if (e.key === 'Enter') jumpToPage();
        });
    }

    initDatePicker() {
        this.datePicker = flatpickr('#dateRange', {
            mode: 'range',
            dateFormat: 'Y/m/d',
            locale: 'zh',
            allowInput: false,
            defaultDate: [this.state.startDate, this.state.endDate],
            onChange: (dates) => {
                if (dates.length === 2) {
                    this.state.startDate = this.formatDate(dates[0]);
                    this.state.endDate = this.formatDate(dates[1]);
                    document.querySelectorAll('#timeFilter .filter-btn').forEach(b => b.classList.remove('active'));
                    this.state.currentPage = 1;
                    this.loadData();
                }
            }
        });
    }

    initDiagNamePicker(names) {
        const options = [{ value: '', label: '全部诊断' }].concat(
            (names || []).map(n => ({ value: n, label: n }))
        );
        if (this.diagPicker) {
            this.diagPicker.setOptions(options, this.state.diagName);
        } else {
            this.diagPicker = new FuzzySelect(document.getElementById('diagNameFuzzy'), {
                options,
                value: '',
                placeholder: '输入关键字搜索诊断',
                onChange: (val) => {
                    this.state.diagName = val || '';
                    this.state.currentPage = 1;
                    this.loadData();
                }
            });
        }
    }

    async loadData() {
        try {
            const body = await ReportAPI.getDiagAnalysisStats({
                startDate: this.state.startDate,
                endDate: this.state.endDate,
                diagName: this.state.diagName,
                topN: this.state.topN,
                page: this.state.currentPage,
                pageSize: this.state.pageSize
            });
            if (!body) return;
            this.initDiagNamePicker(body.diagNameOptions || []);
            this.renderOverview(body.overview || {});
            this.renderChart(body.topList || []);
            this.state.data = (body.table && body.table.list) || [];
            this.state.total = (body.table && body.table.total) || 0;
            this.renderTable();
            this.renderPagination();
        } catch (e) {
            console.error('门诊诊断分析查询失败:', e);
        }
    }

    renderOverview(ov) {
        document.getElementById('totalCount').textContent = Number(ov.totalCount || 0).toLocaleString();
        document.getElementById('distinctDiagCount').textContent = Number(ov.distinctDiagCount || 0).toLocaleString();
    }

    /** 横轴=诊断名称，竖轴=诊断人次 */
    renderChart(topList) {
        const names = topList.map(x => x.diagName || '-');
        const counts = topList.map(x => x.diagCount || 0);
        const option = {
            tooltip: {
                trigger: 'axis',
                axisPointer: { type: 'shadow' },
                formatter: (params) => {
                    const p = params[0];
                    return `${escHtml(p.name)}<br/>诊断人次：<b>${Number(p.value).toLocaleString()}</b>`;
                }
            },
            grid: { left: 40, right: 20, bottom: 20, top: 30, containLabel: true },
            xAxis: {
                type: 'category',
                data: names,
                axisLabel: {
                    interval: 0,
                    rotate: names.length > 8 ? 35 : 0,
                    width: 90,
                    overflow: 'truncate',
                    color: '#595959',
                    fontSize: 12
                },
                axisTick: { alignWithLabel: true }
            },
            yAxis: {
                type: 'value',
                name: '诊断人次',
                minInterval: 1,
                splitLine: { lineStyle: { color: '#f0f0f0' } }
            },
            dataZoom: names.length > 20 ? [{ type: 'slider', height: 16, bottom: 0 }] : [],
            series: [{
                type: 'bar',
                barMaxWidth: 36,
                itemStyle: {
                    borderRadius: [4, 4, 0, 0],
                    color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                        { offset: 0, color: '#40a9ff' },
                        { offset: 1, color: '#1890ff' }
                    ])
                },
                label: { show: names.length <= 20, position: 'top', fontSize: 11, color: '#595959' },
                data: counts
            }]
        };
        this.chart.setOption(option, true);
    }

    renderTable() {
        const tbody = document.getElementById('tableBody');
        if (!this.state.data.length) {
            tbody.innerHTML = '<tr><td colspan="3" class="text-center text-muted py-4">暂无数据</td></tr>';
            return;
        }
        tbody.innerHTML = this.state.data.map(row => `<tr>
            <td>${escHtml(row.statDate || '-')}</td>
            <td>${escHtml(row.diagName || '-')}</td>
            <td>${Number(row.diagCount || 0).toLocaleString()}</td>
        </tr>`).join('');
    }

    renderPagination() {
        const totalPages = Math.ceil(this.state.total / this.state.pageSize);
        const current = this.state.currentPage;
        let html = `<li class="page-item ${current <= 1 ? 'disabled' : ''}">
            <a class="page-link" href="#" onclick="diagAnalysisController.goToPage(${current - 1}); return false;"><</a></li>`;
        const maxVisible = 5;
        let start = Math.max(1, current - Math.floor(maxVisible / 2));
        let end = Math.min(totalPages, start + maxVisible - 1);
        start = Math.max(1, end - maxVisible + 1);
        if (start > 1) {
            html += `<li class="page-item"><a class="page-link" href="#" onclick="diagAnalysisController.goToPage(1); return false;">1</a></li>`;
            if (start > 2) html += `<li class="page-item disabled"><span class="page-link">...</span></li>`;
        }
        for (let i = start; i <= end; i++) {
            html += `<li class="page-item ${i === current ? 'active' : ''}">
                <a class="page-link" href="#" onclick="diagAnalysisController.goToPage(${i}); return false;">${i}</a></li>`;
        }
        if (end < totalPages) {
            if (end < totalPages - 1) html += `<li class="page-item disabled"><span class="page-link">...</span></li>`;
            html += `<li class="page-item"><a class="page-link" href="#" onclick="diagAnalysisController.goToPage(${totalPages}); return false;">${totalPages}</a></li>`;
        }
        html += `<li class="page-item ${current >= totalPages ? 'disabled' : ''}">
            <a class="page-link" href="#" onclick="diagAnalysisController.goToPage(${current + 1}); return false;">></a></li>`;
        document.getElementById('pagination').innerHTML = html;
        document.getElementById('pageInfo').textContent = `${this.state.pageSize}条/页 共${this.state.total}条`;
    }

    goToPage(page) {
        const totalPages = Math.ceil(this.state.total / this.state.pageSize);
        if (page < 1 || page > totalPages) return;
        this.state.currentPage = page;
        this.loadData();
    }
}

function exportDiagData() {
    const rows = diagAnalysisController.state.data;
    if (!rows.length) {
        alert('暂无数据可导出');
        return;
    }
    const aoa = [
        ['日期', '诊断名称', '诊断人次'],
        ...rows.map(r => [r.statDate || '-', r.diagName || '-', r.diagCount || 0])
    ];
    const ws = XLSX.utils.aoa_to_sheet(aoa);
    ws['!cols'] = [{ wch: 16 }, { wch: 36 }, { wch: 14 }];
    const wb = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(wb, ws, '诊断汇总明细');
    XLSX.writeFile(wb, `门诊诊断分析_${new Date().toISOString().slice(0, 10).replace(/-/g, '')}.xlsx`);
}

function jumpToPage() {
    const input = document.getElementById('jumpPage');
    const page = parseInt(input.value, 10);
    if (page) diagAnalysisController.goToPage(page);
    input.value = '';
}

const diagAnalysisController = new DiagAnalysisController();
