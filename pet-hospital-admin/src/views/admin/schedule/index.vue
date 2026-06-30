<template>
  <div class="app-container">

    <!-- 查询 + 新增排班 -->
    <el-card shadow="never">

      <el-form :inline="true" :model="form">

        <!-- 医生选择 -->
        <el-form-item label="医生">
          <el-select
            v-model="form.doctorId"
            placeholder="选择医生"
            style="width:180px"
          >
            <el-option
              v-for="item in doctorList"
              :key="item.id"
              :label="item.realName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <!-- 日期 -->
        <el-form-item label="日期">
          <el-date-picker
            v-model="form.workDate"
            type="date"
            value-format="yyyy-MM-dd"
          />
        </el-form-item>

        <!-- 开始时间 -->
        <el-form-item label="开始时间">
          <el-time-picker
            v-model="form.startTime"
            value-format="HH:mm:ss"
          />
        </el-form-item>

        <!-- 结束时间 -->
        <el-form-item label="结束时间">
          <el-time-picker
            v-model="form.endTime"
            value-format="HH:mm:ss"
          />
        </el-form-item>

        <!-- 号源 -->
        <el-form-item label="号源">
          <el-input-number
            v-model="form.capacity"
            :min="1"
          />
        </el-form-item>

        <!-- 查询按钮 -->
        <el-form-item>
          <el-button type="primary" @click="load">
            查询
          </el-button>
        </el-form-item>

        <!-- 提交按钮 -->
        <el-form-item>
          <el-button type="success" @click="submit">
            新增排班
          </el-button>
        </el-form-item>

      </el-form>

    </el-card>

    <!-- 排班列表 -->
    <el-card shadow="never" style="margin-top:15px">

      <el-table
        :data="tableData"
        border
        stripe
      >

        <el-table-column prop="doctorId" label="医生ID" width="100" />
        <el-table-column prop="workDate" label="日期" width="120" />
        <el-table-column prop="startTime" label="开始时间" width="120" />
        <el-table-column prop="endTime" label="结束时间" width="120" />
        <el-table-column prop="capacity" label="号源" width="100" />

        <el-table-column label="操作" width="120">
          <template slot-scope="scope">
            <el-button
              type="danger"
              size="mini"
              @click="handleDelete(scope.row.id)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>

      </el-table>

    </el-card>

  </div>
</template>

<script>
import {
  saveSchedule,
  deleteSchedule,
  getScheduleByDoctor
} from '@/api/schedule'

import { getDoctorList } from '@/api/user'

export default {

  data() {
    return {
      form: {
        doctorId: '',
        workDate: '',
        startTime: '',
        endTime: '',
        capacity: 10
      },
      tableData: [],
      doctorList: []
    }
  },

  created() {
    this.loadDoctor()
  },

  methods: {

    // 加载医生列表
    async loadDoctor() {
      const res = await getDoctorList()
      this.doctorList = res
    },

    // 查询排班
    async load() {

      if (!this.form.doctorId) {
        this.$message.error('请选择医生')
        return
      }

      const res = await getScheduleByDoctor(this.form.doctorId)
      this.tableData = res
    },

    // 新增排班
    async submit() {

      if (!this.form.doctorId ||
          !this.form.workDate ||
          !this.form.startTime ||
          !this.form.endTime) {
        this.$message.error('请填写完整信息')
        return
      }

      await saveSchedule(this.form)

      this.$message.success('排班成功')

      this.load()
    },

    // 删除排班
    async handleDelete(id) {

      await deleteSchedule(id)

      this.$message.success('删除成功')

      this.load()
    }

  }
}
</script>
