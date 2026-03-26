<template>
  <aside class="sidebar" :class="{ collapsed: appStore.sidebarCollapsed }">
    <div class="sidebar-logo">
      <el-icon class="logo-icon" size="24"><OfficeBuilding /></el-icon>
      <span v-show="!appStore.sidebarCollapsed" class="logo-text">SRM 平台</span>
    </div>

    <el-scrollbar class="sidebar-scroll">
      <el-menu
        :default-active="activeMenu"
        :collapse="appStore.sidebarCollapsed"
        :collapse-transition="false"
        background-color="#001529"
        text-color="#c0c4cc"
        active-text-color="#409EFF"
        router
        unique-opened
      >
        <template v-for="route in menuRoutes" :key="route.path">
          <!-- Single menu item (no children or only one visible child) -->
          <el-menu-item
            v-if="!route.children || visibleChildren(route).length === 0"
            :index="route.path"
          >
            <el-icon><component :is="route.meta?.icon" /></el-icon>
            <template #title>{{ route.meta?.title }}</template>
          </el-menu-item>

          <!-- Sub menu -->
          <el-sub-menu
            v-else
            :index="route.path"
          >
            <template #title>
              <el-icon><component :is="route.meta?.icon" /></el-icon>
              <span>{{ route.meta?.title }}</span>
            </template>
            <el-menu-item
              v-for="child in visibleChildren(route)"
              :key="child.path"
              :index="`${route.path}/${child.path}`"
            >
              <template #title>{{ child.meta?.title }}</template>
            </el-menu-item>
          </el-sub-menu>
        </template>
      </el-menu>
    </el-scrollbar>
  </aside>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '@/store/app'

const appStore = useAppStore()
const route = useRoute()
const router = useRouter()

const activeMenu = computed(() => route.path)

const menuRoutes = computed(() => {
  return router.getRoutes()
    .filter(r => r.meta?.icon && !r.meta?.hidden)
    .map(r => {
      const children = r.children?.filter(c => !c.meta?.hidden) || []
      return { ...r, children }
    })
    .filter((r, index, arr) => {
      // Deduplicate: keep only top-level layout routes
      return !arr.find((x, i) => i < index && x.path === r.path)
    })
    // Only routes that are direct children of layout
    .filter(r => !r.path.includes(':'))
})

const visibleChildren = (route) => {
  return (route.children || []).filter(c => !c.meta?.hidden)
}
</script>

<style scoped>
.sidebar {
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  width: var(--sidebar-width);
  background: #001529;
  transition: width 0.3s;
  z-index: 1000;
  display: flex;
  flex-direction: column;
}

.sidebar.collapsed {
  width: var(--sidebar-collapsed-width);
}

.sidebar-logo {
  height: var(--header-height);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  border-bottom: 1px solid rgba(255,255,255,0.1);
  overflow: hidden;
  flex-shrink: 0;
}

.logo-icon {
  color: #409EFF;
  flex-shrink: 0;
}

.logo-text {
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  white-space: nowrap;
}

.sidebar-scroll {
  flex: 1;
}

.el-menu {
  border-right: none;
}

:deep(.el-menu--collapse) {
  width: var(--sidebar-collapsed-width);
}
</style>
