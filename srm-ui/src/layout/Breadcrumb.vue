<template>
  <el-breadcrumb separator="/">
    <el-breadcrumb-item
      v-for="crumb in breadcrumbs"
      :key="crumb.path"
      :to="crumb.path && !crumb.last ? { path: crumb.path } : undefined"
    >
      {{ crumb.title }}
    </el-breadcrumb-item>
  </el-breadcrumb>
</template>

<script setup>
import { computed, watch } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

const breadcrumbs = computed(() => {
  const crumbs = []
  const matched = route.matched.filter(r => r.meta?.title)
  matched.forEach((r, i) => {
    crumbs.push({
      title: r.meta.title,
      path: r.path,
      last: i === matched.length - 1
    })
  })
  return crumbs
})
</script>
