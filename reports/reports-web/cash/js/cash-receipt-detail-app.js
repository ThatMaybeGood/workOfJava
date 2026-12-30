/**
 * 收据量明细
 * 日期(或月份)×操作员，小计=挂号量+收据张数-有效挂号量，合计=小计+退费张数+自助结算发票打印
 */
class ReceiptDetailApp {
    constructor() {
        this.columns = [
            { key: 'itemDate', label: '日期' },
            { key: 'operNo', label: '工号' },
            { key: 'operName', label: '姓名' },
            { key: 'regCnt', label: '挂号量' },
            { key: 'rcptCnt', label: '收据张数' },
            { key: 'validRegCnt', label: '有效挂号量' },
            { key: 'subtotal', label: '小计' },
            { key: 'refundCnt', label: '退费张数' },
            { key: 'selfPrintCnt', label: '自助结算发票打印' },
            { key: 'total', label: '合计' }
        ];
        this.sumKeys = ['regCnt', 'rcptCnt', 'validRegCnt', 'subtotal', 'refundCnt', 'selfPrintCnt', 'total'];
        this.state = {
            timeDimension: 'day',
            startDate: '',
            endDate: '',
            operatorNo: '',
            page: 1,
            pageSize: this.fitPageSize(),
            manualPageSize: false,
            allList: []
        };
        this.datePicker = null;
        this.monthPicker = null;
        this.syncPageSizeSelect();
        window.addEventListener('resize', () => {
            if (this.state.manualPageSize) return;
            const size = this.fitPageSize();
            if (size !== this.state.pageSize) {
                this.state.pageSize = size;
                this.state.page = 1;
                this.syncPageSizeSelect();
                this.renderBody();
            }
        });
        this.bindEvents();
        this.initDatePicker();
        this.load();
    }

    /** 按可视高度估算每页条数：预留筛选区/表头/分页及底部两行合计的高度 */
    fitPageSize() {
        const rows = Math.floor((window.innerHeight - 320) / 40);
        return Math.min(50, Math.max(5, rows || 10));
    }

    syncPageSizeSelect() {
        const sel = document.getElementById('pageSizeSelect');
        sel.querySelectorAll('option[data-auto="1"]').forEach(o => o.remove());
        const size = String(this.state.pageSize);
        if (!Array.from(sel.options).some(o => o.value === size)) {
            const opt = document.createElement('option');
            opt.value = size;
            opt.textContent = `${size}条/页`;
            opt.dataset.auto = '1';
            sel.insertBefore(opt, sel.firstChild);
        }
        sel.value = size;
    }

    bindEvents() {
        document.querySelectorAll('#timeDimensionFilter .filter-btn').forEach(btn => {
            btn.addEventListener('click', () => {
                if (btn.dataset.value === this.state.timeDimension) return;
                document.querySelectorAll('#timeDimensionFilter .filter-btn').forEach(b => b.classList.remove('active'));
                btn.classList.add('active');
                this.state.timeDimension = btn.dataset.value;
                this.state.page = 1;
                this.resetDatePicker();
                this.load();
            });
        });
        this.operatorPicker = new FuzzySelect(document.getElementById('operatorFilter'), {
            options: [{ value: '', label: '全部' }],
            value: '',
            placeholder: '全部(可搜姓名/工号)',
            onChange: (val) => {
                val = val || '';
                if (val === this.state.operatorNo) return;
                this.state.operatorNo = val;
                this.state.page = 1;
                this.load();
            }
        });
        document.getElementById('pageSizeSelect').addEventListener('change', (e) => {
            this.state.pageSize = parseInt(e.target.value, 10);
            this.state.manualPageSize = true;
            this.state.page = 1;
            this.renderBody();
        });
        document.getElementById('jumpBtn').addEventListener('click', () => this.jumpToPage());
        document.getElementById('jumpPage').addEventListener('keydown', (e) => {
            if (e.key === 'Enter') this.jumpToPage();
        });
        document.getElementById('exportBtn').addEventListener('click', () => this.exportMain());
    }

    formatDate(d, sep = '-') {
        return d.getFullYear() + sep + String(d.getMonth() + 1).padStart(2, '0') + sep + String(d.getDate()).padStart(2, '0');
    }

    initDatePicker() {
        const yesterday = new Date();
        yesterday.setDate(yesterday.getDate() - 1);
        this.state.startDate = this.formatDate(yesterday);
        this.state.endDate = this.formatDate(yesterday);
        this.datePicker = flatpickr(document.getElementById('dateRange'), {
            mode: 'range',
            dateFormat: 'Y/m/d',
            defaultDate: [this.formatDate(yesterday, '/'), this.formatDate(yesterday, '/')],
            locale: 'zh',
            allowInput: false,
            onChange: (selectedDates) => {
                if (selectedDates.length === 2) {
                    this.state.startDate = this.formatDate(selectedDates[0]);
                    this.state.endDate = this.formatDate(selectedDates[1]);
                    this.state.page = 1;
                    this.load();
                }
            }
        });
    }

    resetDatePicker() {
        const monthMode = this.state.timeDimension === 'month';
        const dateRangeInput = document.getElementById('dateRange');
        const monthWrap = document.getElementById('monthRangePicker');
        if (this.datePicker) { this.datePicker.destroy(); this.datePicker = null; }
        if (this.monthPicker) { this.monthPicker.destroy(); this.monthPicker = null; }

        if (monthMode) {
            dateRangeInput.parentElement.style.display = 'none';
            monthWrap.style.display = '';
            const s = new Date(this.state.startDate + 'T00:00:00');
            const e = new Date(this.state.endDate + 'T00:00:00');
            this.state.startDate = this.formatDate(new Date(s.getFullYear(), s.getMonth(), 1));
            this.state.endDate = this.formatDate(new Date(e.getFullYear(), e.getMonth() + 1, 0));
            this.monthPicker = new MonthRangePicker(monthWrap, {
                start: this.state.startDate.slice(0, 7),
                end: this.state.endDate.slice(0, 7),
                onConfirm: (start, end) => {
                    const [sy, sm] = start.split('-').map(Number);
                    const [ey, em] = end.split('-').map(Number);
                    this.state.startDate = this.formatDate(new Date(sy, sm - 1, 1));
                    this.state.endDate = this.formatDate(new Date(ey, em, 0));
                    this.state.page = 1;
                    this.load();
                }
            });
            return;
        }

        monthWrap.style.display = 'none';
        dateRangeInput.parentElement.style.display = '';
        this.datePicker = flatpickr(dateRangeInput, {
            mode: 'range',
            dateFormat: 'Y/m/d',
            defaultDate: [this.state.startDate.replace(/-/g, '/'), this.state.endDate.replace(/-/g, '/')],
            locale: 'zh',
            allowInput: false,
            onChange: (selectedDates) => {
                if (selectedDates.length === 2) {
                    this.state.startDate = this.formatDate(selectedDates[0]);
                    this.state.endDate = this.formatDate(selectedDates[1]);
                    this.state.page = 1;
                    this.load();
                }
            }
        });
    }

    refreshOperatorOptions(operators) {
        if (!this.operatorPicker) return;
        const options = [{ value: '', label: '全部' }].concat((operators || []).map(o => ({
            value: o.operNo,
            label: o.operName || o.operNo
        })));
        this.operatorPicker.setOptions(options, this.state.operatorNo);
    }

    async load() {
        this.renderHead();
        try {
            const body = await ReportAPI.getReceiptDetail({
                timeDimension: this.state.timeDimension,
                startDate: this.state.startDate,
                endDate: this.state.endDate,
                operatorNo: this.state.operatorNo
            });
            this.state.allList = body.list || [];
            this.refreshOperatorOptions(body.operators || []);
        } catch (error) {
            console.error('Load receipt detail failed:', error);
            this.state.allList = [];
        }
        this.renderBody();
    }

    renderHead() {
        document.getElementById('tableHead').innerHTML =
            '<tr>' + this.columns.map(c => `<th>${c.label}</th>`).join('') + '</tr>';
    }

    calcSpans(list) {
        const spans = list.map(() => 1);
        let i = 0;
        while (i < list.length) {
            let j = i;
            while (j + 1 < list.length && list[j + 1].itemDate === list[i].itemDate) j++;
            spans[i] = j - i + 1;
            for (let r = i + 1; r <= j; r++) spans[r] = 0;
            i = j + 1;
        }
        return spans;
    }

    renderBody() {
        const all = this.state.allList;
        const start = (this.state.page - 1) * this.state.pageSize;
        const list = all.slice(start, start + this.state.pageSize);
        document.getElementById('tableEmpty').classList.toggle('d-none', all.length > 0);
        const spans = this.calcSpans(list);
        let html = list.map((row, i) => '<tr>' + this.columns.map(c => {
            if (c.key === 'itemDate') {
                return spans[i] ? `<td rowspan="${spans[i]}">${escHtml(row.itemDate)}</td>` : '';
            }
            const emptyVal = (c.key === 'operNo' || c.key === 'operName') ? '' : 0;
            return `<td>${escHtml(row[c.key] == null ? emptyVal : row[c.key])}</td>`;
        }).join('') + '</tr>').join('');

        if (all.length > 0) {
            const sumRow = (label, rows, cls) => {
                const sums = {};
                this.sumKeys.forEach(k => {
                    sums[k] = rows.reduce((s, r) => s + (Number(r[k]) || 0), 0);
                });
                return `<tr class="${cls} fw-bold sticky-total">` + this.columns.map(c =>
                    c.key === 'itemDate' ? `<td>${label}</td>` : `<td>${sums[c.key] != null ? sums[c.key] : ''}</td>`
                ).join('') + '</tr>';
            };
            html += sumRow('本页合计', list, 'table-light');
            html += sumRow('总计', all, 'table-secondary');
        }
        document.getElementById('tableBody').innerHTML = html;
        const stickyRows = document.querySelectorAll('#tableBody tr.sticky-total');
        if (stickyRows.length === 2) {
            const h = stickyRows[1].offsetHeight + 'px';
            stickyRows[0].querySelectorAll('td').forEach(td => td.style.bottom = h);
        }
        this.renderPagination();
    }

    renderPagination() {
        const total = this.state.allList.length;
        const pages = Math.max(1, Math.ceil(total / this.state.pageSize));
        if (this.state.page > pages) this.state.page = pages;
        document.getElementById('pageInfo').textContent = `${this.state.pageSize}条/页 共${total}条 共${pages}页`;
        const pager = document.getElementById('pagination');
        pager.innerHTML = '';
        const mk = (label, page, disabled, active) => {
            const li = document.createElement('li');
            li.className = `page-item${disabled ? ' disabled' : ''}${active ? ' active' : ''}`;
            li.innerHTML = `<a class="page-link" href="#">${label}</a>`;
            if (!disabled && !active) {
                li.addEventListener('click', (e) => {
                    e.preventDefault();
                    this.state.page = page;
                    this.renderBody();
                });
            }
            return li;
        };
        pager.appendChild(mk('上一页', this.state.page - 1, this.state.page <= 1, false));
        windowPages(this.state.page, pages).forEach(p => {
            if (p === '...') {
                const li = document.createElement('li');
                li.className = 'page-item disabled';
                li.innerHTML = '<span class="page-link">…</span>';
                pager.appendChild(li);
            } else {
                pager.appendChild(mk(p, p, false, p === this.state.page));
            }
        });
        pager.appendChild(mk('下一页', this.state.page + 1, this.state.page >= pages, false));
    }

    jumpToPage() {
        const input = document.getElementById('jumpPage');
        const page = parseInt(input.value, 10);
        const pages = Math.max(1, Math.ceil(this.state.allList.length / this.state.pageSize));
        if (page >= 1 && page <= pages) {
            this.state.page = page;
            this.renderBody();
        }
        input.value = '';
    }

    exportMain() {
        const rows = this.state.allList.map(r => {
            const o = {};
            this.columns.forEach(c => o[c.label] = r[c.key]);
            return o;
        });
        const ws = XLSX.utils.json_to_sheet(rows, { header: this.columns.map(c => c.label) });
        const wb = XLSX.utils.book_new();
        XLSX.utils.book_append_sheet(wb, ws, '收据量明细');
        const fileName = `收据量明细_${this.state.startDate}_${this.state.endDate}.xlsx`;
        XLSX.writeFile(wb, fileName);
    }
}

function windowPages(current, pages) {
    if (pages <= 7) return Array.from({ length: pages }, (_, i) => i + 1);
    if (current <= 4) return [1, 2, 3, 4, 5, '...', pages];
    if (current >= pages - 3) return [1, '...', pages - 4, pages - 3, pages - 2, pages - 1, pages];
    return [1, '...', current - 1, current, current + 1, '...', pages];
}

document.addEventListener('DOMContentLoaded', () => new ReceiptDetailApp());
