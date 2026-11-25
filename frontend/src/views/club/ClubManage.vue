<template>
  <div class="page-container">
    <div class="search-area">
      <el-form :inline="true" :model="query">
        <el-form-item label="社团名称">
          <el-input v-model="query.clubName" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="社团类型">
          <el-select v-model="query.clubType" placeholder="选择类型" clearable style="width:140px">
            <el-option label="学术类" value="学术类" />
            <el-option label="文体类" value="文体类" />
            <el-option label="公益类" value="公益类" />
            <el-option label="科技类" value="科技类" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="请选择" clearable style="width:140px">
            <el-option label="正常" :value="1" />
            <el-option label="已解散" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div v-if="!isStudent" style="margin-bottom:16px">
      <el-button type="primary" @click="handleAdd">新增社团</el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column label="社团Logo" min-width="110">
        <template #default="{ row }">
          <el-avatar :size="40" :src="row.logo" shape="square" />
        </template>
      </el-table-column>
      <el-table-column prop="clubName" label="社团名称" min-width="120" />
      <el-table-column prop="clubType" label="类型" width="90" />
      <el-table-column prop="leaderName" label="负责人" min-width="100" />
      <el-table-column prop="advisor" label="指导老师" min-width="100" />
      <el-table-column prop="memberCount" label="成员数" width="80" />
      <el-table-column prop="foundDate" label="成立日期" width="120" />
      <el-table-column prop="description" label="简介" min-width="200" show-overflow-tooltip />
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '正常' : '已解散' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" min-width="160">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column v-if="!isStudent" label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button size="small" type="success" link @click="goMembers(row)">成员</el-button>
          <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button size="small" type="danger" link>删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="550px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="社团名称" prop="clubName">
          <el-input v-model="form.clubName" />
        </el-form-item>
        <el-form-item label="社团Logo">
          <el-upload
            action="/api/file/upload/image"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="onLogoSuccess"
            accept="image/*"
          >
            <el-avatar v-if="form.logo" :size="80" :src="form.logo" shape="square" />
            <el-button v-else size="small">上传Logo</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="社团类型" prop="clubType">
          <el-select v-model="form.clubType" style="width:100%">
            <el-option label="学术类" value="学术类" />
            <el-option label="文体类" value="文体类" />
            <el-option label="公益类" value="公益类" />
            <el-option label="科技类" value="科技类" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人" prop="leaderId">
          <el-select v-model="form.leaderId" filterable placeholder="搜索选择" style="width:100%">
            <el-option v-for="u in leaders" :key="u.id" :label="u.name + '（' + u.username + '）'" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="指导老师">
          <el-input v-model="form.advisor" />
        </el-form-item>
        <el-form-item label="成立日期">
          <el-date-picker v-model="form.foundDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">已解散</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { formatTime } from '@/utils/time'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const leaders = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const isStudent = computed(() => userStore.userInfo?.roleCode === 'STUDENT' || userStore.userInfo?.roleName === '学生')

const uploadHeaders = { Authorization: localStorage.getItem('token') || '' }

const query = reactive({ pageNum: 1, pageSize: 10, clubName: '', clubType: '', status: undefined })
const form = reactive({ id: null, clubName: '', logo: '', clubType: '', leaderId: null, advisor: '', foundDate: '', description: '', status: 1 })

const rules = {
  clubName: [{ required: true, message: '请输入社团名称', trigger: 'blur' }],
  leaderId: [{ required: true, message: '请选择负责人', trigger: 'change' }]
}

onMounted(() => {
  loadData()
  if (!isStudent.value) {
    loadLeaders()
  }
})

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/api/club/list', { params: query })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

async function loadLeaders() {
  try {
    const res = await request.get('/api/user/leaders')
    leaders.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

function resetQuery() {
  query.clubName = ''
  query.clubType = ''
  query.status = undefined
  query.pageNum = 1
  loadData()
}

function handleAdd() {
  dialogTitle.value = '新增社团'
  Object.assign(form, { id: null, clubName: '', logo: '', clubType: '', leaderId: null, advisor: '', foundDate: '', description: '', status: 1 })
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑社团'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

function onLogoSuccess(res) {
  if (res.code === 200) {
    form.logo = res.data
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (form.id) {
    await request.put('/api/club', form)
    ElMessage.success('更新成功')
  } else {
    await request.post('/api/club', form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

async function handleDelete(id) {
  await request.delete('/api/club/' + id)
  ElMessage.success('删除成功')
  loadData()
}

function goMembers(row) {
  router.push({ path: '/club-member', query: { clubId: row.id, clubName: row.clubName } })
}
</script>

<style scoped>
.page-container {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
}
.search-area {
  margin-bottom: 16px;
}
</style>
