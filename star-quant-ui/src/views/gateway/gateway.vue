<script setup lang="ts">
import {reactive, ref, watch} from 'vue'
import type {FormInstance, FormRules} from 'element-plus'
import GatewayAPI, {
  ConnectionState,
  type Gateway,
  GatewayChannel,
  GatewayUsage,
  settingsTemplates
} from '@/api/gateway.ts'
import ProductAPI, {type Contract, type ContractQueryParams} from '@/api/product.ts'

const props = defineProps<{
  modelValue: boolean,
  activeTab: GatewayUsage,
  viewForm: boolean,
  editForm: boolean,
  formData: Gateway | null
}>()
const emit = defineEmits<{
  (e: 'update:modelValue', value: boolean): void
  (e: 'submit'): void
}>()

const visible = ref(false)
const loading = ref(false)
const formRef = ref<FormInstance>()
const marketGateways = ref<Gateway[]>([])
const subscribedContract = ref<Contract[]>([])

const contractQuery = reactive<ContractQueryParams>({
  keyword: null,
  productId: null,
  gatewayChannel: null,
  exchange: null,
  productClass: null,
  page: 1,
  pageSize: 20
})

const form = reactive<Gateway>({
  name: '',
  desc: '',
  channel: GatewayChannel.CTP,
  usage: GatewayUsage.MARKET,
  autoConnect: false,
  marketGatewayId: null,
  subscribedContracts: [],
  settings: settingsTemplates[GatewayChannel.CTP],
  state: ConnectionState.DISCONNECTED
})

const rules: FormRules<Gateway> = {
  name: [{required: true, message: '请输入名称', trigger: 'blur'}]
}

watch(() => props.modelValue, val => visible.value = val)
watch(visible, val => emit('update:modelValue', val))
watch(() => props.activeTab, v => form.usage = v)
watch(() => form.channel, val => {
  subscribedContract.value = []
  marketGateways.value = []
  loadData(val)
  if (props.editForm) return
  form.marketGatewayId = null
  form.subscribedContracts = reactive([])
  form.settings = reactive({...settingsTemplates[val]})
})
watch(() => props.formData, val => {
  if (val) {
    Object.assign(form, val)
  } else {
    resetForm()
  }
  formRef.value?.clearValidate()
})

function loadContract(keyword: string | null) {
  contractQuery.keyword = keyword
  ProductAPI.contracts(contractQuery).then(res => {
    subscribedContract.value = res.content
  })
}

function loadData(channel: GatewayChannel) {
  GatewayAPI.list(GatewayUsage.MARKET).then(res => {
    marketGateways.value = res.filter(p => p.channel === channel)
  })
  contractQuery.gatewayChannel = channel
  loadContract(null)
}

function resetForm() {
  form.name = ''
  form.desc = ''
  form.channel = GatewayChannel.CTP
  form.autoConnect = false
  form.subscribedContracts = []
  form.marketGatewayId = null
  form.settings = reactive({...settingsTemplates[GatewayChannel.CTP]})
  form.state = ConnectionState.DISCONNECTED
}

function close() {
  emit('submit')
  visible.value = false
}

async function onSubmit() {
  await formRef.value?.validate(async (valid) => {
    if (!valid) {
      return
    }
    loading.value = true
    try {
      if (props.editForm) {
        await GatewayAPI.update({...form}).then(res => {
          if (res) {
            ElNotification({
              title: '创建成功',
              type: 'success',
              duration: 3000
            })
          } else {
            ElNotification({
              title: '创建失败',
              type: 'error',
              duration: 3000
            })
          }
        })
      } else {
        await GatewayAPI.create({...form}).then(res => {
          if (res) {
            ElNotification({
              title: '更新成功',
              type: 'success',
              duration: 3000
            })
          } else {
            ElNotification({
              title: '更新失败',
              type: 'error',
              duration: 3000
            })
          }
        })
      }
      close()
    } finally {
      loading.value = false
    }
  })
}

loadData(form.channel)

</script>

<template>
  <el-drawer v-model="visible" :title="GatewayUsage.MARKET == props.activeTab ? '行情配置' : '交易配置'" direction="rtl"
             size="50%">
    <el-form :model="form" :rules="rules" ref="formRef" label-width="auto">
      <el-form-item label="名称" prop="name">
        <el-input v-model="form.name" />
      </el-form-item>
      <el-form-item label="描述" prop="desc">
        <el-input v-model="form.desc" />
      </el-form-item>
      <el-form-item label="自动连接" prop="autoConnect">
        <el-switch v-model="form.autoConnect" />
      </el-form-item>
      <el-form-item label="渠道">
        <el-radio-group v-model="form.channel" :disabled="props.editForm">
          <el-radio-button v-for="i in GatewayChannel" :key="i" :label="i" :value="i" />
        </el-radio-group>
      </el-form-item>
      <el-form-item :label="GatewayUsage.MARKET == props.activeTab ? '订阅合约' : '行情网关'">
        <el-select v-if="GatewayUsage.MARKET == props.activeTab" v-model="form.subscribedContracts"
                   clearable multiple filterable remote reserve-keyword :remote-method="loadContract"
                   collapse-tags collapse-tags-tooltip :max-collapse-tags="3" :loading="loading">
          <el-option v-for="i in subscribedContract" :key="i.unifiedSymbol" :label="i.name" :value="i.quoteSymbol">
            <span v-if="i.gatewayChannel === GatewayChannel.CTP" style="float: left;">{{ i.productName }}</span>
            <span style="float: left;margin: 0 10px;">{{ i.name }}</span>
            <span style="float: right">{{ i.unifiedSymbol }} </span>
          </el-option>
        </el-select>
        <el-select v-else v-model="form.marketGatewayId" clearable filterable>
          <el-option v-for="i in marketGateways" :key="i.name" :label="i.name" :value="i.name"></el-option>
        </el-select>
      </el-form-item>

      <template v-for="(value, key) in form.settings" :key="key">
        <el-form-item :label="key" :prop="'settings.' + key">
          <el-switch v-if="typeof value === 'boolean'" v-model="form.settings[key]" />
          <el-input-number v-else-if="typeof value === 'number'" v-model="form.settings[key]" />
          <el-input v-else v-model="form.settings[key]" />
        </el-form-item>
      </template>
    </el-form>
    <template #footer v-if="!props.viewForm">
      <div class="flex justify-end space-x-2">
        <el-button @click="close" :disabled="loading">取消</el-button>
        <el-button type="primary" :loading="loading" @click="onSubmit">
          {{ loading ? '提交 ...' : '提交' }}
        </el-button>
      </div>
    </template>
  </el-drawer>
</template>

<style scoped>

</style>
