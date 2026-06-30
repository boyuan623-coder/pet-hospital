<template>
  <div class="app-container">
    <el-card shadow="never">
      <div slot="header">
        <span>历史病例</span>
      </div>

      <el-alert
        v-if="petName || ownerName"
        :title="`宠物：${petName || '-'}    主人：${ownerName || '-'}`"
        type="info"
        :closable="false"
        class="mb16"
      />

      <div class="toolbar">
        <el-button @click="handleBack">返回</el-button>
      </div>

      <el-table
        v-loading="loading"
        :data="list"
        border
        stripe
        empty-text="暂无历史病例"
      >
        <el-table-column prop="appointmentId" label="预约ID" width="100" />

        <el-table-column
          prop="chiefComplaint"
          label="主诉"
          min-width="180"
          show-overflow-tooltip
        >
          <template slot-scope="{ row }">
            <span>{{ row.chiefComplaint || '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column
          prop="examResult"
          label="现病史"
          min-width="200"
          show-overflow-tooltip
        >
          <template slot-scope="{ row }">
            <span>{{ row.examResult || '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column
          prop="diagnosis"
          label="诊断结果"
          min-width="180"
          show-overflow-tooltip
        >
          <template slot-scope="{ row }">
            <span>{{ row.diagnosis || '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column
          prop="treatmentPlan"
          label="治疗方案"
          min-width="200"
          show-overflow-tooltip
        >
          <template slot-scope="{ row }">
            <span>{{ row.treatmentPlan || '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column
          prop="createdAt"
          label="创建时间"
          min-width="180"
        >
          <template slot-scope="{ row }">
            <span>{{ formatDateTime(row.createdAt) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="120" fixed="right">
          <template slot-scope="{ row }">
            <el-button type="text" @click="toDetail(row.appointmentId)">
              查看病历
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { getMedicalRecordHistory } from '@/api/medicalRecord'

export default {
  name: 'DoctorMedicalRecordHistory',
  data() {
    return {
      loading: false,
      petId: null,
      petName: '',
      ownerName: '',
      list: []
    }
  },
  created() {
    this.initFromRoute()
  },
  watch: {
    '$route.query.petId'() {
      this.initFromRoute()
    }
  },
  methods: {
    initFromRoute() {
      const { petId, petName, ownerName } = this.$route.query

      if (!petId) {
        this.$message.error('缺少宠物ID')
        this.$router.push('/doctor/medicalrecord')
        return
      }

      this.petId = Number(petId)
      this.petName = petName || ''
      this.ownerName = ownerName || ''
      this.loadData()
    },

    async loadData() {
      this.loading = true
      try {
        const res = await getMedicalRecordHistory(this.petId)
        this.list = Array.isArray(res) ? res : []
      } catch (e) {
        this.list = []
        this.$message.error(e.message || '加载历史病例失败')
      } finally {
        this.loading = false
      }
    },

    toDetail(appointmentId) {
      this.$router.push({
        path: '/doctor/medicalrecord/detail',
        query: {
          appointmentId,
          from: 'history',
          petId: this.petId,
          petName: this.petName,
          ownerName: this.ownerName
        }
      })
    },

    handleBack() {
      this.$router.push('/doctor/medicalrecord')
    },

    formatDateTime(value) {
      if (!value) return '-'
      const str = String(value).replace('T', ' ')
      return str.length >= 19 ? str.slice(0, 19) : str
    }
  }
}
</script>

<style scoped>
.mb16 {
  margin-bottom: 16px;
}

.toolbar {
  margin-bottom: 16px;
}
</style>