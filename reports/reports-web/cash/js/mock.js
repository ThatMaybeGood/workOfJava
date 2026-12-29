/**
 * Mock 数据服务
 * 出院结算报表模拟数据
 */
const MockService = {
    /**
     * 获取出院结算概览数据
     */
    getDischargeSettlementOverview() {
        return new Promise((resolve) => {
            setTimeout(() => {
                resolve({
                    code: 200,
                    data: {
                        totalDischargeCount: 10726,
                        totalDischargeCompare: -8,
                        dischargedCount: 10726,
                        dischargedCompare: -8,
                        notDischargedCount: 10726,
                        notDischargedCompare: -8,
                        settlementAmount: 10726.00,
                        settlementAmountCompare: 5
                    }
                });
            }, 200);
        });
    },

    /**
     * 获取出院结算图表分析数据
     */
    getDischargeSettlementCharts() {
        return new Promise((resolve) => {
            setTimeout(() => {
                resolve({
                    code: 200,
                    data: {
                        channelAnalysis: [
                            { name: '窗口', value: 128, compare: -8 },
                            { name: '自助机', value: 96, compare: 5 },
                            { name: '掌上医院', value: 66, compare: 1 }
                        ],
                        patientTypeAnalysis: [
                            { name: '职工医保', value: 120, compare: 6 },
                            { name: '异地职工医保', value: 45, compare: 3 },
                            { name: '居民医保', value: 60, compare: -2 },
                            { name: '自费', value: 65, compare: -5 }
                        ],
                        amountTypeAnalysis: [
                            { name: '微信', value: 52, compare: -8 },
                            { name: '支付宝', value: 31, compare: 5 },
                            { name: '银行卡', value: 38, compare: 1 },
                            { name: '现金', value: 25, compare: -14 }
                        ]
                    }
                });
            }, 300);
        });
    },

    /**
     * 出院结算图表钻取明细：渠道→费别人次，支付方式→收/退金额
     * @param {Object} params - { drillType: 'CHANNEL'|'PAY_TYPE', itemName: 分类名 }
     */
    getDischargeSettlementChartDetail(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const feeTypes = ['职工医保', '异地职工医保', '居民医保', '自费'];
                let list;
                if (params.drillType === 'CHANNEL') {
                    list = feeTypes.map((name, i) => ({
                        name, value: 30 + i * 17, compare: 0
                    }));
                } else {
                    list = [
                        { name: '收', value: 82, compare: 0 },
                        { name: '退', value: 18, compare: 0 }
                    ];
                }
                resolve({ code: 200, data: list });
            }, 300);
        });
    },

    /**
     * 获取出院结算表格数据
     * @param {Object} params - 查询参数 { page, pageSize, dimension, startDate, endDate }
     */
    getDischargeSettlementTable(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const allData = this.generateSettlementTableData(params);
                const page = params.page || 1;
                const pageSize = params.pageSize || 10;
                const total = allData.length;
                const startIndex = (page - 1) * pageSize;
                const list = allData.slice(startIndex, startIndex + pageSize);
                // 新接口形状: 表格响应附维度下拉选项(value=工号, label=姓名), 操作员维度三页签共用
                const dims = [
                    { value: 'OP001', label: '张敏' },
                    { value: 'OP002', label: '李强' },
                    { value: 'OP003', label: '王芳' },
                    { value: '9101', label: '自助机' },
                    { value: 'C746', label: '线上退费' }
                ];

                resolve({
                    code: 200,
                    data: { list, total, page, pageSize, dims }
                });
            }, 300);
        });
    },

    /**
     * 生成出院结算表格数据
     */
    generateSettlementTableData(params = {}) {
        const dimension = params.dimension || 'day';
        const count = dimension === 'month' ? 12 : 55;
        const data = [];
        const baseDate = new Date('2025-01-12');

        for (let i = 0; i < count; i++) {
            let dateStr;
            if (dimension === 'month') {
                const d = new Date(baseDate);
                d.setMonth(d.getMonth() - i);
                dateStr = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
            } else {
                const d = new Date(baseDate);
                d.setDate(d.getDate() - i);
                dateStr = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
            }

            data.push({
                date: dateStr,
                totalLast: 100,
                totalCurrent: 120,
                totalCompare: 20,
                dischargedLast: 1000,
                dischargedCurrent: 1100,
                dischargedCompare: 10,
                notDischargedLast: 2000,
                notDischargedCurrent: 3000,
                notDischargedCompare: 50,
                amountLast: 1000000.00,
                amountCurrent: 500000.00,
                amountCompare: -50
            });
        }

        return data;
    },

    /**
     * 获取收费员结账统计概览数据
     */
    getCashierSettlementOverview() {
        return new Promise((resolve) => {
            setTimeout(() => {
                resolve({
                    code: 200,
                    data: {
                        appointmentRegister: 10726,
                        appointmentRegisterCompare: -8,
                        appointmentFetch: 10726,
                        appointmentFetchCompare: 5,
                        todayRegister: 10726,
                        todayRegisterCompare: 5,
                        refund: 10726,
                        refundCompare: 5,
                        outpatientCharge: 10726,
                        outpatientChargeCompare: -8,
                        outpatientRefund: 10726,
                        outpatientRefundCompare: -8,
                        prepayment: 10726,
                        prepaymentCompare: 5,
                        hospitalRefund: 10726,
                        hospitalRefundCompare: 5,
                        dischargeSettlement: 10726,
                        dischargeSettlementCompare: 5
                    }
                });
            }, 200);
        });
    },

    /**
     * 获取收费员结账统计表格数据
     * @param {Object} params - 查询参数 { tab, page, pageSize, dimension, startDate, endDate }
     */
    getCashierSettlementTable(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const tab = params.tab || 'cashier';
                const allData = tab === 'cashier'
                    ? this.generateCashierByCashierData(params)
                    : tab === 'source'
                        ? this.generateCashierBySourceData(params)
                        : this.generateCashierWorkloadData(params);

                const page = params.page || 1;
                const pageSize = params.pageSize || 10;
                const total = allData.length;
                const startIndex = (page - 1) * pageSize;
                const list = allData.slice(startIndex, startIndex + pageSize);

                resolve({
                    code: 200,
                    data: { list, total, page, pageSize }
                });
            }, 300);
        });
    },

    /**
     * 按收费员统计表格数据: 行=日期, 列=全部操作员(姓名), 单元格=9个业务量指标之和
     */
    generateCashierByCashierData(params = {}) {
        const dimension = params.dimension || 'day';
        const count = dimension === 'month' ? 12 : 31;
        const data = [];
        const baseDate = new Date('2025-01-12');
        const cashiers = ['张敏', '李强', '王芳', '赵磊', '陈静', '刘洋', '自助机', '线上退费'];

        for (let i = 0; i < count; i++) {
            let dateStr;
            if (dimension === 'month') {
                const d = new Date(baseDate);
                d.setMonth(d.getMonth() - i);
                dateStr = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
            } else {
                const d = new Date(baseDate);
                d.setDate(d.getDate() - i);
                dateStr = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
            }

            const row = { date: dateStr };
            let total = 0;
            cashiers.forEach((name, index) => {
                const value = 3000 + index * 120 + ((i * 7 + index * 13) % 60);
                row[name] = value;
                total += value;
            });
            row['汇总'] = total;
            data.push(row);
        }

        return data;
    },

    /**
     * 按来源方式统计表格数据: 行=日期, 列=同9个业务量指标(笔数)+汇总
     */
    generateCashierBySourceData(params = {}) {
        const dimension = params.dimension || 'day';
        const count = dimension === 'month' ? 12 : 31;
        const data = [];
        const baseDate = new Date('2025-01-12');
        const METRICS = ['预约挂号量', '预约取号量', '当日挂号量', '退号量', '门诊收费量', '门诊退费量', '收预交金量', '退院量', '出院结算量'];

        for (let i = 0; i < count; i++) {
            let dateStr;
            if (dimension === 'month') {
                const d = new Date(baseDate);
                d.setMonth(d.getMonth() - i);
                dateStr = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
            } else {
                const d = new Date(baseDate);
                d.setDate(d.getDate() - i);
                dateStr = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
            }

            const row = { date: dateStr };
            let total = 0;
            METRICS.forEach((name, index) => {
                const value = [760, 280, 1420, 35, 1500, 18, 38, 5, 10][index] + ((i * 11 + index * 5) % 20);
                row[name] = value;
                total += value;
            });
            row['汇总'] = total;
            data.push(row);
        }

        return data;
    },

    /**
     * 工作量报表表格数据: 行=日期+操作员(姓名), 列=5个工作量指标+汇总
     */
    generateCashierWorkloadData(params = {}) {
        const dimension = params.dimension || 'day';
        const count = dimension === 'month' ? 6 : 10;
        const data = [];
        const baseDate = new Date('2025-01-12');
        const cashiers = ['张敏', '李强', '王芳'];
        const WORKLOAD = ['当日挂号', '有效挂号数', '预约挂号', '门诊收费', '门诊退费'];

        for (let i = 0; i < count; i++) {
            let dateStr;
            if (dimension === 'month') {
                const d = new Date(baseDate);
                d.setMonth(d.getMonth() - i);
                dateStr = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
            } else {
                const d = new Date(baseDate);
                d.setDate(d.getDate() - i);
                dateStr = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
            }

            cashiers.forEach((name, cIdx) => {
                const row = { date: dateStr, '操作员': name };
                let total = 0;
                WORKLOAD.forEach((m, mIdx) => {
                    const value = [520, 540, 260, 1100, 15][mIdx] + ((i * 3 + cIdx * 17 + mIdx * 7) % 18);
                    row[m] = value;
                    total += value;
                });
                row['汇总'] = total;
                data.push(row);
            });
        }

        return data;
    },

    /**
     * 获取住院预交金统计概览数据
     */
    getInpatientPrepaymentOverview() {
        return new Promise((resolve) => {
            setTimeout(() => {
                resolve({
                    code: 200,
                    data: {
                        prepaymentCount: 10726,
                        prepaymentCountCompare: -8,
                        prepaymentAmount: 10726.00,
                        prepaymentAmountCompare: 5
                    }
                });
            }, 200);
        });
    },

    /**
     * 获取住院预交金汇总表格数据
     */
    getInpatientPrepaymentSummaryTable(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const allData = this.generateInpatientPrepaymentSummaryData(params);
                const page = params.page || 1;
                const pageSize = params.pageSize || 10;
                const total = allData.length;
                const startIndex = (page - 1) * pageSize;
                const list = allData.slice(startIndex, startIndex + pageSize);

                resolve({
                    code: 200,
                    data: { list, total, page, pageSize }
                });
            }, 300);
        });
    },

    /**
     * 生成住院预交金汇总数据
     */
    generateInpatientPrepaymentSummaryData(params = {}) {
        const dimension = params.dimension || 'day';
        const count = dimension === 'month' ? 12 : 55;
        const data = [];
        const baseDate = new Date('2025-01-12');

        for (let i = 0; i < count; i++) {
            let dateStr;
            if (dimension === 'month') {
                const d = new Date(baseDate);
                d.setMonth(d.getMonth() - i);
                dateStr = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
            } else {
                const d = new Date(baseDate);
                d.setDate(d.getDate() - i);
                dateStr = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
            }

            data.push({
                date: dateStr,
                countLast: 1000,
                countCurrent: 1100,
                countCompare: 10,
                amountLast: 1000000.00,
                amountCurrent: 500000.00,
                amountCompare: -50
            });
        }

        return data;
    },

    /**
     * 获取住院预交金进项表格数据
     */
    getInpatientPrepaymentIncomeTable(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const allData = this.generateInpatientPrepaymentIncomeData(params);
                const page = params.page || 1;
                const pageSize = params.pageSize || 10;
                const total = allData.length;
                const startIndex = (page - 1) * pageSize;
                const list = allData.slice(startIndex, startIndex + pageSize);

                resolve({
                    code: 200,
                    data: { list, total, page, pageSize }
                });
            }, 300);
        });
    },

    /**
     * 生成住院预交金进项数据
     */
    generateInpatientPrepaymentIncomeData(params = {}) {
        const dimension = params.dimension || 'day';
        const count = dimension === 'month' ? 12 : 55;
        const data = [];
        const baseDate = new Date('2025-01-12');

        for (let i = 0; i < count; i++) {
            let dateStr;
            if (dimension === 'month') {
                const d = new Date(baseDate);
                d.setMonth(d.getMonth() - i);
                dateStr = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
            } else {
                const d = new Date(baseDate);
                d.setDate(d.getDate() - i);
                dateStr = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
            }

            data.push({
                date: dateStr,
                countLast: 800,
                countCurrent: 900,
                countCompare: 12,
                amountLast: 800000.00,
                amountCurrent: 400000.00,
                amountCompare: -50
            });
        }

        return data;
    },

    /**
     * 获取住院预交金退项表格数据
     */
    getInpatientPrepaymentRefundTable(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const allData = this.generateInpatientPrepaymentRefundData(params);
                const page = params.page || 1;
                const pageSize = params.pageSize || 10;
                const total = allData.length;
                const startIndex = (page - 1) * pageSize;
                const list = allData.slice(startIndex, startIndex + pageSize);

                resolve({
                    code: 200,
                    data: { list, total, page, pageSize }
                });
            }, 300);
        });
    },

    /**
     * 生成住院预交金退项数据
     */
    generateInpatientPrepaymentRefundData(params = {}) {
        const dimension = params.dimension || 'day';
        const count = dimension === 'month' ? 12 : 55;
        const data = [];
        const baseDate = new Date('2025-01-12');

        for (let i = 0; i < count; i++) {
            let dateStr;
            if (dimension === 'month') {
                const d = new Date(baseDate);
                d.setMonth(d.getMonth() - i);
                dateStr = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
            } else {
                const d = new Date(baseDate);
                d.setDate(d.getDate() - i);
                dateStr = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
            }

            data.push({
                date: dateStr,
                countLast: 200,
                countCurrent: 200,
                countCompare: 0,
                amountLast: 200000.00,
                amountCurrent: 100000.00,
                amountCompare: -50
            });
        }

        return data;
    },

    /**
     * 获取住院预交金趋势图表数据
     */
    getInpatientPrepaymentTrendChart(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const type = params.type || 'income_count';
                const isRefund = type.startsWith('refund');
                const isAmount = type.endsWith('amount');
                const categories = [];
                const currentData = [];
                const lastData = [];
                for (let i = 13; i >= 0; i--) {
                    const d = new Date('2025-01-12');
                    d.setDate(d.getDate() - i);
                    categories.push(`${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`);
                    currentData.push(Math.floor(Math.random() * 60) + 80);
                    lastData.push(Math.floor(Math.random() * 60) + 50);
                }

                let title;
                if (isRefund) {
                    title = isAmount ? '退院金额分析' : '退院人次分析';
                } else {
                    title = isAmount ? '缴费金额分析' : '缴费人次分析';
                }

                resolve({
                    code: 200,
                    data: {
                        title,
                        legend: ['当前日期', '上年同期'],
                        categories,
                        currentData,
                        lastData
                    }
                });
            }, 300);
        });
    },

    /**
     * 获取住院预交金渠道图表数据（进项）
     */
    getInpatientPrepaymentChannelChart(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const type = params.type || 'income_count';
                const isAmount = type.endsWith('amount');
                const titlePrefix = isAmount ? '缴费金额' : '缴费人次';

                resolve({
                    code: 200,
                    data: {
                        type,
                        channelAnalysis: [
                            { name: '窗口', value: 31, compare: -8 },
                            { name: '自助机', value: 31, compare: 5 },
                            { name: '掌上医院', value: 31, compare: 1 }
                        ],
                        payTypeAnalysis: [
                            { name: '微信', value: 31, compare: -8 },
                            { name: '支付宝', value: 31, compare: 5 },
                            { name: '银行卡', value: 31, compare: 1 },
                            { name: '现金', value: 31, compare: -14 }
                        ],
                        channelPayTypeAnalysis: {
                            categories: ['微信', '支付宝', '银行卡', '现金'],
                            series: [
                                { name: '窗口', data: [45, 30, 20, 25] },
                                { name: '自助机', data: [40, 35, 25, 10] },
                                { name: '掌上医院', data: [50, 20, 10, 0] }
                            ]
                        }
                    }
                });
            }, 300);
        });
    },

    /**
     * 获取住院预交金支付方式图表数据（退项）
     */
    getInpatientPrepaymentPayTypeChart(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const type = params.type || 'refund_count';
                const isAmount = type.endsWith('amount');
                const titlePrefix = isAmount ? '退院金额' : '退院人次';

                resolve({
                    code: 200,
                    data: {
                        type,
                        payTypeAnalysis: [
                            { name: '微信', value: 31, compare: -8 },
                            { name: '支付宝', value: 31, compare: 5 },
                            { name: '银行卡', value: 31, compare: 1 },
                            { name: '现金', value: 31, compare: -14 }
                        ]
                    }
                });
            }, 300);
        });
    },

    /**
     * 导出出院结算 Excel（模拟）
     */
    exportDischargeSettlement(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                resolve({ code: 200, data: { message: '导出成功' } });
            }, 300);
        });
    },

    /**
     * 导出收费员结账统计 Excel（模拟）
     */
    exportCashierSettlement(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                resolve({ code: 200, data: { message: '导出成功' } });
            }, 300);
        });
    },

    /**
     * 导出住院预交金统计 Excel（模拟）
     */
    exportInpatientPrepayment(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                resolve({ code: 200, data: { message: '导出成功' } });
            }, 300);
        });
    },

    /**
     * 获取收费员结账统计图表数据
     */
    getCashierSettlementChart(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const tab = params.tab || 'cashier';
                const categories = [];
                const seriesData = [];
                for (let i = 13; i >= 0; i--) {
                    const d = new Date('2025-01-12');
                    d.setDate(d.getDate() - i);
                    categories.push(`${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`);
                    seriesData.push(Math.floor(Math.random() * 60) + 80);
                }
                resolve({
                    code: 200,
                    data: {
                        title: tab === 'cashier' ? '收费员业务工作量分析' : (tab === 'source' ? '来源方式工作量分析' : '工作量分析'),
                        dateRange: '2025-01-12~2025-01-20',
                        subTitle: '收费员1',
                        categories,
                        series: [{ name: '业务量', data: seriesData }]
                    }
                });
            }, 300);
        });
    },

    /**
     * 获取门诊财务报表复合数据（指标卡片 + 明细表 + 柱状图 + 饼状图）
     * @param {Object} params - { statisticType, timeType, startDate, endDate }
     */
    getOutpatientFinance(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const statisticType = params.statisticType || 1;
                const timeType = params.timeType || 1;
                const startDate = params.startDate || '2026-04';
                const endDate = params.endDate || '2026-04';

                const dates = generateFinanceDates(startDate, endDate, timeType);
                const detailList = dates.map((d, i) => {
                    const ov = 320 + ((i * 7) % 60);
                    const nc = 210 + ((i * 5) % 40);
                    const nr = 260 + ((i * 6) % 50);
                    const am = 95000 + ((i * 1300) % 20000);
                    return {
                        dateTime: d,
                        lastYearOutpatientVolume: Math.round(ov * 0.9),
                        currentDateOutpatientVolume: ov,
                        lastYearNumberCharges: Math.round(nc * 0.92),
                        currentDateNumberCharges: nc,
                        lastYearNumberReceipt: Math.round(nr * 0.9),
                        currentDateNumberReceipt: nr,
                        lastYearAmount: Math.round(am * 0.88),
                        currentDateAmount: am
                    };
                });

                const sum = (key) => detailList.reduce((s, r) => s + (r[key] || 0), 0);
                const indicator = {
                    outpatientVolume: sum('currentDateOutpatientVolume'),
                    numberCharges: sum('currentDateNumberCharges'),
                    numberReceipt: sum('currentDateNumberReceipt'),
                    amount: sum('currentDateAmount'),
                    outpatientVolumeYoy: '5.20%',
                    numberChargesYoy: '3.10%',
                    numberReceiptYoy: '8.40%',
                    amountYoy: '6.30%'
                };

                // 柱状图 1~4：门诊量/缴费人次/收据张数/金额
                const metricKeys = ['OutpatientVolume', 'NumberCharges', 'NumberReceipt', 'Amount'];
                const barList = {};
                metricKeys.forEach((base, idx) => {
                    barList[String(idx + 1)] = detailList.map((r) => ({
                        dateTime: r.dateTime,
                        lastYearNumber: r['lastYear' + base],
                        currentDateNumber: r['currentDate' + base]
                    }));
                });

                // 饼状图：按请求的 pieTypes 返回，没传就全给
                const requested = (params.pieTypes || '').split(',').map(s => s.trim()).filter(Boolean);
                const pieList = {};
                (requested.length ? requested : Array.from({ length: 13 }, (_, i) => String(i + 1)))
                    .forEach(bt => { pieList[bt] = generateFinancePie(bt); });

                resolve({ code: 200, data: { indicator, detailList, barList, pieList } });
            }, 200);
        });
    },

    /**
     * 出院结算人次统计（按维度生成：summary 按费别 / operator 按操作员 / payType 按支付类别）
     */
    getDischSettlePersonCountData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const dimension = params.dimension || 'summary';
                const timeDimension = params.timeDimension || 'day';
                const dates = genDischCntDates(params.startDate, params.endDate, timeDimension);
                const feeTypes = ['军队医改', '普通患者'];
                const channels = ['自助结算', '窗口结算'];
                const operators = [
                    { operatorNo: 'E700', operatorName: '自助机' },
                    { operatorNo: '9111', operatorName: '自助机' },
                    { operatorNo: 'S011', operatorName: '张收费' },
                    { operatorNo: 'S012', operatorName: '李收费' },
                    { operatorNo: 'S013', operatorName: '王收费' }
                ];
                const payTypes = ['微信', '支付宝', '银行卡', '现金', '医保个人账户'];
                const rand = (min, max) => Math.floor(Math.random() * (max - min + 1)) + min;

                const list = [];
                dates.forEach(itemDate => {
                    if (dimension === 'payType') {
                        channels.forEach(channel => {
                            payTypes.forEach(payType => {
                                list.push({ itemDate, feeType: '普通患者', settleChannel: channel, payType, cnt: rand(3, 60) });
                            });
                        });
                        return;
                    }
                    feeTypes.forEach(feeType => {
                        channels.forEach(channel => {
                            if (dimension === 'operator') {
                                const ops = channel === '自助结算' ? operators.slice(0, 2) : operators.slice(2);
                                ops.forEach(op => {
                                    list.push({
                                        itemDate, feeType, settleChannel: channel,
                                        operatorNo: op.operatorNo, operatorName: op.operatorName,
                                        cnt: rand(3, 40),
                                        invoicePrintedTotal: channel === '自助结算' ? rand(0, 20) : 0
                                    });
                                });
                            } else {
                                list.push({ itemDate, feeType, settleChannel: channel, cnt: rand(10, 120), invoicePrintedTotal: channel === '自助结算' ? rand(0, 60) : 0 });
                            }
                        });
                    });
                });
                resolve({ code: 200, data: { list, total: list.length } });
            }, 200);
        });
    },

    /**
     * 院前转住院统计（日期×操作员）
     */
    getPreHospTransData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const dates = genDischCntDates(params.startDate, params.endDate, params.timeDimension || 'day');
                const rand = (min, max) => Math.floor(Math.random() * (max - min + 1)) + min;
                const operators = [
                    { operNo: 'S011', operName: '张收费' },
                    { operNo: 'S012', operName: '李收费' }
                ];
                const list = [];
                dates.forEach(itemDate => {
                    operators.forEach(op => {
                        list.push({
                            itemDate, operNo: op.operNo, operName: op.operName,
                            rcptCnt: rand(1, 20), personCnt: rand(1, 15)
                        });
                    });
                });
                resolve({ code: 200, data: { list, total: list.length } });
            }, 200);
        });
    },

    /** 收据量明细Mock */
    getReceiptDetailData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const dates = genDischCntDates(params.startDate, params.endDate, params.timeDimension || 'day');
                const rand = (min, max) => Math.floor(Math.random() * (max - min + 1)) + min;
                const operators = [
                    { operNo: 'S011', operName: '张收费(S011)' },
                    { operNo: 'S012', operName: '李收费(S012)' }
                ].filter(o => !params.operatorNo || o.operNo === params.operatorNo);
                const list = [];
                dates.forEach(itemDate => {
                    operators.forEach(op => {
                        const regCnt = rand(20, 100);
                        const validRegCnt = rand(10, regCnt);
                        const rcptCnt = rand(50, 120);
                        const refundCnt = rand(0, 8);
                        const subtotal = regCnt + rcptCnt - validRegCnt;
                        list.push({
                            itemDate, operNo: op.operNo, operName: op.operName,
                            regCnt, rcptCnt, validRegCnt, subtotal, refundCnt,
                            selfPrintCnt: 0, total: subtotal + refundCnt
                        });
                    });
                });
                resolve({
                    code: 200,
                    data: {
                        list,
                        total: list.length,
                        operators: [
                            { operNo: 'S011', operName: '张收费(S011)' },
                            { operNo: 'S012', operName: '李收费(S012)' }
                        ]
                    }
                });
            }, 200);
        });
    },

    /**
     * 院前操作员维护（query返回列表, 其余动作返回affected）
     */
    getPreHospOperData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                if (params && params.action === 'query') {
                    resolve({
                        code: 200,
                        data: {
                            list: [
                                { id: 1, operNo: 'S011', operName: '张收费', dbuser: 'zhangsf', validFlag: 1 },
                                { id: 2, operNo: 'S012', operName: '李收费', dbuser: 'lisf', validFlag: 0 }
                            ],
                            total: 2
                        }
                    });
                    return;
                }
                if (params && params.action === 'search') {
                    // 23名候选, 按关键字模糊过滤后分页
                    const all = [];
                    for (let i = 1; i <= 23; i++) {
                        all.push({ operNo: 'S1' + String(i).padStart(2, '0'), operName: '收费员' + i, dbuser: 'sfy' + i });
                    }
                    const kw = (params.keyword || '').trim();
                    const filtered = kw ? all.filter(o => o.operName.indexOf(kw) >= 0
                        || o.operNo.toLowerCase().indexOf(kw.toLowerCase()) >= 0
                        || o.dbuser.toLowerCase().indexOf(kw.toLowerCase()) >= 0) : all;
                    const page = params.page || 1;
                    const size = params.pageSize || 10;
                    resolve({
                        code: 200,
                        data: {
                            list: filtered.slice((page - 1) * size, page * size),
                            total: filtered.length
                        }
                    });
                    return;
                }
                resolve({ code: 200, data: { affected: 1 } });
            }, 200);
        });
    },

    /**
     * 医保对账每日对比(compare返回双边对比行, records返回上传记录, 其余动作返回affected)
     */
    getMiReconData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const typeName = { '310': '职工', '390': '居民', '3101': '异地职工', '3901': '异地居民', '515253': '生育' };
                // 支付构成 dim分支
                if (params && params.action === 'payComp') {
                    const dim = params.dim || 'sum';
                    const month = params.month || '2026-10';
                    const code = params.insurType || '310';
                    const name = typeName[code] || '职工';
                    const mk = (qty, fee) => ({
                        qty, medfeeSumamt: fee, acctPay: Math.round(fee * 0.14 * 100) / 100,
                        hlfpPay: Math.round(fee * 0.64 * 100) / 100, cashPay: Math.round(fee * 0.012 * 100) / 100,
                        cvlservPay: 0, hlfesPay: 0, hlfmiPay: Math.round(fee * 0.002 * 100) / 100,
                        hlfobPay: Math.round(fee * 0.004 * 100) / 100, mafPay: Math.round(fee * 0.0005 * 100) / 100,
                        othPay: Math.round(fee * 0.0005 * 100) / 100
                    });
                    if (dim === 'sum') {
                        const list = Object.keys(typeName).map(c => ({
                            insurType: c, insurTypeName: typeName[c], ...mk(c === '515253' ? 156 : 400 + Math.floor(Math.random() * 100), c === '515253' ? 268430 : 1000000 + Math.floor(Math.random() * 500000))
                        }));
                        resolve({ code: 200, data: { list: params.insurType ? list.filter(r => r.insurType === params.insurType) : list, total: list.length } });
                        return;
                    }
                    if (dim === 'warn') {
                        const warnOf = (c, total, cross, none) => ({ insurType: c, insurTypeName: typeName[c], refundTotal: total, crossCnt: cross, noneCnt: none });
                        const list = [
                            warnOf('310', 5, 1, 1),
                            warnOf('390', 12, 3, 0),
                            warnOf('3101', 4, 0, 0),
                            warnOf('3901', 0, 0, 0),
                            warnOf('515253', 2, 0, 1)
                        ];
                        resolve({ code: 200, data: { list: params.insurType ? list.filter(r => r.insurType === params.insurType) : list, total: list.length } });
                        return;
                    }
                    if (dim === 'cat') {
                        const list = [
                            { insurType: code, insurTypeName: name, category: '账平', ...mk(486, 1524669.90) },
                            { insurType: code, insurTypeName: name, category: '医保负金额-退费', ...mk(3, -1740.00) },
                            { insurType: code, insurTypeName: name, category: '医保正金额-收费', ...mk(1, 560.00) }
                        ];
                        resolve({ code: 200, data: { list, total: list.length } });
                        return;
                    }
                    if (dim === 'day') {
                        const list = [1, 2, 3, 4, 5].map(d => ({
                            insurType: code, insurTypeName: name, settleDate: month + '-' + String(d).padStart(2, '0'), ...mk(30 + d, 90000 + d * 1234.5)
                        }));
                        resolve({ code: 200, data: { list, total: list.length } });
                        return;
                    }
                    if (dim === 'dayCat') {
                        const list = [];
                        [1, 2, 3].forEach(d => {
                            const day = month + '-' + String(d).padStart(2, '0');
                            list.push({ insurType: code, insurTypeName: name, settleDate: day, category: '账平', ...mk(30 + d, 90000 + d * 1000) });
                            if (d === 2) list.push({ insurType: code, insurTypeName: name, settleDate: day, category: '医保负金额-退费', ...mk(1, -325.00) });
                            if (d === 3) list.push({ insurType: code, insurTypeName: name, settleDate: day, category: '医保正金额-收费', ...mk(1, 560.00) });
                        });
                        resolve({ code: 200, data: { list, total: list.length } });
                        return;
                    }
                    if (dim === 'cross') {
                        const list = [
                            { refundSetlId: '4301002026100100007', refundDate: month + '-04', refundFee: -325.00, matchStatus: '本月匹配', posSetlId: '4301002026100111007', posDate: month + '-01', posMonth: month, posFee: 325.00 },
                            { refundSetlId: '4301002026100100012', refundDate: month + '-08', refundFee: -856.40, matchStatus: '本月匹配', posSetlId: '4301002026100111012', posDate: month + '-06', posMonth: month, posFee: 856.40 },
                            { refundSetlId: '4301002026100100018', refundDate: month + '-11', refundFee: -440.60, matchStatus: '本月匹配', posSetlId: '4301002026100111018', posDate: month + '-09', posMonth: month, posFee: 440.60 },
                            { refundSetlId: '4301002026100100023', refundDate: month + '-15', refundFee: -118.00, matchStatus: '跨月匹配', posSetlId: '4301002026090100823', posDate: '2026-09-20', posMonth: '2026-09', posFee: 118.00 },
                            { refundSetlId: '4301002026100100031', refundDate: month + '-21', refundFee: -260.00, matchStatus: '找不到', posSetlId: null, posDate: null, posMonth: null, posFee: null }
                        ];
                        resolve({ code: 200, data: { list, total: list.length } });
                        return;
                    }
                    resolve({ code: 200, data: { list: [], total: 0 } });
                    return;
                }
                if (params && params.action === 'records') {
                    const all = [];
                    for (let i = 1; i <= 23; i++) {
                        const t = i % 2 === 0
                            ? { code: '390', name: '居民' }
                            : { code: '310', name: '职工' };
                        all.push({
                            id: i, fileName: `2026年10月-${t.name}医保-对账_${i}.xls`,
                            insurType: t.code, insurTypeName: t.name,
                            dataDate: '2026-11-' + String((i % 9) + 1).padStart(2, '0'),
                            rowCount: 31, status: i % 4 === 0 ? '0' : '1',
                            statusName: i % 4 === 0 ? '已作废' : '启用',
                            createTime: `2026-11-0${(i % 8) + 1} 09:${String(10 + (i % 49)).padStart(2, '0')}:00`
                        });
                    }
                    let filtered = all.filter(r =>
                        (!params.insurType || r.insurType === params.insurType)
                        && (!params.dataDate || r.dataDate === params.dataDate));
                    const size = params.pageSize || 10;
                    const num = params.pageNum || 1;
                    resolve({
                        code: 200,
                        data: { list: filtered.slice((num - 1) * size, num * size), total: filtered.length }
                    });
                    return;
                }
                if (params && params.action === 'enableFile') {
                    resolve({ code: 200, data: { affected: 1 } });
                    return;
                }
                if (params && params.action === 'deleteFile') {
                    resolve({ code: 200, data: { affected: 1 } });
                    return;
                }
                if (params && params.action === 'unmatchedNeg') {
                    resolve({
                        code: 200,
                        data: {
                            list: [
                                { setlId: '4301002026100100099', settleDate: params.settleDate, insurType: params.insurType, insurTypeName: typeName[params.insurType || '310'], medfeeSumamt: -860.40 },
                                { setlId: '4301002026100100100', settleDate: params.settleDate, insurType: params.insurType, insurTypeName: typeName[params.insurType || '310'], medfeeSumamt: -325.00 }
                            ],
                            total: 2
                        }
                    });
                    return;
                }
                if (params && params.action === 'zpDiff') {
                    resolve({
                        code: 200,
                        data: {
                            list: [
                                { setlId: '4301002026100100001', settleDate: params.settleDate, insurType: params.insurType, insurTypeName: typeName[params.insurType || '310'], diffSide: '仅医保支付表', payZp: '-1', payZpName: '单边', bizZp: null, bizZpName: null, payFee: 3250.80, bizFee: null, offsetPair: '自对冲', pairKey: 'M88001' },
                                { setlId: '4301002026100100002', settleDate: params.settleDate, insurType: params.insurType, insurTypeName: typeName[params.insurType || '310'], diffSide: '仅医保支付表', payZp: '-1', payZpName: '单边', bizZp: null, bizZpName: null, payFee: -3250.80, bizFee: null, offsetPair: '自对冲', pairKey: 'M88001' },
                                { setlId: '4301002026100100003', settleDate: params.settleDate, insurType: params.insurType, insurTypeName: typeName[params.insurType || '310'], diffSide: '仅HIS业务表', payZp: null, payZpName: null, bizZp: '1', bizZpName: '账平', payFee: null, bizFee: 1180.00, offsetPair: null, pairKey: null },
                                { setlId: '4301002026100100004', settleDate: params.settleDate, insurType: params.insurType, insurTypeName: typeName[params.insurType || '310'], diffSide: '账平标志不一致', payZp: '-2', payZpName: '金额不等', bizZp: '1', bizZpName: '账平', payFee: 560.50, bizFee: 560.00, offsetPair: null, pairKey: null }
                            ],
                            total: 3,
                            totals: [
                                { tableName: 'HIS业务表', qty: 486, fee: 1523456.78 },
                                { tableName: '医保支付表', qty: 492, fee: 1523456.78 }
                            ]
                        }
                    });
                    return;
                }
                const month = (params && params.month) || new Date().toISOString().slice(0, 7);
                const dates = genMonthDates(month);
                const rand = (min, max) => Math.floor(Math.random() * (max - min + 1)) + min;
                const list = dates.map((itemDate, idx) => {
                    const miQty = rand(200, 5000);
                    const miFee = rand(100000, 4000000) + 0.12;
                    // 每4天造一笔不平
                    const matched = idx % 4 !== 3;
                    const orgQty = matched ? miQty : miQty - 1;
                    const orgFee = matched ? miFee : miFee + rand(1, 999) + 0.5;
                    // 医疗机构侧按来源类型拆三笔, 合计精确等于orgQty/orgFee
                    const splitCats = (qty, fee) => {
                        const cats = [
                            { sourceType: '1', sourceTypeName: '账平' },
                            { sourceType: '2', sourceTypeName: '医保负金额' },
                            { sourceType: '3', sourceTypeName: '医保正金额' }
                        ];
                        let restQty = qty;
                        let restFeeCents = Math.round(fee * 100);
                        return cats.map((c, i) => {
                            if (i < 2) {
                                const q = Math.floor(restQty * (0.5 + Math.random() * 0.2));
                                const fCents = Math.round(restFeeCents * (0.5 + Math.random() * 0.2));
                                restQty -= q;
                                restFeeCents -= fCents;
                                return { ...c, qty: q, fee: fCents / 100 };
                            }
                            return { ...c, qty: restQty, fee: restFeeCents / 100 };
                        });
                    };
                    const orgDtl = splitCats(orgQty, orgFee);
                    // 金额不等(zp_flag=-2): 不计入合计(excluded), 仅明细展示——每5天造一条
                    if (idx % 5 === 2) {
                        orgDtl.push({ sourceType: '金额不等', sourceTypeName: '金额不等', qty: 2, fee: 118.5, excluded: true });
                    }
                    // 医保机构侧: 与上传对平(造不平全在机构侧), 带自己的来源类型构成
                    const miOrgQty = miQty;
                    const miOrgFee = miFee;
                    const miOrgDtl = splitCats(miOrgQty, miOrgFee);
                    if (idx % 5 === 2) {
                        miOrgDtl.push({ sourceType: '金额不等', sourceTypeName: '金额不等', qty: 1, fee: 118.5, excluded: true });
                    }
                    return {
                        settleDate: itemDate,
                        insurType: params.insurType || '310',
                        insurTypeName: typeName[params.insurType || '310'],
                        miQty, miFee, orgQty, orgFee, orgDtl,
                        miOrgQty, miOrgFee, miOrgDtl,
                        miOrgDiffFee: 0,
                        miOrgMatched: true,
                        diffFee: matched ? 0 : miFee - orgFee,
                        matched
                    };
                });
                resolve({ code: 200, data: { list, total: list.length } });
            }, 200);
        });
    }
};

// ===== 医保对账每日对比 Mock 辅助函数 =====

// 生成某月的日期序列 yyyy-MM-dd(整月)
function genMonthDates(month) {
    const list = [];
    const [y, m] = String(month || '').split('-').map(Number);
    if (!y || !m) return list;
    const last = new Date(y, m, 0).getDate();
    for (let d = 1; d <= last; d++) {
        list.push(y + '-' + String(m).padStart(2, '0') + '-' + String(d).padStart(2, '0'));
    }
    return list;
}

// ===== 出院结算人次统计 Mock 辅助函数 =====

// 按时间粒度生成日期序列（按天 yyyy-MM-dd / 按月 yyyy-MM）
function genDischCntDates(start, end, timeDimension) {
    const list = [];
    const today = new Date();
    const fmtDay = d => d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0');
    const fmtMonth = d => d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0');
    const startDate = start ? new Date(start + 'T00:00:00') : new Date(today.getTime() - 29 * 86400000);
    const endDate = end ? new Date(end + 'T00:00:00') : today;
    const step = timeDimension === 'month'
        ? (d => new Date(d.getFullYear(), d.getMonth() + 1, 1))
        : (d => new Date(d.getTime() + 86400000));
    for (let d = new Date(startDate); d <= endDate; d = step(d)) {
        list.push(timeDimension === 'month' ? fmtMonth(d) : fmtDay(d));
        if (list.length >= 370) break;
    }
    return list;
}

// ===== 门诊财务报表 Mock 辅助函数 =====

// 饼图各业务类型类别清单（bt10 应收金额为示例类别，实际以数据为准）
const FINANCE_PIE_CATEGORIES = {
    '1': ['窗口', '自助机', '掌上医院', '电话预约', '网络预约'],
    '2': ['线下取号', '线上取号'],
    '3': ['微信公众号', 'APP', '官网', '线下'],
    '4': ['窗口', '自助机', '移动支付', '医保'],
    '5': ['现金', '微信', '支付宝', '银行卡', '医保'],
    '6': ['窗口', '自助机', '移动支付', '医保'],
    '7': ['现金', '微信', '支付宝', '银行卡', '医保'],
    '8': ['挂号', '检查', '检验', '药品', '治疗'],
    '9': ['医改统筹/医院垫支', '实收金额', '应收账款'],
    '10': ['挂号', '检查', '检验', '药品', '治疗'],
    '11': ['窗口', '自助机', '移动支付', '医保'],
    '12': ['现金', '微信', '支付宝', '银行卡', '医保'],
    '13': ['现金', '微信', '支付宝', '银行卡', '信用卡', '自助POS', '支票']
};

function generateFinancePie(bt) {
    const cats = FINANCE_PIE_CATEGORIES[String(bt)] || ['类别A', '类别B'];
    const base = 5000 - bt * 300;
    return cats.map((name, i) => ({
        name,
        currValue: Math.round(base + i * 800 + ((bt * 13) % 7) * 100),
        prevValue: Math.round((base + i * 800) * 0.9)
    }));
}

function generateFinanceDates(start, end, timeType) {
    const list = [];
    if (timeType === 2) {
        const s = new Date(start + 'T00:00:00');
        const e = new Date(end + 'T00:00:00');
        for (let d = new Date(s); d <= e; d.setDate(d.getDate() + 1)) {
            list.push(fmtFinanceDate(d));
        }
    } else {
        const sp = start.split('-');
        const ep = end.split('-');
        let y = parseInt(sp[0]);
        let m = parseInt(sp[1]);
        const ey = parseInt(ep[0]);
        const em = parseInt(ep[1]);
        while (y < ey || (y === ey && m <= em)) {
            list.push(y + '-' + String(m).padStart(2, '0'));
            m++;
            if (m > 12) { m = 1; y++; }
        }
    }
    return list;
}

function fmtFinanceDate(d) {
    return d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0');
}
