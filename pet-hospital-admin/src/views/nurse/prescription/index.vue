<template>
  <div class="app-container">

    <el-card shadow="never">
      <el-form :inline="true" size="small">
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width:140px">
            <el-option label="待发药" value="PENDING"/>
            <el-option label="已发药" value="DISPENSED"/>
            <el-option label="已结算" value="PAID"/>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="load">查询</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-table
      :data="list"
      border
      stripe
      style="margin-top:15px"
      v-loading="loading"
    >
      <el-table-column prop="id" label="处方ID" width="90"/>
      <el-table-column prop="petName" label="宠物"/>
      <el-table-column prop="ownerName" label="主人"/>
      <el-table-column prop="doctorName" label="医生"/>
      <el-table-column prop="itemCount" label="药品种类" width="100"/>
      <el-table-column prop="totalAmount" label="金额" width="100">
        <template slot-scope="scope">
          ￥{{ scope.row.totalAmount }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="statusTagType(scope.row.status)">
            {{ statusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="开具时间" width="170"/>
      <el-table-column label="操作" width="220">
        <template slot-scope="scope">
          <el-button size="mini" @click="viewDetail(scope.row.id)">详情</el-button>
          <el-button
            v-if="scope.row.status === 'PENDING'"
            size="mini"
            type="primary"
            @click="handleDispense(scope.row)"
          >
            确认发药
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      style="margin-top:15px;text-align:right"
      background
      layout="total, prev, pager, next"
      :total="total"
      :page-size="query.pageSize"
      :current-page="query.pageNum"
      @current-change="changePage"
    />

  </div>
</template>

<script>
import {
  getPrescriptionPage,
  dispensePrescription
} from '@/api/prescription'

export default {
  name: 'NursePrescription',

  data() {
    return {
      loading: false,
      list: [],
      total: 0,
      query: {
        status: 'PENDING',
        pageNum: 1,
        pageSize: 10
      }
    }
  },

  created() {
    this.load()
  },

  methods: {
    async load() {
      this.loading = true
      try {
        const res = await getPrescriptionPage(this.query)
        this.list = res.records || []
        this.total = res.total || 0
      } finally {
        this.loading = false
      }
    },

    changePage(page) {
      this.query.pageNum = page
      this.load()
    },

    viewDetail(id) {
      this.$router.push(`/doctor/prescription/detail/${id}`)
    },

    handleDispense(row) {
      this.$confirm(`确认为 ${row.petName || '该宠物'} 发药并扣减库存？`, '发药确认', {
        type: 'warning'
      }).then(async () => {
        await dispensePrescription(row.id)
        this.$message.success('发药成功')
        this.load()
      }).catch(() => {})
    },

    statusText(status) {
      const map = {
        PENDING: '待发药',
        DISPENSED: '已发药',
        PAID: '已结算',
        CANCELLED: '已取消'
      }
      return map[status] || status
    },

    statusTagType(status) {
      const map = {
        PENDING: 'warning',
        DISPENSED: 'success',
        PAID: 'info',
        CANCELLED: 'danger'
      }
      return map[status] || 'info'
    }
  }
}
</script>
