<template>
  <!-- 外链 -->
  <a
    v-if="isExternalLink"
    :href="to"
    target="_blank"
    rel="noopener"
    class="sidebar-link"
  >
    <slot />
  </a>

  <!-- 内链 -->
  <router-link
    v-else
    :to="to"
    class="sidebar-link"
  >
    <slot />
  </router-link>
</template>

<script>
import { isExternal } from '@/utils/validate'

export default {
  name: 'AppLink',
  props: {
    to: {
      type: String,
      required: true
    }
  },
  computed: {
    isExternalLink() {
      return isExternal(this.to)
    }
  }
}
</script>

<style scoped>
/* 🔥🔥🔥 核心修复：让真正的点击元素撑满整行 */
.sidebar-link {
  display: flex;
  align-items: center;
  width: 100%;
  height: 100%;
  text-decoration: none;
  color: inherit;
}
</style>
