<template>
  <div class="app-container">

    <!-- 查询条件 -->
    <el-card shadow="never" class="box-card">
      <el-form :inline="true" size="small">

        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            value-format="yyyy-MM-dd"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
          />
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            icon="el-icon-search"
            @click="handleSearch"
          >
            统计
          </el-button>
        </el-form-item>

      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card shadow="never" class="box-card" style="margin-top: 15px">
      <el-table
        :data="tableData"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column
          prop="date"
          label="日期"
          align="center"
        />
        <el-table-column
          prop="appointmentCount"
          label="预约数"
          align="center"
        />
        <el-table-column
          prop="appointmentIncome"
          label="预约收入（元）"
          align="center"
        />
        <el-table-column
          prop="drugIncome"
          label="药品收入（元）"
          align="center"
        />
        <el-table-column
          prop="totalIncome"
          label="总收入（元）"
          align="center"
        />
      </el-table>

      <!-- 分页 -->
      <el-pagination
        style="margin-top: 15px; text-align: right"
        background
        layout="total, prev, pager, next, sizes"
        :current-page="pageNum"
        :page-size="pageSize"
        :page-sizes="[5, 10, 20]"
        :total="total"
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
      />
    </el-card>

  </div>
</template>

<script>
import { getStatisticsPage } from '@/api/statistics'

export default {
  name: 'Statistics',

  data() {
    return {
      dateRange: [],
      tableData: [],
      pageNum: 1,
      pageSize: 5,
      total: 0
    }
  },

  created() {
    // 默认最近 7 天
    const end = new Date()
    const start = new Date()
    start.setDate(end.getDate() - 7)

    this.dateRange = [
      this.formatDate(start),
      this.formatDate(end)
    ]

    this.handleSearch()
  },

  methods: {
    handleSearch() {
      if (!this.dateRange || this.dateRange.length !== 2) {
        this.$message.warning('请选择日期范围')
        return
      }

      getStatisticsPage({
        startDate: this.dateRange[0],
        endDate: this.dateRange[1],
        pageNum: this.pageNum,
        pageSize: this.pageSize
      }).then(res => {
        // ⚠️ res 已经是解包后的业务数据
        this.tableData = res.records || []
        this.total = res.total || 0
      })
    },

    handlePageChange(page) {
      this.pageNum = page
      this.handleSearch()
    },

    handleSizeChange(size) {
      this.pageSize = size
      this.pageNum = 1
      this.handleSearch()
    },

    formatDate(date) {
      const y = date.getFullYear()
      const m = String(date.getMonth() + 1).padStart(2, '0')
      const d = String(date.getDate()).padStart(2, '0')
      return `${y}-${m}-${d}`
    }
  }
}
</script>

<style scoped>
.box-card {
  margin-bottom: 10px;
}
</style>
