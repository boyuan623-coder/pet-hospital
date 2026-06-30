<template>
  <div class="app-container">
    <el-card>
      <el-button type="primary" @click="open()">新增住院</el-button>

      <el-table :data="list" border style="margin-top: 15px;">
        <el-table-column prop="petId" label="宠物ID" />
        <el-table-column prop="bedNo" label="床位" />
        <el-table-column prop="admissionTime" label="入院时间" />
        <el-table-column label="状态">
          <template slot-scope="{ row }">
            <el-tag :type="row.status === 'IN' ? 'success' : 'info'">
              {{ row.status === 'IN' ? '住院中' : '已出院' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template slot-scope="{ row }">
            <el-button size="mini" @click="open(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-dialog title="住院信息" :visible.sync="visible" width="650px">
        <el-form :model="form" label-width="110px">
          <el-form-item label="宠物ID">
            <el-input
              v-model="form.petId"
              readonly
              placeholder="将由下方选择自动填入"
            />
          </el-form-item>

          <el-form-item label="按ID选择宠物">
            <el-select
              v-model="petIdSelectValue"
              filterable
              clearable
              placeholder="请选择宠物ID"
              style="width: 100%;"
              @change="handlePetIdSelect"
            >
              <el-option
                v-for="item in petOptions"
                :key="item.id"
                :label="`宠物ID：${item.id}｜宠物：${item.name || '-'}｜主人：${item.ownerName || '-'}`"
                :value="item.id"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="按名称搜索">
            <el-select
              v-model="petNameSelectValue"
              filterable
              remote
              clearable
              reserve-keyword
              placeholder="请输入宠物名称搜索"
              :remote-method="remoteSearchPet"
              :loading="petSearchLoading"
              style="width: 100%;"
              @change="handlePetNameSelect"
            >
              <el-option
                v-for="item in petSearchOptions"
                :key="item.id"
                :label="`宠物：${item.name || '-'}｜宠物ID：${item.id}｜主人：${item.ownerName || '-'}`"
                :value="item.id"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="床位">
            <el-input v-model="form.bedNo" />
          </el-form-item>

          <el-form-item label="入院时间">
            <el-date-picker
              v-model="form.admissionTime"
              type="datetime"
              value-format="yyyy-MM-dd HH:mm:ss"
              placeholder="请选择入院时间"
              style="width: 100%;"
            />
          </el-form-item>

          <el-form-item label="护理记录">
            <el-input
              type="textarea"
              :rows="4"
              v-model="form.nursingNote"
            />
          </el-form-item>

          <el-form-item label="当前状态" v-if="form.id">
            <el-tag :type="form.status === 'IN' ? 'success' : 'info'">
              {{ form.status === 'IN' ? '住院中' : '已出院' }}
            </el-tag>
          </el-form-item>
        </el-form>

        <span slot="footer">
          <el-button @click="visible = false">取消</el-button>

          <el-button
            v-if="form.id && form.status === 'IN'"
            type="danger"
            @click="handleDischarge"
          >
            出院
          </el-button>

          <el-button type="primary" @click="save">保存</el-button>
        </span>
      </el-dialog>
    </el-card>
  </div>
</template>

<script>
import {
  listHospitalization,
  addHospitalization,
  updateHospitalization,
  dischargeHospitalization
} from '@/api/hospitalization'

import {
  getPetOptions,
  searchPetByName
} from '@/api/pet'

export default {
  data() {
    return {
      list: [],
      visible: false,
      form: {
        id: null,
        petId: '',
        bedNo: '',
        admissionTime: '',
        nursingNote: '',
        status: 'IN'
      },

      // 所有宠物下拉
      petOptions: [],

      // 按ID选择
      petIdSelectValue: null,

      // 按名称搜索
      petNameSelectValue: null,
      petSearchOptions: [],
      petSearchLoading: false
    }
  },

  created() {
    this.load()
    this.loadPetOptions()
  },

  methods: {
    load() {
      listHospitalization().then(res => {
        this.list = res || []
      })
    },

    // 查询全部宠物选项
    loadPetOptions() {
      getPetOptions().then(res => {
        this.petOptions = res || []
      })
    },

    open(row) {
      if (row) {
        this.form = {
          id: row.id || null,
          petId: row.petId || '',
          bedNo: row.bedNo || '',
          admissionTime: row.admissionTime || '',
          nursingNote: row.nursingNote || '',
          status: row.status || 'IN'
        }
        this.petIdSelectValue = row.petId || null
        this.petNameSelectValue = row.petId || null
      } else {
        this.form = {
          id: null,
          petId: '',
          bedNo: '',
          admissionTime: '',
          nursingNote: '',
          status: 'IN'
        }
        this.petIdSelectValue = null
        this.petNameSelectValue = null
        this.petSearchOptions = []
      }

      this.visible = true
    },

    // 按ID选择
    handlePetIdSelect(val) {
      this.form.petId = val || ''
      this.petNameSelectValue = val || null
    },

    // 按名称远程搜索
    remoteSearchPet(query) {
      if (!query || !query.trim()) {
        this.petSearchOptions = []
        return
      }

      this.petSearchLoading = true
      searchPetByName(query.trim())
        .then(res => {
          this.petSearchOptions = res || []
        })
        .finally(() => {
          this.petSearchLoading = false
        })
    },

    // 按名称搜索后选中
    handlePetNameSelect(val) {
      this.form.petId = val || ''
      this.petIdSelectValue = val || null
    },

    save() {
      if (!this.form.petId) {
        this.$message.warning('请选择宠物')
        return
      }

      if (!this.form.bedNo) {
        this.$message.warning('请输入床位')
        return
      }

      if (!this.form.admissionTime) {
        this.$message.warning('请选择入院时间')
        return
      }

      const api = this.form.id ? updateHospitalization : addHospitalization

      api(this.form).then(() => {
        this.$message.success('操作成功')
        this.visible = false
        this.load()
      })
    },

    handleDischarge() {
      if (!this.form.id) {
        this.$message.warning('未找到住院记录ID')
        return
      }

      this.$confirm('确认办理出院？', '提示', {
        type: 'warning'
      }).then(() => {
        dischargeHospitalization(this.form.id).then(() => {
          this.$message.success('已出院')
          this.form.status = 'OUT'
          this.visible = false
          this.load()
        })
      }).catch(() => {})
    }
  }
}
</script>