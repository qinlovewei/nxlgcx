<template>
  <el-card class="simple-page">
    <h2>{{ title }}</h2>
    <p>{{ desc || '页面建设中...' }}</p>
  </el-card>
</template>

<script setup>
defineProps({
  title: { type: String, default: '页面' },
  desc: { type: String, default: '' }
})
</script>

<style scoped>
.simple-page { border: 1px solid #ecd5d7; }
h2 { color: #8b0f15; margin: 0 0 10px; }
p { color: #666; margin: 0; }
</style>
