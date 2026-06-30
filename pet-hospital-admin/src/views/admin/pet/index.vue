<template>
  <div class="app-container">

    <!-- 查询区域 -->
    <el-form :inline="true" :model="queryParams">
      <el-form-item label="宠物名">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入宠物名"
          clearable
          style="width: 200px"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
        <el-button type="success" @click="handleAdd">新增</el-button>
      </el-form-item>
    </el-form>

    <!-- 表格 -->
    <el-table
      v-loading="loading"
      :data="tableData"
      border
      stripe
      style="margin-top: 10px"
    >

      <!-- 序号 -->
      <el-table-column label="序号" width="60" align="center">
        <template #default="scope">
          {{ (queryParams.page - 1) * queryParams.size + scope.$index + 1 }}
        </template>
      </el-table-column>

      <el-table-column prop="name" label="宠物名" />
      <el-table-column prop="species" label="种类" />
      <el-table-column prop="breed" label="品种" />
      <el-table-column prop="ownerName" label="主人" />

      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button size="mini" type="primary" @click="handleEdit(row)">
            编辑
          </el-button>
          <el-button size="mini" type="danger" @click="handleDelete(row)">
            删除
          </el-button>
        </template>
      </el-table-column>

    </el-table>

    <!-- 分页 -->
    <el-pagination
      style="margin-top: 20px; text-align: right"
      background
      layout="total, sizes, prev, pager, next"
      :total="total"
      :current-page="queryParams.page"
      :page-size="queryParams.size"
      :page-sizes="[5, 10, 20, 50, 100]"
      @current-change="handlePageChange"
      @size-change="handleSizeChange"
    />

    <!-- 新增 / 编辑弹窗 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px">
      <el-form :model="form" label-width="80px">

        <el-form-item label="宠物名">
          <el-input v-model="form.name" />
        </el-form-item>

        <el-form-item label="种类">
          <el-select v-model="form.species" placeholder="请选择" style="width: 100%">
            <el-option label="狗" value="狗" />
            <el-option label="猫" value="猫" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>

        <el-form-item label="品种">
          <el-input v-model="form.breed" />
        </el-form-item>

        <!-- 主人选择 -->
        <el-form-item label="主人">
          <el-select
            v-model="form.ownerId"
            placeholder="请选择主人"
            style="width: 100%"
          >
            <el-option
              v-for="user in ownerList"
              :key="user.id"
              :label="user.realName"
              :value="user.id"
            />
          </el-select>
        </el-form-item>

      </el-form>

      <span slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </span>
    </el-dialog>

  </div>
</template>

<script>
import {
  getPetPage,
  addPet,
  updatePet,
  deletePet
} from '@/api/pet'

import { pageUser } from '@/api/user'

export default {
  name: 'AdminPet',

  data() {
    return {
      loading: false,
      tableData: [],
      total: 0,
      ownerList: [],
      queryParams: {
        page: 1,
        size: 5,
        name: ''
      },
      dialogVisible: false,
      dialogTitle: '',
      form: {}
    }
  },

  created() {
    this.getList()
    this.getOwnerList()
  },

  methods: {

    /** 获取宠物分页 */
    getList() {
      this.loading = true

      getPetPage(this.queryParams)
        .then(res => {
          this.tableData = res.records || []
          this.total = res.total || 0
        })
        .finally(() => {
          this.loading = false
        })
    },

    /** 获取主人列表 */
    getOwnerList() {
      pageUser({
        pageNum: 1,
        pageSize: 1000,
        role: 'OWNER'
      }).then(res => {
        this.ownerList = res.records || []
      })
    },

    handleQuery() {
      this.queryParams.page = 1
      this.getList()
    },

    resetQuery() {
      this.queryParams.name = ''
      this.queryParams.page = 1
      this.getList()
    },

    handlePageChange(page) {
      this.queryParams.page = page
      this.getList()
    },

    handleSizeChange(size) {
      this.queryParams.size = size
      this.queryParams.page = 1
      this.getList()
    },

    handleAdd() {
      this.dialogTitle = '新增宠物'
      this.form = {}
      this.dialogVisible = true
    },

    handleEdit(row) {
      this.dialogTitle = '编辑宠物'
      this.form = { ...row }
      this.dialogVisible = true
    },

    submitForm() {
      const api = this.form.id ? updatePet : addPet

      api(this.form).then(() => {
        this.$message.success('操作成功')
        this.dialogVisible = false
        this.getList()
      })
    },

    handleDelete(row) {
      this.$confirm('确认删除该宠物吗？', '提示', { type: 'warning' })
        .then(() => deletePet(row.id))
        .then(() => {
          this.$message.success('删除成功')
          this.getList()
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
