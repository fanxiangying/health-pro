<template>
  <div class="statistics-page">
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <AgePieChart />
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card>
          <AmountLineChart />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import AgePieChart from '@/components/AgePieChart.vue'
import AmountLineChart from '@/components/AmountLineChart.vue'

export default {
  name: 'OperationStatistics',
  components: {
    AgePieChart,
    AmountLineChart
  }
}
</script>

<style scoped>
.statistics-page {
  padding: 20px;
}
</style>
