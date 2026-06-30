<template>
  <div class="app-container">

    <!-- 顶部 -->
    <el-card shadow="never">
      <div class="card-header">
        <span>我的宠物</span>
        <el-button type="primary" size="small" @click="handleAdd">
          新增宠物
        </el-button>
      </div>
    </el-card>

    <!-- 列表 -->
    <el-card shadow="never" style="margin-top: 15px;">
      <el-table :data="tableData" border stripe v-loading="loading">

        <el-table-column type="index" label="序号" width="60" />

        <el-table-column prop="name" label="宠物名字" />

        <el-table-column prop="species" label="种类" />

        <el-table-column label="性别" width="100">
          <template slot-scope="scope">
            {{ formatGender(scope.row.gender) }}
          </template>
        </el-table-column>

        <el-table-column prop="birthday" label="生日" />

        <el-table-column label="操作" width="180">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="primary"
              @click="handleEdit(scope.row)"
            >
              修改
            </el-button>

            <el-button
              size="mini"
              type="danger"
              @click="handleDelete(scope.row.id)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>

      </el-table>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      :title="isEdit ? '修改宠物' : '新增宠物'"
      :visible.sync="dialogVisible"
      width="500px"
      @close="resetForm"
    >
      <el-form :model="form" label-width="90px">

        <el-form-item label="宠物名字">
          <el-input v-model="form.name" placeholder="请输入宠物名字" />
        </el-form-item>

        <el-form-item label="种类">
          <el-input
            v-model="form.species"
            placeholder="请输入种类，例如：猫/狗"
            :disabled="isEdit"
          />
        </el-form-item>

        <el-form-item label="性别">
          <el-select
            v-model="form.gender"
            placeholder="请选择性别"
            style="width: 100%;"
            :disabled="isEdit"
          >
            <el-option label="未知" :value="0" />
            <el-option label="公" :value="1" />
            <el-option label="母" :value="2" />
          </el-select>
        </el-form-item>

        <el-form-item label="生日">
          <el-date-picker
            v-model="form.birthday"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="请选择生日"
            style="width: 100%;"
          />
        </el-form-item>

      </el-form>

      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">
          保存
        </el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
import request from '@/utils/request'

export default {
  name: 'OwnerPet',

  data() {
    return {
      loading: false,
      tableData: [],
      dialogVisible: false,
      isEdit: false,
      form: {
        id: null,
        name: '',
        species: '',
        gender: 0,
        birthday: ''
      }
    }
  },

  created() {
    this.loadData()
  },

  methods: {
    getDefaultForm() {
      return {
        id: null,
        name: '',
        species: '',
        gender: 0,
        birthday: ''
      }
    },

    resetForm() {
      this.form = this.getDefaultForm()
      this.isEdit = false
    },

    formatGender(gender) {
      if (gender === 1 || gender === '1') return '公'
      if (gender === 2 || gender === '2') return '母'
      return '未知'
    },

    async loadData() {
      this.loading = true
      try {
        const res = await request({
          url: '/pet/my',
          method: 'get'
        })
        this.tableData = res || []
      } finally {
        this.loading = false
      }
    },

    handleAdd() {
      this.resetForm()
      this.dialogVisible = true
    },

    handleEdit(row) {
      this.isEdit = true
      this.form = {
        id: row.id,
        name: row.name,
        species: row.species,
        gender: row.gender === null || row.gender === undefined ? 0 : Number(row.gender),
        birthday: row.birthday
      }
      this.dialogVisible = true
    },

    async handleSave() {
      const data = {
        ...this.form,
        gender: this.form.gender === '' || this.form.gender === null || this.form.gender === undefined
          ? 0
          : Number(this.form.gender)
      }

      if (this.isEdit) {
        await request({
          url: '/pet/update',
          method: 'post',
          data: {
            id: data.id,
            name: data.name,
            birthday: data.birthday
          }
        })
        this.$message.success('修改成功')
      } else {
        await request({
          url: '/pet/add',
          method: 'post',
          data
        })
        this.$message.success('新增成功')
      }

      this.dialogVisible = false
      this.resetForm()
      this.loadData()
    },

    handleDelete(id) {
      this.$confirm('确认删除该宠物吗？', '提示', {
        type: 'warning'
      }).then(async () => {
        await request({
          url: `/pet/${id}`,
          method: 'delete'
        })
        this.$message.success('删除成功')
        this.loadData()
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>