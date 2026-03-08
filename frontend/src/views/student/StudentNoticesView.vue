<template>
  <el-card class="notices-page card-red">
    <template #header>
      <div class="page-head">
        <span>通知公告</span>
        <div class="filters">
          <el-input v-model="keyword" placeholder="搜索标题/内容" clearable style="width:220px" />
          <el-select v-model="type" style="width:140px">
            <el-option label="全部" value="ALL" />
            <el-option label="系统通知" value="SYSTEM" />
            <el-option label="活动通知" value="ACTIVITY" />
            <el-option label="审核通知" value="REVIEW" />
          </el-select>
        </div>
      </div>
    </template>

    <div v-if="filtered.length > 0" class="notice-list">
      <el-card v-for="item in filtered" :key="item.id" class="notice-item" shadow="never">
        <div class="top-row">
          <div class="title">{{ item.title }}</div>
          <el-tag size="small" :type="tagType(item.type)">{{ textType(item.type) }}</el-tag>
        </div>
        <div class="time">{{ item.time }}</div>
        <div class="content">{{ item.content }}</div>
      </el-card>
    </div>

    <el-empty v-else description="暂无通知" />
  </el-card>
</template>

<script setup>
import { computed, ref } from 'vue'

const keyword = ref('')
const type = ref('ALL')

const notices = ref([
  { id: 1, type: 'SYSTEM', title: '系统升级通知', time: '2026-03-06 10:00', content: '本周末将进行系统升级维护，请提前保存数据。' },
  { id: 2, type: 'ACTIVITY', title: '双创竞赛报名开启', time: '2026-03-05 09:30', content: '2026年度创新创业竞赛已开启报名，请及时提交申请。' },
  { id: 3, type: 'REVIEW', title: '成果审核结果更新', time: '2026-03-04 14:20', content: '你提交的学科竞赛成果已完成初审，请在我的报名中查看详情。' }
])

const filtered = computed(() => {
  const k = keyword.value.trim()
  return notices.value.filter(n => {
    const okType = type.value === 'ALL' || n.type === type.value
    const okKeyword = !k || n.title.includes(k) || n.content.includes(k)
    return okType && okKeyword
  })
})

function tagType(t) { if (t === 'SYSTEM') return 'info'; if (t === 'ACTIVITY') return 'success'; return 'warning' }
function textType(t) { if (t === 'SYSTEM') return '系统通知'; if (t === 'ACTIVITY') return '活动通知'; return '审核通知' }
</script>

<style scoped>
.page-head { display: flex; align-items: center; justify-content: space-between; font-weight: 700; color: #6f0c11; }
.filters { display: flex; gap: 10px; }
.notice-list { display: flex; flex-direction: column; gap: 12px; }
.notice-item { border: 1px solid #ecd5d7; }
.top-row { display: flex; justify-content: space-between; align-items: center; }
.title { font-size: 16px; color: #8b0f15; font-weight: 700; }
.time { margin-top: 4px; color: #888; font-size: 12px; }
.content { margin-top: 8px; color: #444; line-height: 1.7; }
.card-red { border: 1px solid #ecd5d7; }
.card-red :deep(.el-card__header) { background: #fcf4f4; }
</style>
