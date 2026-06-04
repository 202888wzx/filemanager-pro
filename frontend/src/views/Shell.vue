<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { http } from '../api/http'
import AiDrawer from '../components/AiDrawer.vue'

const route = useRoute()
const router = useRouter()
const aiOpen = ref(false)
const user = computed(() => JSON.parse(localStorage.getItem('user') || '{}'))
const title = computed(() => route.meta.title || 'FileManager Pro')
const tasks = ref([])
let timer

const menus = [
  ['/dashboard', 'DataBoard', '仪表盘'],
  ['/files', 'FolderOpened', '文件管理'],
  ['/trash', 'Delete', '回收站'],
  ['/tasks', 'UploadFilled', '导入导出'],
  ['/jobs', 'Timer', '定时任务'],
  ['/logs', 'Document', '操作日志'],
  ['/permissions', 'User', '权限管理'],
  ['/storage', 'Coin', '存储配置'],
  ['/profile', 'Avatar', '个人中心'],
  ['/help', 'QuestionFilled', '帮助文档'],
  ['/about', 'InfoFilled', '关于'],
  ['/ai-config', 'Setting', 'AI配置']
]

function logout() {
  localStorage.clear()
  router.push('/login')
}

async function pollAi() {
  try { tasks.value = await http.get('/api/ai/tasks') } catch {}
}

onMounted(() => {
  pollAi()
  timer = setInterval(pollAi, 8000)
})
onUnmounted(() => clearInterval(timer))
</script>

<template>
  <el-container class="shell">
    <el-aside width="232px" class="side">
      <div class="brand">FileManager Pro</div>
      <el-menu router :default-active="$route.path">
        <el-menu-item v-for="m in menus" :key="m[0]" :index="m[0]">
          <el-icon><component :is="m[1]" /></el-icon><span>{{ m[2] }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="top">
        <strong>{{ title }}</strong>
        <div class="top-actions">
          <el-tag type="info">{{ user.DISPLAY_NAME || user.display_name || user.USERNAME || '用户' }}</el-tag>
          <el-button :icon="'ChatDotRound'" circle @click="aiOpen = true" />
          <el-button @click="logout">退出</el-button>
        </div>
      </el-header>
      <el-main><router-view /></el-main>
    </el-container>
    <el-button class="ai-float" type="primary" :icon="'ChatDotRound'" circle @click="aiOpen = true" />
    <AiDrawer v-model="aiOpen" :tasks="tasks" />
  </el-container>
</template>

<style scoped>
.shell { min-height: 100vh; }
.side {
  background: #fff;
  border-right: 1px solid #e5e7eb;
}
.brand {
  height: 60px;
  display: flex;
  align-items: center;
  padding: 0 18px;
  font-weight: 700;
}
.top {
  background: #fff;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.top-actions { display: flex; align-items: center; gap: 10px; }
.ai-float { position: fixed; right: 24px; bottom: 24px; z-index: 10; }
</style>
