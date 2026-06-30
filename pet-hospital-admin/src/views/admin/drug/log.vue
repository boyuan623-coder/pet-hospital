<template>
  <div class="app-container">
    <el-table :data="logs" border stripe>
      <el-table-column prop="changeQty" label="变动数量"/>
      <el-table-column prop="bizType" label="类型"/>
      <el-table-column prop="operatorId" label="操作人"/>
      <el-table-column prop="createdAt" label="时间"/>
    </el-table>
  </div>
</template>

<script>
import { getStockLogs } from '@/api/drug'

export default {
  data() {
    return {
      logs: []
    }
  },
  created() {
    const drugId = this.$route.params.drugId || this.$route.query.id
    if (!drugId) {
      return
    }
    getStockLogs(drugId).then(res => {
      this.logs = Array.isArray(res) ? res : []
    })
  }
}
</script>
