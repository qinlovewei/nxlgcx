<template>
  <el-container class="main-layout">
    <el-aside width="220px" class="left-menu">
      <div class="logo">双创管理系统</div>
      <el-menu :default-active="$route.path" router class="menu-red">
        <template v-for="m in menus" :key="m.path">
          <el-sub-menu v-if="m.children && m.children.length" :index="m.path || m.name">
            <template #title>{{ m.name }}</template>
            <el-menu-item v-for="c in m.children" :key="c.path" :index="c.path">{{ c.name }}</el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else :index="m.path">
            <span>{{ m.name }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="top-bar">
        <div class="welcome">欢迎，{{ user.realName || user.username || '用户' }}</div>
        <el-button link type="danger" @click="logout">退出登录</el-button>
      </el-header>
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { menus as getMenus } from '../api/auth'
import { clearAuth, getLoginRole, getUserInfo } from '../store/auth'

const router = useRouter()
const menus = ref([])
const user = ref(getUserInfo())

onMounted(async () => {
  try {
    const res = await getMenus()
    menus.value = res.data || []
  } catch {
    menus.value = []
  }
})

function logout() {
  clearAuth()
  router.replace('/login')
}

function roleHome(role) {
  if (role === 'STUDENT') return '/student/dashboard'
  if (role === 'TEACHER') return '/teacher/dashboard'
  if (role === 'ADMIN') return '/admin/dashboard'
  return '/login'
}

if (!user.value || !user.value.username) {
  router.replace(roleHome(getLoginRole()))
}
</script>

<style scoped>
.main-layout {
  min-height: 100vh;
  background: #f7f3f3;
}

.left-menu {
  background: #fff;
  border-right: 1px solid #e8cfd1;
}

.logo {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  color: #8b0f15;
  border-bottom: 1px solid #f0dfe1;
}

.menu-red :deep(.el-menu-item.is-active) {
  color: #8b0f15;
  background: #f8e9ea;
  border-right: 3px solid #8b0f15;
}

.menu-red :deep(.el-menu-item:hover),
.menu-red :deep(.el-sub-menu__title:hover) {
  background: #fcf2f3;
}

.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #e8cfd1;
  background: #fff;
}

.welcome {
  color: #6f0c11;
  font-weight: 600;
}

.main-content {
  padding: 16px;
}
</style>
