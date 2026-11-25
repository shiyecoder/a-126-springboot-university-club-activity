<template>
  <div class="page-container">
    <div class="search-area">
      <el-form :inline="true">
        <el-form-item label="活动名称">
          <el-input v-model="query.activityName" clearable placeholder="请输入" />
        </el-form-item>
        <el-form-item label="活动类型">
          <el-select v-model="query.typeId" clearable placeholder="选择类型" style="width:180px">
            <el-option v-for="t in types" :key="t.id" :label="t.typeName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-row :gutter="16">
      <el-col :span="8" v-for="item in tableData" :key="item.id" style="margin-bottom:16px">
        <el-card :body-style="{padding:'0'}">
          <div class="card-cover" :style="{backgroundImage: item.coverImage ? `url(${item.coverImage})` : 'none'}">
            <div class="card-tag">
              <el-tag type="primary" size="small">{{ item.typeName }}</el-tag>
            </div>
          </div>
          <div style="padding:16px">
            <h3 class="card-title">{{ item.activityName }}</h3>
            <p class="card-info"><el-icon><OfficeBuilding /></el-icon> {{ item.clubName }}</p>
            <p class="card-info"><el-icon><Location /></el-icon> {{ item.location }}</p>
            <p class="card-info"><el-icon><Clock /></el-icon> {{ formatTime(item.startTime) }}</p>
            <p class="card-info"><el-icon><User /></el-icon> {{ item.registrationCount || 0 }}/{{ item.maxParticipants || '不限' }} 人</p>
            <el-button v-if="myRegSet.has(item.id)" type="info" style="width:100%;margin-top:10px" disabled>已报名</el-button>
            <el-button v-else type="primary" style="width:100%;margin-top:10px" @click="handleRegister(item)">立即报名</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <div v-if="tableData.length===0 && !loading" style="text-align:center;padding:40px;color:#909399">
      暂无可报名活动
    </div>

    <div class="pagination-wrap">
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, prev, pager, next" @current-change="loadData" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatTime } from '@/utils/time'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const types = ref([])
const myRegSet = ref(new Set())
const query = reactive({pageNum:1,pageSize:9,activityName:'',typeId:undefined})

onMounted(()=>{loadData();loadTypes();loadMyRegistrations()})

async function loadData(){
  loading.value=true
  try{const res=await request.get('/api/activity/available',{params:query});tableData.value=res.data.list||[];total.value=res.data.total||0}
  finally{loading.value=false}
}

async function loadTypes(){const res=await request.get('/api/activity-type/all');types.value=res.data||[]}

async function loadMyRegistrations(){
  try{const res=await request.get('/api/registration/my',{params:{pageNum:1,pageSize:999}});const list=res.data?.list||res.data||[];myRegSet.value=new Set(list.filter(r=>r.status!==3).map(r=>r.activityId))}catch(e){}
}

function resetQuery(){query.activityName='';query.typeId=undefined;query.pageNum=1;loadData()}

async function handleRegister(item){
  try{
    await ElMessageBox.confirm(`确定报名参加"${item.activityName}"？`,'提示',{type:'info'})
    await request.post('/api/registration/register',{activityId:item.id})
    ElMessage.success('报名成功，请耐心等待审核')
    loadData();loadMyRegistrations()
  }catch(e){/* cancelled */}
}
</script>

<style scoped>
.page-container{background:#fff;padding:20px;border-radius:8px}
.search-area{margin-bottom:16px}
.card-cover{height:140px;background:#e8edf3 center/cover no-repeat;position:relative;border-radius:4px 4px 0 0}
.card-tag{position:absolute;top:8px;right:8px}
.card-title{font-size:16px;margin-bottom:8px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap}
.card-info{font-size:13px;color:#666;margin-bottom:4px;display:flex;align-items:center;gap:4px}
</style>
