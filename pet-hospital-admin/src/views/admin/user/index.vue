<template>
  <div class="app-container">
    <el-card>

      <!-- 操作栏 -->
      <div style="margin-bottom:15px">
        <el-button type="primary" @click="open()">新增用户</el-button>

        <el-button
          type="danger"
          :disabled="selectedIds.length === 0"
          style="margin-left:10px"
          @click="removeBatch"
        >
          批量删除
        </el-button>

        <el-button style="margin-left:10px" @click="load">
          刷新
        </el-button>
      </div>

      <!-- 表格 -->
      <el-table
        :data="list"
        border
        row-key="id"
        @selection-change="handleSelectionChange"
      >

        <el-table-column type="selection" width="55"/>

        <!-- 序号 -->
        <el-table-column label="序号" width="70">
          <template slot-scope="scope">
            {{ (pageNum - 1) * pageSize + scope.$index + 1 }}
          </template>
        </el-table-column>

        <el-table-column prop="username" label="账号"/>
        <el-table-column prop="realName" label="姓名"/>
        <el-table-column prop="phone" label="手机号"/>
        <el-table-column prop="email" label="邮箱"/>

        <!-- 角色 -->
        <el-table-column label="角色" align="center">
          <template slot-scope="{ row }">
            <el-tag v-if="row.roleName" size="mini">
              {{ row.roleName }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>

        <!-- 状态 -->
        <el-table-column label="状态" width="100" align="center">
          <template slot-scope="{ row }">
            <el-tag v-if="row.status === 1" type="success">
              启用
            </el-tag>
            <el-tag v-else type="info">
              禁用
            </el-tag>
          </template>
        </el-table-column>

        <!-- 操作 -->
        <el-table-column label="操作" width="180" align="center">
          <template slot-scope="{ row }">
            <el-button size="mini" @click="open(row)">
              编辑
            </el-button>

            <el-button
              size="mini"
              type="danger"
              @click="remove(row.id)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>

      </el-table>

      <!-- 分页 -->
      <div style="margin-top:15px;text-align:right">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :current-page.sync="pageNum"
          :page-size="pageSize"
          :total="total"
          @current-change="load"
        />
      </div>

      <!-- 用户弹窗 -->
      <el-dialog
        title="用户信息"
        :visible.sync="visible"
        width="480px"
      >

        <el-form :model="form" label-width="90px">

          <el-form-item label="账号">
            <el-input
              v-model="form.username"
              :disabled="!!form.id"
            />
          </el-form-item>

          <el-form-item label="密码" v-if="!form.id">
            <el-input
              v-model="form.password"
              type="password"
            />
          </el-form-item>

          <el-form-item label="姓名">
            <el-input v-model="form.realName"/>
          </el-form-item>

          <el-form-item label="手机号">
            <el-input v-model="form.phone"/>
          </el-form-item>

          <el-form-item label="邮箱">
            <el-input v-model="form.email"/>
          </el-form-item>

          <el-form-item label="角色">
            <el-select
              v-model="form.roleIds"
              multiple
              style="width:100%"
              placeholder="请选择角色"
            >
              <el-option
                v-for="role in roleList"
                :key="role.id"
                :label="role.name"
                :value="role.id"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="状态">
            <el-switch
              v-model="form.status"
              :active-value="1"
              :inactive-value="0"
            />
          </el-form-item>

        </el-form>

        <span slot="footer">
          <el-button @click="visible=false">
            取消
          </el-button>

          <el-button type="primary" @click="save">
            保存
          </el-button>
        </span>

      </el-dialog>

    </el-card>
  </div>
</template>

<script>
import {
  pageUser,
  addUser,
  updateUser,
  deleteUser,
  deleteUserBatch,
  getRoleList
} from '@/api/user'

export default {

  name: 'AdminUser',

  data() {
    return {
      list: [],
      roleList: [],
      visible: false,
      form: {},
      pageNum: 1,
      pageSize: 5,
      total: 0,
      selectedIds: []
    }
  },

  created() {
    this.load()
    this.loadRoles()
  },

  methods: {

    // ⭐ 加载用户
    load() {

  pageUser({
    pageNum: this.pageNum,
    pageSize: this.pageSize
  }).then(res => {
    this.list = res.records || []
    this.total = res.total || 0
  })
},

    // 加载角色
    loadRoles() {
  getRoleList().then(res => {
    this.roleList = res || []
  })
},

    handleSelectionChange(rows) {

      this.selectedIds = rows.map(item => item.id)

    },

    open(row) {

      if (row) {

        this.form = {
          ...row,
          roleIds: row.roleIds || []
        }

      } else {

        this.form = {
          status: 1,
          roleIds: []
        }

      }

      this.visible = true

    },

    save() {

      const api = this.form.id ? updateUser : addUser

      api(this.form).then(() => {

        this.$message.success("操作成功")

        this.visible = false

        this.pageNum = 1

        this.load()

      })

    },

    remove(id) {

      this.$confirm("确认删除该用户？", "提示", {
        type: "warning"
      }).then(() => {

        deleteUser(id).then(() => {

          this.$message.success("已删除")

          this.load()

        })

      })

    },

    removeBatch() {

      this.$confirm(
        `确认删除选中的 ${this.selectedIds.length} 条用户？`,
        "提示",
        { type: "warning" }
      ).then(() => {

        deleteUserBatch(this.selectedIds).then(() => {

          this.$message.success("批量删除成功")

          this.selectedIds = []

          this.load()

        })

      })

    }

  }

}
</script>

<style scoped>

.app-container{
  padding:20px;
}

</style>