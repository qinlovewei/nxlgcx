<template>
  <div class="student-dashboard">
    <el-row :gutter="16">
      <el-col :span="8">
        <el-card class="info-card card-red" shadow="hover">
          <template #header>学生信息</template>
          <div class="line"><span>姓名：</span>{{ user.realName || '-' }}</div>
          <div class="line"><span>账号：</span>{{ user.username || '-' }}</div>
          <div class="line"><span>角色：</span>{{ (user.roles || []).join(', ') || '-' }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card card-red clickable" shadow="hover" @click="goRegistrations">
          <div class="num">{{ stats.activityTotal }}</div>
          <div class="label">我的比赛</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card card-red clickable" shadow="hover" @click="goProjects">
          <div class="num">{{ stats.projectTotal }}</div>
          <div class="label">我的项目</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="mt16">
      <el-col :span="12">
        <el-card class="card-red" shadow="hover">
          <template #header>我的报名概览</template>
          <div class="line">总报名数：{{ stats.registrationTotal }}</div>
          <div class="line">待审核：{{ stats.pendingTotal }}</div>
          <div class="line">已通过：{{ stats.approvedTotal }}</div>
          <div class="line">已驳回：{{ stats.rejectedTotal }}</div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="card-red" shadow="hover">
          <template #header>通知公告</template>
          <ul class="notice-list">
            <li>1. 请在截止日前完成活动报名与成果申报。</li>
            <li>2. 审核结果可在“我的报名”中查看。</li>
            <li>3. 如有问题请联系学院双创管理员。</li>
          </ul>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { getActivities, getMyInfo, getProjects, getRegistrations } from '../../api/student'

const router = useRouter()

const user = reactive({ realName: '', username: '', roles: [] })
const stats = reactive({
  activityTotal: 0,
  registrationTotal: 0,
  projectTotal: 0,
  pendingTotal: 0,
  approvedTotal: 0,
  rejectedTotal: 0
})

onMounted(async () => {
  const [meRes, actRes, regRes, projRes] = await Promise.all([
    getMyInfo(),
    getActivities({ page: 1, pageSize: 1 }),
    getRegistrations({ page: 1, pageSize: 200 }),
    getProjects({ page: 1, pageSize: 1 })
  ])

  Object.assign(user, meRes.data || {})
  stats.activityTotal = actRes?.data?.total || 0
  stats.projectTotal = projRes?.data?.total || 0
  stats.registrationTotal = regRes?.data?.total || 0

  const records = regRes?.data?.records || []
  stats.pendingTotal = records.filter(r => r.reviewStatus === 'PENDING').length
  stats.approvedTotal = records.filter(r => r.reviewStatus === 'APPROVED').length
  stats.rejectedTotal = records.filter(r => r.reviewStatus === 'REJECTED').length
})

function goRegistrations() {
  router.push('/student/registrations')
}

function goProjects() {
  router.push('/student/projects')
}
</script>

<style scoped>
.mt16 { margin-top: 16px; }
.line { margin-bottom: 8px; color: #5a5a5a; }
.line span { color: #8f8f8f; }
.stat-card { text-align: center; }
.num { font-size: 32px; color: #8b0f15; font-weight: 700; }
.label { color: #666; margin-top: 6px; }
.notice-list { margin: 0; padding-left: 18px; color: #555; line-height: 1.9; }

.card-red {
  border: 1px solid #ecd5d7;
}

.card-red :deep(.el-card__header) {
  color: #6f0c11;
  font-weight: 700;
  background: #fcf4f4;
}
</style>
