<template>
  <el-card class="registration-page">
    <template #header>
      <div class="page-head">
        <span>双创申报（比赛申报）</span>
        <el-button type="primary" @click="showApply=true">申请</el-button>
      </div>
    </template>

    <el-table :data="rows" border stripe height="520" v-loading="loading">
      <el-table-column type="index" label="序号" width="70" />
      <el-table-column prop="category" label="组织方式" width="140" />
      <el-table-column prop="title" label="项目名称" min-width="220" />
      <el-table-column prop="occurDate" label="获得项目时间" width="150" />
      <el-table-column prop="semester" label="学年学期" width="140" />
      <el-table-column prop="awardLevel" label="认定学分" width="100" />
      <el-table-column label="审核状态" width="120">
        <template #default="scope">
          <el-tag :type="tagType(scope.row.status)">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="latestReviewComment" label="备注" min-width="180" />

      <template #empty>
        <div class="empty-wrap">
          <el-empty description="暂无申报记录" />
        </div>
      </template>
    </el-table>

    <div class="pager">
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.pageSize"
        layout="total, prev, pager, next"
        :total="total"
        @current-change="loadData"
      />
    </div>

    <el-dialog v-model="showApply" title="学科竞赛成果申报" width="640px">
      <el-form :model="applyForm" label-width="108px">
        <el-form-item label="成果标题"><el-input v-model="applyForm.title" /></el-form-item>
        <el-form-item label="发生时间"><el-date-picker v-model="applyForm.occurDate" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item>
        <el-form-item label="指导教师ID"><el-input-number v-model="applyForm.teacherUserId" :min="1" style="width:100%" /></el-form-item>
        <el-form-item label="团队人数"><el-input-number v-model="applyForm.teamMemberCount" :min="1" style="width:100%" /></el-form-item>
        <el-form-item label="竞赛名称"><el-input v-model="applyForm.competitionName" /></el-form-item>
        <el-form-item label="获奖级别"><el-select v-model="applyForm.awardLevel" style="width:100%"><el-option label="国家级" value="NATIONAL" /><el-option label="区级" value="REGIONAL" /><el-option label="院级以上" value="COLLEGE" /><el-option label="未获奖" value="NO_AWARD" /></el-select></el-form-item>
        <el-form-item label="获奖等级"><el-select v-model="applyForm.awardGrade" style="width:100%"><el-option label="一等奖" value="FIRST" /><el-option label="二等奖" value="SECOND" /><el-option label="三等奖" value="THIRD" /><el-option label="优秀奖" value="EXCELLENT" /><el-option label="未获奖" value="NO_AWARD" /></el-select></el-form-item>
        <el-form-item label="学年学期"><el-input v-model="applyForm.semester" placeholder="例如 2025-2026-2" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="applyForm.remark" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showApply=false">取消</el-button>
        <el-button type="primary" @click="submitApply">提交</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { createCompetitionAchievement, getMyAchievements } from '../../api/student'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const showApply = ref(false)
const query = reactive({ page: 1, pageSize: 10 })
const applyForm = reactive({
  title: '', occurDate: '', teacherUserId: 2, teamMemberCount: 1, teamMembers: [], clubName: '', fromTeacherResearch: false,
  proofFileUrls: [], competitionName: '', awardLevel: 'NATIONAL', awardGrade: 'SECOND', semester: '', credit: null, remark: ''
})

function tagType(status) { if (status === 'APPROVED') return 'success'; if (status === 'REJECTED') return 'danger'; return 'warning' }
function textCategory(category) { return category === 'DISCIPLINE_COMPETITION' ? '学科竞赛' : (category || '-') }

async function loadData() {
  loading.value = true
  try {
    const res = await getMyAchievements(query)
    const records = res?.data?.records || []
    rows.value = records.map(r => ({ ...r, category: textCategory(r.category) }))
    total.value = res?.data?.total || 0
  } finally { loading.value = false }
}

async function submitApply() {
  if (!applyForm.title || !applyForm.occurDate || !applyForm.competitionName) return ElMessage.warning('请完整填写必填项')
  await createCompetitionAchievement({ ...applyForm })
  ElMessage.success('提交成功')
  showApply.value = false
  applyForm.title = ''; applyForm.occurDate = ''; applyForm.competitionName = ''; applyForm.semester = ''; applyForm.remark = ''
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.registration-page { min-height: 680px; }
.page-head { display: flex; align-items: center; justify-content: space-between; font-weight: 600; }
.empty-wrap { padding: 28px 0; }
.pager { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
