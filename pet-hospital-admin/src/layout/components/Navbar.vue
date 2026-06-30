<template>
  <div class="navbar">
    <div class="navbar-right">
      <el-dropdown trigger="click">
        <span class="user-info">
          {{ name }}
          <i class="el-icon-arrow-down el-icon--right" />
        </span>

        <el-dropdown-menu slot="dropdown">
          <el-dropdown-item divided @click.native="handleLogout">
            <span class="logout-text">退出登录</span>
          </el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'

export default {
  name: 'Navbar',
  computed: {
    ...mapGetters(['name'])
  },
  methods: {
    handleLogout() {
      this.$confirm('确认退出登录吗？', '提示', {
        type: 'warning'
      }).then(() => {
        this.$store.dispatch('user/logout').then(() => {
          this.$router.push('/login')
        })
      })
    }
  }
}
</script>

<style scoped>
/* 顶部栏整体 */
.navbar {
  height: 50px;
  background: #ffffff;
  border-bottom: 1px solid #ebeef5;

  display: flex;
  justify-content: flex-end;
  align-items: center;

  padding: 0 24px;

  /* ⭐ 关键：始终在顶部 */
  position: sticky;
  top: 0;
  z-index: 1000;
}

/* 右侧用户区 */
.navbar-right {
  display: flex;
  align-items: center;
}

.user-info {
  cursor: pointer;
  font-size: 14px;
  color: #303133;
}

.logout-text {
  color: #f56c6c; /* 红色退出 */
  font-weight: 500;
}
</style>
