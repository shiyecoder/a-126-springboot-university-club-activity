<template>
  <div class="page-container">
    <div class="search-area">
      <el-form :inline="true">
        <el-form-item label="社团">
          <el-select v-model="query.clubId" placeholder="选择社团" clearable style="width:180px" @change="loadData">
            <el-option v-for="c in clubs" :key="c.id" :label="c.clubName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="query.userName" clearable placeholder="请输入" style="width:130px" />
        </el-form-item>
        <el-form-item label="学号">
          <el-input v-model="query.studentNo" clearable placeholder="请输入" style="width:150px" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="query.memberRole" clearable placeholder="选择角色" style="width:130px">
            <el-option label="社长" value="社长" />
            <el-option label="副社长" value="副社长" />
            <el-option label="部长" value="部长" />
            <el-option label="普通成员" value="普通成员" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div style="margin-bottom:16px">
      <el-button type="primary" @click="handleAdd">添加成员</el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="clubName" label="社团名称" min-width="120" />
      <el-table-column prop="userName" label="姓名" min-width="100" />
      <el-table-column prop="studentNo" label="学号" min-width="120" />
      <el-table-column prop="grade" label="年级" min-width="80" />
      <el-table-column prop="major" label="专业" min-width="120" />
      <el-table-column label="角色" min-width="100">
        <template #default="{ row }">
          <el-tag v-if="row.memberRole === '社长'" type="warning">社长</el-tag>
          <el-tag v-else-if="row.memberRole === '副社长'">副社长</el-tag>
          <el-tag v-else-if="row.memberRole === '部长'" type="success">部长</el-tag>
          <el-tag v-else type="info">普通成员</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="加入时间" min-width="160">
        <template #default="{ row }">{{ formatTime(row.joinTime || row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="primary" link @click="handleChangeRole(row)">修改角色</el-button>
          <el-popconfirm title="确定移除？" @confirm="handleRemove(row.id)">
            <template #reference>
              <el-button size="small" type="danger" link>移除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadData"
      />
    </div>

    <!-- 添加成员弹窗 -->
    <el-dialog title="添加成员" v-model="addDialogVisible" width="400px" destroy-on-close>
      <el-form :model="addForm" label-width="80px">
        <el-form-item label="社团">
          <el-select v-model="addForm.clubId" placeholder="选择社团" style="width:100%">
            <el-option v-for="c in clubs" :key="c.id" :label="c.clubName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="用户">
          <el-select v-model="addForm.userId" filterable placeholder="搜索选择" style="width:100%">
            <el-option v-for="u in students" :key="u.id" :label="u.name + '（' + u.studentNo + '）'" :value="u.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAdd">确定</el-button>
      </template>
    </el-dialog>

    <!-- 修改角色弹窗 -->
    <el-dialog title="修改成员角色" v-model="roleDialogVisible" width="400px" destroy-on-close>
      <el-form :model="roleForm" label-width="80px">
        <el-form-item label="角色">
          <el-select v-model="roleForm.memberRole" style="width:100%">
            <el-option label="社长" value="社长" />
            <el-option label="副社长" value="副社长" />
            <el-option label="部长" value="部长" />
            <el-option label="普通成员" value="普通成员" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRole">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { formatTime } from '@/utils/time'

const route = useRoute()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const clubs = ref([])
const students = ref([])
const clubName = ref(route.query.clubName || '')

const query = reactive({
  pageNum: 1, pageSize: 10,
  clubId: route.query.clubId ? Number(route.query.clubId) : undefined,
  userName: '', studentNo: '', memberRole: undefined
})

const addDialogVisible = ref(false)
const addForm = reactive({ clubId: null, userId: null, memberRole: '普通成员' })

const roleDialogVisible = ref(false)
const roleForm = reactive({ id: null, memberRole: '' })

onMounted(() => {
  loadData()
  loadClubs()
  loadStudents()
})

function resetQuery(){query.clubId=undefined;query.userName='';query.studentNo='';query.memberRole=undefined;query.pageNum=1;loadData()}

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/api/club-member/list', { params: query })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

async function loadClubs() {
  const res = await request.get('/api/club/all')
  clubs.value = res.data || []
}

async function loadStudents() {
  const res = await request.get('/api/user/students')
  students.value = res.data.list || []
}

function handleAdd() {
  addForm.clubId = query.clubId || null
  addForm.userId = null
  addDialogVisible.value = true
}

async function submitAdd() {
  if (!addForm.clubId || !addForm.userId) {
    ElMessage.warning('请选择社团和用户')
    return
  }
  await request.post('/api/club-member', addForm)
  ElMessage.success('添加成功')
  addDialogVisible.value = false
  loadData()
}

function handleChangeRole(row) {
  roleForm.id = row.id
  roleForm.memberRole = row.memberRole
  roleDialogVisible.value = true
}

async function submitRole() {
  await request.put('/api/club-member/role', roleForm)
  ElMessage.success('修改成功')
  roleDialogVisible.value = false
  loadData()
}

async function handleRemove(id) {
  await request.delete('/api/club-member/' + id, { params: { clubId: query.clubId } })
  ElMessage.success('移除成功')
  loadData()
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
