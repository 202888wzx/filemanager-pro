<script setup>
import { ref } from 'vue'
import { http } from '../api/http'

defineProps({ modelValue: Boolean, tasks: { type: Array, default: () => [] } })
const emit = defineEmits(['update:modelValue'])
const question = ref('')
const messages = ref([{ role: 'assistant', text: '可以询问文件、导入导出或统计相关问题。' }])

async function ask() {
  if (!question.value.trim()) return
  const text = question.value
  messages.value.push({ role: 'user', text })
  question.value = ''
  const res = await http.post('/api/ai/ask', { question: text })
  messages.value.push({ role: 'assistant', text: res.answer, files: res.files || [] })
}
</script>

<template>
  <el-drawer :model-value="modelValue" title="AI助手" size="420px" @update:model-value="emit('update:modelValue', $event)">
    <div class="messages">
      <div v-for="(m, i) in messages" :key="i" :class="['message', m.role]">
        <div>{{ m.text }}</div>
        <el-tag v-for="f in m.files" :key="f.ID" class="file-tag">{{ f.ORIGINAL_NAME || f.original_name }}</el-tag>
      </div>
    </div>
    <div class="ask">
      <el-input v-model="question" placeholder="例如：找出上周上传的Excel文件" @keyup.enter="ask" />
      <el-button type="primary" @click="ask">发送</el-button>
    </div>
    <el-divider />
    <h4>AI任务状态</h4>
    <el-empty v-if="!tasks.length" description="暂无任务" />
    <el-timeline v-else>
      <el-timeline-item v-for="task in tasks" :key="task.ID" :timestamp="task.UPDATED_AT || task.updated_at">
        {{ task.TYPE || task.type }} · {{ task.STATUS || task.status }}
      </el-timeline-item>
    </el-timeline>
  </el-drawer>
</template>

<style scoped>
.messages { display: grid; gap: 10px; margin-bottom: 14px; }
.message { padding: 10px 12px; border-radius: 8px; background: #f3f4f6; }
.message.user { background: #e0f2fe; }
.ask { display: grid; grid-template-columns: 1fr auto; gap: 8px; }
.file-tag { margin: 8px 6px 0 0; }
</style>
