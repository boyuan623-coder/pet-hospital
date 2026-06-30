<template>
  <div class="app-container">
    <el-card shadow="never">
      <div slot="header">
        <span>预约列表</span>
      </div>

      <el-table
        :data="list"
        border
        stripe
        v-loading="loading"
        style="width: 100%"
      >
        <el-table-column prop="id" label="预约ID" width="90" />
        <el-table-column prop="ownerName" label="主人" min-width="120" />
        <el-table-column prop="petName" label="宠物" min-width="120" />
        <el-table-column prop="doctorName" label="医生" min-width="120" />

        <el-table-column label="预约时间" min-width="180">
          <template slot-scope="{ row }">
            {{ formatDateTime(row.appointmentTime) }}
          </template>
        </el-table-column>

        <el-table-column label="预约状态" width="120" align="center">
          <template slot-scope="{ row }">
            <el-tag :type="statusTagType(row.status)" size="mini">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="病例状态" width="120" align="center">
          <template slot-scope="{ row }">
            <el-tag :type="hasMedicalRecord(row) ? 'success' : 'info'" size="mini">
              {{ hasMedicalRecord(row) ? '已建病例' : '未建病例' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="320" fixed="right">
          <template slot-scope="{ row }">
            <template v-if="row.status === 'CANCELLED'">
              <span class="action-disabled">已取消</span>
            </template>

            <template v-else-if="row.status === 'PENDING'">
              <span class="action-disabled">待主人支付</span>
            </template>

            <template v-else-if="row.status === 'CONFIRMED'">
              <el-button
                v-if="!hasMedicalRecord(row)"
                type="text"
                @click="handleCreateRecord(row)"
              >
                新建病例
              </el-button>

              <el-button
                v-else
                type="text"
                @click="handleEditRecord(row)"
              >
                修改病例
              </el-button>

              <el-button
                type="text"
                @click="handleHistory(row)"
              >
                历史病例
              </el-button>
            </template>

            <template v-else-if="row.status === 'FINISHED'">
              <el-button
                v-if="hasMedicalRecord(row)"
                type="text"
                @click="handleEditRecord(row)"
              >
                修改病例
              </el-button>

              <el-button
                type="text"
                @click="handleHistory(row)"
              >
                历史病例
              </el-button>

              <span
                v-if="!hasMedicalRecord(row)"
                class="action-disabled"
              >
                无病例可修改
              </span>
            </template>

            <template v-else>
              <span class="action-disabled">-</span>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :current-page.sync="queryParams.current"
          :page-size="queryParams.size"
          :total="total"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script>
import { getAppointmentPage } from '@/api/appointment'
import { getOrCreateByAppointment } from '@/api/medicalRecord'

export default {
  name: 'DoctorAppointment',

  data() {
    return {
      loading: false,
      list: [],
      total: 0,
      queryParams: {
        current: 1,
        size: 10
      }
    }
  },

  created() {
    this.loadData()
  },

  methods: {
    async loadData() {
      this.loading = true
      try {
        const res = await getAppointmentPage(this.queryParams)
        const records = (res && res.records) || []

        this.list = records.map(item => ({
          ...item,
          hasMedicalRecord: !!item.hasMedicalRecord
        }))

        this.total = (res && res.total) || 0
      } catch (e) {
        this.list = []
        this.total = 0
        this.$message.error(e.message || '加载预约列表失败')
      } finally {
        this.loading = false
      }
    },

    handlePageChange(page) {
      this.queryParams.current = page
      this.loadData()
    },

    formatDateTime(val) {
      if (!val) return '-'
      return String(val).replace('T', ' ')
    },

    hasMedicalRecord(row) {
      return !!row.hasMedicalRecord
    },

    statusText(status) {
      const map = {
        PENDING: '待支付',
        CONFIRMED: '已确认',
        FINISHED: '已完成',
        CANCELLED: '已取消',
        EXPIRED: '已过期'
      }
      return map[status] || status || '-'
    },

    statusTagType(status) {
      const map = {
        PENDING: 'warning',
        CONFIRMED: 'primary',
        FINISHED: 'success',
        CANCELLED: 'info',
        EXPIRED: 'danger'
      }
      return map[status] || ''
    },

    async handleCreateRecord(row) {
      try {
        const res = await getOrCreateByAppointment(row.id)
        this.$router.push({
          path: '/doctor/medicalrecord/detail',
          query: {
            appointmentId: row.id,
            medicalRecordId: res && res.id ? res.id : '',
            mode: 'create'
          }
        })
      } catch (e) {
        this.$message.error(e.message || '进入新建病例页面失败')
      }
    },

    async handleEditRecord(row) {
      try {
        const res = await getOrCreateByAppointment(row.id)
        this.$router.push({
          path: '/doctor/medicalrecord/detail',
          query: {
            appointmentId: row.id,
            medicalRecordId: res && res.id ? res.id : '',
            mode: 'edit'
          }
        })
      } catch (e) {
        this.$message.error(e.message || '进入修改病例页面失败')
      }
    },

    handleHistory(row) {
      this.$router.push({
        path: '/doctor/medicalrecord/history',
        query: {
          petId: row.petId,
          petName: row.petName || '',
          ownerName: row.ownerName || ''
        }
      })
    }
  }
}
</script>

<style scoped>
.pagination-wrap {
  margin-top: 16px;
  text-align: right;
}

.action-disabled {
  color: #909399;
}
</style>