<template>
  <div class="page-container">
    <div class="search-area">
      <el-form :inline="true" :model="query">
        <el-form-item label="类型名称">
          <el-input v-model="query.typeName" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    <div style="margin-bottom:16px">
      <el-button type="primary" @click="handleAdd">新增类型</el-button>
    </div>
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="typeName" label="类型名称" min-width="150" />
      <el-table-column prop="description" label="描述" min-width="250" show-overflow-tooltip />
      <el-table-column label="创建时间" min-width="160">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
            <template #reference><el-button size="small" type="danger" link>删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-wrap">
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, prev, pager, next" @current-change="loadData" />
    </div>

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="450px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="类型名称" prop="typeName"><el-input v-model="form.typeName" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { formatTime } from '@/utils/time'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const query = reactive({ pageNum: 1, pageSize: 10, typeName: '' })
const form = reactive({ id: null, typeName: '', description: '' })
const rules = { typeName: [{ required: true, message: '请输入类型名称', trigger: 'blur' }] }

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/api/activity-type/list', { params: query })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

function resetQuery() { query.typeName = ''; query.pageNum = 1; loadData() }

function handleAdd() {
  dialogTitle.value = '新增类型'
  Object.assign(form, { id: null, typeName: '', description: '' })
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑类型'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (form.id) { await request.put('/api/activity-type', form); ElMessage.success('更新成功') }
  else { await request.post('/api/activity-type', form); ElMessage.success('新增成功') }
  dialogVisible.value = false
  loadData()
}

async function handleDelete(id) {
  await request.delete('/api/activity-type/' + id)
  ElMessage.success('删除成功')
  loadData()
}
</script>

<style scoped>
.page-container { background: #fff; padding: 20px; border-radius: 8px; }
.search-area { margin-bottom: 16px; }
</style>
