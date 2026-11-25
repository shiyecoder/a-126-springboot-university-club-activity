<template>
  <div class="page-container">
    <div class="search-area">
      <el-form :inline="true" :model="query">
        <el-form-item label="学号">
          <el-input v-model="query.studentNo" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="query.name" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="年级">
          <el-select v-model="query.grade" placeholder="选择年级" clearable style="width:140px">
            <el-option label="2021级" value="2021级" />
            <el-option label="2022级" value="2022级" />
            <el-option label="2023级" value="2023级" />
            <el-option label="2024级" value="2024级" />
            <el-option label="2025级" value="2025级" />
          </el-select>
        </el-form-item>
        <el-form-item label="专业">
          <el-input v-model="query.major" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div style="margin-bottom:16px;display:flex;gap:10px">
      <el-button type="primary" @click="handleAdd">新增学生</el-button>
      <el-button @click="handleTemplateDownload">下载模板</el-button>
      <el-upload
        action="/api/user/students/import"
        :headers="uploadHeaders"
        :show-file-list="false"
        :on-success="onImportSuccess"
        :on-error="onImportError"
        accept=".xlsx,.xls"
      >
        <el-button type="success">批量导入</el-button>
      </el-upload>
      <el-button type="warning" @click="handleExport">导出Excel</el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="studentNo" label="学号" min-width="120" />
      <el-table-column prop="name" label="姓名" min-width="90" />
      <el-table-column label="性别" width="70">
        <template #default="{ row }">{{ row.gender === 1 ? '男' : '女' }}</template>
      </el-table-column>
      <el-table-column prop="grade" label="年级" min-width="90" />
      <el-table-column prop="major" label="专业" min-width="120" />
      <el-table-column prop="phone" label="手机号" min-width="120" />
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status===1?'success':'danger'">{{ row.status===1?'正常':'禁用' }}</el-tag>
        </template>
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
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :page-sizes="[10,20,50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="学号" prop="studentNo"><el-input v-model="form.studentNo" /></el-form-item>
        <el-form-item label="姓名" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-select v-model="form.gender" style="width:100%">
            <el-option label="男" :value="1" /><el-option label="女" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="年级" prop="grade">
          <el-select v-model="form.grade" style="width:100%">
            <el-option label="2021级" value="2021级" /><el-option label="2022级" value="2022级" />
            <el-option label="2023级" value="2023级" /><el-option label="2024级" value="2024级" />
            <el-option label="2025级" value="2025级" />
          </el-select>
        </el-form-item>
        <el-form-item label="专业" prop="major"><el-input v-model="form.major" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">正常</el-radio><el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const uploadHeaders = { Authorization: localStorage.getItem('token') || '' }

const query = reactive({ pageNum: 1, pageSize: 10, studentNo: '', name: '', grade: '', major: '' })
const form = reactive({ id: null, studentNo: '', name: '', gender: '', grade: '', major: '', phone: '', status: 1 })

const rules = {
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  grade: [{ required: true, message: '请选择年级', trigger: 'change' }],
  major: [{ required: true, message: '请输入专业', trigger: 'blur' }]
}

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/api/user/students', { params: query })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

function resetQuery() { query.studentNo = ''; query.name = ''; query.grade = ''; query.major = ''; query.pageNum = 1; loadData() }

function handleAdd() {
  dialogTitle.value = '新增学生'
  Object.assign(form, { id: null, studentNo: '', name: '', gender: '', grade: '', major: '', phone: '', status: 1 })
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑学生'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  const data = { ...form, username: form.studentNo, name: form.name, roleId: 4 }
  if (form.id) { await request.put('/api/user', data); ElMessage.success('更新成功') }
  else { data.password = '123456'; await request.post('/api/user', data); ElMessage.success('新增成功') }
  dialogVisible.value = false; loadData()
}

async function handleDelete(id) {
  await request.delete('/api/user/' + id); ElMessage.success('删除成功'); loadData()
}

async function handleExport() {
  const token = localStorage.getItem('token') || ''
  const res = await axios.get('/api/user/students/export', {
    responseType: 'blob',
    headers: { Authorization: token }
  })
  const link = document.createElement('a')
  const url = window.URL.createObjectURL(new Blob([res.data]))
  link.href = url
  link.download = '学生信息.xlsx'
  link.click()
  window.URL.revokeObjectURL(url)
}

async function handleTemplateDownload() {
  const token = localStorage.getItem('token') || ''
  const res = await axios.get('/api/user/students/template', {
    responseType: 'blob',
    headers: { Authorization: token }
  })
  const link = document.createElement('a')
  const url = window.URL.createObjectURL(new Blob([res.data]))
  link.href = url
  link.download = '学生导入模板.xlsx'
  link.click()
  window.URL.revokeObjectURL(url)
}

function onImportSuccess(res) {
  if (res.code === 200) { ElMessage.success(res.data); loadData() }
  else ElMessage.error(res.message || '导入失败')
}

function onImportError() { ElMessage.error('导入请求失败') }
</script>

<style scoped>
.page-container { background: #fff; padding: 20px; border-radius: 8px; }
.search-area { margin-bottom: 16px; }
</style>
