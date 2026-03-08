<template>
  <el-card class="my-projects-page card-red">
    <template #header>
      <div class="page-head">我的项目</div>
    </template>

    <el-table :data="rows" border stripe v-loading="loading" height="560">
      <el-table-column type="index" label="序号" width="70" />
      <el-table-column prop="projectName" label="项目名称" min-width="220" />
      <el-table-column prop="projectType" label="项目类型" width="180" />
      <el-table-column prop="teacherName" label="指导老师" width="120" />
      <el-table-column prop="projectLevel" label="立项级别" width="120" />
      <el-table-column prop="projectProgressStatus" label="项目状态" width="120" />
      <el-table-column prop="startMonth" label="立项时间" width="120" />
      <el-table-column prop="endMonth" label="结束时间" width="120" />
      <el-table-column label="权限" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.editable ? 'success' : 'info'">{{ scope.row.editable ? '可编辑' : '仅查看' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="scope">
          <el-button link type="primary" @click="openView(scope.row)">查看</el-button>
          <el-button link type="danger" :disabled="!scope.row.editable" @click="openEdit(scope.row)">编辑</el-button>
        </template>
      </el-table-column>

      <template #empty>
        <el-empty description="暂无项目记录" />
      </template>
    </el-table>

    <div class="pager">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.pageSize" layout="total, prev, pager, next" :total="total" @current-change="loadData" />
    </div>

    <el-dialog v-model="showDetail" title="项目详情" width="680px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="项目名称">{{ current.projectName }}</el-descriptions-item>
        <el-descriptions-item label="项目类型">{{ current.projectType }}</el-descriptions-item>
        <el-descriptions-item label="指导老师">{{ current.teacherName }}</el-descriptions-item>
        <el-descriptions-item label="指导教师ID">{{ current.teacherUserId }}</el-descriptions-item>
        <el-descriptions-item label="学院">{{ current.college }}</el-descriptions-item>
        <el-descriptions-item label="专业">{{ current.major }}</el-descriptions-item>
        <el-descriptions-item label="立项级别">{{ current.projectLevel }}</el-descriptions-item>
        <el-descriptions-item label="项目状态">{{ current.projectProgressStatus }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog v-model="showEdit" title="编辑项目" width="780px">
      <el-form :model="editForm" label-width="120px">
        <el-form-item label="项目名称"><el-input v-model="editForm.projectName" /></el-form-item>
        <el-form-item label="项目类型"><el-input v-model="editForm.projectType" /></el-form-item>
        <el-form-item label="指导教师ID"><el-input-number v-model="editForm.teacherUserId" :min="1" style="width:100%" /></el-form-item>
        <el-form-item label="学院"><el-input v-model="editForm.college" /></el-form-item>
        <el-form-item label="专业"><el-input v-model="editForm.major" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="editForm.hostName" /></el-form-item>
        <el-form-item label="学号"><el-input v-model="editForm.hostStudentNo" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="editForm.hostPhone" /></el-form-item>
        <el-form-item label="立项级别"><el-input v-model="editForm.projectLevel" /></el-form-item>
        <el-form-item label="项目状态"><el-input v-model="editForm.projectProgressStatus" /></el-form-item>
        <el-form-item label="立项时间"><el-input v-model="editForm.startMonth" placeholder="yyyy-MM" /></el-form-item>
        <el-form-item label="结束时间"><el-input v-model="editForm.endMonth" placeholder="yyyy-MM" /></el-form-item>
        <el-form-item label="项目简介"><el-input v-model="editForm.summary" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEdit=false">取消</el-button>
        <el-button type="primary" @click="submitEdit">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getProjects, updateProject } from '../../api/student'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ page: 1, pageSize: 10 })
const showDetail = ref(false)
const showEdit = ref(false)
const current = reactive({})
const editId = ref(null)
const editForm = reactive({ projectName: '', projectType: '', teacherUserId: null, college: '', major: '', hostName: '', hostStudentNo: '', hostPhone: '', projectLevel: '', projectProgressStatus: '', startMonth: '', endMonth: '', members: [], summary: '' })

async function loadData() {
  loading.value = true
  try { const res = await getProjects(query); rows.value = res?.data?.records || []; total.value = res?.data?.total || 0 } finally { loading.value = false }
}
function openView(row) { Object.assign(current, row); showDetail.value = true }
function openEdit(row) {
  if (!row.editable) return ElMessage.warning('仅主持人、指导老师或管理员可编辑')
  editId.value = row.id
  Object.assign(editForm, {
    projectName: row.projectName || '', projectType: row.projectType || '', teacherUserId: row.teacherUserId || null,
    college: row.college || '', major: row.major || '', hostName: row.hostName || '', hostStudentNo: row.hostStudentNo || '', hostPhone: row.hostPhone || '',
    projectLevel: row.projectLevel || '', projectProgressStatus: row.projectProgressStatus || '', startMonth: row.startMonth || '', endMonth: row.endMonth || '',
    members: row.members || [], summary: row.summary || ''
  })
  showEdit.value = true
}
async function submitEdit() { if (!editId.value) return; await updateProject(editId.value, { ...editForm }); ElMessage.success('更新成功'); showEdit.value = false; loadData() }

onMounted(loadData)
</script>

<style scoped>
.page-head { font-weight: 700; color: #6f0c11; }
.card-red { border: 1px solid #ecd5d7; }
.card-red :deep(.el-card__header) { background: #fcf4f4; }
.pager { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
