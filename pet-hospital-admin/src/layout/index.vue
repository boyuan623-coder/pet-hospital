<template>
  <!-- 整个后台根容器 -->
  <el-container class="layout-container">
    <!-- 左侧侧边栏 -->
    <el-aside class="layout-aside">
      <sidebar />
    </el-aside>

    <!-- 右侧主区域 -->
    <el-container direction="vertical" class="layout-main">
      <!-- 顶部导航栏 -->
      <el-header class="layout-header">
        <navbar />
      </el-header>

      <!-- 页面内容 -->
      <el-main class="layout-content">
        <app-main />
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
import Sidebar from './components/Sidebar'
import Navbar from './components/Navbar'
import AppMain from './components/AppMain'

export default {
  name: 'Layout',
  components: {
    Sidebar,
    Navbar,
    AppMain
  }
}
</script>

<style scoped>
/* 整体高度 */
.layout-container {
  height: 100vh;
}

/* ⭐ 关键：真正控制侧边栏宽度 */
.layout-aside {
  width: 220px !important;
  min-width: 220px !important;
  max-width: 220px !important;
  background-color: #304156;
}

/* 右侧主区域 */
.layout-main {
  height: 100vh;
}

/* 顶部导航栏 */
.layout-header {
  height: 50px !important;
  padding: 0 !important;
  background-color: #ffffff;
  border-bottom: 1px solid #ebeef5;
}

/* 内容区 */
.layout-content {
  padding: 16px;
  background-color: #f5f7fa;
  overflow: auto;
}
</style>
