<template>
  <div class="app-container">
    <el-card shadow="never">
      <div slot="header" class="clearfix">
        <span>我的病例</span>
      </div>

      <el-table
        v-loading="loading"
        :data="list"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column
          prop="medicalRecordId"
          label="病例号"
          width="100"
          align="center"
        />

        <el-table-column
          prop="petName"
          label="宠物名称"
          width="120"
          align="center"
        />

        <el-table-column
          prop="doctorName"
          label="医生姓名"
          width="120"
          align="center"
        />

        <el-table-column
          prop="appointmentTime"
          label="就诊时间"
          min-width="180"
          align="center"
        >
          <template slot-scope="scope">
            {{ formatDateTime(scope.row.appointmentTime) }}
          </template>
        </el-table-column>

        <el-table-column
          prop="chiefComplaint"
          label="主诉"
          min-width="180"
          show-overflow-tooltip
        />

        <el-table-column
          prop="diagnosis"
          label="诊断结果"
          min-width="180"
          show-overflow-tooltip
        />

        <el-table-column
          label="操作"
          width="120"
          align="center"
          fixed="right"
        >
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="primary"
              plain
              @click="handleView(scope.row)"
            >
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :current-page="query.current"
          :page-size="query.size"
          :total="total"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog
      title="病例详情"
      :visible.sync="dialogVisible"
      width="760px"
      class="record-detail-dialog"
    >
      <div v-if="currentRow" class="record-detail">
        <!-- 顶部信息 -->
        <div class="record-header">
          <div class="record-title">
            <span class="record-no">病例号：{{ currentRow.medicalRecordId }}</span>
            <span class="record-tag">已完成就诊</span>
          </div>

          <div class="record-base-info">
            <div class="info-item">
              <span class="label">宠物名称</span>
              <span class="value">{{ currentRow.petName || '-' }}</span>
            </div>

            <div class="info-item">
              <span class="label">接诊医生</span>
              <span class="value">{{ currentRow.doctorName || '-' }}</span>
            </div>

            <div class="info-item">
              <span class="label">就诊时间</span>
              <span class="value">{{ formatDateTime(currentRow.appointmentTime) }}</span>
            </div>
          </div>
        </div>

        <!-- 诊疗内容 -->
        <div class="record-section">
          <div class="section-title">主诉</div>
          <div class="section-content">
            {{ currentRow.chiefComplaint || '暂无内容' }}
          </div>
        </div>

        <div class="record-section">
          <div class="section-title">检查结果</div>
          <div class="section-content">
            {{ currentRow.examResult || '暂无内容' }}
          </div>
        </div>

        <div class="record-section">
          <div class="section-title">诊断结果</div>
          <div class="section-content">
            {{ currentRow.diagnosis || '暂无内容' }}
          </div>
        </div>

        <div class="record-section">
          <div class="section-title">治疗方案</div>
          <div class="section-content">
            {{ currentRow.treatmentPlan || '暂无内容' }}
          </div>
        </div>
      </div>

      <span slot="footer">
        <el-button @click="dialogVisible = false">关闭</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { getOwnerMedicalRecordPage } from '@/api/medicalRecord'

export default {
  name: 'OwnerMedicalRecord',
  data() {
    return {
      loading: false,
      list: [],
      total: 0,
      dialogVisible: false,
      currentRow: null,
      query: {
        current: 1,
        size: 10
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      getOwnerMedicalRecordPage(this.query)
        .then(res => {
          this.list = res.records || []
          this.total = res.total || 0
        })
        .finally(() => {
          this.loading = false
        })
    },

    handleCurrentChange(page) {
      this.query.current = page
      this.getList()
    },

    handleView(row) {
      this.currentRow = row
      this.dialogVisible = true
    },

    formatDateTime(val) {
      if (!val) return '-'
      return String(val).replace('T', ' ')
    }
  }
}
</script>

<style scoped>
.pagination-wrap {
  margin-top: 16px;
  text-align: right;
}

.record-detail {
  padding: 4px 2px;
}

.record-header {
  background: #f8fafc;
  border: 1px solid #ebeef5;
  border-radius: 10px;
  padding: 18px 20px;
  margin-bottom: 18px;
}

.record-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 15px;
}

.record-no {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.record-tag {
  display: inline-block;
  padding: 4px 10px;
  background: #ecf5ff;
  color: #409eff;
  border-radius: 12px;
  font-size: 12px;
}

.record-base-info {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.info-item {
  min-width: 180px;
  flex: 1;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 12px 14px;
  box-sizing: border-box;
}

.info-item .label {
  display: block;
  font-size: 13px;
  color: #909399;
  margin-bottom: 6px;
}

.info-item .value {
  font-size: 15px;
  color: #303133;
  font-weight: 500;
}

.record-section {
  margin-bottom: 16px;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
  padding-left: 10px;
  border-left: 4px solid #409eff;
}

.section-content {
  background: #fafafa;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 14px 16px;
  color: #606266;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
}
</style>