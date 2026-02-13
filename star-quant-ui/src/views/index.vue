<script setup lang="ts">
import {useDark, useToggle} from '@vueuse/core'

const isDark = useDark()
const toggleDark = useToggle(isDark)

</script>

<template>
  <el-container class="layout">
    <el-header>
      <el-menu class="el-menu-header" mode="horizontal" :ellipsis="false" router>
        <el-menu-item index="/">
          <div class="flex items-center justify-center gap-2">
            <div class="text-xl" i-ep-star />
            <span>Star Quant</span>
          </div>
        </el-menu-item>
        <el-menu-item index="product">产品</el-menu-item>
        <el-menu-item index="gateway">网关</el-menu-item>
        <el-menu-item index="trading">交易</el-menu-item>
        <el-menu-item index="playback">回测</el-menu-item>
        <el-menu-item index="logger">日志</el-menu-item>

        <el-menu-item h="full" @click="toggleDark()">
          <button class="w-full cursor-pointer border-none bg-transparent">
            <i inline-flex i="dark:ep-moon ep-sunny" />
          </button>
        </el-menu-item>
        <el-menu-item h="full">
          <a class="size-full flex items-center justify-center" href="/" target="_blank">
            <div i-ep-switch-button />
          </a>
        </el-menu-item>
      </el-menu>
    </el-header>
    <el-main class="main">
      <router-view v-slot="{ Component }">
        <component :is="Component" class="page" />
      </router-view>
    </el-main>
  </el-container>
</template>

<style lang="scss" scoped>
.layout {
  height: 100%;
}

.el-menu-header {
  &.ep-menu--horizontal > .ep-menu-item:nth-child(1) {
    margin-right: auto;
  }
}

.main {
  padding: 0;
  display: flex;
}

.page {
  flex: 1;
  padding: 0;
  overflow: auto;
}
</style>
