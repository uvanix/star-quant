<template>
  <el-config-provider :locale="zhCn" size="small" :z-index="3000" namespace="ep">
    <RouterView />
  </el-config-provider>
</template>

<script setup lang="ts">
import zhCn from 'element-plus/es/locale/lang/zh-cn'
</script>

<style scoped>
</style>
