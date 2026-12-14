/**
 * 患者画像页面主逻辑
 */
class PatientPortraitController {
    constructor() {
        const today = this.formatDate(new Date());
        this.state = {
            patientType: 'outp',
            timeRange: 'today',
            startDate: today,
            endDate: today,
            deptName: '',
            deptCode: ''
        };
        this.charts = {};
        this.lastChartData = null;

        this.init();
    }

    formatDate(date) {
        const y = date.getFullYear();
        const m = String(date.getMonth() + 1).padStart(2, '0');
        const d = String(date.getDate()).padStart(2, '0');
        return `${y}-${m}-${d}`;
    }

    async init() {
        this.initCharts();
        this.bindEvents();
        this.initDateRangePicker();
        await this.initDeptSelect();
        this.loadData();
    }

    initCharts() {
        this.charts.age = echarts.init(document.getElementById('ageChart'));
        this.charts.insurance = echarts.init(document.getElementById('insuranceChart'));
        this.charts.identity = echarts.init(document.getElementById('identityChart'));
        this.charts.registerOrigin = echarts.init(document.getElementById('registerOriginChart'));
        this.charts.archiveOrigin = echarts.init(document.getElementById('archiveOriginChart'));

        window.addEventListener('resize', () => {
            Object.values(this.charts).forEach(chart => chart.resize());
        });

        const compactMq = window.matchMedia('(max-width: 1300px)');
        compactMq.addEventListener('change', () => {
            if (this.lastChartData) {
                this.renderCharts(this.lastChartData);
            }
        });
    }

    async initDeptSelect(options = {}) {
        this.deptInfo = await initDeptSelect({
            selectId: 'deptSelect',
            deptType: 0,
            showAll: true,
            allCode: '0000',
            allText: '全部',
            onChange: (dept) => {
                this.state.deptName = dept.deptName === '全部' ? '' : dept.deptName;
                this.state.deptCode = dept.deptCode === '0000' ? '' : dept.deptCode;
                this.loadData();
            },
            ...options
        });
    }

    bindEvents() {
        // 患者类型切换
        document.querySelectorAll('.patient-type-tab').forEach(tab => {
            tab.addEventListener('click', (e) => this.handlePatientTypeChange(e));
        });

        // 时间筛选
        document.querySelectorAll('#timeFilter .filter-btn').forEach(btn => {
            btn.addEventListener('click', (e) => this.handleTimeFilter(e));
        });

    }

    initDateRangePicker() {
        const dateRangeInput = document.getElementById('dateRange');
        if (!dateRangeInput) return;

        const today = this.formatDate(new Date()).replace(/-/g, '/');
        this.datePicker = flatpickr(dateRangeInput, {
            mode: 'range',
            dateFormat: 'Y/m/d',
            defaultDate: [today, today],
            locale: 'zh',
            allowInput: false,
            onChange: (selectedDates) => {
                if (selectedDates.length === 2) {
                    this.state.startDate = this.formatDate(selectedDates[0]);
                    this.state.endDate = this.formatDate(selectedDates[1]);
                    this.loadData();
                }
            }
        });
    }

    handlePatientTypeChange(e) {
        const tab = e.target;
        document.querySelectorAll('.patient-type-tab').forEach(t => t.classList.remove('active'));
        tab.classList.add('active');
        this.state.patientType = tab.dataset.type;
        const originChartsRow = document.getElementById('originChartsRow');
        if (originChartsRow) {
            originChartsRow.style.display = this.state.patientType === 'inp' ? 'none' : '';
        }
        this.loadData();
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
        this.loadData();
    }

    async loadData() {
        try {
            const body = await ReportAPI.getPatientPortrait({
                patientType: this.state.patientType,
                startDate: this.state.startDate,
                endDate: this.state.endDate,
                deptName: this.state.deptName,
                deptCode: this.state.deptCode
            });
            this.lastChartData = body || {};
            this.renderSummary(body && body.summary, body && body.ageAnalysis);
            this.renderCharts(this.lastChartData);
        } catch (error) {
            console.error('Load patient portrait data failed:', error);
        }
    }

    renderCharts(data) {
        this.renderAgeChart(data.ageAnalysis || { categories: [], archiveData: [], outpatientData: [] });
        this.renderPieChart(this.charts.insurance, data.insuranceAnalysis || [], '患者医保身份构成分析');
        this.renderPieChart(this.charts.identity, data.identityAnalysis || [], '患者身份类别构成分析');
        if (this.state.patientType !== 'inp') {
            this.renderPieChart(this.charts.registerOrigin, data.registerOriginAnalysis || [], '挂号患者归属地分析');
            this.renderPieChart(this.charts.archiveOrigin, data.archiveOriginAnalysis || [], '建档患者归属地分析');
        }
    }

    renderSummary(summary, ageData) {
        const isOutpatient = this.state.patientType !== 'inp';
        const sum = arr => (arr || []).reduce((s, v) => s + (Number(v) || 0), 0);
        const archiveVal = summary && summary.archiveCount != null ? summary.archiveCount : sum(ageData && ageData.archiveData);
        const outpatientVal = summary && summary.outpatientCount != null ? summary.outpatientCount : sum(ageData && ageData.outpatientData);
        document.getElementById('archiveTotal').textContent = Number(archiveVal || 0).toLocaleString();
        document.getElementById('outpatientTotal').textContent = Number(outpatientVal || 0).toLocaleString();
        const cardCol = document.getElementById('outpatientCardCol');
        if (cardCol) cardCol.style.display = isOutpatient ? '' : 'none';
    }

    renderAgeChart(ageData) {
        const categories = (ageData && ageData.categories) ? ageData.categories : [];
        const archiveData = (ageData && ageData.archiveData) ? ageData.archiveData : [];
        const outpatientData = (ageData && ageData.outpatientData) ? ageData.outpatientData : [];
        const isOutpatient = this.state.patientType !== 'inp';
        const option = {
            tooltip: {
                trigger: 'axis',
                axisPointer: { type: 'cross' }
            },
            legend: {
                data: isOutpatient ? ['建档量', '门诊量'] : ['建档量'],
                right: 60,
                top: 0
            },
            grid: {
                left: 60,
                right: 60,
                bottom: 30,
                top: 40,
                containLabel: true
            },
            xAxis: {
                type: 'category',
                data: categories,
                axisLine: { lineStyle: { color: '#d9d9d9' } },
                axisLabel: { color: '#8c8c8c' }
            },
            yAxis: [
                {
                    type: 'value',
                    name: '人次',
                    position: 'left',
                    axisLine: { show: false },
                    axisTick: { show: false },
                    splitLine: { lineStyle: { color: '#f0f0f0' } },
                    axisLabel: { color: '#8c8c8c' }
                },
                isOutpatient ? {
                    type: 'value',
                    name: '人',
                    position: 'right',
                    axisLine: { show: false },
                    axisTick: { show: false },
                    splitLine: { show: false },
                    axisLabel: { color: '#8c8c8c' }
                } : null
            ].filter(Boolean),
            series: [
                {
                    name: '建档量',
                    type: 'bar',
                    barWidth: '40%',
                    itemStyle: { color: '#1890ff' },
                    data: archiveData,
                    label: {
                        show: true,
                        position: 'top',
                        color: '#1890ff',
                        fontSize: 11
                    }
                },
                ...(isOutpatient ? [{
                    name: '门诊量',
                    type: 'line',
                    yAxisIndex: 1,
                    smooth: false,
                    itemStyle: { color: '#fa8c16' },
                    lineStyle: { color: '#fa8c16', width: 2 },
                    symbol: 'circle',
                    symbolSize: 6,
                    data: outpatientData
                }] : [])
            ]
        };
        this.charts.age.setOption(option, true);
    }

    renderPieChart(chart, data, title) {
        const colors = ['#1890ff', '#52c41a', '#13c2c2', '#faad14', '#f5222d', '#722ed1', '#eb2f96', '#fa541c'];
        const chartData = (data && Array.isArray(data)) ? data : [];
        const legendData = chartData.map(item => item.name);
        const compact = window.matchMedia('(max-width: 1300px)').matches;
        const legend = compact
            ? { orient: 'horizontal', bottom: 0, itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 11 }, data: legendData }
            : { orient: 'vertical', right: 10, top: 'center', itemWidth: 10, itemHeight: 10, textStyle: { color: '#595959', fontSize: 12 }, data: legendData };
        const radius = compact ? ['34%', '52%'] : ['42%', '66%'];
        const center = compact ? ['50%', '46%'] : ['35%', '58%'];
        const pieTotal = chartData.reduce((s, item) => s + (Number(item.value) || 0), 0);
        const option = {
            title: {
                text: title,
                subtext: `合计 ${pieTotal.toLocaleString()} 人次（占比按本图合计计算）`,
                left: 'left',
                top: 0,
                textStyle: {
                    fontSize: 14,
                    fontWeight: 600,
                    color: '#262626'
                },
                subtextStyle: {
                    fontSize: 11,
                    color: '#8c8c8c'
                }
            },
            tooltip: {
                trigger: 'item',
                formatter: '{b}: {c} ({d}%)'
            },
            legend,
            color: colors,
            series: [
                {
                    type: 'pie',
                    radius,
                    center,
                    avoidLabelOverlap: true,
                    label: {
                        show: true,
                        formatter: '{c}\n({d}%)',
                        fontSize: 11,
                        color: '#595959'
                    },
                    labelLine: {
                        show: true,
                        length: 10,
                        length2: 10
                    },
                    data: chartData
                }
            ]
        };
        chart.setOption(option, true);
    }
}

const patientPortraitController = new PatientPortraitController();
