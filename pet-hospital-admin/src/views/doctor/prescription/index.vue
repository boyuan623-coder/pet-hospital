<template>
  <div class="app-container">

    <!-- 选择药品 -->
    <el-card shadow="never">

      <el-form label-width="100px">

        <el-form-item label="选择药品">
          <el-select
            v-model="currentDrugId"
            placeholder="请选择药品"
            filterable
            style="width:300px"
          >
            <el-option
              v-for="item in drugList"
              :key="item.id"
              :label="item.name + '（库存:' + item.quantity + '）'"
              :value="item.id"
              :disabled="item.quantity === 0"
            />
          </el-select>

          <el-button
            type="primary"
            style="margin-left:10px"
            @click="addDrug"
          >
            添加
          </el-button>

        </el-form-item>

      </el-form>

    </el-card>

    <!-- 已选药品列表 -->
    <el-card shadow="never" style="margin-top:15px">

      <el-table :data="form.items" border stripe>

        <el-table-column prop="name" label="药品" />

        <el-table-column prop="quantity" label="库存" />

        <el-table-column label="数量">
          <template slot-scope="scope">
            <el-input-number
              v-model="scope.row.count"
              :min="1"
              :max="scope.row.quantity"
            />
          </template>
        </el-table-column>

        <el-table-column label="预警">
          <template slot-scope="scope">
            <el-tag
              type="danger"
              v-if="scope.row.quantity <= scope.row.warningThreshold"
            >
              库存不足
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作">
          <template slot-scope="scope">
            <el-button
              type="danger"
              size="mini"
              @click="remove(scope.$index)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>

      </el-table>

      <div style="margin-top:20px;text-align:right">
        <el-button type="primary" @click="submit">
          提交处方
        </el-button>
      </div>

    </el-card>

  </div>
</template>

<script>
import { getDrugList } from '@/api/drug'
import { addPrescription } from '@/api/prescription'

export default {

  name: 'DoctorPrescription',

  data() {
    return {
      drugList: [],
      currentDrugId: null,
      medicalRecordId: null,   //  关键：处方主表关联病历
      form: {
        items: []
      }
    }
  },

  created() {
    //  从路由获取病历ID
    this.medicalRecordId = this.$route.query.medicalRecordId

    if (!this.medicalRecordId) {
      this.$message.error('缺少病历ID')
      this.$router.back()
      return
    }

    this.loadDrugs()
  },

  methods: {

    /* 加载药品 */
    loadDrugs() {
      getDrugList().then(res => {
        this.drugList = res
      })
    },

    /* 添加药品 */
    addDrug() {

      if (!this.currentDrugId) {
        this.$message.warning('请选择药品')
        return
      }

      const drug = this.drugList.find(
        d => d.id === this.currentDrugId
      )

      if (!drug) return

      const exist = this.form.items.find(
        item => item.id === drug.id
      )

      if (exist) {
        this.$message.warning('该药品已添加')
        return
      }

      this.form.items.push({
        id: drug.id,
        name: drug.name,
        quantity: drug.quantity,
        warningThreshold: drug.warningThreshold,
        count: 1
      })

      this.currentDrugId = null
    },

    /* 删除 */
    remove(index) {
      this.form.items.splice(index, 1)
    },

    /* 提交处方 */
    submit() {

      if (this.form.items.length === 0) {
        this.$message.warning('请选择药品')
        return
      }

      const items = this.form.items.map(item => ({
        drugId: item.id,
        quantity: item.count
      }))

      //  正确数据结构
      const data = {
        prescription: {
          medicalRecordId: this.medicalRecordId
        },
        items
      }

      addPrescription(data).then(() => {

        this.$message.success('开药成功')

        this.$router.push('/doctor/appointment')
      })
    }

  }
}
</script>

<style scoped>
.app-container {
  padding: 20px;
}
</style>
