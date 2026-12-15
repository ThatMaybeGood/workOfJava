/**
 * Mock 数据服务
 * 模拟后端接口返回数据
 */
const DEPT_CODE_MAP = {
    '心血管内科门诊': '0101', '呼吸科门诊': '0102', '消化科门诊': '0103',
    '神经内科门诊': '0104', '肾内科门诊': '0105', '骨科门诊': '0201',
    '泌尿外科门诊': '0202', '神经外科门诊': '0203', '心脏血管外科门诊': '0204',
    '肝胆胰外科门诊': '0205'
};

const MockService = {
    /**
     * 获取门诊运行数据统计（概览 + 表格）
     * @param {Object} params - 查询参数 { page, pageSize, deptName, startDate, endDate }
     * @returns {Promise} 返回模拟数据
     */
    getOperationStats(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const allData = this.generateTableData();
                const page = params.page || 1;
                const pageSize = params.pageSize || 10;

                // 科室筛选
                let filteredData = allData;
                if (params.deptName) {
                    filteredData = allData.filter(item => item.deptName.includes(params.deptName));
                }

                const total = filteredData.length;
                const startIndex = (page - 1) * pageSize;
                const list = filteredData.slice(startIndex, startIndex + pageSize);

                resolve({
                    code: 200,
                    data: {
                        overview: {
                            totalVisits: 12536,
                            appointmentRate: '83.10%',
                            apptRegRate: '75.00%',
                            apptRegCount: 4200,
                            totalRegCount: 5600,
                            grossVisits: 13236,
                            returnVisits: 700,
                            treatCount: 11200,
                            selfSettleCount: 6319,
                            selfPayTotal: 11200,
                            visitCount: 112,
                            examRate: '56.50%',
                            efficiency: 27.5,
                            effectiveUnits: 112,
                            totalUnits: 251,
                            famousExpert: 112,
                            specialExpert: 112,
                            knownExpert: 112,
                            expertA: 112,
                            expertB: 112,
                            ordinary: 112,
                            unitFamousEffective: 52,
                            unitFamousTotal: 112,
                            unitSpecialEffective: 52,
                            unitSpecialTotal: 112,
                            unitKnownEffective: 52,
                            unitKnownTotal: 112,
                            unitAEffective: 52,
                            unitATotal: 112,
                            unitBEffective: 52,
                            unitBTotal: 112,
                            unitOrdinaryEffective: 52,
                            unitOrdinaryTotal: 112
                        },
                        table: {
                            list,
                            total,
                            page,
                            pageSize
                        }
                    }
                });
            }, 300);
        });
    },

    /**
     * 获取统计概览数据
     * @returns {Promise} 返回模拟数据
     */
    getOverviewData() {
        return new Promise((resolve) => {
            setTimeout(() => {
                resolve({
                    code: 200,
                    data: {
                        totalVisits: 12536,
                        appointmentRate: '83.10%',
                        visitCount: 112,
                        examRate: '56.50%',
                        efficiency: 27.5,
                        effectiveUnits: 112,
                        totalUnits: 251,
                        famousExpert: 112,
                        specialExpert: 112,
                        knownExpert: 112,
                        expertA: 112,
                        expertB: 112,
                        ordinary: 112,
                        unitFamousEffective: 52,
                        unitFamousTotal: 112,
                        unitSpecialEffective: 52,
                        unitSpecialTotal: 112,
                        unitKnownEffective: 52,
                        unitKnownTotal: 112,
                        unitAEffective: 52,
                        unitATotal: 112,
                        unitBEffective: 52,
                        unitBTotal: 112,
                        unitOrdinaryEffective: 52,
                        unitOrdinaryTotal: 112
                    }
                });
            }, 200);
        });
    },

    /**
     * 获取表格数据
     * @param {Object} params - 查询参数 { page, pageSize, deptName, startDate, endDate }
     * @returns {Promise} 返回模拟数据
     */
    getTableData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const allData = this.generateTableData();
                const page = params.page || 1;
                const pageSize = params.pageSize || 10;

                // 科室筛选
                let filteredData = allData;
                if (params.deptName) {
                    filteredData = allData.filter(item => item.deptName.includes(params.deptName));
                }

                const total = filteredData.length;
                const startIndex = (page - 1) * pageSize;
                const list = filteredData.slice(startIndex, startIndex + pageSize);

                resolve({
                    code: 200,
                    data: {
                        list,
                        total,
                        page,
                        pageSize
                    }
                });
            }, 300);
        });
    },

    /**
     * 生成表格数据
     * @returns {Array} 科室门诊统计数据
     */
    generateTableData() {
        const deptNames = [
            '心血管内科门诊', '呼吸科门诊', '消化科门诊', '神经内科门诊', '肾内科门诊',
            '骨科门诊', '泌尿外科门诊', '神经外科门诊', '心脏血管外科门诊', '肝胆胰外科门诊',
            '胸外科门诊', '普外科门诊', '妇科门诊', '产科门诊', '儿科门诊',
            '眼科门诊', '耳鼻喉科门诊', '口腔科门诊', '皮肤科门诊', '中医科门诊',
            '康复医学科门诊', '肿瘤科门诊', '内分泌科门诊', '血液科门诊', '风湿免疫科门诊',
            '感染科门诊', '精神科门诊', '老年医学科门诊', '疼痛科门诊', '营养科门诊',
            '全科医学科门诊', '急诊科门诊', '针灸科门诊', '推拿科门诊', '理疗科门诊',
            '体检中心', '放疗科门诊', '介入科门诊', '麻醉科门诊', '病理科门诊',
            '影像科门诊', '超声科门诊', '核医学科门诊', '检验科门诊', '输血科门诊',
            '药学门诊', '心理咨询门诊', '睡眠门诊', '肥胖门诊', '记忆门诊',
            '眩晕门诊', '戒烟门诊', '伤口造口门诊', 'PICC门诊', '糖尿病门诊'
        ];

        return deptNames.map((deptName, index) => {
            const apptRegCount = 120 + Math.floor(Math.random() * 60);
            const totalRegCount = apptRegCount + 20 + Math.floor(Math.random() * 60);
            return {
            deptName,
            totalVisits: 350 + Math.floor(Math.random() * 100),
            appointmentRate: (60 + Math.random() * 25).toFixed(2) + '%',
            apptRegRate: (apptRegCount * 100 / totalRegCount).toFixed(2) + '%',
            apptRegCount,
            totalRegCount,
            visitCount: 25 + Math.floor(Math.random() * 15),
            examRate: (70 + Math.random() * 20).toFixed(2) + '%',
            efficiency: (20 + Math.random() * 15).toFixed(2),
            effectiveUnits: 45 + Math.floor(Math.random() * 15),
            totalUnits: 50 + Math.floor(Math.random() * 10),
            famousExpert: Math.floor(Math.random() * 5),
            specialExpert: Math.floor(Math.random() * 8),
            knownExpert: Math.floor(Math.random() * 6),
            expertA: Math.floor(Math.random() * 12),
            expertB: Math.floor(Math.random() * 10),
            ordinary: Math.floor(Math.random() * 6),
            unitFamousEffective: Math.floor(Math.random() * 4),
            unitFamousTotal: 4,
            unitSpecialEffective: Math.floor(Math.random() * 4),
            unitSpecialTotal: 4,
            unitKnownEffective: Math.floor(Math.random() * 4),
            unitKnownTotal: 4,
            unitAEffective: Math.floor(Math.random() * 4),
            unitATotal: 4,
            unitBEffective: Math.floor(Math.random() * 4),
            unitBTotal: 4,
            unitOrdinaryEffective: Math.floor(Math.random() * 4),
            unitOrdinaryTotal: 4
            };
        });
    },

    /**
     * 获取门诊收入分析（概览 + 科室表 + 医生表，单次请求）
     */
    getRevenueStats(params = {}) {
        return new Promise(async (resolve) => {
            setTimeout(async () => {
                const dept = await this.getDeptRevenueData({ page: params.deptPage, pageSize: params.deptPageSize, deptName: params.deptName, deptCode: params.deptCode });
                const doctor = await this.getDoctorRevenueData({ page: params.doctorPage, pageSize: params.doctorPageSize, deptName: params.deptName, deptCode: params.deptCode });
                resolve({
                    code: 200,
                    data: {
                        overview: { outpatientRevenue: 52612536.3, serviceRevenue: 7353266.8 },
                       deptTable: dept.data,
                       doctorTable: doctor.data
                    }
                });
            }, 200);
        });
    },

    /**
     * 获取科室收入统计数据
     */
    getDeptRevenueData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const allData = this.generateDeptRevenueData();
                const page = params.page || 1;
                const pageSize = params.pageSize || 10;

                let filteredData = allData;
                if (params.deptName) {
                    filteredData = filteredData.filter(item => item.deptName.includes(params.deptName));
                }
                if (params.deptCode) {
                    filteredData = filteredData.filter(item => item.deptCode === params.deptCode);
                }

                const total = filteredData.length;
                const startIndex = (page - 1) * pageSize;
                const list = filteredData.slice(startIndex, startIndex + pageSize);

                resolve({
                    code: 200,
                    data: { list, total, page, pageSize }
                });
            }, 300);
        });
    },

    /**
     * 生成科室收入数据
     */
    generateDeptRevenueData() {
        const deptNames = [
            '心血管内科门诊', '呼吸科门诊', '消化科门诊', '神经内科门诊', '肾内科门诊',
            '骨科门诊', '泌尿外科门诊', '神经外科门诊', '心脏血管外科门诊', '肝胆胰外科门诊'
        ];
        return deptNames.map(deptName => ({
            deptName,
            deptCode: DEPT_CODE_MAP[deptName],
            outpatientRevenue: (300 + Math.random() * 200).toFixed(1),
            serviceRevenue: (300 + Math.random() * 200).toFixed(1)
        }));
    },

    /**
     * 获取医生收入统计数据
     */
    getDoctorRevenueData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const allData = this.generateDoctorRevenueData();
                const page = params.page || 1;
                const pageSize = params.pageSize || 10;

                let filteredData = allData;
                if (params.deptName) {
                    filteredData = filteredData.filter(item => item.deptName.includes(params.deptName));
                }
                if (params.deptCode) {
                    filteredData = filteredData.filter(item => item.deptCode === params.deptCode);
                }

                const total = filteredData.length;
                const startIndex = (page - 1) * pageSize;
                const list = filteredData.slice(startIndex, startIndex + pageSize);

                resolve({
                    code: 200,
                    data: { list, total, page, pageSize }
                });
            }, 300);
        });
    },

    /**
     * 生成医生收入数据
     */
    generateDoctorRevenueData() {
        const doctors = [
            { name: '张三', dept: '心血管内科门诊' },
            { name: '李四', dept: '呼吸科门诊' },
            { name: '王五', dept: '消化科门诊' },
            { name: '赵六', dept: '神经内科门诊' },
            { name: '孙七', dept: '肾内科门诊' },
            { name: '周八', dept: '骨科门诊' },
            { name: '吴九', dept: '泌尿外科门诊' },
            { name: '郑十', dept: '神经外科门诊' },
            { name: '钱十一', dept: '心脏血管外科门诊' },
            { name: '陈十二', dept: '肝胆胰外科门诊' }
        ];
        const result = [];
        for (let i = 0; i < 55; i++) {
            const doctor = doctors[i % doctors.length];
            result.push({
                doctorName: doctor.name,
                deptName: doctor.dept,
                deptCode: DEPT_CODE_MAP[doctor.dept],
                doctorBenefit: (300 + Math.random() * 200).toFixed(1),
                serviceRevenue: (300 + Math.random() * 200).toFixed(1)
            });
        }
        return result;
    },

    /**
     * 获取患者画像数据
     */
    getPatientPortraitData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const patientType = params.patientType || 'outp';
                const isOutp = patientType === 'outp' || patientType === 'outpatient';
                const age = this.generateAgeAnalysisData(isOutp ? 'outpatient' : 'inpatient');
                const sum = arr => arr.reduce((s, v) => s + v, 0);
                resolve({
                    code: 200,
                    data: {
                        summary: {
                            archiveCount: sum(age.archiveData),
                            outpatientCount: sum(age.outpatientData)
                        },
                        ageAnalysis: age,
                        insuranceAnalysis: this.generateInsuranceAnalysisData(),
                        identityAnalysis: this.generateIdentityAnalysisData(),
                        registerOriginAnalysis: this.generateOriginAnalysisData(),
                        archiveOriginAnalysis: this.generateOriginAnalysisData()
                    }
                });
            }, 300);
        });
    },

    /**
     * 生成年龄区间分析数据
     */
    generateAgeAnalysisData(patientType) {
        const categories = ['0-5', '6-10', '11-15', '16-20', '21-25', '26-30', '31-35', '36-40', '41-45', '80+'];
        const archiveData = [8500, 6500, 5000, 3800, 3500, 2800, 2200, 1800, 1500, 1200];
        const outpatientData = [4500, 5800, 7200, 6800, 7000, 7500, 8000, 4200, 2800, 1500];
        return {
            categories,
            archiveData,
            outpatientData: patientType === 'outpatient' ? outpatientData : outpatientData.map(v => Math.floor(v * 0.6))
        };
    },

    /**
     * 生成医保身份构成数据
     */
    generateInsuranceAnalysisData() {
        return [
            { name: '本地职工医保', value: 31 },
            { name: '本地居民医保', value: 31 },
            { name: '本地自费', value: 31 },
            { name: '本地其他', value: 31 },
            { name: '异地职工医保', value: 31 },
            { name: '异地居民医保', value: 31 },
            { name: '异地自费', value: 31 },
            { name: '异地其他', value: 31 }
        ];
    },

    /**
     * 生成身份类别构成数据
     */
    generateIdentityAnalysisData() {
        return [
            { name: '一般人员', value: 31 },
            { name: '军属', value: 31 },
            { name: '离休干部', value: 31 },
            { name: '其他（地/退军人）', value: 31 }
        ];
    },

    /**
     * 生成归属地分析数据
     */
    generateOriginAnalysisData() {
        return [
            { name: '重庆', value: 31 },
            { name: '四川', value: 31 },
            { name: '贵州', value: 31 },
            { name: '云南', value: 31 },
            { name: '其他', value: 31 }
        ];
    },

    /**
     * 获取人工窗口统计数据
     */
    getWindowStatsData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                resolve({
                    code: 200,
                    data: {
                        overview: {
                            registerCount: 12536,
                            paymentCount: 12536,
                            refundCount: 12536
                        },
                        originAnalysis: [
                            { name: '重庆', value: 31 },
                            { name: '四川', value: 31 },
                            { name: '贵州', value: 31 },
                            { name: '云南', value: 31 },
                            { name: '其他', value: 31 }
                        ],
                        ageAnalysis: {
                            categories: ['0-14', '15-19', '20-29', '30-39', '40-49', '50-59', '60-69', '70-79', '80-89', '90+'],
                            data: [1000, 1000, 1000, 1000, 1000, 1000, 1000, 1000, 1000, 1000]
                        },
                        timeAnalysis: {
                            categories: ['08:00~09:00', '09:00~10:00', '10:00~11:00', '11:00~12:00', '12:00~13:00', '13:00~14:00', '14:00~15:00', '15:00~16:00', '16:00~17:00'],
                            data: [3500, 5200, 3800, 5500, 4800, 6200, 8500, 9000, 7800]
                        },
                        workloadTable: {
                            headers: ['08:00~09:00', '09:00~10:00', '10:00~11:00', '11:00~12:00', '12:00~13:00', '13:00~14:00', '14:00~15:00', '15:00~16:00', '16:00~17:00'],
                            rows: [
                                { business: '挂号', data: [357, 357, 357, 357, 357, 357, 357, 357, 357] },
                                { business: '缴费', data: [357, 357, 357, 357, 357, 357, 357, 357, 357] },
                                { business: '退费', data: [357, 357, 357, 357, 357, 357, 357, 357, 357] }
                            ]
                        }
                    }
                });
            }, 300);
        });
    },

    /**
     * 获取检验统计数据
     */
    getLabStatsData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                resolve({
                    code: 200,
                    data: {
                        overview: {
                            bloodCollection: 12536,
                            bloodEfficiency: '37.5分',
                            labEfficiency: '92.6%'
                        },
                        timeAnalysis: {
                            categories: ['08:00~09:00', '09:00~10:00', '10:00~11:00', '11:00~12:00', '12:00~13:00', '13:00~14:00', '14:00~15:00', '15:00~16:00', '16:00~17:00'],
                            data: [2800, 5500, 4800, 6200, 5200, 7500, 8500, 7200, 4500]
                        },
                        reportRank: {
                            categories: ['项目1', '项目2', '项目3', '项目4', '项目5', '项目6', '项目7', '项目8', '项目9', '项目10'],
                            data: [130, 100, 75, 60, 55, 45, 35, 30, 25, 20]
                        }
                    }
                });
            }, 300);
        });
    },

    /**
     * 获取医技统计数据
     */
    getMedTechStatsData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const tableData = [
                    { deptName: 'CT', checkCount: 357, onTimeRate: '62.2%', waitTime: 15.8, avgWaitLate: 56.6, avgReportTime: 56.6 },
                    { deptName: '核磁', checkCount: 357, onTimeRate: '62.2%', waitTime: 15.8, avgWaitLate: 56.6, avgReportTime: 56.6 },
                    { deptName: 'X光', checkCount: 357, onTimeRate: '62.2%', waitTime: 15.8, avgWaitLate: 56.6, avgReportTime: 56.6 },
                    { deptName: '妇科超声', checkCount: 357, onTimeRate: '62.2%', waitTime: 15.8, avgWaitLate: 56.6, avgReportTime: 56.6 },
                    { deptName: '其他超声', checkCount: 357, onTimeRate: '62.2%', waitTime: 15.8, avgWaitLate: 56.6, avgReportTime: 56.6 },
                    { deptName: '胃肠镜', checkCount: 357, onTimeRate: '62.2%', waitTime: 15.8, avgWaitLate: 56.6, avgReportTime: 56.6 },
                    { deptName: '支气管', checkCount: 357, onTimeRate: '62.2%', waitTime: 15.8, avgWaitLate: 56.6, avgReportTime: 56.6 },
                    { deptName: '神经内科', checkCount: 357, onTimeRate: '62.2%', waitTime: 15.8, avgWaitLate: 56.6, avgReportTime: 56.6 },
                    { deptName: '心电图', checkCount: 357, onTimeRate: '62.2%', waitTime: 15.8, avgWaitLate: 56.6, avgReportTime: 56.6 },
                    { deptName: '心内科', checkCount: 357, onTimeRate: '62.2%', waitTime: 15.8, avgWaitLate: 56.6, avgReportTime: 56.6 }
                ];

                const page = params.page || 1;
                const pageSize = params.pageSize || 10;
                const startIndex = (page - 1) * pageSize;
                const list = tableData.slice(startIndex, startIndex + pageSize);

                resolve({
                    code: 200,
                    data: {
                        overview: {
                            checkCount: 12536,
                            onTimeRate: '73.2%',
                            waitTime: '26.6分',
                            avgWaitLate: '216.7分',
                            avgReportTime: '216.7分'
                        },
                        table: {
                            list,
                            total: tableData.length,
                            page,
                            pageSize
                        }
                    }
                });
            }, 300);
        });
    },

    /**
     * 获取爽约退号统计数据
     */
    getNoShowStatsData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const deptNames = [
                    '心血管内科门诊', '呼吸科门诊', '消化科门诊', '神经内科门诊', '肾内科门诊',
                    '骨科门诊', '泌尿外科门诊', '神经外科门诊', '心脏血管外科门诊', '肝胆胰外科门诊'
                ];
                const tableData = deptNames.map(deptName => ({
                    deptName,
                    refundCount: 357,
                    refundRate: '62.2%',
                    refundOrigin: { chongqing: '357 (30%)', sichuan: '357 (30%)', guizhou: '357 (30%)', yunnan: '357 (30%)', other: '357 (30%)' },
                    refundChannel: { window: 357, miniprogram: 357 },
                    noShowCount: 357,
                    noShowRate: '62.5%',
                    noShowOrigin: { chongqing: '357 (30%)', sichuan: '357 (30%)', guizhou: '357 (30%)', yunnan: '357 (30%)', other: '357 (30%)' }
                }));

                const page = params.page || 1;
                const pageSize = params.pageSize || 10;
                const startIndex = (page - 1) * pageSize;
                const list = tableData.slice(startIndex, startIndex + pageSize);

                resolve({
                    code: 200,
                    data: {
                        overview: {
                            refundCount: 12536,
                            refundRate: '14.6%',
                            noShowCount: 12536,
                            noShowRate: '14.6%'
                        },
                        refundOrigin: [
                            { name: '重庆', value: 31 },
                            { name: '四川', value: 31 },
                            { name: '贵州', value: 31 },
                            { name: '云南', value: 31 },
                            { name: '其他', value: 31 }
                        ],
                        refundChannel: [
                            { name: '窗口', value: 31 },
                            { name: '小程序', value: 31 }
                        ],
                        ageAnalysis: {
                            categories: ['0-14', '15-19', '20-29', '30-39', '40-49', '50-59', '60-69', '70-79', '80-89', '90+'],
                            data: [1000, 1000, 1000, 1000, 1000, 1000, 1000, 1000, 1000, 1000]
                        },
                        table: {
                            list,
                            total: tableData.length,
                            page,
                            pageSize
                        }
                    }
                });
            }, 300);
        });
    },

    /**
     * 获取门诊预警统计数据
     */
    getAlertStatsData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const deptNames = [
                    '心血管内科门诊', '呼吸科门诊', '消化科门诊', '神经内科门诊', '肾内科门诊',
                    '骨科门诊', '泌尿外科门诊', '神经外科门诊', '心脏血管外科门诊', '肝胆胰外科门诊'
                ];
                const doctors = [
                    { name: '张三', dept: '心血管内科门诊' },
                    { name: '李四', dept: '呼吸科门诊' },
                    { name: '王五', dept: '消化科门诊' },
                    { name: '赵六', dept: '神经内科门诊' },
                    { name: '孙七', dept: '肾内科门诊' },
                    { name: '周八', dept: '骨科门诊' },
                    { name: '吴九', dept: '泌尿外科门诊' },
                    { name: '郑十', dept: '神经外科门诊' },
                    { name: '钱十一', dept: '心脏血管外科门诊' },
                    { name: '陈十二', dept: '肝胆胰外科门诊' }
                ];

                const deptTable = deptNames.map(deptName => ({
                    deptName,
                    remainAlert: 357,
                    appointmentAlert: 357,
                    earlyLeave: 357
                }));

                const doctorTable = [];
                for (let i = 0; i < 55; i++) {
                    const d = doctors[i % doctors.length];
                    doctorTable.push({
                        doctorName: d.name,
                        deptName: d.dept,
                        remainAlert: 357,
                        appointmentAlert: 357,
                        earlyLeave: 357
                    });
                }

                // 早退明细（抽屉用）
                if (params.detail) {
                    let detailList = [];
                    for (let i = 0; i < 26; i++) {
                        const d = doctors[i % doctors.length];
                        const isMorning = Math.floor(i / doctors.length) % 2 === 0;
                        detailList.push({
                            statDate: '2025-10-0' + ((i % 9) + 1),
                            deptName: d.dept,
                            doctorName: d.name,
                            clinicPeriod: isMorning ? '上午' : '下午',
                            hisLogoutTime: isMorning ? '11:25:00' : '16:30:00',
                            remainAlert: 2,
                            appointmentAlert: 1,
                            earlyLeave: 1
                        });
                    }
                    if (params.deptName) {
                        detailList = detailList.filter(item => item.deptName.includes(params.deptName));
                    }
                    if (params.doctorName) {
                        detailList = detailList.filter(item => item.doctorName.includes(params.doctorName));
                    }
                    if (params.clinicPeriod) {
                        detailList = detailList.filter(item => item.clinicPeriod.includes(params.clinicPeriod));
                    }
                    resolve({ code: 200, data: { detailList } });
                    return;
                }

                const page = params.page || 1;
                const pageSize = params.pageSize || 10;

                let filteredDept = deptTable;
                let filteredDoctor = doctorTable;
                if (params.deptName) {
                    filteredDept = deptTable.filter(item => item.deptName.includes(params.deptName));
                    filteredDoctor = doctorTable.filter(item => item.deptName.includes(params.deptName));
                }

                const deptStart = (page - 1) * pageSize;
                const doctorStart = (page - 1) * pageSize;

                resolve({
                    code: 200,
                    data: {
                        overview: {
                            remainAlert: 462,
                            appointmentAlert: 462,
                            earlyLeave: 462
                        },
                        deptTable: {
                            list: filteredDept.slice(deptStart, deptStart + pageSize),
                            total: filteredDept.length,
                            page,
                            pageSize
                        },
                        doctorTable: {
                            list: filteredDoctor.slice(doctorStart, doctorStart + pageSize),
                            total: filteredDoctor.length,
                            page,
                            pageSize
                        }
                    }
                });
            }, 300);
        });
    },

    /**
     * 获取诊室使用率统计数据
     */
    getRoomUsageStatsData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const deptNames = [
                    '心血管内科门诊', '呼吸科门诊', '消化科门诊', '神经内科门诊', '肾内科门诊',
                    '骨科门诊', '泌尿外科门诊', '神经外科门诊', '心脏血管外科门诊', '肝胆胰外科门诊'
                ];

                const tableData = deptNames.map(deptName => ({
                    deptName,
                    avgUsage: '62.2%',
                    amUsage: '62.2%',
                    pmUsage: '62.2%',
                    holidayUsage: '62.2%'
                }));

                const page = params.page || 1;
                const pageSize = params.pageSize || 10;

                let filteredData = tableData;
                if (params.deptName) {
                    filteredData = tableData.filter(item => item.deptName.includes(params.deptName));
                }

                const total = filteredData.length;
                const startIndex = (page - 1) * pageSize;
                const list = filteredData.slice(startIndex, startIndex + pageSize);

                resolve({
                    code: 200,
                    data: {
                        overview: {
                            avgUsage: '66.9%',
                            amUsage: '66.9%',
                            pmUsage: '66.9%',
                            holidayUsage: '66.9%'
                        },
                        table: {
                            list,
                            total,
                            page,
                            pageSize
                        }
                    }
                });
            }, 300);
        });
    },

    /**
     * 获取专科治疗量统计数据
     */
    getSpecialtyTreatmentStatsData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const deptNames = [
                    '心血管内科门诊', '呼吸科门诊', '消化科门诊', '神经内科门诊', '肾内科门诊',
                    '骨科门诊', '泌尿外科门诊', '神经外科门诊', '心脏血管外科门诊', '肝胆胰外科门诊'
                ];

                const tableData = deptNames.map(deptName => ({
                    deptName,
                    treatmentCount: 257,
                    treatmentAmount: 343734.6,
                    patientCount: 52
                }));

                const page = params.page || 1;
                const pageSize = params.pageSize || 10;

                let filteredData = tableData;
                if (params.deptName) {
                    filteredData = tableData.filter(item => item.deptName.includes(params.deptName));
                }

                const total = filteredData.length;
                const startIndex = (page - 1) * pageSize;
                const list = filteredData.slice(startIndex, startIndex + pageSize);

                resolve({
                    code: 200,
                    data: {
                        overview: {
                            treatmentCount: 256,
                            treatmentAmount: 5566.9,
                            patientCount: 66
                        },
                        table: {
                            list,
                            total,
                            page,
                            pageSize
                        }
                    }
                });
            }, 300);
        });
    },

    /**
     * 获取治疗统计报表数据
     */
    getTreatmentStatsData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const deptNames = [
                    '心血管内科', '呼吸科', '消化科', '神经内科', '肾内科',
                    '骨科', '泌尿外科', '神经外科', '心脏血管外科', '肝胆胰外科'
                ];

                // 生成30天趋势数据
                const trendDates = [];
                const trendData = [];
                for (let i = 29; i >= 0; i--) {
                    const d = new Date();
                    d.setDate(d.getDate() - i);
                    const m = String(d.getMonth() + 1).padStart(2, '0');
                    const day = String(d.getDate()).padStart(2, '0');
                    trendDates.push(`${m}-${day}`);
                    trendData.push(Math.floor(Math.random() * 80) + 20);
                }

                // TOP10治疗项目
                const topProjects = [
                    { name: '推拿按摩', value: 452 },
                    { name: '针灸治疗', value: 389 },
                    { name: '拔罐疗法', value: 356 },
                    { name: '艾灸治疗', value: 298 },
                    { name: '刮痧治疗', value: 267 },
                    { name: '中药熏蒸', value: 234 },
                    { name: '穴位贴敷', value: 198 },
                    { name: '经络检测', value: 176 },
                    { name: '电针治疗', value: 154 },
                    { name: '耳穴压豆', value: 132 }
                ];

                // 表格数据
                const tableData = deptNames.map((deptName, index) => {
                    const patientCount = Math.floor(Math.random() * 60) + 20;
                    const treatmentCount = patientCount * Math.floor(Math.random() * 5) + 5;
                    const treatmentAmount = treatmentCount * (Math.random() * 1000 + 500);
                    return {
                        rank: index + 1,
                        deptName,
                        patientCount,
                        treatmentCount,
                        treatmentAmount: parseFloat(treatmentAmount.toFixed(1)),
                        avgAmount: parseFloat((treatmentAmount / treatmentCount).toFixed(1))
                    };
                });

                const page = params.page || 1;
                const pageSize = params.pageSize || 10;
                const total = tableData.length;
                const startIndex = (page - 1) * pageSize;
                const list = tableData.slice(startIndex, startIndex + pageSize);

                resolve({
                    code: 200,
                    data: {
                        overview: {
                            patientCount: 256,
                            treatmentCount: 1236,
                            treatmentAmount: 5566.9,
                            avgAmount: 43.4
                        },
                        trend: {
                            dates: trendDates,
                            data: trendData
                        },
                        topProjects,
                        table: {
                            list,
                            total,
                            page,
                            pageSize
                        }
                    }
                });
            }, 300);
        });
    },

    /**
     * 获取预测门诊量统计数据
     * 模拟公式形态: 工作日460上下,周末8折
     */
    getForecastStatsData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const monthDates = [];
                const monthData = [];
                for (let i = 1; i <= 30; i++) {
                    const d = new Date();
                    d.setDate(d.getDate() + i);
                    monthDates.push(d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0'));
                    const weekend = d.getDay() === 0 || d.getDay() === 6;
                    monthData.push(Math.round(500 * 0.92 * (weekend ? 0.8 : 1)));
                }

                const yearMonths = [];
                const yearData = [];
                const now = new Date();
                for (let i = 1; i <= 12; i++) {
                    yearMonths.push(now.getFullYear() + '-' + String(i).padStart(2, '0'));
                    yearData.push(12000 + i * 200);
                }

                resolve({
                    code: 200,
                    data: {
                        overview: {
                            tomorrow: monthData[0],
                            nextWeek: monthData.slice(0, 7).reduce((a, b) => a + b, 0),
                            nextMonth: monthData.reduce((a, b) => a + b, 0),
                            nextYear: yearData.reduce((a, b) => a + b, 0)
                        },
                        monthForecast: {
                            dates: monthDates,
                            data: monthData
                        },
                        yearForecast: {
                            months: yearMonths,
                            data: yearData
                        }
                    }
                });
            }, 300);
        });
    },

    getServiceQualityStatsData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const deptNames = [
                    '心血管内科门诊', '呼吸科门诊', '消化科门诊', '神经内科门诊', '肾内科门诊',
                    '骨科门诊', '泌尿外科门诊', '神经外科门诊', '心脏血管外科门诊', '肝胆胰外科门诊'
                ];
                const positions = ['医师', '护士', '技师', '药师', '劳务派遣', '第三方购买服务'];
                const complaintCategories = ['病历问题', '费用问题', '服务问题', '告知问题', '沟通问题', '医疗质量'];
                const complaintResults = ['有效投诉', '无效投诉'];
                const praiseMethods = ['锦旗', '感谢信', '口头传达'];
                const feedbacks = ['已反馈', '未反馈'];

                const complaintContents = [
                    '本人为患者家属，于近期在贵院专家门诊代诊咨询，现如实投诉该医生接诊态度傲慢、缺乏医德、拒不履行诊疗告知义务，仅生硬回复一句"等结果出来再来"，对家属所有关于空窗期护理、注意事项的合理疑问一概拒绝解答。',
                    '线上问诊收了诊金不做回复，多次催促无人应答。',
                    '预约挂号后到院被告知医生停诊，未提前通知，白跑一趟。'
                ];

                // 两个来源都展示：院领导信箱(源库)只给源里有的列，人工登记给人工补的列，靠"来源"列区分
                const generateComplaints = () => deptNames.map((dept, i) => i % 2 === 0
                    ? {
                        source: '院领导信箱',
                        time: '2025-11-25 13:50',
                        dept,
                        person: '张三',
                        result: complaintResults[i % complaintResults.length],
                        content: complaintContents[i % complaintContents.length],
                        appeal: '要求批评教育并整改，加强门诊行风管理'
                    }
                    : {
                        source: '人工登记',
                        time: '2025-11-25 13:50',
                        dept,
                        person: '张三',
                        position: positions[i % positions.length],
                        category: complaintCategories[i % complaintCategories.length],
                        result: complaintResults[i % complaintResults.length],
                        remark: '行风办已回访'
                    });

                // 源库表扬分支的表单里没有科室和被表扬人这两题，留空
                const generatePraise = () => deptNames.map((dept, i) => i % 2 === 0
                    ? {
                        source: '院领导信箱',
                        time: '2025-11-25 13:50',
                        content: '我要表扬心内科刘曦医生，接诊耐心细致，把病情和后续注意事项讲得很清楚，麻烦帮我表扬转发一下。'
                    }
                    : {
                        source: '人工登记',
                        time: '2025-11-25 13:50',
                        dept,
                        person: '张三',
                        position: positions[i % positions.length],
                        method: praiseMethods[i % praiseMethods.length],
                        feedback: feedbacks[i % feedbacks.length],
                        remark: ''
                    });

                const page = params.page || 1;
                const pageSize = params.pageSize || 10;
                const tab = params.tab || 'complaint';

                const allData = tab === 'complaint' ? generateComplaints() : generatePraise();
                let filteredData = allData;
                if (params.deptName) {
                    filteredData = allData.filter(item => item.dept.includes(params.deptName));
                }
                const total = filteredData.length;
                const startIndex = (page - 1) * pageSize;
                const list = filteredData.slice(startIndex, startIndex + pageSize);

                resolve({
                    code: 200,
                    data: {
                        overview: {
                            complaintCount: 46,
                            praiseCount: 46
                        },
                        [tab]: {
                            list,
                            total,
                            page,
                            pageSize
                        }
                    }
                });
            }, 300);
        });
    },

    getQualityControlStatsData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const allMonths = ['2025-12', '2025-11', '2025-10', '2025-09', '2025-08', '2025-07', '2025-06', '2025-05', '2025-04', '2025-03'];
                const startMonth = params.startMonth || allMonths[allMonths.length - 1];
                const endMonth = params.endMonth || allMonths[0];
                const months = allMonths.filter(m => m >= startMonth && m <= endMonth);
                const indicators = [
                    'emrUsageRate', 'standardDiagnosisRate', 'onTimeRate', 'stopRate',
                    'chemoRecordRate', 'chemoAdverseRate', 'chemoInfusionRate',
                    'criticalValueRate', 'bloodDrawErrorRate', 'surgeryComplicationRate', 'adverseEventRate'
                ];

                const tableData = months.map(month => {
                    const row = { month };
                    indicators.forEach(ind => {
                        row[ind] = '62.2%';
                    });
                    return row;
                });

                const page = params.page || 1;
                const pageSize = params.pageSize || 10;
                const total = tableData.length;
                const startIndex = (page - 1) * pageSize;
                const list = tableData.slice(startIndex, startIndex + pageSize);

                resolve({
                    code: 200,
                    data: {
                        overview: {
                            emrUsageRate: '46.2%',
                            standardDiagnosisRate: '46.2%',
                            onTimeRate: '46.2%',
                            stopRate: '46.2%',
                            chemoRecordRate: '46.2%',
                            chemoAdverseRate: '46.2%',
                            chemoInfusionRate: '46.2%',
                            criticalValueRate: '46.2%',
                            bloodDrawErrorRate: '46.2%',
                            surgeryComplicationRate: '46.2%',
                            adverseEventRate: '46.2%'
                        },
                        table: {
                            list,
                            total,
                            page,
                            pageSize
                        }
                    }
                });
            }, 300);
        });
    },

    getInternetHospitalStatsData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const operationItems = [
                    { name: '总挂号量（含退号）', current: 120, last: 100 },
                    { name: '净接诊量（不含退号）', current: 120, last: 100 },
                    { name: '病历书写量', current: 120, last: 100 },
                    { name: '药品处方开具量', current: 120, last: 100 },
                    { name: '药品处方执行量', current: 120, last: 100 },
                    { name: '挂号费（元）', current: '12,000.00', last: '10,000.00' },
                    { name: '检查检验费（元）', current: '12,000.00', last: '10,000.00' },
                    { name: '药品处方费（元）', current: '12,000.00', last: '10,000.00' },
                    { name: '住院证开具量', current: 100, last: 120 }
                ];

                const businessCategories = ['在线诊疗', '用药咨询', '护理咨询', '便民咨询', '线上免费回诊', '复诊续方', '特色制剂', '快速问诊', '自助开单', '心理咨询'];
                const businessData = businessCategories.map(() => ({
                    current: Math.floor(Math.random() * 5000) + 5000,
                    last: Math.floor(Math.random() * 5000) + 5000
                }));

                const deptNames = ['皮肤_风湿免疫科门诊', '全科医学科门诊', '心血管内科门诊', '神经内科门诊', '肾病科门诊', '营养科门诊', '血液科门诊', '妇产科门诊', '中医科门诊', '消化科门诊'];
                const deptRanking = deptNames.map((dept, i) => ({
                    rank: i + 1,
                    deptName: dept,
                    currentMonth: 120,
                    lastMonth: 100,
                    growth: `+${Math.floor(Math.random() * 30) + 10}%`
                }));

                const doctorNames = ['张一', '张二', '张三', '张四', '张五', '张六', '张七', '张八', '张九', '张十'];
                const doctorRanking = doctorNames.map((name, i) => ({
                    rank: i + 1,
                    doctorName: name,
                    deptName: deptNames[i % deptNames.length],
                    title: '主治医师',
                    currentMonth: 100
                }));

                // 平均候诊时长TOP20：科室名 + 分钟数
                const growthCategories = ['皮肤_风湿免疫科门诊', '心血管内科门诊', '神经内科门诊', '消化科门诊', '呼吸科门诊', '肾病科门诊', '中医科门诊', '血液科门诊', '营养科门诊', '妇产科门诊', '全科医学科门诊', '内分泌科门诊', '眼科门诊', '耳鼻喉科门诊', '口腔科门诊', '皮肤科门诊', '骨科门诊', '泌尿外科门诊', '儿科门诊', '康复医学科门诊'];
                const growthData = growthCategories.map(() => Math.floor(Math.random() * 70) + 20);

                const deptPage = params.deptPage || 1;
                const deptPageSize = params.deptPageSize || 10;
                const doctorPage = params.doctorPage || 1;
                const doctorPageSize = params.doctorPageSize || 10;

                resolve({
                    code: 200,
                    data: {
                        overview: {
                            outpatientVolume: 4652,
                            doctorRatio: '73.5%',
                            receptionRate: '92.6%',
                            prescriptionRate: '83.1%',
                            recordRate: '95.7%',
                            reviewRate: '68.7%',
                            executionRate: '71.9%'
                        },
                        operationTable: operationItems.map(item => ({
                            ...item,
                            growth: `+${Math.floor(Math.random() * 30) + 10}%`
                        })),
                        businessChart: {
                            categories: businessCategories,
                            current: businessData.map(d => d.current),
                            last: businessData.map(d => d.last)
                        },
                        deptRanking: {
                            list: deptRanking.slice((deptPage - 1) * deptPageSize, deptPage * deptPageSize),
                            total: deptRanking.length,
                            page: deptPage,
                            pageSize: deptPageSize
                        },
                        doctorRanking: {
                            list: doctorRanking.slice((doctorPage - 1) * doctorPageSize, doctorPage * doctorPageSize),
                            total: doctorRanking.length,
                            page: doctorPage,
                            pageSize: doctorPageSize
                        },
                        growthChart: {
                            categories: growthCategories,
                            data: growthData
                        }
                    }
                });
            }, 300);
        });
    },

    /**
     * 获取科室字典
     * @param {Object} params - { deptType, deptCode, deptName, ...ext }
     * @returns {Promise} 返回科室列表
     */
    getDeptDict(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const deptType = params.deptType != null ? params.deptType : 0;
                const deptCode = params.deptCode || '';
                const deptName = params.deptName || '';

                // 门诊科室样例数据
                const outpatientDepts = [
                    { deptCode: '0000', deptName: '全部', deptType: 0, parentCode: '', level: 0 },
                    { deptCode: '0101', deptName: '心血管内科门诊', deptType: 0, parentCode: '0100', level: 2 },
                    { deptCode: '0102', deptName: '呼吸科门诊', deptType: 0, parentCode: '0100', level: 2 },
                    { deptCode: '0103', deptName: '消化科门诊', deptType: 0, parentCode: '0100', level: 2 },
                    { deptCode: '0104', deptName: '神经内科门诊', deptType: 0, parentCode: '0100', level: 2 },
                    { deptCode: '0105', deptName: '肾内科门诊', deptType: 0, parentCode: '0100', level: 2 },
                    { deptCode: '0201', deptName: '骨科门诊', deptType: 0, parentCode: '0200', level: 2 },
                    { deptCode: '0202', deptName: '泌尿外科门诊', deptType: 0, parentCode: '0200', level: 2 },
                    { deptCode: '0203', deptName: '神经外科门诊', deptType: 0, parentCode: '0200', level: 2 },
                    { deptCode: '0204', deptName: '心脏血管外科门诊', deptType: 0, parentCode: '0200', level: 2 },
                    { deptCode: '0205', deptName: '肝胆胰外科门诊', deptType: 0, parentCode: '0200', level: 2 }
                ];

                // 住院科室样例数据
                const inpatientDepts = [
                    { deptCode: '0000', deptName: '全部', deptType: 1, parentCode: '', level: 0 },
                    { deptCode: '1101', deptName: '心血管内科病房', deptType: 1, parentCode: '1100', level: 2 },
                    { deptCode: '1102', deptName: '呼吸科病房', deptType: 1, parentCode: '1100', level: 2 },
                    { deptCode: '1103', deptName: '消化科病房', deptType: 1, parentCode: '1100', level: 2 }
                ];

                // 其他科室样例数据
                const otherDepts = [
                    { deptCode: '0000', deptName: '全部', deptType: 2, parentCode: '', level: 0 },
                    { deptCode: '9001', deptName: '体检中心', deptType: 2, parentCode: '', level: 1 },
                    { deptCode: '9002', deptName: '检验科', deptType: 2, parentCode: '', level: 1 }
                ];

                let list = [];
                if (deptType === 0) list = outpatientDepts;
                else if (deptType === 1) list = inpatientDepts;
                else if (deptType === 2) list = otherDepts;
                else list = [...outpatientDepts, ...inpatientDepts, ...otherDepts];

                // 按 deptCode 精确筛选（0000 表示全部，保留所有）
                if (deptCode && deptCode !== '0000') {
                    list = list.filter(item => item.deptCode === deptCode);
                }

                // 按 deptName 模糊匹配
                if (deptName) {
                    list = list.filter(item => item.deptName.includes(deptName));
                }

                resolve({
                    code: 200,
                    data: {
                        list,
                        total: list.length
                    }
                });
            }, 200);
        });
    },

    /**
     * 通用字典（localStorage 持久化，支持 query/add/delete）
     */
    getDataDict(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const seed = {
                    position: ['医师', '护士', '技师', '药师', '劳务派遣', '第三方购买服务'],
                    complaintCategory: ['病历问题', '费用问题', '服务问题', '告知问题', '沟通问题', '医疗质量'],
                    complaintResult: ['有效投诉', '无效投诉'],
                    praiseMethod: ['锦旗', '感谢信', '口头传达'],
                    feedback: ['已反馈', '未反馈']
                };
                const storeKey = 'mock_common_dict';
                let store = JSON.parse(localStorage.getItem(storeKey) || 'null');
                if (!store) {
                    store = {};
                    let id = 1;
                    Object.keys(seed).forEach(type => {
                        store[type] = seed[type].map((name, idx) => ({
                            id: id++, dictType: type, dictCode: type + '_' + (idx + 1),
                            dictName: name, sortNo: idx + 1, status: 1
                        }));
                    });
                    localStorage.setItem(storeKey, JSON.stringify(store));
                }

                const action = params.action || 'query';
                if (action === 'add') {
                    const type = params.dictType;
                    if (!store[type]) store[type] = [];
                    const maxId = Math.max(0, ...Object.values(store).flat().map(i => i.id || 0));
                    store[type].push({
                        id: maxId + 1, dictType: type,
                        dictCode: params.dictCode || (type + '_' + (store[type].length + 1)),
                        dictName: params.dictName, sortNo: store[type].length + 1, status: 1
                    });
                    localStorage.setItem(storeKey, JSON.stringify(store));
                    resolve({ code: 200, data: { affected: 1 } });
                    return;
                }
                if (action === 'delete') {
                    Object.keys(store).forEach(type => {
                        store[type] = store[type].filter(i => i.id !== params.id);
                    });
                    localStorage.setItem(storeKey, JSON.stringify(store));
                    resolve({ code: 200, data: { affected: 1 } });
                    return;
                }
                const list = params.dictType ? (store[params.dictType] || []) : Object.values(store).flat();
                resolve({ code: 200, data: { list, total: list.length } });
            }, 200);
        });
    },

    /**
     * 人员字典
     */
    getStaffDict(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const depts = [
                    { deptCode: '0101', deptName: '心血管内科门诊' },
                    { deptCode: '0102', deptName: '呼吸科门诊' },
                    { deptCode: '0103', deptName: '消化科门诊' },
                    { deptCode: '0104', deptName: '神经内科门诊' },
                    { deptCode: '0105', deptName: '肾内科门诊' }
                ];
                const names = ['张医生', '李医生', '王护士', '赵技师', '钱药师', '孙医生', '周护士', '吴医生'];
                const positions = ['医师', '护士', '技师', '药师'];
                let list = names.map((name, i) => ({
                    id: i + 1,
                    staffCode: 'S' + String(1001 + i),
                    staffName: name,
                    deptCode: depts[i % depts.length].deptCode,
                    deptName: depts[i % depts.length].deptName,
                    position: positions[i % positions.length],
                    status: 1
                }));
                if (params.deptCode && params.deptCode !== '0000') {
                    list = list.filter(s => s.deptCode === params.deptCode);
                }
                if (params.staffName) {
                    list = list.filter(s => s.staffName.includes(params.staffName));
                }
                resolve({ code: 200, data: { list, total: list.length } });
            }, 200);
        });
    },

    /**
     * 门诊服务质量数据维护（localStorage 持久化，支持 query/save/delete）
     */
    getServiceQualityMaintainData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const storeKey = 'mock_svc_quality_maintain';
                let store = JSON.parse(localStorage.getItem(storeKey) || 'null');
                if (!store) {
                    store = { complaint: [], praise: [] };
                    for (let i = 1; i <= 23; i++) {
                        store.complaint.push({
                            id: i, time: '2025-09-' + String((i % 28) + 1).padStart(2, '0') + ' 10:30',
                            deptCode: '010' + (i % 5 + 1), deptName: '心血管内科门诊',
                            personName: '张医生', position: '医师',
                            category: i % 2 ? '病历问题' : '费用问题',
                            result: i % 2 ? '有效投诉' : '无效投诉', remark: ''
                        });
                        store.praise.push({
                            id: i, time: '2025-09-' + String((i % 28) + 1).padStart(2, '0') + ' 11:00',
                            deptCode: '010' + (i % 5 + 1), deptName: '心血管内科门诊',
                            personName: '李医生', position: '医师',
                            method: i % 2 ? '锦旗' : '感谢信',
                            feedback: i % 2 ? '已反馈' : '未反馈', remark: ''
                        });
                    }
                    localStorage.setItem(storeKey, JSON.stringify(store));
                }

                const type = params.type === 'praise' ? 'praise' : 'complaint';
                const action = params.action || 'query';

                if (action === 'save') {
                    const maxId = Math.max(0, ...store.complaint.map(i => i.id || 0), ...store.praise.map(i => i.id || 0));
                    let nextId = maxId + 1;
                    (params.list || []).forEach(item => {
                        if (item.id) {
                            const idx = store[type].findIndex(i => i.id === item.id);
                            if (idx >= 0) store[type][idx] = { ...store[type][idx], ...item };
                        } else {
                            store[type].push({ ...item, id: nextId++ });
                        }
                    });
                    localStorage.setItem(storeKey, JSON.stringify(store));
                    resolve({ code: 200, data: { affected: (params.list || []).length } });
                    return;
                }
                if (action === 'delete') {
                    store[type] = store[type].filter(i => i.id !== params.id);
                    localStorage.setItem(storeKey, JSON.stringify(store));
                    resolve({ code: 200, data: { affected: 1 } });
                    return;
                }
                // query：按日期过滤（time 前10位为日期）
                let list = store[type];
                if (params.startDate) list = list.filter(i => (i.time || '').slice(0, 10) >= params.startDate);
                if (params.endDate) list = list.filter(i => (i.time || '').slice(0, 10) <= params.endDate);
                const page = params.page || 1;
                const pageSize = params.pageSize || 10;
                const total = list.length;
                const start = (page - 1) * pageSize;
                resolve({
                    code: 200,
                    data: { list: list.slice(start, start + pageSize), total, page, pageSize }
                });
            }, 200);
        });
    },

    /**
     * 门诊管理质量控制数据维护（localStorage 持久化，query/save，按 月份+指标 覆盖）
     */
    getQcMaintainData(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const storeKey = 'mock_qc_maintain';
                let store = JSON.parse(localStorage.getItem(storeKey) || 'null');
                if (!store) {
                    store = {};
                    localStorage.setItem(storeKey, JSON.stringify(store));
                }
                const month = params.statMonth || new Date().toISOString().slice(0, 7);
                if (params.action === 'save') {
                    if (!store[month]) store[month] = {};
                    (params.list || []).forEach(item => {
                        store[month][item.indicatorCode] = item;
                    });
                    localStorage.setItem(storeKey, JSON.stringify(store));
                    resolve({ code: 200, data: { affected: (params.list || []).length } });
                    return;
                }
                resolve({ code: 200, data: { list: Object.values(store[month] || {}) } });
            }, 200);
        });
    },


    /**
     * 候诊排行分析（概览 + 科室排行）
     */
    getWaitingRankStats(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const depts = [
                    ['0501', '眼科门诊'], ['0401', '儿科门诊'], ['0301', '妇科门诊'],
                    ['0205', '肝胆胰外科门诊'], ['0204', '心脏血管外科门诊'], ['0203', '神经外科门诊'],
                    ['0202', '泌尿外科门诊'], ['0201', '骨科门诊'], ['0105', '肾内科门诊'],
                    ['0104', '神经内科门诊'], ['0103', '消化科门诊'], ['0101', '心血管内科门诊']
                ];
                const all = depts.map(([deptCode, deptName], i) => ({
                    rankNum: i + 1,
                    deptCode,
                    deptName,
                    avgWaitingTime: Math.round((18.5 + i * 2.3) * 100) / 100,
                    waitingCount: 12 + i
                }));
                let filtered = all;
                if (params.deptCode) filtered = all.filter(d => d.deptCode === params.deptCode);
                if (params.deptName) filtered = filtered.filter(d => d.deptName.includes(params.deptName));
                const sortField = params.sortField || 'avgWaitingTime';
                const dir = params.sortDir === 'desc' ? -1 : 1;
                filtered.sort((a, b) => {
                    if (a[sortField] < b[sortField]) return -1 * dir;
                    if (a[sortField] > b[sortField]) return 1 * dir;
                    return a.rankNum - b.rankNum;
                });
                const page = params.page || 1;
                const pageSize = params.pageSize || 10;
                const start = (page - 1) * pageSize;
                resolve({
                    code: 200,
                    data: {
                        overview: { avgWaitingTime: 26.80, waitingCount: 142 },
                        table: {
                            list: filtered.slice(start, start + pageSize),
                            total: filtered.length,
                            page,
                            pageSize
                        }
                    }
                });
            }, 200);
        });
    },

    /**
     * 挂号接诊时段分析（概览 + 分时段趋势 + 医生×时段矩阵）
     */
    getReceptSlotStats(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const slots = Array.from({ length: 24 }, (_, h) => `${String(h).padStart(2, '0')}:00`);
                const regByHour = { 7: 12, 8: 180, 9: 260, 10: 230, 11: 150, 12: 60, 13: 140, 14: 190, 15: 170, 16: 110, 17: 65, 18: 20, 19: 8 };
                const recByHour = { 8: 90, 9: 170, 10: 240, 11: 210, 12: 120, 13: 110, 14: 160, 15: 185, 16: 135, 17: 70, 18: 10 };
                const regCounts = slots.map((_, h) => regByHour[h] || 0);
                const receptCounts = slots.map((_, h) => recByHour[h] || 0);
                const regTotal = regCounts.reduce((a, b) => a + b, 0);
                const receptTotal = receptCounts.reduce((a, b) => a + b, 0);
                resolve({
                    code: 200,
                    data: {
                        overview: {
                            regCount: regTotal,
                            receptCount: receptTotal
                        },
                        depts: [
                            { deptCode: '1001', deptName: '心血管内科' },
                            { deptCode: '1002', deptName: '呼吸内科' },
                            { deptCode: '1003', deptName: '消化内科' }
                        ],
                        chart: { slots, regCounts, receptCounts }
                    }
                });
            }, 200);
        });
    },

    /**
     * 门诊诊断分析（概览 + TOP柱状图 + 汇总表格）
     */
    getDiagAnalysisStats(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                const seed = [
                    ['2026-12-14', '高血压', 320],
                    ['2026-12-14', '急性上呼吸道感染', 286],
                    ['2026-12-14', '2型糖尿病', 215],
                    ['2026-12-13', '高血压', 298],
                    ['2026-12-13', '慢性胃炎', 178],
                    ['2026-12-13', '急性上呼吸道感染', 265],
                    ['2026-12-12', '2型糖尿病', 198],
                    ['2026-12-12', '高血压', 305],
                    ['2026-12-12', '眩晕病', 152],
                    ['2026-12-11', '腰痛', 136],
                    ['2026-12-11', '高血压', 312],
                    ['2026-12-11', '心绞痛', 118]
                ];
                const list = seed
                    .map(([statDate, diagName, diagCount]) => ({ statDate, diagName, diagCount }))
                    .filter(r => !params.diagName || r.diagName === params.diagName);
                const sumMap = {};
                list.forEach(r => { sumMap[r.diagName] = (sumMap[r.diagName] || 0) + r.diagCount; });
                const topN = params.topN == null ? 10 : (params.topN <= 0 ? Infinity : params.topN);
                const topList = Object.entries(sumMap)
                    .map(([diagName, diagCount]) => ({ diagName, diagCount }))
                    .sort((a, b) => b.diagCount - a.diagCount)
                    .slice(0, topN);
                const page = params.page || 1, pageSize = params.pageSize || 10;
                const start = (page - 1) * pageSize;
                resolve({
                    code: 200,
                    data: {
                        overview: {
                            totalCount: list.reduce((s, r) => s + r.diagCount, 0),
                            distinctDiagCount: topList.length
                        },
                        diagNameOptions: ['高血压', '急性上呼吸道感染', '2型糖尿病', '慢性胃炎', '眩晕病', '腰痛', '心绞痛'],
                        topList,
                        table: { list: list.slice(start, start + pageSize), total: list.length, page, pageSize }
                    }
                });
            }, 200);
        });
    },

    /**
     * 导出 Excel（模拟）
     */
    exportExcel(params = {}) {
        return new Promise((resolve) => {
            setTimeout(() => {
                resolve({ code: 200, data: { message: '导出成功' } });
            }, 300);
        });
    }
};
