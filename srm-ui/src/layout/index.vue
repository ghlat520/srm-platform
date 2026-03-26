<template>
  <div class="layout-wrapper" :class="{ 'sidebar-collapsed': appStore.sidebarCollapsed }">
    <Sidebar />
    <div class="layout-main">
      <Header />
      <div class="layout-content">
        <router-view v-slot="{ Component }">
          <keep-alive :include="appStore.cachedViews">
            <component :is="Component" />
          </keep-alive>
        </router-view>
      </div>
    </div>
  </div>
</template>

<script setup>
import Sidebar from './Sidebar.vue'
import Header from './Header.vue'
import { useAppStore } from '@/store/app'

const appStore = useAppStore()
</script>

<style scoped>
.layout-wrapper {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.layout-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  margin-left: var(--sidebar-width);
  transition: margin-left 0.3s;
}

.layout-wrapper.sidebar-collapsed .layout-main {
  margin-left: var(--sidebar-collapsed-width);
}

.layout-content {
  flex: 1;
  overflow-y: auto;
  background: var(--color-bg-light);
}
</style>
