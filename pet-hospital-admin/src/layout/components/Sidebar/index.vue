<template>
  <el-scrollbar class="sidebar-container">
    <el-menu
      router
      :default-active="activeMenu"
      :collapse="false"
      background-color="#304156"
      text-color="#bfcbd9"
      active-text-color="#409EFF"
      mode="vertical"
      class="sidebar-menu"
    >
      <sidebar-item
        v-for="route in routes"
        :key="route.path"
        :item="route"
        :base-path="route.path"
      />
    </el-menu>
  </el-scrollbar>
</template>

<script>
import { mapGetters } from 'vuex'
import SidebarItem from './SidebarItem.vue'

export default {
  name: 'Sidebar',
  components: { SidebarItem },
  computed: {
    ...mapGetters(['routes', 'sidebar']),
    activeMenu() {
      return this.$route.path
    },
    isCollapse() {
      return !this.sidebar.opened
    }
  }
}
</script>

<style scoped>
.sidebar-container {
  width: 220px;      /* ⭐ 关键：侧边栏宽度 */
  height: 100%;
}

.sidebar-menu {
  border-right: none;
}
</style>
