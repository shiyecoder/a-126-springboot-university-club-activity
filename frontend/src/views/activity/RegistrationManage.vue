<template>
  <div class="page-container">
    <div class="search-area">
      <el-form :inline="true">
        <el-form-item label="活动名称">
          <el-input v-model="query.activityName" clearable placeholder="请输入" />
        </el-form-item>
        <el-form-item label="报名人">
          <el-input v-model="query.userName" clearable placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="审核状态">
          <el-select v-model="query.status" clearable placeholder="选择" style="width:140px">
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div style="margin-bottom:16px">
      <el-button type="warning" @click="handleExport">导出Excel</el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="activityName" label="活动名称" min-width="150" />
      <el-table-column prop="userName" label="报名人" min-width="100" />
      <el-table-column prop="studentNo" label="学号" min-width="120" />
      <el-table-column label="状态" width="90">
        <template #default="{row}">
          <el-tag :type="row.status===0?'warning':row.status===1?'success':'danger'">{{ regStatusMap[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="报名时间" min-width="160">
        <template #default="{row}">{{ formatTime(row.registerTime||row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{row}">
          <template v-if="row.status===0">
            <el-button size="small" type="success" link @click="handleAudit(row.id,1)">通过</el-button>
            <el-button size="small" type="danger" link @click="handleAudit(row.id,2)">拒绝</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :page-sizes="[10,20,50]" :total="total" layout="total, sizes, prev, pager, next, jumper" @size-change="loadData" @current-change="loadData" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { formatTime } from '@/utils/time'

const regStatusMap = {0:'待审核',1:'已通过',2:'已拒绝',3:'已取消'}
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({pageNum:1,pageSize:10,activityName:'',userName:'',status:undefined})

onMounted(()=>loadData())

async function loadData(){
  loading.value=true
  try{const res=await request.get('/api/registration/list',{params:query});tableData.value=res.data.list||[];total.value=res.data.total||0}
  finally{loading.value=false}
}

function resetQuery(){query.activityName='';query.userName='';query.status=undefined;query.pageNum=1;loadData()}

async function handleAudit(id,status){
  await request.put('/api/registration/audit',{id,status})
  ElMessage.success(status===1?'已通过':'已拒绝');loadData()
}

async function handleExport(){
  const res = await axios.get('/api/registration/export', {
    responseType: 'blob',
    headers: { Authorization: localStorage.getItem('token') || '' }
  })
  const link = document.createElement('a')
  const url = window.URL.createObjectURL(new Blob([res.data]))
  link.href = url
  link.download = '报名名单.xlsx'
  link.click()
  window.URL.revokeObjectURL(url)
}
</script>

<style scoped>
.page-container{background:#fff;padding:20px;border-radius:8px}
.search-area{margin-bottom:16px}
</style>
