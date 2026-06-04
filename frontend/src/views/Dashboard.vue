<script setup>
import { onMounted, ref } from 'vue'
import { http } from '../api/http'

const summary = ref({})
const trend = ref([])

async function load() {
  summary.value = await http.get('/api/dashboard/summary')
  trend.value = await http.get('/api/dashboard/trend')
}
onMounted(load)
</script>

<template>
  <div class="dashboard">
    <div class="cards">
      <el-card><div class="label">今日上传</div><strong>{{ summary.todayUploads || 0 }}</strong></el-card>
      <el-card><div class="label">总文件数</div><strong>{{ summary.totalFiles || 0 }}</strong></el-card>
      <el-card><div class="label">存储占用</div><strong>{{ Math.round((summary.storageBytes || 0) / 1024) }} KB</strong></el-card>
      <el-card><div class="label">今日导出</div><strong>{{ summary.todayExports || 0 }}</strong></el-card>
    </div>
    <section class="panel">
      <h3>近7天趋势</h3>
      <el-table :data="trend" height="260">
        <el-table-column prop="STAT_DATE" label="日期" />
        <el-table-column prop="UPLOAD_COUNT" label="上传" />
        <el-table-column prop="EXPORT_COUNT" label="导出" />
        <el-table-column prop="STORAGE_BYTES" label="存储字节" />
      </el-table>
    </section>
    <section class="panel">
      <h3>存储容量</h3>
      <p class="muted">{{ summary.storage }}</p>
      <el-alert title="云服务器部署时请挂载 /data/filemanager/files 并确保容器可读写。" type="info" show-icon />
    </section>
  </div>
</template>

<style scoped>
.dashboard { display: grid; gap: 16px; }
.cards { display: grid; grid-template-columns: repeat(4, minmax(150px, 1fr)); gap: 14px; }
.label { color: #6b7280; margin-bottom: 8px; }
strong { font-size: 28px; }
@media (max-width: 900px) { .cards { grid-template-columns: repeat(2, 1fr); } }
</style>
