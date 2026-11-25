<template>
  <div class="page-container">
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="activityName" label="活动名称" min-width="150" />
      <el-table-column label="签到时间范围" min-width="200">
        <template #default="{row}">
          <span v-if="row.startTime && row.endTime">{{ formatTime(row.startTime) }} ~ {{ formatTime(row.endTime) }}</span>
          <span v-else style="color:#999">不限</span>
        </template>
      </el-table-column>
      <el-table-column label="签到状态" width="100">
        <template #default="{row}">
          <el-tag :type="row.status===1?'success':'warning'">{{ row.status===1?'已签到':'未签到' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="签到时间" min-width="160">
        <template #default="{row}">{{ row.status===1?formatTime(row.checkinTime):'—' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{row}">
          <el-button v-if="row.status===0" size="small" type="primary" @click="handleCheckin(row)">签到</el-button>
          <span v-else style="color:#52c41a">已完成</span>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-wrap">
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, prev, pager, next" @current-change="loadData" />
    </div>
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
const query = reactive({pageNum:1,pageSize:10})

onMounted(()=>loadData())

async function loadData(){
  loading.value=true
  try{const res=await request.get('/api/checkin/my',{params:query});tableData.value=res.data.list||res.data||[];total.value=res.data.total||tableData.value.length}
  finally{loading.value=false}
}

async function handleCheckin(row){
  await request.post('/api/checkin/do',{activityId:row.activityId})
  ElMessage.success('签到成功');loadData()
}
</script>

<style scoped>
.page-container{background:#fff;padding:20px;border-radius:8px}
</style>
