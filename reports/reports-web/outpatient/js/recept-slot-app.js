/**
 * 挂号接诊时段分析页面主逻辑
 * 单张双折线趋势图：横轴固定 08:00~18:00 每小时一个点，纵轴为对应时段挂号/接诊人次
 */
class ReceptSlotController {
    constructor() {
        const today = new Date();
        this.state = {
            startDate: this.formatDate(today),
            endDate: this.formatDate(today),
            deptCode: '',
            doctorCode: ''
        };
        this.chart = null;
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
        this.chart = echarts.init(document.getElementById('slotChart'));
        window.addEventListener('resize', () => this.chart && this.chart.resize());
        await this.initDeptSelect();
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
                this.loadData();
            });
        });
        document.getElementById('refreshBtn').addEventListener('click', () => this.loadData());
        if (typeof bootstrap !== 'undefined') {
            document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(el => new bootstrap.Tooltip(el));
        }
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
                    this.loadData();
                }
            }
        });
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
                this.state.deptCode = dept.deptCode === '0000' ? '' : dept.deptCode;
                this.loadData();
            }
        });
    }

    async loadData() {
        try {
            const body = await ReportAPI.getReceptSlotStats({
                startDate: this.state.startDate,
                endDate: this.state.endDate,
                deptCode: this.state.deptCode
            });
            if (!body) return;
            this.renderChart(body.chart || {});
        } catch (e) {
            console.error('挂号接诊时段分析查询失败:', e);
        }
    }

    renderChart(chart) {
        const option = {
            tooltip: {
                trigger: 'axis',
                axisPointer: { type: 'line' },
                formatter: (params) => {
                    if (!params || !params.length) return '';
                    const endHour = parseInt(params[0].axisValue, 10);
                    const range = `${String(endHour - 1).padStart(2, '0')}:00 ~ ${params[0].axisValue}`;
                    const lines = params.map(p => `${p.marker}${p.seriesName}：<b>${Number(p.value || 0).toLocaleString()}</b> 人次`);
                    return `时段：${range}<br/>${lines.join('<br/>')}`;
                }
            },
            legend: {
                top: 10,
                right: 30,
                itemWidth: 18,
                textStyle: { fontSize: 13, color: '#595959' },
                data: ['挂号人次', '接诊人次']
            },
            grid: { left: 60, right: 50, bottom: 45, top: 60, containLabel: true },
            xAxis: {
                type: 'category',
                boundaryGap: false,
                data: chart.slots || [],
                axisLine: { lineStyle: { color: '#d9d9d9' } },
                axisLabel: { color: '#595959', fontSize: 13, interval: 0 }
            },
            yAxis: {
                type: 'value',
                name: '人次',
                minInterval: 1,
                axisLine: { show: false },
                axisTick: { show: false },
                splitLine: { lineStyle: { color: '#f0f0f0' } },
                axisLabel: { color: '#8c8c8c' }
            },
            series: [
                {
                    name: '挂号人次',
                    type: 'line',
                    smooth: true,
                    symbol: 'circle',
                    symbolSize: 7,
                    lineStyle: { width: 3, color: '#1890ff' },
                    itemStyle: { color: '#1890ff' },
                    areaStyle: {
                        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                            { offset: 0, color: 'rgba(24, 144, 255, 0.35)' },
                            { offset: 1, color: 'rgba(24, 144, 255, 0.02)' }
                        ])
                    },
                    data: chart.regCounts || []
                },
                {
                    name: '接诊人次',
                    type: 'line',
                    smooth: true,
                    symbol: 'circle',
                    symbolSize: 7,
                    lineStyle: { width: 3, color: '#fa8c16' },
                    itemStyle: { color: '#fa8c16' },
                    areaStyle: {
                        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                            { offset: 0, color: 'rgba(250, 140, 22, 0.30)' },
                            { offset: 1, color: 'rgba(250, 140, 22, 0.02)' }
                        ])
                    },
                    data: chart.receptCounts || []
                }
            ]
        };
        this.chart.setOption(option, true);
    }
}

const receptSlotController = new ReceptSlotController();
