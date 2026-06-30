<template>
  <div class="app-container">

    <el-button type="primary" @click="load">
      刷新
    </el-button>

    <el-table
      :data="tableData"
      border
      stripe
      style="margin-top:15px"
    >

      <el-table-column label="序号" width="60">
        <template slot-scope="scope">
          {{ scope.$index + 1 }}
        </template>
      </el-table-column>

      <el-table-column prop="name" label="药品名称"/>
      <el-table-column prop="spec" label="规格"/>
      <el-table-column prop="unit" label="单位"/>
      <el-table-column prop="price" label="价格"/>
      <el-table-column prop="quantity" label="库存"/>

      <el-table-column label="状态">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
            {{ scope.row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="预警">
        <template slot-scope="scope">
          <el-tag
            v-if="scope.row.quantity <= scope.row.warningThreshold"
            type="danger">
            库存不足
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="createdAt" label="创建时间"/>

      <el-table-column label="操作" width="200">
        <template slot-scope="scope">

          <!-- 护士只允许入库 -->
          <el-button size="mini" @click="handleStock(scope.row)">
            入库
          </el-button>

        </template>
      </el-table-column>

    </el-table>

  </div>
</template>

<script>
import {
  getDrugList,
  increaseStock
} from '@/api/drug'

export default {

  data() {
    return {
      tableData: []
    }
  },

  created() {
    this.load()
  },

  methods: {

    load() {
      getDrugList().then(res => {
        this.tableData = Array.isArray(res) ? res : []
      })
    },

    handleStock(row) {
      this.$prompt('请输入入库数量', '入库', {
        inputType: 'number'
      }).then(({ value }) => {

        increaseStock(row.id, value).then(() => {
          this.$message.success('入库成功')
          this.load()
        })

      })
    }

  }
}
</script>
