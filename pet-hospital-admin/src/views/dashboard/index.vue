<template>
  <div class="dashboard-container">
    <!-- 欢迎区 -->
    <el-card class="welcome-card" shadow="never">
      <div class="welcome-content">
        <div>
          <h2>欢迎你，{{ name }}</h2>
          <p>这里是智慧宠物医院管理系统后台首页，可实时查看系统运行概况。</p>
        </div>
      </div>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <el-card class="stat-card card-user" shadow="hover" v-loading="loading">
          <div class="stat-title">用户总数</div>
          <div class="stat-value">{{ stat.userCount }}</div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="stat-card card-pet" shadow="hover" v-loading="loading">
          <div class="stat-title">宠物总数</div>
          <div class="stat-value">{{ stat.petCount }}</div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="stat-card card-appointment" shadow="hover" v-loading="loading">
          <div class="stat-title">今日已有预约</div>
          <div class="stat-value">{{ stat.todayAppointment }}</div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="stat-card card-doctor" shadow="hover" v-loading="loading">
          <div class="stat-title">医生数量</div>
          <div class="stat-value">{{ stat.doctorCount }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="stat-row">
      <el-col :span="8">
        <el-card class="stat-card card-income" shadow="hover" v-loading="loading">
          <div class="stat-title">今日预约收入</div>
          <div class="stat-value income-value">￥{{ stat.todayAppointmentIncome }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card card-drug" shadow="hover" v-loading="loading">
          <div class="stat-title">今日药品收入</div>
          <div class="stat-value income-value">￥{{ stat.todayDrugIncome }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card card-total" shadow="hover" v-loading="loading">
          <div class="stat-title">今日总收入</div>
          <div class="stat-value income-value">￥{{ stat.todayTotalIncome }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card">
          <div slot="header">今日预约完成率</div>
          <div ref="gaugeChart" class="chart-box"></div>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card shadow="hover" class="chart-card">
          <div slot="header">系统数据总览</div>
          <div ref="barChart" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="24">
        <el-card shadow="hover" class="chart-card">
          <div slot="header">预约状态分布</div>
          <div ref="pieChart" class="chart-box pie-box"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'
import request from '@/utils/request'
import * as echarts from 'echarts'

export default {
  name: 'Dashboard',
  data() {
    return {
      loading: false,
      timer: null,
      gaugeChart: null,
      barChart: null,
      pieChart: null,
      stat: {
        userCount: 0,
        petCount: 0,
        todayAppointment: 0,
        doctorCount: 0,
        completedAppointment: 0,
        pendingAppointment: 0,
        cancelledAppointment: 0,
        confirmedAppointment: 0,
        todayAppointmentIncome: 0,
        todayDrugIncome: 0,
        todayTotalIncome: 0,
        pendingPrescription: 0
      }
    }
  },
  computed: {
    ...mapGetters(['name']),
    finishRate() {
      const total = this.stat.todayAppointment || 0
      const completed = this.stat.completedAppointment || 0
      if (!total) return 0
      return Number(((completed / total) * 100).toFixed(0))
    }
  },
  mounted() {
    this.initCharts()
    this.loadStat()
    this.startAutoRefresh()
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    this.clearAutoRefresh()
    window.removeEventListener('resize', this.handleResize)

    if (this.gaugeChart) this.gaugeChart.dispose()
    if (this.barChart) this.barChart.dispose()
    if (this.pieChart) this.pieChart.dispose()
  },
  methods: {
    async loadStat() {
    this.loading = true
    try {
      const data = await request({
        url: '/dashboard/stat',
        method: 'get'
      })

      this.stat = {
        userCount: data.userCount || 0,
        petCount: data.petCount || 0,
        todayAppointment: data.todayAppointment || 0,
        doctorCount: data.doctorCount || 0,
        completedAppointment: data.completedAppointment || 0,
        pendingAppointment: data.pendingAppointment || 0,
        cancelledAppointment: data.cancelledAppointment || 0,
        confirmedAppointment: data.confirmedAppointment || 0,
        todayAppointmentIncome: data.todayAppointmentIncome || 0,
        todayDrugIncome: data.todayDrugIncome || 0,
        todayTotalIncome: data.todayTotalIncome || 0,
        pendingPrescription: data.pendingPrescription || 0
      }

      this.renderCharts()
    } catch (error) {
      console.error('获取首页统计失败', error)
    } finally {
      this.loading = false
    }
  },

    initCharts() {
      this.$nextTick(() => {
        if (this.$refs.gaugeChart) {
          this.gaugeChart = echarts.init(this.$refs.gaugeChart)
        }
        if (this.$refs.barChart) {
          this.barChart = echarts.init(this.$refs.barChart)
        }
        if (this.$refs.pieChart) {
          this.pieChart = echarts.init(this.$refs.pieChart)
        }
        this.renderCharts()
      })
    },

    renderCharts() {
      this.renderGaugeChart()
      this.renderBarChart()
      this.renderPieChart()
    },

    renderGaugeChart() {
      if (!this.gaugeChart) return

      const option = {
        tooltip: {
          formatter: '{a} <br/>{b}: {c}%'
        },
        series: [
          {
            name: '完成率',
            type: 'gauge',
            progress: {
              show: true,
              width: 16
            },
            axisLine: {
              lineStyle: {
                width: 16
              }
            },
            axisTick: {
              show: false
            },
            splitLine: {
              length: 12
            },
            axisLabel: {
              distance: 18,
              fontSize: 12
            },
            detail: {
              valueAnimation: true,
              formatter: '{value}%',
              fontSize: 24,
              offsetCenter: [0, '65%']
            },
            data: [
              {
                value: this.finishRate,
                name: '今日完成率'
              }
            ]
          }
        ]
      }

      this.gaugeChart.setOption(option)
    },

    renderBarChart() {
      if (!this.barChart) return

      const option = {
        tooltip: {
          trigger: 'axis'
        },
        grid: {
          left: '5%',
          right: '5%',
          bottom: '8%',
          top: '12%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: ['用户总数', '宠物总数', '今日预约', '医生数量', '待发药处方']
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '数量',
            type: 'bar',
            barWidth: '40%',
            data: [
              this.stat.userCount,
              this.stat.petCount,
              this.stat.todayAppointment,
              this.stat.doctorCount,
              this.stat.pendingPrescription
            ],
            label: {
              show: true,
              position: 'top'
            }
          }
        ]
      }

      this.barChart.setOption(option)
    },

    renderPieChart() {
  if (!this.pieChart) return

  const pieData = [
    { value: this.stat.pendingAppointment, name: '待确认' },
    { value: this.stat.confirmedAppointment, name: '已确认' },
    { value: this.stat.completedAppointment, name: '已完成' },
    { value: this.stat.cancelledAppointment, name: '已取消' }
  ]

  const option = {
    tooltip: {
      trigger: 'item'
    },
    legend: {
      bottom: 10
    },
    series: [
      {
        name: '预约状态',
        type: 'pie',
        radius: '70%', // ✅ 标准饼图
        center: ['50%', '45%'],
        avoidLabelOverlap: false,
        label: {
          formatter: '{b}\n{d}%',
          fontSize: 12
        },
        emphasis: {
          itemStyle: {
            shadowBlur: 15,
            shadowOffsetX: 0
          }
        },
        data: pieData
      }
    ]
  }

  this.pieChart.setOption(option)
},

    startAutoRefresh() {
      this.timer = setInterval(() => {
        this.loadStat()
      }, 30000)
    },

    clearAutoRefresh() {
      if (this.timer) {
        clearInterval(this.timer)
        this.timer = null
      }
    },

    handleResize() {
      if (this.gaugeChart) this.gaugeChart.resize()
      if (this.barChart) this.barChart.resize()
      if (this.pieChart) this.pieChart.resize()
    }
  }
}
</script>

<style lang="scss" scoped>
.dashboard-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100%;
}

.welcome-card {
  margin-bottom: 20px;
  border-radius: 12px;

  .welcome-content {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  h2 {
    margin: 0 0 10px;
    font-size: 24px;
    color: #303133;
  }

  p {
    margin: 0;
    color: #606266;
    font-size: 14px;
  }
}

.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  height: 120px;
  border-radius: 12px;
  color: #fff;
  text-align: center;
  display: flex;
  flex-direction: column;
  justify-content: center;

  .stat-title {
    font-size: 14px;
    margin-bottom: 12px;
    opacity: 0.95;
  }

  .stat-value {
    font-size: 34px;
    font-weight: bold;
    line-height: 1;
  }
}

.card-user {
  background: linear-gradient(135deg, #409eff, #66b1ff);
}

.card-pet {
  background: linear-gradient(135deg, #67c23a, #85ce61);
}

.card-appointment {
  background: linear-gradient(135deg, #e6a23c, #ebb563);
}

.card-doctor {
  background: linear-gradient(135deg, #909399, #a6a9ad);
}

.card-income {
  background: linear-gradient(135deg, #409eff, #66b1ff);
}

.card-drug {
  background: linear-gradient(135deg, #67c23a, #85ce61);
}

.card-total {
  background: linear-gradient(135deg, #e6a23c, #ebb563);
}

.income-value {
  font-size: 28px;
}

.chart-row {
  margin-bottom: 20px;
}

.chart-card {
  border-radius: 12px;
}

.chart-box {
  width: 100%;
  height: 360px;
}

.pie-box {
  height: 400px;
}
</style>