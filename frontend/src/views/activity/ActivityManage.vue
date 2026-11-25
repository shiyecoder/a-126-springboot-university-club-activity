<template>
  <div class="page-container">
    <div class="search-area">
      <el-form :inline="true" :model="query">
        <el-form-item label="活动名称">
          <el-input v-model="query.activityName" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="请选择" clearable style="width:140px">
            <el-option v-for="(v,k) in statusMap" :key="k" :label="v" :value="Number(k)" />
          </el-select>
        </el-form-item>
        <el-form-item label="社团">
          <el-select v-model="query.clubId" placeholder="请选择" clearable style="width:180px">
            <el-option v-for="c in clubs" :key="c.id" :label="c.clubName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="query.typeId" placeholder="请选择" clearable style="width:140px">
            <el-option v-for="t in types" :key="t.id" :label="t.typeName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div style="margin-bottom:16px">
      <el-button type="primary" @click="handleAdd">新增活动</el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="activityName" label="活动名称" min-width="150" />
      <el-table-column prop="clubName" label="所属社团" min-width="120" />
      <el-table-column prop="typeName" label="活动类型" min-width="100" />
      <el-table-column prop="location" label="活动地点" min-width="120" />
      <el-table-column label="活动时间" min-width="180">
        <template #default="{ row }">{{ formatTime(row.startTime) }} ~ {{ formatTime(row.endTime) }}</template>
      </el-table-column>
      <el-table-column label="报名人数" width="90">
        <template #default="{ row }">{{ row.registrationCount || 0 }}/{{ row.maxParticipants || '-' }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)">{{ statusMap[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button v-if="row.status===2||row.status===4||row.status===5" size="small" type="warning" link @click="handleCancel(row)">取消</el-button>
          <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
            <template #reference><el-button size="small" type="danger" link>删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :page-sizes="[10,20,50]" :total="total" layout="total, sizes, prev, pager, next, jumper" @size-change="loadData" @current-change="loadData" />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="650px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="活动名称" prop="activityName"><el-input v-model="form.activityName" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="所属社团" prop="clubId">
              <el-select v-model="form.clubId" placeholder="选择" style="width:100%">
                <el-option v-for="c in clubs" :key="c.id" :label="c.clubName" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="活动类型" prop="typeId">
              <el-select v-model="form.typeId" placeholder="选择" style="width:100%">
                <el-option v-for="t in types" :key="t.id" :label="t.typeName" :value="t.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="活动地点" prop="location"><el-input v-model="form.location" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="最大人数"><el-input-number v-model="form.maxParticipants" :min="0" style="width:200px" /></el-form-item>
        <el-form-item label="活动封面">
          <el-upload action="/api/file/upload/image" :headers="uploadHeaders" :show-file-list="false" :on-success="onCoverSuccess" accept="image/*">
            <el-image v-if="form.coverImage" :src="form.coverImage" style="width:120px;height:80px;border-radius:4px" fit="cover" />
            <el-button v-else size="small">上传封面</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="活动描述"><el-input v-model="form.description" type="textarea" :rows="4" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleFormSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatTime } from '@/utils/time'

const statusMap = { 0: '草稿', 1: '待审批', 2: '已通过', 3: '已拒绝', 4: '报名中', 5: '进行中', 6: '已结束' }
function statusTagType(s) { return { 0:'info',1:'warning',2:'success',3:'danger',4:'primary',5:'',6:'info' }[s] || '' }

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const clubs = ref([])
const types = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const uploadHeaders = { Authorization: localStorage.getItem('token') || '' }

const query = reactive({ pageNum: 1, pageSize: 10, activityName: '', status: undefined, clubId: undefined, typeId: undefined })
const form = reactive({ id: null, activityName: '', clubId: null, typeId: null, location: '', startTime: '', endTime: '', maxParticipants: 0, coverImage: '', description: '' })

const rules = {
  activityName: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  clubId: [{ required: true, message: '请选择社团', trigger: 'change' }],
  typeId: [{ required: true, message: '请选择活动类型', trigger: 'change' }],
  location: [{ required: true, message: '请输入活动地点', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

onMounted(() => { loadData(); loadClubs(); loadTypes() })

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/api/activity/list', { params: query })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

async function loadClubs() { const res = await request.get('/api/club/all'); clubs.value = res.data || [] }
async function loadTypes() { const res = await request.get('/api/activity-type/all'); types.value = res.data || [] }

function resetQuery() { query.activityName = ''; query.status = undefined; query.clubId = undefined; query.typeId = undefined; query.pageNum = 1; loadData() }

function handleAdd() {
  dialogTitle.value = '新增活动'
  Object.assign(form, { id: null, activityName: '', clubId: null, typeId: null, location: '', startTime: '', endTime: '', maxParticipants: 0, coverImage: '', description: '' })
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑活动'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

function onCoverSuccess(res) {
  if (res.code === 200) form.coverImage = res.data
  else ElMessage.error(res.message || '上传失败')
}

async function handleFormSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (form.id) { await request.put('/api/activity', form); ElMessage.success('更新成功') }
  else { await request.post('/api/activity', form); ElMessage.success('新增成功') }
  dialogVisible.value = false
  loadData()
}

async function handleCancel(row) {
  try {
    await ElMessageBox.confirm(`确定取消活动"${row.activityName}"？`, '提示', { type: 'warning' })
    await request.put('/api/activity/cancel/' + row.id)
    ElMessage.success('已取消')
    loadData()
  } catch(e) {/* cancelled */}
}

async function handleDelete(id) {
  await request.delete('/api/activity/' + id)
  ElMessage.success('删除成功')
  loadData()
}
</script>

<style scoped>
.page-container { background: #fff; padding: 20px; border-radius: 8px; }
.search-area { margin-bottom: 16px; }
</style>
