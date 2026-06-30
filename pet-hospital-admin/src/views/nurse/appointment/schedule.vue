<template>
  <div class="app-container">

    <el-card shadow="never" style="margin-bottom:15px">
      <el-form :inline="true">

        <el-form-item label="选择宠物">
          <el-select
            v-model="petId"
            placeholder="选择宠物"
            clearable
            filterable
            style="width: 220px"
          >
            <el-option
              v-for="p in pets"
              :key="p.id"
              :label="p.name + '（主人：' + (p.ownerName || '-') + '）'"
              :value="p.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="选择医生">
          <el-select
            v-model="doctorId"
            placeholder="选择医生"
            @change="loadSlots"
            clearable
            style="width: 180px"
          >
            <el-option
              v-for="d in doctors"
              :key="d.id"
              :label="d.realName"
              :value="d.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="选择日期">
          <el-date-picker
            v-model="date"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="选择日期"
            @change="loadSlots"
            style="width: 180px"
          />
        </el-form-item>

      </el-form>
    </el-card>

    <el-card shadow="never">
      <div v-if="slots.length === 0" style="text-align:center;padding:30px">
        暂无排班
      </div>

      <el-tag
        v-for="slot in slots"
        :key="slot.time"
        :type="getType(slot.status)"
        style="margin:6px;cursor:pointer"
        @click="handleClick(slot)"
      >
        {{ slot.time }} |
        {{ slot.status }} |
        剩余: {{ slot.remaining }}
      </el-tag>
    </el-card>

  </div>
</template>

<script>
import { getDoctorDaySlots } from '@/api/schedule'
import { createAppointment } from '@/api/appointment'
import request from '@/utils/request'

export default {
  data() {
    return {
      doctors: [],
      pets: [],
      doctorId: null,
      petId: null,
      date: '',
      slots: []
    }
  },
  created() {
    this.loadDoctors()
    this.loadPets()
  },
  methods: {
    async loadDoctors() {
      const res = await request({
        url: '/admin/user/doctor/list',
        method: 'get'
      })
      this.doctors = res || []
    },

    async loadPets() {
      const res = await request({
        url: '/pet/page',
        method: 'get',
        params: {
          page: 1,
          size: 100
        }
      })
      this.pets = res.records || []
    },

    async loadSlots() {
      if (!this.doctorId || !this.date) return
      const res = await getDoctorDaySlots(this.doctorId, this.date)
      this.slots = res.slots || []
    },

    async handleClick(slot) {
      if (slot.status !== 'FREE') return

      if (!this.petId) {
        this.$message.warning('请先选择宠物')
        return
      }

      if (!this.doctorId || !this.date) {
        this.$message.warning('请先选择医生和日期')
        return
      }

      await createAppointment({
        doctorId: this.doctorId,
        petId: this.petId,
        appointmentTime: this.date + 'T' + slot.time
      })

      this.$message.success('预约成功')
      this.loadSlots()
    },

    getType(status) {
      if (status === 'FULL') return 'danger'
      if (status === 'BUSY') return 'warning'
      if (status === 'PAST') return 'info'
      return 'success'
    }
  }
}
</script>