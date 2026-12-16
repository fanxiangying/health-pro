<template>
  <div class="chart-container">
    <div ref="amountLineChart" class="chart"></div>
  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  name: 'AmountLineChart',
  data() {
    return {
      chart: null
    }
  },
  mounted() {
    this.chart = echarts.init(this.$refs.amountLineChart)
    this.fetchData()
    window.addEventListener('resize', this.resizeChart)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.resizeChart)
    this.chart && this.chart.dispose()
  },
  methods: {
    resizeChart() {
      this.chart && this.chart.resize()
    },

    /**
     * 模拟获取成交额数据
     * 后续直接替换成 axios 请求即可
     */
    fetchData() {
      this.$axios.get('/order/amount/statistics')
        .then(res => {
          const data = res.data.data
          const xData = data.map(item => item.month)
          const yData = data.map(item => item.totalAmount)
          this.renderChart(xData, yData)
        })
        .catch(err => {
          console.error('获取统计数据失败', err)
        })
    },

    renderChart(xData, yData) {
      const option = {
        title: {
          text: '体检成交额统计',
          left: 'center'
        },
        tooltip: {
          trigger: 'axis',
          formatter: '{b}：¥{c}'
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: xData
        },
        yAxis: {
          type: 'value',
          axisLabel: {
            formatter: '¥{value}'
          }
        },
        series: [
          {
            name: '成交额',
            type: 'line',
            smooth: true,
            data: yData,
            areaStyle: {}
          }
        ]
      }

      this.chart.setOption(option)
    }
  }
}
</script>

<style scoped>
.chart-container {
  width: 100%;
}

.chart {
  width: 100%;
  height: 400px;
}
</style>
