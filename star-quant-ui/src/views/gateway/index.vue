<script setup lang="ts">
import {ref} from 'vue'
import GatewayForm from '@/views/gateway/gateway.vue'
import GatewayAPI, {ConnectionState, type Gateway, GatewayUsage} from '@/api/gateway.ts'

const activeTab = ref<GatewayUsage>(GatewayUsage.MARKET)
const loading = ref(false)
const drawerVisible = ref(false)
const viewForm = ref(false)
const editForm = ref(false)
const currentForm = ref<Gateway | null>(null)
const tableData = ref<Gateway[]>([])

function loadGateway() {
  loading.value = true
  GatewayAPI.list(activeTab.value).then(res => {
    tableData.value = res
  }).finally(() => {
    loading.value = false
  })
}

function onAdd() {
  currentForm.value = null
  viewForm.value = false
  editForm.value = false
  drawerVisible.value = true
}

function onView(row: Gateway) {
  currentForm.value = {...row}
  viewForm.value = true
  drawerVisible.value = true
}

function onEdit(row: Gateway) {
  currentForm.value = {...row}
  viewForm.value = false
  editForm.value = true
  drawerVisible.value = true
}

function onDelete(name: string) {
  GatewayAPI.delete(name).then(res => {
    if (res) {
      ElNotification({
        title: '删除成功',
        type: 'success',
        duration: 3000
      })
      loadGateway()
    } else {
      ElNotification({
        title: '删除失败',
        type: 'error',
        duration: 3000
      })
    }
  })
}

function connect(row: Gateway) {
  loading.value = true
  GatewayAPI.connect(row.name).then(() => {
    loadGateway()
  }).finally(() => {
    loading.value = false
  })
}

function disconnect(row: Gateway) {
  loading.value = true
  GatewayAPI.disconnect(row.name).then(() => {
    loadGateway()
  }).finally(() => {
    loading.value = false
  })
}

loadGateway()

</script>

<template>
  <div class="page-container">
    <el-tabs v-model="activeTab" @tab-change="loadGateway">
      <el-tab-pane label="行情" :name="GatewayUsage.MARKET" />
      <el-tab-pane label="账户" :name="GatewayUsage.TRADE" />
    </el-tabs>

    <el-table :data="tableData" v-loading="loading">
      <el-table-column type="index" />
      <el-table-column label="名称" prop="name" />
      <el-table-column label="描述" prop="desc" />
      <el-table-column label="渠道" prop="channel" />
      <el-table-column :label="GatewayUsage.MARKET === activeTab ? '订阅合约' : '行情网关'">
        <template #default="{row}">
          <div v-if="GatewayUsage.MARKET === row.usage">
            <el-tag v-for="n in row.subscribedContracts" :key="n">
              {{ n }}
            </el-tag>
          </div>
          <div v-else>
            {{ row.marketGatewayId }}
          </div>
        </template>
      </el-table-column>
      <el-table-column label="状态" prop="state">
        <template #default="{row}">
          <span v-if="row.state === ConnectionState.CONNECTING">连接中</span>
          <span v-else-if="row.state === ConnectionState.CONNECTED" class="color-green">已连接</span>
          <span v-else-if="row.state === ConnectionState.DISCONNECTING">断开中</span>
          <span v-else-if="row.state === ConnectionState.DISCONNECTED" class="color-red">已断开</span>
        </template>
      </el-table-column>
      <el-table-column label="自动连接" prop="autoConnect">
        <template #default="{row}">
          <el-switch v-model="row.autoConnect" disabled />
        </template>
      </el-table-column>
      <el-table-column label="操作" fixed="right" min-width="80">
        <template #default="{row}">
          <el-button v-if="row.state === ConnectionState.DISCONNECTED" @click="connect(row)">连线</el-button>
          <el-button v-if="row.state  === ConnectionState.CONNECTED || row.state === ConnectionState.CONNECTING"
                     @click="disconnect(row)">断开
          </el-button>
          <el-button v-if="row.state !== ConnectionState.DISCONNECTED" @click="onView(row)">查看</el-button>
          <el-button v-if="row.state === ConnectionState.DISCONNECTED" @click="onEdit(row)">修改</el-button>
          <el-popconfirm v-if="row.state === ConnectionState.DISCONNECTED" title="确定移除吗？"
                         @confirm="onDelete(row.name)">
            <template #reference>
              <el-button type="danger" :disabled="row.state !== ConnectionState.DISCONNECTED">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-button type="primary" style="width: 100%" @click="onAdd">新建</el-button>

    <GatewayForm v-model="drawerVisible" :activeTab="activeTab" :viewForm="viewForm" :editForm="editForm"
                 :formData="currentForm" @submit="loadGateway" />
  </div>
</template>

<style scoped>
.page-container {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
}
</style>
