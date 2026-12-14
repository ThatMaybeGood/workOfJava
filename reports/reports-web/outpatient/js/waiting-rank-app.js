/**
 * 候诊排行分析页面主逻辑
 * 顶部卡片取全院口径(仅随日期变化)，下方表格按科室聚合(科室筛选只过滤表格)
 */
class WaitingRankController {
    constructor() {
        const today = this.formatDate(new Date());
        this.state = {
            timeRange: 'today',
            startDate: today,
            endDate: today,
            deptCode: '',
            sortField: 'avgWaitingTime',
            sortDir: 'asc',
            currentPage: 1,
            pageSize: 10,
            total: 0,
            data: [],
            overview: null
        };
        this.datePicker = null;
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
        this.initDateRangePicker();
        await this.initDeptSelect();
        this.loadData(true);
    }

    async initDeptSelect() {
        await initDeptSelect({
            selectId: 'deptSelect',
            deptType: 0,
            showAll: true,
            allCode: '0000',
            allText: '全部',
            triggerDefault: false,
            onChange: (dept) => {
                // 科室筛选只过滤下方表格，顶部全院卡片保持不变
                this.state.deptCode = dept.deptCode === '0000' ? '' : dept.deptCode;
                this.state.currentPage = 1;
                this.loadData(false);
            }
        });
    }

    bindEvents() {
        document.querySelectorAll('#timeFilter .filter-btn').forEach(btn => {
            btn.addEventListener('click', (e) => this.handleTimeFilter(e));
        });
        document.getElementById('pageSizeSelect').addEventListener('change', (e) => {
            this.state.pageSize = parseInt(e.target.value, 10);
            this.state.currentPage = 1;
            this.loadData(false);
        });
        document.querySelectorAll('#waitingTable .sortable').forEach(th => {
            th.addEventListener('click', () => this.handleSort(th.dataset.column));
        });
        document.getElementById('refreshBtn').addEventListener('click', () => this.loadData(true));
        document.getElementById('jumpPage').addEventListener('keydown', (e) => {
            if (e.key === 'Enter') jumpToPage();
        });
        if (typeof bootstrap !== 'undefined') {
            document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(el => new bootstrap.Tooltip(el));
        }
    }

    handleTimeFilter(e) {
        const btn = e.target;
        document.querySelectorAll('#timeFilter .filter-btn').forEach(b => b.classList.remove('active'));
        btn.classList.add('active');
        const range = getDateRangeByTimeRange(btn.dataset.value);
        this.state.timeRange = btn.dataset.value;
        this.state.startDate = range.startDate;
        this.state.endDate = range.endDate;
        if (this.datePicker) {
            this.datePicker.setDate([toFlatpickrDate(range.startDate), toFlatpickrDate(range.endDate)], false);
        }
        this.state.currentPage = 1;
        this.loadData(true);
    }

    initDateRangePicker() {
        const today = this.formatDate(new Date()).replace(/-/g, '/');
        this.datePicker = flatpickr('#dateRange', {
            mode: 'range',
            dateFormat: 'Y/m/d',
            locale: 'zh',
            allowInput: false,
            defaultDate: [today, today],
            onChange: (dates) => {
                if (dates.length === 2) {
                    this.state.startDate = this.formatDate(dates[0]);
                    this.state.endDate = this.formatDate(dates[1]);
                    document.querySelectorAll('#timeFilter .filter-btn').forEach(b => b.classList.remove('active'));
                    this.state.currentPage = 1;
                    this.loadData(true);
                }
            }
        });
    }

    handleSort(column) {
        if (this.state.sortField === column) {
            this.state.sortDir = this.state.sortDir === 'asc' ? 'desc' : 'asc';
        } else {
            this.state.sortField = column;
            this.state.sortDir = column === 'waitingCount' ? 'desc' : 'asc';
        }
        this.state.currentPage = 1;
        this.syncSortIcons();
        this.loadData(false);
    }

    syncSortIcons() {
        document.querySelectorAll('#waitingTable .sortable').forEach(th => {
            const icon = th.querySelector('i');
            const active = th.dataset.column === this.state.sortField;
            th.classList.toggle('asc', active && this.state.sortDir === 'asc');
            th.classList.toggle('desc', active && this.state.sortDir === 'desc');
            icon.className = !active ? 'bi bi-arrow-down-up'
                : (this.state.sortDir === 'asc' ? 'bi bi-arrow-up' : 'bi bi-arrow-down');
        });
    }

    async loadData(refreshOverview) {
        try {
            const body = await ReportAPI.getWaitingRankStats({
                timeRange: this.state.timeRange,
                startDate: this.state.startDate,
                endDate: this.state.endDate,
                deptCode: this.state.deptCode,
                sortField: this.state.sortField,
                sortDir: this.state.sortDir,
                page: this.state.currentPage,
                pageSize: this.state.pageSize
            });
            if (!body) return;
            if (refreshOverview || !this.state.overview) {
                this.state.overview = body.overview || {};
                this.renderOverview(this.state.overview);
            }
            this.state.data = (body.table && body.table.list) || [];
            this.state.total = (body.table && body.table.total) || 0;
            this.renderTable();
            this.renderPagination();
        } catch (e) {
            console.error('候诊排行分析查询失败:', e);
        }
    }

    renderOverview(data) {
        document.getElementById('avgWaitingTime').textContent = Number(data.avgWaitingTime || 0).toFixed(2);
        document.getElementById('waitingCount').textContent = Number(data.waitingCount || 0).toLocaleString();
    }

    renderTable() {
        const tbody = document.getElementById('tableBody');
        if (!this.state.data.length) {
            tbody.innerHTML = '<tr><td colspan="5" class="text-center text-muted py-4">暂无数据</td></tr>';
            return;
        }
        tbody.innerHTML = this.state.data.map(row => {
            const rank = row.rankNum || 0;
            const topClass = rank >= 1 && rank <= 3 ? ` top-${rank}` : '';
            return `<tr>
                <td class="text-center"><span class="rank-badge${topClass}">${rank || '-'}</span></td>
                <td>${escHtml(row.deptCode)}</td>
                <td>${escHtml(row.deptName)}</td>
                <td>${Number(row.avgWaitingTime || 0).toFixed(2)}</td>
                <td>${Number(row.waitingCount || 0).toLocaleString()}</td>
            </tr>`;
        }).join('');
    }

    renderPagination() {
        const totalPages = Math.ceil(this.state.total / this.state.pageSize);
        const current = this.state.currentPage;
        let html = `<li class="page-item ${current <= 1 ? 'disabled' : ''}">
            <a class="page-link" href="#" onclick="waitingRankController.goToPage(${current - 1}); return false;"><</a></li>`;
        const maxVisible = 5;
        let start = Math.max(1, current - Math.floor(maxVisible / 2));
        let end = Math.min(totalPages, start + maxVisible - 1);
        start = Math.max(1, end - maxVisible + 1);
        if (start > 1) {
            html += `<li class="page-item"><a class="page-link" href="#" onclick="waitingRankController.goToPage(1); return false;">1</a></li>`;
            if (start > 2) html += `<li class="page-item disabled"><span class="page-link">...</span></li>`;
        }
        for (let i = start; i <= end; i++) {
            html += `<li class="page-item ${i === current ? 'active' : ''}">
                <a class="page-link" href="#" onclick="waitingRankController.goToPage(${i}); return false;">${i}</a></li>`;
        }
        if (end < totalPages) {
            if (end < totalPages - 1) html += `<li class="page-item disabled"><span class="page-link">...</span></li>`;
            html += `<li class="page-item"><a class="page-link" href="#" onclick="waitingRankController.goToPage(${totalPages}); return false;">${totalPages}</a></li>`;
        }
        html += `<li class="page-item ${current >= totalPages ? 'disabled' : ''}">
            <a class="page-link" href="#" onclick="waitingRankController.goToPage(${current + 1}); return false;">></a></li>`;
        document.getElementById('pagination').innerHTML = html;
        document.getElementById('pageInfo').textContent = `${this.state.pageSize}条/页 共${this.state.total}条`;
    }

    goToPage(page) {
        const totalPages = Math.ceil(this.state.total / this.state.pageSize);
        if (page < 1 || page > totalPages) return;
        this.state.currentPage = page;
        this.loadData(false);
    }
}

function exportData() {
    const rows = waitingRankController.state.data;
    if (!rows.length) {
        alert('暂无数据可导出');
        return;
    }
    const aoa = [
        ['排名', '科室编码', '科室名称', '平均等候时长(分钟)', '等候人数(人)'],
        ...rows.map(r => [r.rankNum, r.deptCode, r.deptName, r.avgWaitingTime, r.waitingCount])
    ];
    const ws = XLSX.utils.aoa_to_sheet(aoa);
    ws['!cols'] = [{ wch: 8 }, { wch: 14 }, { wch: 26 }, { wch: 22 }, { wch: 16 }];
    const wb = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(wb, ws, '候诊排行');
    XLSX.writeFile(wb, `候诊排行分析_${new Date().toISOString().slice(0, 10).replace(/-/g, '')}.xlsx`);
}

function jumpToPage() {
    const input = document.getElementById('jumpPage');
    const page = parseInt(input.value, 10);
    if (page) waitingRankController.goToPage(page);
    input.value = '';
}

const waitingRankController = new WaitingRankController();
