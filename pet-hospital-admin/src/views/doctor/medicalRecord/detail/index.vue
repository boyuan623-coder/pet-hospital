<template>
  <div class="app-container">
    <el-card shadow="never">
      <div slot="header">
        <span>{{ pageTitle }}</span>
      </div>

      <div class="mb16 record-meta" v-if="form.id || baseInfo.appointmentTime">
        <span class="meta-item">病历号：{{ form.id || '-' }}</span>
        <span class="meta-item">日期：{{ formatDate(form.createdAt || baseInfo.appointmentTime) }}</span>
      </div>

      <el-descriptions
        v-if="form.id || baseInfo.appointmentTime"
        :column="2"
        border
        class="mb16"
      >
        <el-descriptions-item label="宠物ID">{{ baseInfo.petId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="医生ID">{{ baseInfo.doctorId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="预约时间">{{ formatDate(baseInfo.appointmentTime) }}</el-descriptions-item>
      </el-descriptions>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="主诉" prop="chiefComplaint">
          <el-input
            v-model="form.chiefComplaint"
            placeholder="请输入主诉"
          />
        </el-form-item>

        <el-form-item label="现病史" prop="examResult">
          <el-input
            v-model="form.examResult"
            type="textarea"
            :rows="4"
            placeholder="请输入现病史/检查结果"
          />
        </el-form-item>

        <el-form-item label="诊断结果" prop="diagnosis">
          <el-input
            v-model="form.diagnosis"
            type="textarea"
            :rows="4"
            placeholder="请输入诊断结果"
          />
        </el-form-item>

        <el-form-item label="治疗方案" prop="treatmentPlan">
          <el-input
            v-model="form.treatmentPlan"
            type="textarea"
            :rows="4"
            placeholder="请输入治疗方案"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleSubmit">
            保存病例
          </el-button>
          <el-button
            v-if="form.id"
            type="success"
            @click="handleCreatePrescription"
          >
            开具处方
          </el-button>
          <el-button @click="handleBack">
            返回
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import {
  getOrCreateByAppointment,
  updateMedicalRecord
} from '@/api/medicalRecord'

export default {
  name: 'DoctorMedicalRecordDetail',
  data() {
    return {
      loading: false,
      appointmentId: null,
      pageTitle: '病例详情',
      baseInfo: {
        appointmentId: null,
        appointmentTime: '',
        petId: null,
        doctorId: null
      },
      form: {
        id: null,
        appointmentId: null,
        petId: null,
        doctorId: null,
        createdAt: '',
        chiefComplaint: '',
        examResult: '',
        diagnosis: '',
        treatmentPlan: ''
      },
      rules: {
        chiefComplaint: [
          { required: true, message: '请输入主诉', trigger: 'blur' }
        ]
      }
    }
  },

  created() {
    this.initFromRoute()
  },

  watch: {
    '$route.query.appointmentId'() {
      this.initFromRoute()
    }
  },

  methods: {
    initFromRoute() {
      const appointmentId = this.$route.query.appointmentId
      if (!appointmentId) {
        this.$message.error('缺少预约ID')
        this.safeBack()
        return
      }

      this.appointmentId = Number(appointmentId)
      this.pageTitle = this.$route.query.mode === 'create' ? '新建病例' : '修改病例'
      this.loadDetail()
    },

    formatDate(time) {
      if (!time) return '-'
      return String(time).substring(0, 10)
    },

    async loadDetail() {
      this.loading = true
      try {
        const res = await getOrCreateByAppointment(this.appointmentId)

        this.baseInfo = {
          appointmentId: res.appointmentId || this.appointmentId,
          appointmentTime: res.appointmentTime || '',
          petId: res.petId || null,
          doctorId: res.doctorId || null
        }

        this.form = {
          id: res.id || null,
          appointmentId: res.appointmentId || this.appointmentId,
          petId: res.petId || null,
          doctorId: res.doctorId || null,
          createdAt: res.createdAt || '',
          chiefComplaint: res.chiefComplaint || '',
          examResult: res.examResult || '',
          diagnosis: res.diagnosis || '',
          treatmentPlan: res.treatmentPlan || ''
        }
      } catch (e) {
        this.$message.error(e.message || '加载病例失败')
        this.safeBack()
      } finally {
        this.loading = false
      }
    },

    handleSubmit() {
      this.$refs.formRef.validate(async valid => {
        if (!valid) return

        this.loading = true
        try {
          await updateMedicalRecord({
            ...this.form,
            appointmentId: this.appointmentId
          })
          this.$message.success('保存成功')
          this.safeBack()
        } catch (e) {
          this.$message.error(e.message || '保存失败')
        } finally {
          this.loading = false
        }
      })
    },

    handleBack() {
      this.safeBack()
    },

    handleCreatePrescription() {
      if (!this.form.id) {
        this.$message.warning('请先保存病例')
        return
      }
      this.$router.push({
        path: '/doctor/prescription/create',
        query: {
          medicalRecordId: this.form.id,
          appointmentId: this.appointmentId
        }
      })
    },

    safeBack() {
      const { from, petId, petName, ownerName } = this.$route.query

      if (from === 'history') {
        this.$router.push({
          path: '/doctor/medicalrecord/history',
          query: {
            petId: petId || '',
            petName: petName || '',
            ownerName: ownerName || ''
          }
        })
        return
      }

      this.$router.push('/doctor/medicalrecord')
    }
  }
}
</script>

<style scoped>
.mb16 {
  margin-bottom: 16px;
}
</style>