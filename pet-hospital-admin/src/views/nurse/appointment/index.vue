<template>
  <div class="app-container">

    <!-- 查询区域 -->
    <el-card shadow="never" style="margin-bottom:15px">
      <el-form :inline="true">
        <el-form-item label="宠物名">
          <el-input
            v-model="query.petName"
            placeholder="输入宠物名"
            clearable
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="load">
            查询
          </el-button>
        </el-form-item>

        <el-form-item>
          <el-button type="success" @click="goCreate">
            创建预约
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card shadow="never">
      <el-table
        :data="list"
        border
        stripe
      >
        <el-table-column prop="petName" label="宠物"/>
        <el-table-column prop="doctorName" label="医生"/>
        <el-table-column prop="appointmentTime" label="时间"/>
        <el-table-column prop="status" label="状态"/>

        <el-table-column label="操作" width="120">
          <template slot-scope="{row}">
            <el-button
              size="mini"
              type="danger"
              @click="cancel(row.id)"
              v-if="row.status !== 'CANCELLED'"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        style="margin-top:15px;text-align:right"
        background
        layout="total, prev, pager, next"
        :total="total"
        :page-size="query.size"
        @current-change="changePage"
      />
    </el-card>

  </div>
</template>

<script>
import {
  getAppointmentPage,
  cancelAppointment
} from '@/api/appointment'

export default {
  data() {
    return {
      list: [],
      total: 0,
      query: {
        current: 1,
        size: 10,
        petName: ''
      }
    }
  },
  created() {
    this.load()
  },
  methods: {

    async load() {
      const res = await getAppointmentPage(this.query)
      this.list = res.records
      this.total = res.total
    },

    changePage(page) {
      this.query.current = page
      this.load()
    },

    cancel(id) {
      this.$confirm('确认取消预约？').then(async () => {
        await cancelAppointment(id)
        this.$message.success('已取消')
        this.load()
      })
    },

    goCreate() {
      this.$router.push('/nurse/appointment/create')
    }
  }
}
</script>
