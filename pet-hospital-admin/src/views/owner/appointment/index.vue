<template>
  <div class="app-container">
    <el-card shadow="never">
      <div slot="header" class="page-header">
        <span>{{ showMyAppointments ? '我的预约' : '在线预约' }}</span>
        <div>
          <el-button
            v-if="!showMyAppointments"
            type="primary"
            size="mini"
            @click="openMyAppointments"
          >
            我的预约
          </el-button>
          <el-button
            v-else
            size="mini"
            @click="backToReserve"
          >
            返回在线预约
          </el-button>
        </div>
      </div>

      <!-- 在线预约 -->
      <div v-if="!showMyAppointments">
        <el-alert
          title="请先选择宠物，再选择可预约时段进行预约。"
          type="info"
          :closable="false"
          show-icon
          style="margin-bottom: 16px"
        />

        <!-- 宠物选择 -->
        <el-form :inline="true" class="filter-form">
          <el-form-item label="宠物">
            <el-select
              v-model="selectedPetId"
              placeholder="请选择宠物"
              clearable
              filterable
              style="width: 220px"
            >
              <el-option
                v-for="item in petOptions"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
        </el-form>

        <!-- 日期切换 -->
        <div v-if="dateTabs.length" class="date-tabs">
          <div
            v-for="item in dateTabs"
            :key="item.date"
            class="date-tab"
            :class="{ active: activeDate === item.date }"
            @click="activeDate = item.date"
          >
            <div class="date-tab-week">{{ item.weekText }}</div>
            <div class="date-tab-date">{{ item.date }}</div>
          </div>
        </div>

        <div v-loading="loading">
          <div v-if="!loading && filteredDoctorList.length === 0" class="empty-wrap">
            暂无可预约内容
          </div>

          <el-card
            v-for="doctor in filteredDoctorList"
            :key="doctor.doctorId"
            class="doctor-card"
            shadow="hover"
          >
            <div class="doctor-header">
              <div>
                <div class="doctor-name">{{ doctor.doctorName || '医生' }}</div>
                <div class="doctor-desc">
                  {{ doctor.title || '门诊医生' }}
                  <span v-if="doctor.specialty">｜{{ doctor.specialty }}</span>
                </div>
              </div>
            </div>

            <div class="slot-list">
              <div
                v-for="slot in doctor.slots"
                :key="slot.scheduleId + '_' + slot.appointmentTime"
                class="slot-item"
              >
                <div class="slot-time">{{ formatTime(slot.appointmentTime) }}</div>
                <div
                  class="slot-count"
                  :class="{ full: Number(slot.remainingCount) <= 0 }"
                >
                  剩余：{{ slot.remainingCount }}
                </div>
                <div class="slot-btn">
                  <el-button
                    type="primary"
                    size="mini"
                    :disabled="Number(slot.remainingCount) <= 0"
                    @click="handleReserve(doctor, slot)"
                  >
                    {{ isSlotFull(slot) ? '已约满' : '预约' }}
                  </el-button>
                </div>
              </div>
            </div>
          </el-card>
        </div>
      </div>

      <!-- 我的预约 -->
      <div v-else>
        <div v-loading="appointmentLoading">
          <div v-if="!appointmentLoading && sortedMyAppointments.length === 0" class="empty-wrap">
            暂无预约记录
          </div>

          <el-card
            v-for="item in sortedMyAppointments"
            :key="item.id"
            class="appointment-card"
            shadow="hover"
          >
            <div class="appointment-top">
              <div class="appointment-title">
                医生：{{ item.doctorName || '-' }}
              </div>

              <div class="appointment-row">
                <span class="label">宠物：</span>
                <span>{{ item.petName || '-' }}</span>
              </div>

              <el-tag
                size="mini"
                :type="appointmentStatusType(item)"
              >
                {{ appointmentStatusText(item) }}
              </el-tag>
            </div>

            <div class="appointment-row">
              <span class="label">预约时间段：</span>
              <span>{{ getTimeRangeText(item) }}</span>
            </div>

            <div class="appointment-row">
              <span class="label">预约时间：</span>
              <span>{{ formatDateTime(item.appointmentTime) }}</span>
            </div>

            <div v-if="item.status === 'PENDING'" class="appointment-actions">
              <el-button type="primary" size="mini" @click="handlePay(item)">
                立即支付
              </el-button>
              <el-button size="mini" @click="handleCancel(item)">
                取消预约
              </el-button>
            </div>
            <div v-else-if="item.status === 'CONFIRMED'" class="appointment-actions">
              <el-button size="mini" @click="handleCancel(item)">
                取消预约
              </el-button>
            </div>
          </el-card>
        </div>
      </div>
    </el-card>

    <!-- 确认预约 -->
    <el-dialog
      title="确认预约"
      :visible.sync="reserveDialogVisible"
      width="420px"
      @close="resetCurrentReserve"
    >
      <el-form label-width="90px">
        <el-form-item label="宠物">
          <span>{{ currentPetName }}</span>
        </el-form-item>

        <el-form-item label="医生">
          <span>{{ currentReserve.doctorName }}</span>
        </el-form-item>

        <el-form-item label="预约时间">
          <span>{{ formatDateTime(currentReserve.appointmentTime) }}</span>
        </el-form-item>

        <el-form-item label="时间段">
          <span>{{ getTimeRangeText(currentReserve) }}</span>
        </el-form-item>

        <el-form-item label="费用">
          <span style="color: #f56c6c;">￥{{ currentReserve.fee || 0 }}</span>
        </el-form-item>
      </el-form>

      <span slot="footer">
        <el-button @click="reserveDialogVisible = false">取消</el-button>
        <el-button
          type="primary"
          :loading="reserveLoading"
          @click="submitReserve"
        >
          确认预约
        </el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import {
  getOwnerScheduleList,
  reserveAppointment,
  payAppointment,
  cancelAppointment,
  getMyAppointmentPage
} from '@/api/appointment'
import { getMyPets } from '@/api/pet'

function createEmptyReserve() {
  return {
    doctorId: null,
    doctorName: '',
    scheduleId: null,
    appointmentTime: '',
    fee: 0
  }
}

export default {
  name: 'OwnerAppointment',

  data() {
    return {
      loading: false,
      appointmentLoading: false,
      reserveLoading: false,
      reserveDialogVisible: false,

      showMyAppointments: false,

      scheduleList: [],
      myAppointments: [],
      petOptions: [],
      selectedPetId: null,

      dateTabs: [],
      activeDate: '',

      currentReserve: createEmptyReserve()
    }
  },

  computed: {
    filteredDoctorList() {
      if (!this.activeDate) return []

      return this.scheduleList
        .filter(item => item.workDate === this.activeDate)
        .map(item => ({
          doctorId: item.doctorId,
          doctorName: item.doctorName,
          title: item.title,
          specialty: item.specialty,
          slots: Array.isArray(item.slots) ? item.slots : []
        }))
    },

    sortedMyAppointments() {
      const list = Array.isArray(this.myAppointments) ? [...this.myAppointments] : []
      const now = Date.now()

      return list.sort((a, b) => {
        const timeA = new Date(a.appointmentTime).getTime()
        const timeB = new Date(b.appointmentTime).getTime()

        const aPast = timeA < now
        const bPast = timeB < now

        if (aPast !== bPast) {
          return aPast ? 1 : -1
        }

        if (!aPast && !bPast) {
          return timeA - timeB
        }

        return timeB - timeA
      })
    },

    currentPetName() {
      const pet = this.petOptions.find(item => item.id === this.selectedPetId)
      return pet ? pet.name : '-'
    }
  },

  created() {
    this.initDateTabs()
    this.loadPetOptions()
    this.loadScheduleList()
  },

  methods: {
    initDateTabs() {
      const arr = []
      const weekMap = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
      const now = new Date()

      for (let i = 0; i < 7; i++) {
        const d = new Date(now)
        d.setDate(now.getDate() + i)

        const year = d.getFullYear()
        const month = String(d.getMonth() + 1).padStart(2, '0')
        const day = String(d.getDate()).padStart(2, '0')
        const dateStr = `${year}-${month}-${day}`

        arr.push({
          date: dateStr,
          weekText: i === 0 ? '今天' : weekMap[d.getDay()]
        })
      }

      this.dateTabs = arr
      this.activeDate = arr.length ? arr[0].date : ''
    },

    async loadPetOptions() {
      try {
        const res = await getMyPets()
        this.petOptions = Array.isArray(res) ? res : []

        if (!this.selectedPetId && this.petOptions.length > 0) {
          this.selectedPetId = this.petOptions[0].id
        }
      } catch (e) {
        this.petOptions = []
        this.$message.error((e && e.message) || '获取宠物列表失败')
      }
    },

    async loadScheduleList() {
      if (!this.dateTabs.length) return

      this.loading = true
      try {
        const params = {
          startDate: this.dateTabs[0].date,
          endDate: this.dateTabs[this.dateTabs.length - 1].date
        }
        const res = await getOwnerScheduleList(params)
        this.scheduleList = Array.isArray(res) ? res : []
      } catch (e) {
        this.scheduleList = []
        this.$message.error((e && e.message) || '获取排班失败')
      } finally {
        this.loading = false
      }
    },

    async openMyAppointments() {
      this.showMyAppointments = true
      await this.loadMyAppointments()
    },

    backToReserve() {
      this.showMyAppointments = false
    },

    async loadMyAppointments() {
      this.appointmentLoading = true
      try {
        const res = await getMyAppointmentPage({
          current: 1,
          size: 1000
        })
        this.myAppointments = res && res.records ? res.records : []
      } catch (e) {
        this.myAppointments = []
        this.$message.error((e && e.message) || '获取我的预约失败')
      } finally {
        this.appointmentLoading = false
      }
    },

    isSlotFull(slot) {
      return Number(slot.remainingCount) <= 0
    },

    appointmentStatusText(item) {
      const map = {
        PENDING: '待支付',
        CONFIRMED: '已确认',
        FINISHED: '已完成',
        CANCELLED: '已取消',
        EXPIRED: '已过期'
      }
      return map[item.status] || item.status || '-'
    },

    appointmentStatusType(item) {
      const map = {
        PENDING: 'warning',
        CONFIRMED: 'success',
        FINISHED: 'info',
        CANCELLED: 'info',
        EXPIRED: 'danger'
      }
      return map[item.status] || ''
    },

    async handlePay(item) {
      try {
        await payAppointment(item.id)
        this.$message.success('支付成功')
        await this.loadMyAppointments()
        await this.loadScheduleList()
      } catch (e) {
        this.$message.error((e && e.message) || '支付失败')
      }
    },

    async handleCancel(item) {
      try {
        await this.$confirm('确认取消该预约吗？', '提示', { type: 'warning' })
        await cancelAppointment(item.id)
        this.$message.success('已取消')
        await this.loadMyAppointments()
        await this.loadScheduleList()
      } catch (e) {
        if (e !== 'cancel') {
          this.$message.error((e && e.message) || '取消失败')
        }
      }
    },

    formatTime(str) {
      if (!str) return ''
      const value = str.replace('T', ' ')
      return value.length >= 16 ? value.substring(11, 16) : value
    },

    formatDateTime(str) {
      if (!str) return '-'
      return str.replace('T', ' ').substring(0, 16)
    },

    isPastAppointment(item) {
      if (!item || !item.appointmentTime) return false
      return new Date(item.appointmentTime).getTime() < Date.now()
    },

    getTimeRangeText(item) {
      if (!item || !item.appointmentTime) return '-'

      const start = new Date(item.appointmentTime)
      if (isNaN(start.getTime())) return '-'

      const end = new Date(start.getTime() + 30 * 60 * 1000)

      const formatHM = date => {
        const h = String(date.getHours()).padStart(2, '0')
        const m = String(date.getMinutes()).padStart(2, '0')
        return `${h}:${m}`
      }

      return `${formatHM(start)} - ${formatHM(end)}`
    },

    resetCurrentReserve() {
      this.currentReserve = createEmptyReserve()
    },

    handleReserve(doctor, slot) {
      if (!this.selectedPetId) {
        this.$message.warning('请先选择宠物')
        return
      }

      if (!doctor || !slot) {
        this.$message.error('预约数据异常')
        return
      }

      if (!slot.scheduleId) {
        this.$message.error('排班ID不存在')
        return
      }

      if (Number(slot.remainingCount) <= 0) {
        this.$message.warning('当前时段已约满')
        return
      }

      this.currentReserve = {
        doctorId: doctor.doctorId,
        doctorName: doctor.doctorName,
        scheduleId: slot.scheduleId,
        appointmentTime: slot.appointmentTime,
        fee: slot.fee || 0
      }

      this.reserveDialogVisible = true
    },

    async submitReserve() {
      if (this.reserveLoading) return

      if (!this.selectedPetId) {
        this.$message.warning('请选择宠物')
        return
      }

      if (!this.currentReserve.doctorId || !this.currentReserve.scheduleId) {
        this.$message.error('预约信息不完整')
        return
      }

      this.reserveLoading = true
      try {
        const data = {
          doctorId: this.currentReserve.doctorId,
          petId: this.selectedPetId,
          scheduleId: this.currentReserve.scheduleId,
          appointmentTime: this.currentReserve.appointmentTime,
          fee: this.currentReserve.fee
        }

        const appointmentId = await reserveAppointment(data)
        await payAppointment(appointmentId)

        this.$message.success('预约并支付成功')
        this.reserveDialogVisible = false
        this.resetCurrentReserve()

        await this.loadScheduleList()
      } catch (e) {
        this.$message.error((e && e.message) || '预约失败')
      } finally {
        this.reserveLoading = false
      }
    }
  }
}
</script>

<style scoped>
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.filter-form {
  margin-bottom: 16px;
}

.date-tabs {
  display: flex;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.date-tab {
  width: 110px;
  margin-right: 12px;
  margin-bottom: 12px;
  padding: 10px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  cursor: pointer;
  text-align: center;
  transition: all 0.2s;
  background: #fff;
}

.date-tab:hover {
  border-color: #409eff;
  color: #409eff;
}

.date-tab.active {
  background: #409eff;
  color: #fff;
  border-color: #409eff;
}

.date-tab-week {
  font-size: 14px;
  font-weight: 600;
}

.date-tab-date {
  margin-top: 4px;
  font-size: 12px;
}

.doctor-card,
.appointment-card {
  margin-bottom: 16px;
}

.doctor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.doctor-name {
  font-size: 18px;
  font-weight: 700;
  color: #303133;
}

.doctor-desc {
  margin-top: 4px;
  font-size: 13px;
  color: #909399;
}

.slot-list {
  display: flex;
  flex-wrap: wrap;
}

.slot-item {
  width: 180px;
  margin-right: 12px;
  margin-bottom: 12px;
  padding: 12px;
  border: 1px solid #ebeef5;
  border-radius: 6px;
  background: #fafafa;
}

.slot-time {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.slot-count {
  margin-top: 8px;
  font-size: 13px;
  color: #67c23a;
}

.slot-count.full {
  color: #f56c6c;
}

.slot-btn {
  margin-top: 12px;
}

.appointment-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.appointment-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.appointment-row {
  margin-bottom: 8px;
  color: #606266;
  font-size: 14px;
}

.appointment-row .label {
  color: #909399;
}

.appointment-actions {
  margin-top: 12px;
}

.empty-wrap {
  padding: 40px 0;
  text-align: center;
  color: #909399;
  font-size: 14px;
}
</style>