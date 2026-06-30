<template>
  <div class="app-container">

    <el-card shadow="never">
      <h2>处方详情</h2>

      <el-descriptions
        v-if="detail.prescription"
        :column="2"
        border
        style="margin-bottom:20px"
      >
        <el-descriptions-item label="处方ID">
          {{ detail.prescription.id }}
        </el-descriptions-item>

        <el-descriptions-item label="病历ID">
          {{ detail.prescription.medicalRecordId }}
        </el-descriptions-item>

        <el-descriptions-item label="总金额">
          ￥{{ detail.prescription.totalAmount }}
        </el-descriptions-item>

        <el-descriptions-item label="状态">
          <el-tag>{{ statusText(detail.prescription.status) }}</el-tag>
        </el-descriptions-item>

        <el-descriptions-item label="开具时间">
          {{ detail.prescription.createdAt }}
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card style="margin-top:16px">
      <el-table :data="detail.items" border stripe>

        <el-table-column prop="drugName" label="药品"/>

        <el-table-column prop="quantity" label="数量" width="100"/>

        <el-table-column prop="unitPrice" label="单价" width="120">
          <template slot-scope="scope">
            ￥{{ scope.row.unitPrice }}
          </template>
        </el-table-column>

        <el-table-column prop="usageNote" label="用法说明"/>
      </el-table>
    </el-card>

    <div style="margin-top:20px;text-align:right">
      <el-button @click="$router.back()">返回</el-button>
    </div>

  </div>
</template>

<script>
import { getPrescriptionDetail } from '@/api/prescription'

export default {
  name: 'PrescriptionDetail',

  data() {
    return {
      detail: {
        prescription: null,
        items: []
      }
    }
  },

  created() {
    this.loadDetail()
  },

  methods: {
    statusText(status) {
      const map = {
        PENDING: '待发药',
        DISPENSED: '已发药',
        PAID: '已结算',
        CANCELLED: '已取消'
      }
      return map[status] || status || '-'
    },

    async loadDetail() {
      const id = this.$route.params.id
      this.detail = await getPrescriptionDetail(id)
    }
  }
}
</script>
