<template>
    
  <div class="app-container">
    <el-card shadow="never">
      <!-- 查询区域 -->
      <el-form :inline="true" :model="queryParams" class="mb-10">
        <el-form-item label="宠物名">
          <el-input
            v-model="queryParams.petName"
            placeholder="请输入宠物名"
            clearable
            style="width: 160px"
            @keyup.enter.native="handleQuery"
          />
        </el-form-item>

        <el-form-item label="主人名">
          <el-input
            v-model="queryParams.ownerName"
            placeholder="请输入主人名"
            clearable
            style="width: 160px"
            @keyup.enter.native="handleQuery"
          />
        </el-form-item>

        <el-form-item label="医生名">
          <el-input
            v-model="queryParams.doctorName"
            placeholder="请输入医生名"
            clearable
            style="width: 160px"
            @keyup.enter.native="handleQuery"
          />
        </el-form-item>

        <el-form-item label="渠道">
          <el-select v-model="queryParams.channel" placeholder="请选择" clearable style="width: 140px">
            <el-option label="电话" value="PHONE" />
            <el-option label="微信" value="WECHAT" />
            <el-option label="到店" value="ONSITE" />
          </el-select>
        </el-form-item>

        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 140px">
            <el-option label="待回访" value="PENDING" />
            <el-option label="已完成" value="FINISHED" />
            <el-option label="回访失败" value="FAILED" />
            <el-option label="需复诊" value="RECHECK" />
          </el-select>
        </el-form-item>

        <el-form-item label="需复诊">
          <el-select v-model="queryParams.needRecheck" placeholder="请选择" clearable style="width: 140px">
            <el-option label="否" :value="0" />
            <el-option label="是" :value="1" />
          </el-select>
        </el-form-item>

        <el-form-item label="结果">
          <el-input
            v-model="queryParams.result"
            placeholder="请输入回访结果"
            clearable
            style="width: 180px"
            @keyup.enter.native="handleQuery"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleQuery">查询</el-button>
          <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
          <el-button type="success" icon="el-icon-plus" @click="handleAdd">新增回访</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格区域 -->
      <el-table
        v-loading="loading"
        :data="list"
        border
        stripe
      >
        <el-table-column label="回访ID" prop="id" width="80" align="center" />
        <el-table-column label="宠物名称" prop="petName" min-width="120" align="center" />
        <el-table-column label="主人姓名" prop="ownerName" min-width="120" align="center" />
        <el-table-column label="医生姓名" prop="doctorName" min-width="120" align="center" />
        <el-table-column label="病历号" prop="medicalRecordNo" min-width="100" align="center" />
        <el-table-column label="回访时间" prop="followTime" min-width="170" align="center">
          <template slot-scope="scope">
            {{ formatDateTime(scope.row.followTime) }}
          </template>
        </el-table-column>
        <el-table-column label="回访渠道" prop="channel" min-width="100" align="center">
          <template slot-scope="scope">
            {{ formatChannel(scope.row.channel) }}
          </template>
        </el-table-column>
        <el-table-column label="回访状态" prop="status" min-width="100" align="center">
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
        <el-table-column label="操作" fixed="right" width="360" align="center">
          <template slot-scope="scope">
            <el-button size="mini" type="text" @click="handleDetail(scope.row)">详情</el-button>
            <el-button size="mini" type="text" @click="handleEdit(scope.row)">编辑</el-button>

            <el-button
              v-if="scope.row.status === 'PENDING'"
              size="mini"
              type="text"
              @click="handleFinish(scope.row)"
            >
              标记完成
            </el-button>

            <el-button
              v-if="scope.row.status === 'PENDING'"
              size="mini"
              type="text"
              @click="handleFail(scope.row)"
            >
              标记失败
            </el-button>

            <el-button
              v-if="scope.row.status === 'PENDING' || scope.row.status === 'FAILED'"
              size="mini"
              type="text"
              @click="handleRecheck(scope.row)"
            >
              标记复诊
            </el-button>

            <el-button
              size="mini"
              type="text"
              style="color: #f56c6c"
              @click="handleDelete(scope.row)"
            >
              删除
            </el-button>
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      :title="form.id ? '编辑回访' : '新增回访'"
      :visible.sync="formVisible"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="宠物ID" prop="petId">
              <el-select
                v-model="form.petId"
                filterable
                clearable
                placeholder="请选择宠物"
                style="width: 100%"
                @change="handleRelationChange('petId')"
                @clear="handleRelationClear"
              >
                <el-option
                  v-for="item in petOptions"
                  :key="'pet-' + item.petId"
                  :label="item.petId + ' - ' + item.petName"
                  :value="item.petId"
                />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="主人ID" prop="ownerId">
              <el-select
                v-model="form.ownerId"
                filterable
                clearable
                placeholder="请选择主人"
                style="width: 100%"
                @change="handleRelationChange('ownerId')"
                @clear="handleRelationClear"
              >
                <el-option
                  v-for="item in ownerOptions"
                  :key="'owner-' + item.ownerId"
                  :label="item.ownerId + ' - ' + item.ownerName"
                  :value="item.ownerId"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="医生ID" prop="doctorId">
              <el-select
                v-model="form.doctorId"
                filterable
                clearable
                placeholder="请选择医生"
                style="width: 100%"
                @change="handleRelationChange('doctorId')"
                @clear="handleRelationClear"
              >
                <el-option
                  v-for="item in doctorOptions"
                  :key="'doctor-' + item.doctorId"
                  :label="item.doctorId + ' - ' + item.doctorName"
                  :value="item.doctorId"
                />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="病历ID" prop="medicalRecordId">
              <el-select
                v-model="form.medicalRecordId"
                filterable
                clearable
                placeholder="请选择病历"
                style="width: 100%"
                @change="handleRelationChange('medicalRecordId')"
                @clear="handleRelationClear"
              >
                <el-option
                  v-for="item in medicalRecordOptions"
                  :key="'mr-' + item.medicalRecordId"
                  :label="buildMedicalRecordLabel(item)"
                  :value="item.medicalRecordId"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="回访时间" prop="followTime">
          <el-date-picker
            v-model="form.followTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            placeholder="选择回访时间">
            </el-date-picker>
        </el-form-item>

        <el-form-item label="回访渠道" prop="channel">
          <el-select v-model="form.channel" placeholder="请选择回访渠道" style="width: 100%">
            <el-option label="电话" value="PHONE" />
            <el-option label="微信" value="WECHAT" />
            <el-option label="到店" value="ONSITE" />
          </el-select>
        </el-form-item>

        <el-form-item label="回访状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择回访状态" style="width: 100%">
            <el-option label="待回访" value="PENDING" />
            <el-option label="已完成" value="FINISHED" />
            <el-option label="回访失败" value="FAILED" />
            <el-option label="需复诊" value="RECHECK" />
          </el-select>
        </el-form-item>

        <el-form-item label="是否复诊" prop="needRecheck">
          <el-radio-group v-model="form.needRecheck">
            <el-radio :label="0">否</el-radio>
            <el-radio :label="1">是</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="回访内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="4"
            placeholder="请输入回访内容"
          />
        </el-form-item>

        <el-form-item label="回访结果" prop="result">
          <el-input
            v-model="form.result"
            type="textarea"
            :rows="3"
            placeholder="请输入回访结果"
          />
        </el-form-item>

        <el-form-item label="备注">
          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="2"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>

      <div slot="footer">
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitForm">确定</el-button>
      </div>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog
      title="回访详情"
      :visible.sync="detailVisible"
      width="700px"
      :close-on-click-modal="false"
    >
      <div v-if="detailData" class="detail-header-bar">
        <div class="detail-header-left">
          <span class="detail-header-title">回访单 #{{ detailData.id }}</span>
          <span class="detail-header-sub">病历号：{{ detailData.medicalRecordNo || detailData.recordNo || detailData.medicalRecordId || '-' }}</span>
        </div>
        <div class="detail-header-tags">
          <el-tag size="medium" :type="statusTagType(detailData.status)">
            {{ formatStatus(detailData.status) }}
          </el-tag>
          <el-tag size="medium" :type="detailData.needRecheck === 1 ? 'danger' : 'success'">
            {{ detailData.needRecheck === 1 ? '需复诊' : '无需复诊' }}
          </el-tag>
        </div>
      </div>

      <el-form v-if="detailData" :model="detailData" label-width="110px" class="detail-form readonly-form">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="宠物ID">
              <el-select v-model="detailData.petId" disabled style="width: 100%">
                <el-option
                  v-for="item in petOptions"
                  :key="'detail-pet-' + item.petId"
                  :label="item.petId + ' - ' + item.petName"
                  :value="item.petId"
                />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="主人ID">
              <el-select v-model="detailData.ownerId" disabled style="width: 100%">
                <el-option
                  v-for="item in ownerOptions"
                  :key="'detail-owner-' + item.ownerId"
                  :label="item.ownerId + ' - ' + item.ownerName"
                  :value="item.ownerId"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="医生ID">
              <el-select v-model="detailData.doctorId" disabled style="width: 100%">
                <el-option
                  v-for="item in doctorOptions"
                  :key="'detail-doctor-' + item.doctorId"
                  :label="item.doctorId + ' - ' + item.doctorName"
                  :value="item.doctorId"
                />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="病历ID">
              <el-select v-model="detailData.medicalRecordId" disabled style="width: 100%">
                <el-option
                  v-for="item in medicalRecordOptions"
                  :key="'detail-mr-' + item.medicalRecordId"
                  :label="buildMedicalRecordLabel(item)"
                  :value="item.medicalRecordId"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="回访时间">
          <el-date-picker
            v-model="detailData.followTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            disabled
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="回访渠道">
          <el-select v-model="detailData.channel" disabled style="width: 100%">
            <el-option label="电话" value="PHONE" />
            <el-option label="微信" value="WECHAT" />
            <el-option label="到店" value="ONSITE" />
          </el-select>
        </el-form-item>

        <el-form-item label="回访状态">
          <el-select v-model="detailData.status" disabled style="width: 100%">
            <el-option label="待回访" value="PENDING" />
            <el-option label="已完成" value="FINISHED" />
            <el-option label="回访失败" value="FAILED" />
            <el-option label="需复诊" value="RECHECK" />
          </el-select>
        </el-form-item>

        <el-form-item label="是否复诊">
          <el-radio-group v-model="detailData.needRecheck" disabled>
            <el-radio :label="0">否</el-radio>
            <el-radio :label="1">是</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="回访内容">
          <el-input
            v-model="detailData.content"
            type="textarea"
            :rows="4"
            readonly
          />
        </el-form-item>

        <el-form-item label="回访结果">
          <el-input
            v-model="detailData.result"
            type="textarea"
            :rows="3"
            readonly
          />
        </el-form-item>

        <el-form-item label="备注">
          <el-input
            v-model="detailData.remark"
            type="textarea"
            :rows="2"
            readonly
          />
        </el-form-item>
      </el-form>

      <div slot="footer">
        <el-button type="primary" @click="detailVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  getFollowUpPage,
  getFollowUpDetail,
  addFollowUp,
  updateFollowUp,
  deleteFollowUp,
  finishFollowUp,
  failFollowUp,
  recheckFollowUp,
  getFollowUpRelationOptions
} from '@/api/followUp'

export default {
  name: 'FollowUp',
  data() {
    return {
      loading: false,
      submitLoading: false,
      list: [],
      total: 0,
      queryParams: {
        current: 1,
        size: 10,
        petName: '',
        ownerName: '',
        doctorName: '',
        channel: '',
        status: '',
        needRecheck: undefined,
        result: ''
      },
      formVisible: false,
      detailVisible: false,
      detailData: null,
      form: this.getDefaultForm(),

      relationList: [],
      petOptions: [],
      ownerOptions: [],
      doctorOptions: [],
      medicalRecordOptions: [],

      rules: {
        petId: [{ required: true, message: '请选择宠物', trigger: 'change' }],
        ownerId: [{ required: true, message: '请选择主人', trigger: 'change' }],
        doctorId: [{ required: true, message: '请选择医生', trigger: 'change' }],
        medicalRecordId: [{ required: true, message: '请选择病历', trigger: 'change' }],
        followTime: [{ required: true, message: '请选择回访时间', trigger: 'change' }],
        channel: [{ required: true, message: '请选择回访渠道', trigger: 'change' }],
        status: [{ required: true, message: '请选择回访状态', trigger: 'change' }],
        content: [{ required: true, message: '请输入回访内容', trigger: 'blur' }],
        result: [{ required: true, message: '请输入回访结果', trigger: 'blur' }],
        needRecheck: [{ required: true, message: '请选择是否复诊', trigger: 'change' }]
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getDefaultForm() {
      return {
        id: null,
        petId: undefined,
        ownerId: undefined,
        doctorId: undefined,
        medicalRecordId: undefined,
        followTime: '',
        channel: 'PHONE',
        content: '',
        result: '',
        status: 'PENDING',
        remark: '',
        needRecheck: 0
      }
    },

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
        ownerName: '',
        doctorName: '',
        channel: '',
        status: '',
        needRecheck: undefined,
        result: ''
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

    async loadRelationOptions() {
  try {
    const res = await getFollowUpRelationOptions()
    this.relationList = Array.isArray(res) ? res : (res.data || [])
    this.refreshRelationOptions()
  } catch (error) {
    this.relationList = []
    this.petOptions = []
    this.ownerOptions = []
    this.doctorOptions = []
    this.medicalRecordOptions = []
    this.$message.error('加载关联数据失败，请稍后重试')
    console.error('getFollowUpRelationOptions error:', error)
    throw error
  }
},

async handleAdd() {
  this.form = this.getDefaultForm()
  this.formVisible = true

  this.$nextTick(() => {
    if (this.$refs.formRef) {
      this.$refs.formRef.clearValidate()
    }
  })

  try {
    await this.loadRelationOptions()
  } catch (error) {
    // 弹窗先打开，至少用户能看到界面，不会感觉按钮没反应
  }
},

    async handleEdit(row) {
      const [detailRes, relationRes] = await Promise.all([
        getFollowUpDetail(row.id),
        getFollowUpRelationOptions()
      ])

      const relations = Array.isArray(relationRes) ? relationRes : (relationRes.data || [])
      this.relationList = relations

      this.form = {
        id: detailRes.id,
        petId: detailRes.petId,
        ownerId: detailRes.ownerId,
        doctorId: detailRes.doctorId,
        medicalRecordId: detailRes.medicalRecordId,
        followTime: detailRes.followTime,
        channel: detailRes.channel,
        content: detailRes.content,
        result: detailRes.result,
        status: detailRes.status,
        remark: detailRes.remark,
        needRecheck: detailRes.needRecheck
      }

      this.refreshRelationOptions()
      this.formVisible = true
      this.$nextTick(() => {
        if (this.$refs.formRef) {
          this.$refs.formRef.clearValidate()
        }
      })
    },

    async handleDetail(row) {
      const [detailRes, relationRes] = await Promise.all([
        getFollowUpDetail(row.id),
        this.relationList.length ? Promise.resolve(this.relationList) : getFollowUpRelationOptions()
      ])

      const relations = Array.isArray(relationRes) ? relationRes : (relationRes.data || [])
      this.relationList = relations
      this.petOptions = this.uniqueBy(relations, 'petId')
      this.ownerOptions = this.uniqueBy(relations, 'ownerId')
      this.doctorOptions = this.uniqueBy(relations, 'doctorId')
      this.medicalRecordOptions = this.uniqueBy(relations, 'medicalRecordId')

      this.detailData = {
        ...detailRes,
        followTime: detailRes.followTime || '',
        remark: detailRes.remark || ''
      }
      this.detailVisible = true
    },

    submitForm() {
  this.$refs.formRef.validate(async valid => {
    if (!valid) return

    const data = {
      ...this.form,
      followTime: this.form.followTime
        ? String(this.form.followTime).replace('T', ' ')
        : ''
    }

    this.submitLoading = true
    try {
      if (data.id) {
        await updateFollowUp(data)
        this.$message.success('修改成功')
      } else {
        await addFollowUp(data)
        this.$message.success('新增成功')
      }
      this.formVisible = false
      this.getList()
    } finally {
      this.submitLoading = false
    }
  })
},

    handleDelete(row) {
      this.$confirm(`确认删除回访记录【${row.id}】吗？`, '提示', {
        type: 'warning'
      }).then(async () => {
        await deleteFollowUp(row.id)
        this.$message.success('删除成功')
        if (this.list.length === 1 && this.queryParams.current > 1) {
          this.queryParams.current -= 1
        }
        this.getList()
      }).catch(() => {})
    },

    handleFinish(row) {
      this.$prompt('请输入完成备注', '标记完成', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputPlaceholder: '可填写恢复情况'
      }).then(async ({ value }) => {
        await finishFollowUp({
          id: row.id,
          remark: value || '恢复良好，已完成回访',
          result: row.result || '已完成回访'
        })
        this.$message.success('已标记完成')
        this.getList()
      }).catch(() => {})
    },

    handleFail(row) {
      this.$prompt('请输入失败原因', '标记失败', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputPlaceholder: '如电话无人接听'
      }).then(async ({ value }) => {
        await failFollowUp({
          id: row.id,
          remark: value || '本次回访失败',
          result: row.result || '回访失败'
        })
        this.$message.success('已标记失败')
        this.getList()
      }).catch(() => {})
    },

    handleRecheck(row) {
      this.$prompt('请输入复诊建议', '标记需复诊', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputPlaceholder: '请输入需复诊原因'
      }).then(async ({ value }) => {
        await recheckFollowUp({
          id: row.id,
          remark: value || '建议复诊',
          result: row.result || '需复诊'
        })
        this.$message.success('已标记需复诊')
        this.getList()
      }).catch(() => {})
    },

    uniqueBy(list, key) {
      const map = new Map()
      list.forEach(item => {
        const val = item[key]
        if (val !== undefined && val !== null && !map.has(val)) {
          map.set(val, item)
        }
      })
      return Array.from(map.values())
    },

    getFilteredRelationList() {
      return this.relationList.filter(item => {
        return (!this.form.petId || item.petId === this.form.petId) &&
          (!this.form.ownerId || item.ownerId === this.form.ownerId) &&
          (!this.form.doctorId || item.doctorId === this.form.doctorId) &&
          (!this.form.medicalRecordId || item.medicalRecordId === this.form.medicalRecordId)
      })
    },

    refreshRelationOptions() {
      const filtered = this.getFilteredRelationList()

      this.petOptions = this.uniqueBy(filtered, 'petId')
      this.ownerOptions = this.uniqueBy(filtered, 'ownerId')
      this.doctorOptions = this.uniqueBy(filtered, 'doctorId')
      this.medicalRecordOptions = this.uniqueBy(filtered, 'medicalRecordId')

      this.autoFillRelation(filtered)
    },

    autoFillRelation(filtered) {
      if (!filtered || !filtered.length) return

      if (this.form.medicalRecordId) {
        const row = filtered.find(item => item.medicalRecordId === this.form.medicalRecordId)
        if (row) {
          this.form.petId = row.petId
          this.form.ownerId = row.ownerId
          this.form.doctorId = row.doctorId
          return
        }
      }

      if (filtered.length === 1) {
        const row = filtered[0]
        this.form.petId = row.petId
        this.form.ownerId = row.ownerId
        this.form.doctorId = row.doctorId
        this.form.medicalRecordId = row.medicalRecordId
        return
      }

      if (this.form.petId) {
        const petRows = filtered.filter(item => item.petId === this.form.petId)
        if (petRows.length) {
          const ownerSet = [...new Set(petRows.map(item => item.ownerId).filter(v => v !== undefined && v !== null))]
          const doctorSet = [...new Set(petRows.map(item => item.doctorId).filter(v => v !== undefined && v !== null))]
          const recordSet = [...new Set(petRows.map(item => item.medicalRecordId).filter(v => v !== undefined && v !== null))]

          if (ownerSet.length === 1) this.form.ownerId = ownerSet[0]
          if (doctorSet.length === 1) this.form.doctorId = doctorSet[0]
          if (recordSet.length === 1) this.form.medicalRecordId = recordSet[0]
        }
      }

      if (this.form.ownerId) {
        const ownerRows = filtered.filter(item => item.ownerId === this.form.ownerId)
        if (ownerRows.length) {
          const petSet = [...new Set(ownerRows.map(item => item.petId).filter(v => v !== undefined && v !== null))]
          const doctorSet = [...new Set(ownerRows.map(item => item.doctorId).filter(v => v !== undefined && v !== null))]
          const recordSet = [...new Set(ownerRows.map(item => item.medicalRecordId).filter(v => v !== undefined && v !== null))]

          if (petSet.length === 1) this.form.petId = petSet[0]
          if (doctorSet.length === 1) this.form.doctorId = doctorSet[0]
          if (recordSet.length === 1) this.form.medicalRecordId = recordSet[0]
        }
      }

      if (this.form.doctorId) {
        const doctorRows = filtered.filter(item => item.doctorId === this.form.doctorId)
        if (doctorRows.length) {
          const petSet = [...new Set(doctorRows.map(item => item.petId).filter(v => v !== undefined && v !== null))]
          const ownerSet = [...new Set(doctorRows.map(item => item.ownerId).filter(v => v !== undefined && v !== null))]
          const recordSet = [...new Set(doctorRows.map(item => item.medicalRecordId).filter(v => v !== undefined && v !== null))]

          if (petSet.length === 1) this.form.petId = petSet[0]
          if (ownerSet.length === 1) this.form.ownerId = ownerSet[0]
          if (recordSet.length === 1) this.form.medicalRecordId = recordSet[0]
        }
      }
    },

    handleRelationChange(type) {
      if (type === 'medicalRecordId' && this.form.medicalRecordId) {
        const row = this.relationList.find(item => item.medicalRecordId === this.form.medicalRecordId)
        if (row) {
          this.form.petId = row.petId
          this.form.ownerId = row.ownerId
          this.form.doctorId = row.doctorId
        }
      }

      if (type === 'petId' && this.form.petId) {
        const petRows = this.relationList.filter(item => item.petId === this.form.petId)
        const ownerSet = [...new Set(petRows.map(item => item.ownerId).filter(v => v !== undefined && v !== null))]
        if (ownerSet.length === 1) {
          this.form.ownerId = ownerSet[0]
        }
      }

      this.removeInvalidValue()
      this.refreshRelationOptions()
    },

    handleRelationClear() {
      this.removeInvalidValue()
      this.refreshRelationOptions()
    },

    removeInvalidValue() {
      const filtered = this.getFilteredRelationList()

      const petIds = filtered.map(item => item.petId)
      const ownerIds = filtered.map(item => item.ownerId)
      const doctorIds = filtered.map(item => item.doctorId)
      const medicalRecordIds = filtered.map(item => item.medicalRecordId)

      if (this.form.petId && !petIds.includes(this.form.petId)) {
        this.form.petId = undefined
      }
      if (this.form.ownerId && !ownerIds.includes(this.form.ownerId)) {
        this.form.ownerId = undefined
      }
      if (this.form.doctorId && !doctorIds.includes(this.form.doctorId)) {
        this.form.doctorId = undefined
      }
      if (this.form.medicalRecordId && !medicalRecordIds.includes(this.form.medicalRecordId)) {
        this.form.medicalRecordId = undefined
      }
    },

    buildMedicalRecordLabel(item) {
      const medicalRecordId = item.medicalRecordId || '-'
      const petName = item.petName || '-'
      const ownerName = item.ownerName || '-'
      const recordNo = item.recordNo || item.medicalRecordNo || '-'
      return `${medicalRecordId} - 病历号:${recordNo} / 宠物:${petName} / 主人:${ownerName}`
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

.detail-header-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
  padding: 14px 16px;
  border-radius: 8px;
  background: #f5f7fa;
  border: 1px solid #ebeef5;
}

.detail-header-left {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.detail-header-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.detail-header-sub {
  font-size: 13px;
  color: #909399;
}

.detail-header-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.readonly-form /deep/ .el-input.is-disabled .el-input__inner,
.readonly-form /deep/ .el-textarea.is-disabled .el-textarea__inner {
  color: #606266;
}

.readonly-form /deep/ .el-textarea__inner[readonly] {
  background-color: #f5f7fa;
  border-color: #dcdfe6;
  color: #606266;
}
</style>