<template>
  <div class="login-container">

    <div class="login-wrapper">

      <!-- 标题区域 -->
      <div class="title-container">
        <h1 class="main-title">智慧宠物医院管理系统</h1>
        <p class="sub-title">Smart Pet Clinic Management System</p>
      </div>

      <!-- 登录表单 -->
      <el-form
        ref="loginForm"
        :model="loginForm"
        class="login-form"
      >

        <el-form-item>
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            prefix-icon="el-icon-user"
          />
        </el-form-item>

        <el-form-item>
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="el-icon-lock"
            @keyup.enter.native="handleLogin"
          />
        </el-form-item>

        <el-button
          type="primary"
          class="login-btn"
          :loading="loading"
          @click="handleLogin"
        >
          登录
        </el-button>

        <el-button
          type="success"
          plain
          class="register-btn"
          @click="registerVisible = true"
        >
          注册账号
        </el-button>

      </el-form>

    </div>

    <!-- 注册弹窗 -->
    <el-dialog
      title="用户注册"
      :visible.sync="registerVisible"
      width="400px"
    >
      <el-form :model="registerForm">

        <el-form-item label="用户名">
          <el-input v-model="registerForm.username" />
        </el-form-item>

        <el-form-item label="密码">
          <el-input type="password" v-model="registerForm.password" />
        </el-form-item>

        <el-form-item label="邮箱">
          <el-input v-model="registerForm.email" />
        </el-form-item>

      </el-form>

      <div slot="footer">
        <el-button @click="registerVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRegister">
          注册
        </el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
import { register } from '@/api/auth'

export default {
  name: 'Login',

  data() {
    return {
      loginForm: {
        username: '',
        password: ''
      },
      registerForm: {
        username: '',
        password: '',
        email: ''
      },
      registerVisible: false,
      loading: false
    }
  },

  methods: {

    handleLogin() {
      this.loading = true

      this.$store.dispatch('user/login', this.loginForm)
        .then(() => this.$store.dispatch('user/getInfo'))
        .then(() => {
          this.$router.push('/')
        })
        .finally(() => {
          this.loading = false
        })
    },

    async handleRegister() {
      try {
        await register(this.registerForm)
        this.$message.success('注册成功，请登录')
        this.registerVisible = false
      } catch (e) {
        this.$message.error(e)
      }
    }

  }
}
</script>

<style scoped>

.login-container {
  height: 100vh;
  background: linear-gradient(135deg, #1f2d3d, #2d3a4b);
  display: flex;
  justify-content: center;
  align-items: center;
}

.login-wrapper {
  width: 420px;
  padding: 40px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.3);
  backdrop-filter: blur(10px);
}

.title-container {
  text-align: center;
  margin-bottom: 30px;
}

.main-title {
  font-size: 26px;
  color: #ffffff;
  margin-bottom: 8px;
}

.sub-title {
  font-size: 14px;
  color: #c0c4cc;
}

.login-form {
  margin-top: 20px;
}

.login-btn {
  width: 100%;
  margin-bottom: 12px;
  height: 40px;
}

.register-btn {
  width: 100%;
  height: 40px;
}

</style>
