<template>
  <el-card class="project-apply-page card-red">
    <template #header>
      <div class="page-head">
        <span>项目申报</span>
        <el-button type="primary" @click="showCreate = true">新建项目</el-button>
      </div>
    </template>

    <el-table :data="rows" border stripe v-loading="loading" height="560">
      <el-table-column type="index" label="序号" width="70" />
      <el-table-column prop="projectName" label="项目名称" min-width="220" />
      <el-table-column prop="projectType" label="项目类型" width="220" />
      <el-table-column prop="teacherName" label="指导老师" width="140" />
      <el-table-column prop="teacherUserId" label="指导教师ID" width="120" />
      <el-table-column prop="college" label="学院" width="160" />
      <el-table-column prop="major" label="专业" width="180" />
      <el-table-column prop="projectLevel" label="立项级别" width="120" />
      <el-table-column prop="projectProgressStatus" label="项目状态" width="120" />
      <el-table-column prop="startMonth" label="立项时间" width="120" />
      <el-table-column prop="endMonth" label="结束时间" width="120" />
      <el-table-column prop="currentStage" label="当前阶段" width="120" />
      <el-table-column label="状态" width="110">
        <template #default="scope">
          <el-tag :type="statusTag(scope.row.status)">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>

      <template #empty>
        <el-empty description="暂无项目记录" />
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

    <el-dialog v-model="showCreate" title="新建项目" width="860px">
      <el-form :model="form" label-width="120px" :rules="rules" ref="formRef" require-asterisk-position="left">
        <el-divider>基本信息</el-divider>

        <el-form-item label="项目名称" prop="projectName" required><el-input v-model="form.projectName" /></el-form-item>

        <el-form-item label="项目类型" prop="projectType" required>
          <el-select v-model="form.projectType" style="width:100%" placeholder="请选择项目类型">
            <el-option label="大学生创新创业项目" value="大学生创新创业项目" />
            <el-option label="国际大学生创新创业（原互联网+）" value="国际大学生创新创业（原互联网+）" />
            <el-option label="挑战杯" value="挑战杯" />
            <el-option label="教师指导项目" value="教师指导项目" />
            <el-option label="日常项目" value="日常项目" />
          </el-select>
        </el-form-item>

        <el-form-item label="指导老师" prop="teacherUserId" required>
          <el-select v-model="form.teacherUserId" filterable remote reserve-keyword placeholder="输入教师姓名/学院/工号检索" :remote-method="queryTeachers" :loading="teacherLoading" style="width:100%">
            <el-option v-for="t in teacherOptions" :key="t.teacherUserId" :label="`${t.teacherName}-${t.college || '未填写学院'}-${t.teacherNo}`" :value="t.teacherUserId" />
          </el-select>
        </el-form-item>

        <el-form-item label="学院" prop="college" required><el-select v-model="form.college" style="width:100%" @change="onCollegeChange"><el-option v-for="c in collegeOptions" :key="c.name" :label="c.name" :value="c.name" /></el-select></el-form-item>
        <el-form-item label="专业" prop="major" required><el-select v-model="form.major" style="width:100%" :disabled="!form.college" placeholder="请先选择学院再选专业"><el-option v-for="m in majorOptions" :key="m" :label="m" :value="m" /></el-select></el-form-item>
        <el-form-item label="立项级别" prop="projectLevel" required><el-select v-model="form.projectLevel" style="width:100%"><el-option label="国家级" value="国家级" /><el-option label="省级" value="省级" /><el-option label="校级" value="校级" /></el-select></el-form-item>
        <el-form-item label="项目状态" prop="projectProgressStatus" required><el-select v-model="form.projectProgressStatus" style="width:100%"><el-option label="进行中" value="进行中" /><el-option label="已结项" value="已结项" /></el-select></el-form-item>
        <el-form-item label="立项时间" prop="startMonth" required><el-date-picker v-model="form.startMonth" type="month" value-format="YYYY-MM" style="width:100%" /></el-form-item>
        <el-form-item label="结束时间" prop="endMonth"><el-date-picker v-model="form.endMonth" type="month" value-format="YYYY-MM" style="width:100%" /></el-form-item>
        <el-form-item label="项目简介" prop="summary"><el-input v-model="form.summary" type="textarea" :rows="4" maxlength="500" show-word-limit /></el-form-item>

        <el-divider>主持人信息</el-divider>
        <el-form-item label="姓名" prop="hostName" required><el-input v-model="form.hostName" /></el-form-item>
        <el-form-item label="学号" prop="hostStudentNo" required><el-input v-model="form.hostStudentNo" /></el-form-item>
        <el-form-item label="手机号" prop="hostPhone" required><el-input v-model="form.hostPhone" /></el-form-item>

        <el-divider>成员信息</el-divider>
        <div v-for="(member, idx) in form.members" :key="idx" class="member-row multi">
          <el-input v-model="form.members[idx].name" placeholder="成员姓名" />
          <el-input v-model="form.members[idx].studentNo" placeholder="成员学号" />
          <el-input v-model="form.members[idx].phone" placeholder="成员手机号" />
          <el-button type="danger" link @click="removeMember(idx)">删除</el-button>
        </div>
        <el-button link type="primary" @click="addMember">+ 添加成员</el-button>
      </el-form>
      <template #footer>
        <el-button @click="showCreate = false">取消</el-button>
        <el-button type="primary" @click="submit">提交</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { createProject, getProjects, getProjectTeachers } from '../../api/student'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const showCreate = ref(false)
const teacherLoading = ref(false)
const teacherOptions = ref([])
const formRef = ref()
const query = reactive({ page: 1, pageSize: 10 })
const form = reactive({ projectName: '', projectType: '', teacherUserId: null, college: '', major: '', hostName: '', hostStudentNo: '', hostPhone: '', projectLevel: '', projectProgressStatus: '', startMonth: '', endMonth: '', members: [], summary: '' })

const rules = {
  projectName: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  projectType: [{ required: true, message: '请选择项目类型', trigger: 'change' }],
  teacherUserId: [{ required: true, message: '请选择指导老师（可按姓名/学院/工号搜索）', trigger: 'change' }],
  college: [{ required: true, message: '请选择学院', trigger: 'change' }],
  major: [{ required: true, message: '请先选择学院后再选择专业', trigger: 'change' }],
  hostName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  hostStudentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  hostPhone: [{ required: true, message: '请输入手机号', trigger: 'blur' }, { pattern: /^1\d{10}$/, message: '手机号格式不正确（11位）', trigger: 'blur' }],
  projectLevel: [{ required: true, message: '请选择立项级别', trigger: 'change' }],
  projectProgressStatus: [{ required: true, message: '请选择项目状态', trigger: 'change' }],
  startMonth: [{ required: true, message: '请选择立项时间（yyyy-MM）', trigger: 'change' }]
}

function emptyMember() { return { name: '', studentNo: '', phone: '' } }
const collegeOptions = [
  { name: '理学与化学工程学院', majors: ['应用化学', '制药工程', '资源循环科学与工程', '能源化学工程', '材料化学', '应用化工技术'] },
  { name: '机械工程学院', majors: ['机械工程', '能源与动力工程', '汽车服务工程', '工业设计', '交通运输', '材料成型及控制工程', '智能制造工程', '机电一体化技术', '汽车制造与试验技术'] },
  { name: '电气信息工程学院', majors: ['物联网工程', '电气工程及其自动化（智能电气）', '电气工程及其自动化', '自动化', '电子信息工程', '机器人工程', '电力系统自动化技术'] },
  { name: '经济管理学院', majors: ['会计学', '财务管理', '审计学', '电子商务', '市场营销', '国际经济与贸易', '金融学', '经济与金融', '社会工作', '大数据与会计', '社区管理与服务'] },
  { name: '建筑与环境学院', majors: ['安全工程', '给排水科学与工程', '工程管理', '环境工程', '土木工程', '智能建设', '建筑工程技术'] },
  { name: '文学与艺术学院', majors: ['环境设计', '音乐学', '汉语言文学', '学前教育'] },
  { name: '民航现代产业学院', majors: ['航空服务艺术与管理', '交通运输'] },
  { name: '外国语学院', majors: ['日语', '英语', '应用英语', '空中乘务'] },
  { name: '计算机科学与工程学院', majors: ['数字媒体技术', '数据科学与大数据技术', '网络工程', '软件工程', '计算机科学与技术', '应用技术'] },
  { name: '体育系', majors: ['体育教育'] }
]
const majorOptions = computed(() => (collegeOptions.find(i => i.name === form.college)?.majors || []))

function onCollegeChange() { form.major = '' }
function addMember() { form.members.push(emptyMember()) }
function removeMember(idx) { form.members.splice(idx, 1) }
function statusTag(status) { if (status === 'ACTIVE') return 'success'; if (status === 'CANCELLED') return 'danger'; return 'info' }

async function queryTeachers(keyword) {
  teacherLoading.value = true
  try { const res = await getProjectTeachers({ keyword }); teacherOptions.value = res?.data || [] } finally { teacherLoading.value = false }
}

async function loadData() {
  loading.value = true
  try { const res = await getProjects(query); rows.value = res?.data?.records || []; total.value = res?.data?.total || 0 } finally { loading.value = false }
}

async function submit() {
  await formRef.value.validate()
  const invalidMemberIndex = form.members.findIndex(m => (m.name || m.studentNo || m.phone) && (!m.name || !m.studentNo || !m.phone))
  if (invalidMemberIndex >= 0) return ElMessage.warning(`成员第${invalidMemberIndex + 1}行信息不完整（姓名/学号/手机号）`)

  await createProject({ ...form, members: form.members.filter(m => m.name && m.studentNo && m.phone) })
  ElMessage.success('项目提交成功，待指导老师审核')
  showCreate.value = false
  Object.assign(form, { projectName: '', projectType: '', teacherUserId: null, college: '', major: '', hostName: '', hostStudentNo: '', hostPhone: '', projectLevel: '', projectProgressStatus: '', startMonth: '', endMonth: '', members: [], summary: '' })
  loadData()
}

onMounted(async () => { await loadData(); await queryTeachers('') })
</script>

<style scoped>
.page-head { font-weight: 700; color: #6f0c11; display: flex; justify-content: space-between; align-items: center; }
.card-red { border: 1px solid #ecd5d7; }
.card-red :deep(.el-card__header) { background: #fcf4f4; }
.pager { margin-top: 16px; display: flex; justify-content: flex-end; }
.member-row { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; }
</style>
