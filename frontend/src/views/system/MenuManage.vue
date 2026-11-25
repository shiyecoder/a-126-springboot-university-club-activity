<template>
  <div class="page-container">
    <div style="margin-bottom:16px">
      <el-button type="primary" @click="handleAdd(0)">新增顶级菜单</el-button>
    </div>

    <el-table :data="menuTree" row-key="id" border default-expand-all v-loading="loading">
      <el-table-column prop="menuName" label="菜单名称" min-width="160" />
      <el-table-column prop="path" label="路由路径" min-width="140" />
      <el-table-column prop="icon" label="图标" min-width="100" />
      <el-table-column prop="sortOrder" label="排序" width="80" />
      <el-table-column label="类型" width="80">
        <template #default="{ row }">
          <el-tag v-if="row.menuType === 0" type="primary">目录</el-tag>
          <el-tag v-else type="success">菜单</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="primary" link @click="handleAdd(row.id)" v-if="row.menuType === 0">新增子菜单</el-button>
          <el-button size="small" type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button size="small" type="danger" link>删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="450px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="form.menuName" />
        </el-form-item>
        <el-form-item label="路由路径" prop="path">
          <el-input v-model="form.path" placeholder="如：/user" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="Element Plus图标名" />
        </el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="form.menuType">
            <el-radio :label="0">目录</el-radio>
            <el-radio :label="1">菜单</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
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
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const menuTree = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()

const form = reactive({ id: null, parentId: 0, menuName: '', path: '', icon: '', menuType: 1, sortOrder: 0, component: '', hidden: 0 })

const rules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  path: [{ required: true, message: '请输入路由路径', trigger: 'blur' }]
}

onMounted(() => { loadData() })

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/api/menu/list')
    menuTree.value = res.data || []
  } finally {
    loading.value = false
  }
}

function handleAdd(parentId) {
  dialogTitle.value = parentId === 0 ? '新增顶级菜单' : '新增子菜单'
  Object.assign(form, { id: null, parentId, menuName: '', path: '', icon: '', menuType: parentId === 0 ? 0 : 1, sortOrder: 0, component: '', hidden: 0 })
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑菜单'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (form.id) {
    await request.put('/api/menu', form)
    ElMessage.success('更新成功')
  } else {
    await request.post('/api/menu', form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

async function handleDelete(id) {
  await request.delete('/api/menu/' + id)
  ElMessage.success('删除成功')
  loadData()
}
</script>

<style scoped>
.page-container {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
}
</style>
