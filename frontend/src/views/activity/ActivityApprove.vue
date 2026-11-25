<template>
  <div class="page-container">
    <div class="search-area">
      <el-form :inline="true">
        <el-form-item label="活动名称">
          <el-input v-model="query.activityName" clearable placeholder="请输入" />
        </el-form-item>
        <el-form-item label="社团">
          <el-select v-model="query.clubId" clearable placeholder="选择社团" filterable style="width:180px">
            <el-option v-for="c in clubs" :key="c.id" :label="c.clubName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="选择状态" style="width:140px">
            <el-option label="待审批" :value="1" />
            <el-option label="已通过" :value="2" />
            <el-option label="已拒绝" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="activityName" label="活动名称" min-width="150" />
      <el-table-column prop="clubName" label="社团" min-width="120" />
      <el-table-column prop="applicantName" label="申请人" min-width="100" />
      <el-table-column prop="location" label="地点" min-width="120" />
      <el-table-column label="活动时间" min-width="180">
        <template #default="{row}">{{ formatTime(row.startTime) }} ~ {{ formatTime(row.endTime) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{row}">
          <el-tag :type="row.status===1?'warning':row.status===2?'success':'danger'">{{ statusMap[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{row}">
          <template v-if="row.status===1">
            <el-button size="small" type="success" link @click="handleApprove(row)">通过</el-button>
            <el-button size="small" type="danger" link @click="handleReject(row)">拒绝</el-button>
          </template>
          <el-button size="small" type="primary" link @click="handleDetail(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, prev, pager, next" @current-change="loadData" />
    </div>

    <!-- 详情弹窗 -->
    <el-dialog title="活动详情" v-model="detailVisible" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="活动名称" :span="2">{{ detail.activityName }}</el-descriptions-item>
        <el-descriptions-item label="活动主题" :span="2">{{ detail.theme || '—' }}</el-descriptions-item>
        <el-descriptions-item label="社团">{{ detail.clubName }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ detail.typeName }}</el-descriptions-item>
        <el-descriptions-item label="地点">{{ detail.location }}</el-descriptions-item>
        <el-descriptions-item label="最大人数">{{ detail.maxParticipants }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ formatTime(detail.startTime) }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ formatTime(detail.endTime) }}</el-descriptions-item>
        <el-descriptions-item label="封面图" :span="2" v-if="detail.coverImage">
          <el-image :src="detail.coverImage" style="max-width:200px;max-height:120px" fit="cover" />
        </el-descriptions-item>
        <el-descriptions-item label="附件" :span="2" v-if="detail.attachment">
          <a :href="detail.attachment" target="_blank">查看附件</a>
        </el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">{{ detail.description || '—' }}</el-descriptions-item>
        <el-descriptions-item label="审批意见" :span="2" v-if="detail.approvalComment">{{ detail.approvalComment }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 审批意见弹窗(通过) -->
    <el-dialog title="审批通过" v-model="approveVisible" width="400px">
      <el-input v-model="approveComment" type="textarea" :rows="3" placeholder="请输入审批意见（可选）" />
      <template #footer>
        <el-button @click="approveVisible=false">取消</el-button>
        <el-button type="success" @click="submitApprove">确定通过</el-button>
      </template>
    </el-dialog>

    <!-- 拒绝原因弹窗 -->
    <el-dialog title="拒绝原因" v-model="rejectVisible" width="400px">
      <el-input v-model="rejectReason" type="textarea" :rows="3" placeholder="请输入拒绝原因" />
      <template #footer>
        <el-button @click="rejectVisible=false">取消</el-button>
        <el-button type="danger" @click="submitReject">确定拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { formatTime } from '@/utils/time'

const statusMap = {0:'草稿',1:'待审批',2:'已通过',3:'已拒绝',4:'报名中',5:'进行中',6:'已结束'}
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const clubs = ref([])
const detailVisible = ref(false)
const detail = ref({})
const approveVisible = ref(false)
const approveComment = ref('')
const approveId = ref(null)
const rejectVisible = ref(false)
const rejectReason = ref('')
const rejectId = ref(null)
const query = reactive({pageNum:1,pageSize:10,activityName:'',clubId:undefined,status:undefined})

onMounted(()=>{loadData();loadClubs()})

async function loadData(){
  loading.value=true
  try{const res=await request.get('/api/activity/pending',{params:query});tableData.value=res.data.list||[];total.value=res.data.total||0}
  finally{loading.value=false}
}

async function loadClubs(){const res=await request.get('/api/club/all');clubs.value=res.data||[]}

function resetQuery(){query.activityName='';query.clubId=undefined;query.status=undefined;query.pageNum=1;loadData()}

function handleApprove(row){
  approveId.value=row.id;approveComment.value='';approveVisible.value=true
}

async function submitApprove(){
  await request.put('/api/activity/approve',{id:approveId.value,comment:approveComment.value||'审批通过'})
  ElMessage.success('已通过');approveVisible.value=false;loadData()
}

function handleReject(row){
  rejectId.value=row.id;rejectReason.value='';rejectVisible.value=true
}

async function submitReject(){
  await request.put('/api/activity/reject',{id:rejectId.value,comment:rejectReason.value})
  ElMessage.success('已拒绝');rejectVisible.value=false;loadData()
}

function handleDetail(row){detail.value=row;detailVisible.value=true}
</script>

<style scoped>
.page-container{background:#fff;padding:20px;border-radius:8px}
.search-area{margin-bottom:16px}
</style>
