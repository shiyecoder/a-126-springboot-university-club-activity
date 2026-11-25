<template>
  <div class="page-container">
    <div class="search-area">
      <el-form :inline="true">
        <el-form-item label="活动">
          <el-select v-model="query.activityId" clearable filterable placeholder="选择活动" style="width:220px" @change="loadData">
            <el-option v-for="a in activities" :key="a.id" :label="a.activityName" :value="a.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
        </el-form-item>
      </el-form>
    </div>
    <div style="margin-bottom:16px">
      <el-button type="primary" @click="handleInit">初始化签到</el-button>
      <el-button type="warning" @click="handleExport">导出Excel</el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="activityName" label="活动名称" min-width="150" />
      <el-table-column prop="userName" label="姓名" min-width="100" />
      <el-table-column prop="studentNo" label="学号" min-width="120" />
      <el-table-column label="签到状态" width="100">
        <template #default="{row}">
          <el-tag :type="row.status===1?'success':'info'">{{ row.status===1?'已签到':'未签到' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="签到时间" min-width="160">
        <template #default="{row}">{{ formatTime(row.checkinTime) }}</template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, prev, pager, next" @current-change="loadData" />
    </div>

    <!-- 初始化签到弹窗 -->
    <el-dialog title="初始化签到" v-model="initVisible" width="450px">
      <el-form :model="initForm" label-width="100px">
        <el-form-item label="选择活动">
          <el-select v-model="initForm.activityId" filterable placeholder="选择活动" style="width:100%">
            <el-option v-for="a in activities" :key="a.id" :label="a.activityName" :value="a.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="签到开始时间">
          <el-date-picker v-model="initForm.startTime" type="datetime" placeholder="选择开始时间" style="width:100%" />
        </el-form-item>
        <el-form-item label="签到结束时间">
          <el-date-picker v-model="initForm.endTime" type="datetime" placeholder="选择结束时间" style="width:100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="initVisible=false">取消</el-button>
        <el-button type="primary" @click="submitInit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { formatTime } from '@/utils/time'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const activities = ref([])
const initVisible = ref(false)
const initForm = reactive({activityId:null,startTime:null,endTime:null})
const query = reactive({pageNum:1,pageSize:10,activityId:undefined})

onMounted(()=>{loadData();loadActivities()})

async function loadData(){
  loading.value=true
  try{const res=await request.get('/api/checkin/list',{params:query});tableData.value=res.data.list||[];total.value=res.data.total||0}
  finally{loading.value=false}
}

async function loadActivities(){
  const res=await request.get('/api/activity/list',{params:{pageNum:1,pageSize:100}})
  activities.value=res.data.list||[]
}

function handleInit(){initForm.activityId=null;initForm.startTime=null;initForm.endTime=null;initVisible.value=true}

async function submitInit(){
  if(!initForm.activityId){ElMessage.warning('请选择活动');return}
  await request.post('/api/checkin/init',{activityId:initForm.activityId,startTime:initForm.startTime,endTime:initForm.endTime})
  ElMessage.success('签到初始化成功');initVisible.value=false;loadData()
}

async function handleExport(){
  const params = new URLSearchParams()
  if (query.activityId) params.append('activityId', query.activityId)
  const res = await axios.get('/api/checkin/export' + (params.toString() ? '?' + params.toString() : ''), {
    responseType: 'blob',
    headers: { Authorization: localStorage.getItem('token') || '' }
  })
  const link = document.createElement('a')
  const url = window.URL.createObjectURL(new Blob([res.data]))
  link.href = url
  link.download = '签到记录.xlsx'
  link.click()
  window.URL.revokeObjectURL(url)
}
</script>

<style scoped>
.page-container{background:#fff;padding:20px;border-radius:8px}
.search-area{margin-bottom:16px}
</style>
