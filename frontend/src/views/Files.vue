<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { downloadUrl, http } from '../api/http'

const files = ref([])
const folders = ref([])
const keyword = ref('')
const view = ref('table')

async function load() {
  files.value = await http.get('/api/files', { params: { keyword: keyword.value, deleted: false } })
  folders.value = await http.get('/api/folders')
}

async function upload(options) {
  const form = new FormData()
  form.append('file', options.file)
  await http.post('/api/files/upload', form)
  ElMessage.success('上传成功')
  load()
}

async function rename(row) {
  const { value } = await ElMessageBox.prompt('请输入新文件名', '重命名', { inputValue: row.ORIGINAL_NAME })
  await http.put(`/api/files/${row.ID}/rename`, { name: value })
  load()
}

async function remove(row) {
  await http.delete(`/api/files/${row.ID}`)
  load()
}

async function ai(row) {
  try {
    await http.post(`/api/ai/files/${row.ID}/description`)
    ElMessage.success('AI任务已创建')
  } catch {}
}

async function suggest(row) {
  const data = await http.get(`/api/ai/files/${row.ID}/suggest`)
  ElMessageBox.alert(`${data.suggestedFolder}：${data.reason}`, '智能分类建议')
}

async function share(row) {
  const data = await http.post(`/api/share/files/${row.ID}`, { hours: 24, maxVisits: 10 })
  ElMessageBox.alert(`分享码：${data.SHARE_CODE || data.share_code}`, '分享已创建')
}

onMounted(load)
</script>

<template>
  <section class="panel">
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索文件名" style="width: 240px" clearable @keyup.enter="load" />
      <el-button type="primary" @click="load">搜索</el-button>
      <el-upload :http-request="upload" :show-file-list="false">
        <el-button>上传文件</el-button>
      </el-upload>
      <el-segmented v-model="view" :options="['table', 'card']" />
    </div>
    <div class="layout">
      <aside>
        <h4>文件夹</h4>
        <el-tree :data="folders" node-key="ID" :props="{ label: 'NAME' }" default-expand-all />
      </aside>
      <main>
        <el-table v-if="view === 'table'" :data="files" height="560">
          <el-table-column prop="ORIGINAL_NAME" label="文件名" min-width="220" />
          <el-table-column prop="FILE_EXT" label="类型" width="90" />
          <el-table-column prop="SIZE_BYTES" label="大小" width="120" />
          <el-table-column prop="AI_PROCESSED" label="AI" width="80" />
          <el-table-column label="操作" width="430">
            <template #default="{ row }">
              <el-button size="small" tag="a" :href="downloadUrl(`/api/files/${row.ID}/download`)" target="_blank">下载</el-button>
              <el-button size="small" @click="rename(row)">重命名</el-button>
              <el-button size="small" @click="suggest(row)">分类建议</el-button>
              <el-button size="small" @click="ai(row)">AI描述</el-button>
              <el-button size="small" @click="share(row)">分享</el-button>
              <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div v-else class="file-grid">
          <el-card v-for="file in files" :key="file.ID">
            <h4>{{ file.ORIGINAL_NAME }}</h4>
            <p class="muted">{{ file.FILE_EXT }} · {{ file.SIZE_BYTES }} bytes</p>
            <el-button-group>
              <el-button size="small" @click="suggest(file)">分类</el-button>
              <el-button size="small" @click="ai(file)">AI</el-button>
              <el-button size="small" type="danger" @click="remove(file)">删除</el-button>
            </el-button-group>
          </el-card>
        </div>
      </main>
    </div>
  </section>
</template>

<style scoped>
.layout { display: grid; grid-template-columns: 220px 1fr; gap: 16px; }
aside { border-right: 1px solid #e5e7eb; padding-right: 12px; }
.file-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 12px; }
</style>
