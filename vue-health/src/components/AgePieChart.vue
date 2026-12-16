<template>
    <div class="chart-container">
        <div ref="agePieChart" style="width: 100%; height: 400px;"></div>
    </div>
</template>

<script>
import * as echarts from 'echarts';

export default {
    data() {
        return {
            myChart: null
        };
    },
    mounted() {
        this.myChart = echarts.init(this.$refs.agePieChart);
        this.fetchData();
        window.addEventListener('resize', this.resizeChart);
    },
    beforeDestroy() {
        window.removeEventListener('resize', this.resizeChart);
        if (this.myChart) {
            this.myChart.dispose();
        }
    },
    methods: {
        resizeChart() {
            this.myChart && this.myChart.resize();
        },
        async fetchData() {
            try {
                const res = await this.$axios.get('/user/countAge');
                const responseBody = res.data;
                if (responseBody.code === 1) {
                    // 1) 固定顺序（也控制 legend 顺序）
                    const ranges = ['18岁以下', '19-30岁', '31-40岁', '41-50岁', '51岁以上'];
                    // 2) 后端返回转 Map，便于补全
                    const map = new Map((responseBody.data || []).map(i => [i.ageRange, i.count]));
                    // 3) 补全缺失项（没返回的视为 0）
                    const chartData = ranges.map(r => ({
                        name: r,
                        value: map.get(r) || 0
                    }));
                    this.renderChart(chartData);
                } else {
                    this.$message.error(responseBody.msg || '获取年龄统计失败');
                }
            } catch (error) {
                console.error('获取数据失败:', error);
                this.$message.error('服务器连接失败');
            }
        },
        renderChart(data) {
            const option = {
                color: [
                    '#EE6666', // 柔红
                    '#FAC858', // 浅橙黄
                    '#73C0DE', // 天蓝
                    '#FFC0CB', // 淡粉
                    '#9A60B4'  // 淡紫
                ],
                title: {
                    text: '用户年龄段分布统计',
                    left: 'center'
                },
                tooltip: {
                    trigger: 'item',
                    formatter: '{b}: {c} 人 ({d}%)'
                },
                legend: {
                    bottom: '5%',
                    left: 'center'
                },
                series: [
                    {
                        name: '年龄分段',
                        type: 'pie',
                        radius: ['40%', '70%'],
                        label: {
                            formatter: '{b}'
                        },
                        data
                    }
                ]
            };
            this.myChart.setOption(option);
        }
    }
};
</script>
