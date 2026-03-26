import { defineStore } from 'pinia'

export const useAppStore = defineStore('app', {
  state: () => ({
    sidebarCollapsed: false,
    breadcrumbs: [],
    cachedViews: []
  }),

  actions: {
    toggleSidebar() {
      this.sidebarCollapsed = !this.sidebarCollapsed
    },

    setBreadcrumbs(crumbs) {
      this.breadcrumbs = crumbs
    },

    addCachedView(name) {
      if (!this.cachedViews.includes(name)) {
        this.cachedViews.push(name)
      }
    },

    removeCachedView(name) {
      const idx = this.cachedViews.indexOf(name)
      if (idx > -1) this.cachedViews.splice(idx, 1)
    }
  }
})
