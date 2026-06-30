<template>
  <div class="schedule-container">

    <!-- ===== 顶部统计区域 ===== -->
    <div class="stat-row">

      <div class="stat-card gradient-blue">
        <div class="stat-title">本周总号源</div>
        <div class="stat-value">{{ totalCapacity }}</div>
      </div>

      <div class="stat-card gradient-red">
        <div class="stat-title">已占用</div>
        <div class="stat-value">{{ totalUsed }}</div>
      </div>

      <div class="stat-card gradient-green">
        <div class="stat-title">利用率</div>
        <div class="stat-value">
          {{ usageRate }}%
        </div>
        <el-progress
          :percentage="usageRate"
          :stroke-width="8"
          :show-text="false"
          status="success"
        />
      </div>

    </div>

    <!-- ===== Loading ===== -->
    <div v-if="loading" class="loading-box">
      <i class="el-icon-loading" />
      加载排班数据...
    </div>

    <!-- ===== 周排班 ===== -->
    <div v-else class="week-wrapper">

      <el-row :gutter="20">

        <el-col
          v-for="day in weekData"
          :key="day.date"
          :xs="24"
          :sm="12"
          :md="8"
          :lg="6"
        >
          <div class="day-card">

            <div class="day-header">
              {{ day.date }}
            </div>

            <div class="slot-grid">

              <div
                v-for="slot in day.slots"
                :key="slot.time"
                :class="[
                  'slot',
                  slot.status === 'FREE' ? 'free' : 'occupied'
                ]"
              >
                <div class="slot-time">{{ slot.time }}</div>
                <div class="slot-status">
                  {{ slot.status }}
                </div>
              </div>

              <div
                v-if="!day.slots || day.slots.length === 0"
                class="empty"
              >
                无排班
              </div>

            </div>

          </div>
        </el-col>

      </el-row>

    </div>

  </div>
</template>

<script>
import { getMyWeekSchedule } from '@/api/schedule'

export default {
  name: 'DoctorSchedule',

  data() {
    return {
      loading: false,
      weekData: []
    }
  },

  computed: {
    totalCapacity() {
      return this.weekData.reduce((sum, day) => {
        return sum + (day.slots ? day.slots.length : 0)
      }, 0)
    },

    totalUsed() {
      return this.weekData.reduce((sum, day) => {
        if (!day.slots) return sum
        return sum + day.slots.filter(s => s.status !== 'FREE').length
      }, 0)
    },

    usageRate() {
      if (this.totalCapacity === 0) return 0
      return Math.round((this.totalUsed / this.totalCapacity) * 100)
    }
  },

  mounted() {
    this.loadData()
  },

  methods: {
    async loadData() {
      this.loading = true
      try {
        const res = await getMyWeekSchedule()
        this.weekData = Array.isArray(res) ? res : []
      } catch (e) {
        console.error('加载排班失败:', e)
        this.weekData = []
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>

.schedule-container {
  padding: 20px;
}

/* ===== 统计卡片 ===== */

.stat-row {
  display: flex;
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  flex: 1;
  padding: 20px;
  border-radius: 14px;
  color: white;
  box-shadow: 0 6px 18px rgba(0,0,0,0.08);
}

.stat-title {
  font-size: 14px;
  opacity: 0.8;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 26px;
  font-weight: bold;
}

/* 渐变色 */

.gradient-blue {
  background: linear-gradient(135deg, #409EFF, #66b1ff);
}

.gradient-red {
  background: linear-gradient(135deg, #f56c6c, #ff9a9e);
}

.gradient-green {
  background: linear-gradient(135deg, #67c23a, #85e085);
}

/* ===== 排班卡片 ===== */

.day-card {
  background: white;
  border-radius: 16px;
  padding: 18px;
  margin-bottom: 20px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
  transition: 0.3s;
}

.day-card:hover {
  transform: translateY(-4px);
}

.day-header {
  font-weight: bold;
  margin-bottom: 12px;
  font-size: 16px;
}

/* ===== 时间块 ===== */

.slot-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.slot {
  width: 80px;
  padding: 8px;
  border-radius: 10px;
  text-align: center;
  font-size: 12px;
  transition: 0.2s;
}

.slot-time {
  font-weight: bold;
}

.slot-status {
  font-size: 11px;
  margin-top: 4px;
}

.free {
  background: #f0f9eb;
  color: #67c23a;
}

.occupied {
  background: #fde2e2;
  color: #f56c6c;
}

.slot:hover {
  transform: scale(1.05);
}

.empty {
  color: #bbb;
  font-size: 13px;
}

/* ===== Loading ===== */

.loading-box {
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  color: #999;
}

</style>
