<template>
  <div class="page-container">
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="activityName" label="活动名称" min-width="150" />
      <el-table-column prop="clubName" label="社团" min-width="120" />
      <el-table-column prop="location" label="地点" min-width="120" />
      <el-table-column label="活动时间" min-width="180">
        <template #default="{row}">{{ formatTime(row.startTime) }} ~ {{ formatTime(row.endTime) }}</template>
      </el-table-column>
      <el-table-column label="报名状态" width="100">
        <template #default="{row}">
          <el-tag :type="row.status===1?'success':row.status===2?'danger':'info'">{{ regStatusMap[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="报名时间" min-width="160">
        <template #default="{row}">{{ formatTime(row.registerTime || row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{row}">
          <el-popconfirm v-if="row.status===0||row.status===1" title="确定取消报名？" @confirm="handleCancel(row.activityId)">
            <template #reference><el-button size="small" type="danger" link>取消</el-button></template>
          </el-popconfirm>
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

const regStatusMap = {0:'待审核',1:'已通过',2:'已拒绝',3:'已取消'}
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({pageNum:1,pageSize:10})

onMounted(()=>loadData())

async function loadData(){
  loading.value=true
  try{const res=await request.get('/api/registration/my',{params:query});tableData.value=res.data.list||res.data||[];total.value=res.data.total||tableData.value.length}
  finally{loading.value=false}
}

async function handleCancel(id){
  await request.put('/api/registration/cancel', { activityId: id })
  ElMessage.success('已取消');loadData()
}
</script>

<style scoped>
.page-container{background:#fff;padding:20px;border-radius:8px}
</style>
