import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Shell from '../views/Shell.vue'
import Dashboard from '../views/Dashboard.vue'
import Files from '../views/Files.vue'
import SimplePage from '../views/SimplePage.vue'

const child = (path, name, title, api) => ({
  path,
  name,
  component: SimplePage,
  meta: { title, api }
})

const routes = [
  { path: '/login', component: Login },
  {
    path: '/',
    component: Shell,
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', component: Dashboard, meta: { title: '仪表盘' } },
      { path: 'files', component: Files, meta: { title: '文件管理' } },
      child('trash', 'trash', '回收站', '/api/files?deleted=true'),
      child('tasks', 'tasks', '导入导出任务', '/api/import-export/tasks'),
      child('jobs', 'jobs', '定时任务记录', '/api/jobs'),
      child('logs', 'logs', '操作日志', '/api/logs'),
      child('permissions', 'permissions', '权限管理', '/api/admin/users'),
      child('storage', 'storage', '存储配置', '/api/admin/storage'),
      child('profile', 'profile', '个人中心', '/api/profile/shares'),
      child('help', 'help', '帮助文档', null),
      child('about', 'about', '关于', null),
      child('ai-assistant', 'aiAssistant', 'AI助手', '/api/ai/tasks'),
      child('ai-config', 'aiConfig', 'AI配置', '/api/ai/config')
    ]
  }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to) => {
  if (to.path !== '/login' && !localStorage.getItem('token')) return '/login'
})

export default router
