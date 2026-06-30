<template>
  <div class="app-container">
    <el-card shadow="never">
      <!-- 查询区域 -->
      <el-form :inline="true" :model="queryParams" class="mb-10">
        <el-form-item label="宠物名称">
          <el-input
            v-model="queryParams.petName"
            placeholder="请输入宠物名称"
            clearable
            style="width: 180px"
            @keyup.enter.native="handleQuery"
          />
        </el-form-item>

        <el-form-item label="医生姓名">
          <el-input
            v-model="queryParams.doctorName"
            placeholder="请输入医生姓名"
            clearable
            style="width: 180px"
            @keyup.enter.native="handleQuery"
          />
        </el-form-item>

        <el-form-item label="回访状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 140px">
            <el-option label="待回访" value="PENDING" />
            <el-option label="已完成" value="FINISHED" />
            <el-option label="回访失败" value="FAILED" />
            <el-option label="需复诊" value="RECHECK" />
          </el-select>
        </el-form-item>

        <el-form-item label="需复诊">
          <el-select v-model="queryParams.needRecheck" placeholder="请选择" clearable style="width: 120px">
            <el-option label="否" :value="0" />
            <el-option label="是" :value="1" />
          </el-select>
        </el-form-item>

        <el-form-item label="回访渠道">
          <el-select v-model="queryParams.channel" placeholder="请选择" clearable style="width: 140px">
            <el-option label="电话" value="PHONE" />
            <el-option label="微信" value="WECHAT" />
            <el-option label="到店" value="ONSITE" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleQuery">查询</el-button>
          <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 列表 -->
      <el-table
        v-loading="loading"
        :data="list"
        border
        stripe
      >
        <el-table-column label="回访ID" prop="id" width="80" align="center" />
        <el-table-column label="宠物名称" prop="petName" min-width="120" align="center" />
        <el-table-column label="医生姓名" prop="doctorName" min-width="120" align="center" />
        <el-table-column label="病历号" prop="medicalRecordNo" min-width="100" align="center" />
        <el-table-column label="回访时间" prop="followTime" min-width="170" align="center">
          <template slot-scope="scope">
            {{ formatDateTime(scope.row.followTime) }}
          </template>
        </el-table-column>
        <el-table-column label="回访渠道" prop="channel" width="100" align="center">
          <template slot-scope="scope">
            {{ formatChannel(scope.row.channel) }}
          </template>
        </el-table-column>
        <el-table-column label="回访状态" prop="status" width="100" align="center">
          <template slot-scope="scope">
            <el-tag :type="statusTagType(scope.row.status)">
              {{ formatStatus(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="需复诊" prop="needRecheck" width="90" align="center">
          <template slot-scope="scope">
            <el-tag :type="scope.row.needRecheck === 1 ? 'danger' : 'success'">
              {{ scope.row.needRecheck === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="回访结果" prop="result" min-width="180" show-overflow-tooltip />
        <el-table-column label="备注" prop="remark" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="100" fixed="right" align="center">
          <template slot-scope="scope">
            <el-button size="mini" type="text" @click="handleDetail(scope.row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next, jumper"
          :current-page="queryParams.current"
          :page-size="queryParams.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog
      title="回访详情"
      :visible.sync="detailVisible"
      width="720px"
    >
      <el-descriptions :column="2" border v-if="detailData">
        <el-descriptions-item label="回访ID">{{ detailData.id }}</el-descriptions-item>
        <el-descriptions-item label="病历号">{{ detailData.medicalRecordNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="宠物名称">{{ detailData.petName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="主人姓名">{{ detailData.ownerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="医生姓名">{{ detailData.doctorName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="回访渠道">{{ formatChannel(detailData.channel) }}</el-descriptions-item>
        <el-descriptions-item label="回访状态">
          <el-tag :type="statusTagType(detailData.status)">
            {{ formatStatus(detailData.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="需复诊">
          <el-tag :type="detailData.needRecheck === 1 ? 'danger' : 'success'">
            {{ detailData.needRecheck === 1 ? '是' : '否' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="回访时间" :span="2">
          {{ formatDateTime(detailData.followTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="回访结果" :span="2">
          {{ detailData.result || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">
          {{ detailData.remark || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="回访内容" :span="2">
          {{ detailData.content || '-' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script>
import { getFollowUpPage, getFollowUpDetail } from '@/api/followUp'

export default {
  name: 'OwnerFollowUp',
  data() {
    return {
      loading: false,
      list: [],
      total: 0,
      detailVisible: false,
      detailData: null,
      queryParams: {
        current: 1,
        size: 10,
        petName: '',
        doctorName: '',
        status: '',
        needRecheck: undefined,
        channel: ''
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    async getList() {
      this.loading = true
      try {
        const res = await getFollowUpPage(this.queryParams)
        this.list = res.records || []
        this.total = res.total || 0
      } finally {
        this.loading = false
      }
    },
    handleQuery() {
      this.queryParams.current = 1
      this.getList()
    },
    resetQuery() {
      this.queryParams = {
        current: 1,
        size: 10,
        petName: '',
        doctorName: '',
        status: '',
        needRecheck: undefined,
        channel: ''
      }
      this.getList()
    },
    handleSizeChange(size) {
      this.queryParams.size = size
      this.queryParams.current = 1
      this.getList()
    },
    handleCurrentChange(current) {
      this.queryParams.current = current
      this.getList()
    },
    async handleDetail(row) {
      const res = await getFollowUpDetail(row.id)
      this.detailData = res
      this.detailVisible = true
    },
    formatChannel(channel) {
      const map = {
        PHONE: '电话',
        WECHAT: '微信',
        ONSITE: '到店'
      }
      return map[channel] || channel || '-'
    },
    formatStatus(status) {
      const map = {
        PENDING: '待回访',
        FINISHED: '已完成',
        FAILED: '回访失败',
        RECHECK: '需复诊'
      }
      return map[status] || status || '-'
    },
    statusTagType(status) {
      const map = {
        PENDING: 'warning',
        FINISHED: 'success',
        FAILED: 'info',
        RECHECK: 'danger'
      }
      return map[status] || ''
    },
    formatDateTime(val) {
      if (!val) return '-'
      return String(val).replace('T', ' ')
    }
  }
}
</script>

<style scoped>
.mb-10 {
  margin-bottom: 10px;
}

.pagination-wrapper {
  margin-top: 20px;
  text-align: right;
}
</style>