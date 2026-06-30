<template>
  <div v-if="!item.hidden">
    <!-- 只有一个子路由 -->
    <el-menu-item
      v-if="hasOneShowingChild(item.children, item) && !item.alwaysShow"
      :index="resolvePath(onlyOneChild.path)"
    >
      <item
        :icon="onlyOneChild.meta && onlyOneChild.meta.icon"
        :title="onlyOneChild.meta && onlyOneChild.meta.title"
      />
    </el-menu-item>

    <!-- 多子路由（关键：关闭 popper） -->
    <el-submenu
      v-else
      :index="resolvePath(item.path)"
      :popper-append-to-body="false"
    >
      <template #title>
        <item
          v-if="item.meta"
          :icon="item.meta.icon"
          :title="item.meta.title"
        />
      </template>

      <sidebar-item
        v-for="child in item.children"
        :key="child.path"
        :item="child"
        :base-path="resolvePath(child.path)"
        :is-nest="true"
        class="nest-menu"
      />
    </el-submenu>
  </div>
</template>

<script>
import path from 'path'
import Item from './Item.vue'

export default {
  name: 'SidebarItem',
  components: { Item },
  props: {
    item: {
      type: Object,
      required: true
    },
    isNest: {
      type: Boolean,
      default: false
    },
    basePath: {
      type: String,
      default: ''
    }
  },
  data() {
    return {
      onlyOneChild: null
    }
  },
  methods: {
    hasOneShowingChild(children = [], parent) {
      const showingChildren = children.filter(child => {
        if (child.hidden) return false
        this.onlyOneChild = child
        return true
      })

      if (showingChildren.length === 1) return true

      if (showingChildren.length === 0) {
        this.onlyOneChild = { ...parent, path: '', noShowingChildren: true }
        return true
      }

      return false
    },
    resolvePath(routePath) {
      return routePath.startsWith('/')
        ? routePath
        : path.resolve(this.basePath, routePath)
    }
  }
}
</script>

<style scoped>
/* ===============================
   一级 / 子级菜单：整行可点
   =============================== */
.el-menu-item,
.el-submenu__title {
  width: 100% !important;
  height: 52px;
  line-height: 52px;

  display: flex;
  align-items: center;

  padding: 0 20px !important;
  box-sizing: border-box;

  font-size: 14px;
  cursor: pointer;

  position: relative;
  overflow: hidden;
}

/* ===============================
   整行 hover 背景（最终方案）
   =============================== */
.el-menu-item::before,
.el-submenu__title::before {
  content: '';
  position: absolute;
  inset: 0;
  background-color: transparent;
  transition: background-color 0.2s;
  z-index: 0;
}

.el-menu-item:hover::before,
.el-submenu__title:hover::before {
  background-color: #263445;
}

/* 内容层始终在背景之上 */
.el-menu-item > *,
.el-submenu__title > * {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
}

/* ===============================
   子菜单缩进
   =============================== */
.nest-menu .el-menu-item {
  padding-left: 36px !important;
}
</style>
