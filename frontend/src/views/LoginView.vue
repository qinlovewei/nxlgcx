<template>
  <div class="login-page">
    <el-card class="login-card">
      <template #header>
        <div class="title">双创管理系统登录</div>
      </template>
      <el-form :model="form" label-width="72px" @keyup.enter="doLogin">
        <el-form-item label="账号">
          <el-input v-model="form.username" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" style="width:100%">
            <el-option label="学生" value="STUDENT" />
            <el-option label="教师" value="TEACHER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" style="width:100%" @click="doLogin">登录</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { login } from '../api/auth'
import { setAuth } from '../store/auth'

const router = useRouter()
const form = reactive({ username: '', password: '', role: 'STUDENT' })

function home(role) {
  if (role === 'STUDENT') return '/student/dashboard'
  if (role === 'TEACHER') return '/teacher/dashboard'
  if (role === 'ADMIN') return '/admin/dashboard'
  return '/login'
}

async function doLogin() {
  if (!form.username || !form.password || !form.role) {
    return ElMessage.warning('请填写完整登录信息')
  }
  const res = await login(form)
  const data = res?.data || {}
  setAuth(data.token, data.userInfo, form.role)
  ElMessage.success('登录成功')
  router.replace(home(form.role))
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f7f3f3;
}
.login-card {
  width: 420px;
  border: 1px solid #ecd5d7;
}
.title {
  color: #8b0f15;
  font-weight: 700;
  text-align: center;
}
</style>
