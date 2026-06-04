<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { http } from '../api/http'

const route = useRoute()
const rows = ref([])
const objectData = ref(null)
const loading = ref(false)

async function load() {
  rows.value = []
  objectData.value = null
  const api = route.meta.api
  if (!api) return
  loading.value = true
  try {
    const data = await http.get(api)
    if (Array.isArray(data)) rows.value = data
    else objectData.value = data
  } finally {
    loading.value = false
  }
}

async function startTask(type) {
  await http.post('/api/import-export/tasks', null, { params: { type } })
  ElMessage.success('任务已创建')
  load()
}

async function triggerJob(name) {
  await http.post('/api/jobs/trigger', null, { params: { name } })
  ElMessage.success('任务已触发')
  load()
}

async function storageCheck() {
  objectData.value = await http.post('/api/admin/storage/check')
}

async function testAi() {
  objectData.value = await http.post('/api/ai/config/test')
}

onMounted(load)
watch(() => route.fullPath, load)
</script>

<template>
  <section class="panel" v-loading="loading">
    <div class="toolbar">
      <el-button v-if="$route.path === '/tasks'" type="primary" @click="startTask('IMPORT')">发起导入</el-button>
      <el-button v-if="$route.path === '/tasks'" @click="startTask('EXPORT')">发起导出</el-button>
      <el-button v-if="$route.path === '/jobs'" @click="triggerJob('daily-stat')">每日统计</el-button>
      <el-button v-if="$route.path === '/jobs'" @click="triggerJob('disk-check')">磁盘巡检</el-button>
      <el-button v-if="$route.path === '/storage'" @click="storageCheck">手动巡检</el-button>
      <el-button v-if="$route.path === '/ai-config'" @click="testAi">测试AI连接</el-button>
    </div>

    <template v-if="$route.path === '/help'">
      <h2>帮助文档</h2>
      <p>支持统一上传、下载、回收站、分享、异步导入导出、AI描述和分类建议。</p>
      <p>文件类型和大小由后端配置控制，云服务器部署时建议使用持久化目录。</p>
    </template>
    <template v-else-if="$route.path === '/about'">
      <h2>FileManager Pro</h2>
      <p>版本：0.1.0 MVP</p>
      <p>技术栈：Spring Boot、MySQL8、Redis、Nacos、PowerJob、Vue3、Element Plus。</p>
    </template>
    <template v-else>
      <el-descriptions v-if="objectData" border :column="1">
        <el-descriptions-item v-for="(value, key) in objectData" :key="key" :label="key">{{ value }}</el-descriptions-item>
      </el-descriptions>
      <el-table v-else :data="rows" height="620">
        <el-table-column v-for="key in Object.keys(rows[0] || { EMPTY: '' })" :key="key" :prop="key" :label="key" min-width="140" />
      </el-table>
      <el-empty v-if="!objectData && !rows.length" description="暂无数据" />
    </template>
  </section>
</template>
