<template>
  <div class="page-container">
    <div style="margin-bottom:16px">
      <el-button type="primary" @click="handleAdd">新增角色</el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="roleCode" label="角色编码" min-width="120" />
      <el-table-column prop="roleName" label="角色名称" min-width="120" />
      <el-table-column prop="description" label="描述" min-width="200" />
      <el-table-column label="创建时间" min-width="160">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button size="small" type="success" link @click="handleAssignMenu(row)">分配菜单</el-button>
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
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadData"
      />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="450px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="form.roleCode" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配菜单弹窗 -->
    <el-dialog title="分配菜单" v-model="menuDialogVisible" width="460px" destroy-on-close>
      <el-tree
        ref="treeRef"
        :data="menuTree"
        node-key="id"
        :props="{ label: 'menuName', children: 'children' }"
        show-checkbox
        default-expand-all
        :default-checked-keys="checkedMenuIds"
      />
      <template #footer>
        <el-button @click="menuDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAssignMenu">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { formatTime } from '@/utils/time'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const menuDialogVisible = ref(false)
const treeRef = ref()
const menuTree = ref([])
const checkedMenuIds = ref([])
const currentRoleId = ref(null)

const query = reactive({ pageNum: 1, pageSize: 10 })
const form = reactive({ id: null, roleCode: '', roleName: '', description: '' })

const rules = {
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }]
}

onMounted(() => { loadData() })

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/api/role/list', { params: query })
    tableData.value = res.data.list || res.data || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  dialogTitle.value = '新增角色'
  Object.assign(form, { id: null, roleCode: '', roleName: '', description: '' })
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑角色'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (form.id) {
    await request.put('/api/role', form)
    ElMessage.success('更新成功')
  } else {
    await request.post('/api/role', form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

async function handleDelete(id) {
  await request.delete('/api/role/' + id)
  ElMessage.success('删除成功')
  loadData()
}

async function handleAssignMenu(row) {
  currentRoleId.value = row.id
  // 加载所有菜单树
  const menuRes = await request.get('/api/menu/list')
  menuTree.value = menuRes.data || []
  // 加载当前角色的菜单
  const roleMenuRes = await request.get('/api/menu/role/' + row.id)
  checkedMenuIds.value = filterLeafMenuIds(menuTree.value, roleMenuRes.data || [])
  menuDialogVisible.value = true
  await nextTick()
  treeRef.value?.setCheckedKeys(checkedMenuIds.value)
}

function filterLeafMenuIds(tree, selectedIds) {
  const leafIds = new Set()
  collectLeafMenuIds(tree, leafIds)
  return (selectedIds || []).filter(id => leafIds.has(id))
}

function collectLeafMenuIds(menus, bucket) {
  for (const menu of menus) {
    if (menu.children && menu.children.length) {
      collectLeafMenuIds(menu.children, bucket)
    } else {
      bucket.add(menu.id)
    }
  }
}

async function submitAssignMenu() {
  const checked = treeRef.value.getCheckedKeys()
  const half = treeRef.value.getHalfCheckedKeys()
  const menuIds = [...checked, ...half]
  await request.post('/api/role/assignMenus', { roleId: currentRoleId.value, menuIds })
  ElMessage.success('分配成功')
  menuDialogVisible.value = false
}
</script>

<style scoped>
.page-container {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
}
</style>
