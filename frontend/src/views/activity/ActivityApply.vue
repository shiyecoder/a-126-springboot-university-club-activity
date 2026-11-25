<template>
  <div class="page-container">
    <div class="search-area">
      <el-form :inline="true">
        <el-form-item label="活动名称">
          <el-input v-model="query.activityName" clearable placeholder="请输入" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="选择状态" style="width:140px">
            <el-option label="草稿" :value="0" />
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
    <div style="margin-bottom:16px">
      <el-button type="primary" @click="handleAdd">申请活动</el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="activityName" label="活动名称" min-width="150" />
      <el-table-column prop="clubName" label="社团" min-width="120" />
      <el-table-column prop="typeName" label="类型" min-width="100" />
      <el-table-column prop="location" label="地点" min-width="120" />
      <el-table-column label="时间" min-width="180">
        <template #default="{row}">{{ formatTime(row.startTime) }} ~ {{ formatTime(row.endTime) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{row}">
          <el-tag :type="statusTagType(row.status)">{{ statusMap[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{row}">
          <el-button v-if="row.status===0" size="small" type="warning" link @click="handleSubmit(row)">提交审批</el-button>
          <el-button v-if="row.status===0||row.status===3" size="small" type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button v-if="row.status===3||row.status===2" size="small" type="info" link @click="handleViewComment(row)">审批意见</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-wrap">
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, prev, pager, next" @current-change="loadData" />
    </div>

    <!-- 申请弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="活动名称" prop="activityName"><el-input v-model="form.activityName" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="所属社团" prop="clubId">
              <el-select v-model="form.clubId" style="width:100%"><el-option v-for="c in myClubs" :key="c.id" :label="c.clubName" :value="c.id" /></el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="活动类型" prop="typeId">
              <el-select v-model="form.typeId" style="width:100%"><el-option v-for="t in types" :key="t.id" :label="t.typeName" :value="t.id" /></el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="活动地点" prop="location"><el-input v-model="form.location" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="开始时间" prop="startTime"><el-date-picker v-model="form.startTime" type="datetime" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="结束时间" prop="endTime"><el-date-picker v-model="form.endTime" type="datetime" style="width:100%" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="最大人数"><el-input-number v-model="form.maxParticipants" :min="0" style="width:200px" /></el-form-item>
        <el-form-item label="活动主题"><el-input v-model="form.theme" placeholder="请输入活动主题" /></el-form-item>
        <el-form-item label="封面图片">
          <el-upload action="/api/file/upload/image" :headers="uploadHeaders" :show-file-list="false" :on-success="onCoverSuccess" accept="image/*">
            <el-image v-if="form.coverImage" :src="form.coverImage" style="width:160px;height:90px;border-radius:4px" fit="cover" />
            <el-button v-else size="small">上传封面</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="附件">
          <el-upload action="/api/file/upload/file" :headers="uploadHeaders" :file-list="attachList" :on-success="onAttachSuccess" :on-remove="onAttachRemove" :limit="3">
            <el-button size="small">上传附件</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="活动描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="handleFormSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 审批意见弹窗 -->
    <el-dialog title="审批意见" v-model="commentVisible" width="450px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="审批状态">
          <el-tag :type="commentRow.status===2?'success':'danger'">{{ statusMap[commentRow.status] }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="审批意见">{{ commentRow.approvalComment || '无' }}</el-descriptions-item>
        <el-descriptions-item label="审批时间">{{ commentRow.approvalTime ? formatTime(commentRow.approvalTime) : '—' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { formatTime } from '@/utils/time'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const statusMap = {0:'草稿',1:'待审批',2:'已通过',3:'已拒绝',4:'报名中',5:'进行中',6:'已结束'}
function statusTagType(s){return {0:'info',1:'warning',2:'success',3:'danger',4:'primary',5:'',6:'info'}[s]||''}

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const myClubs = ref([])
const types = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()

const uploadHeaders = { Authorization: localStorage.getItem('token') || '' }
const attachList = ref([])
const commentVisible = ref(false)
const commentRow = ref({})

const query = reactive({pageNum:1,pageSize:10,activityName:'',status:undefined})
const form = reactive({id:null,activityName:'',clubId:null,typeId:null,location:'',startTime:'',endTime:'',maxParticipants:0,theme:'',coverImage:'',attachment:'',description:''})
const rules = {
  activityName:[{required:true,message:'请输入',trigger:'blur'}],
  clubId:[{required:true,message:'请选择',trigger:'change'}],
  typeId:[{required:true,message:'请选择',trigger:'change'}],
  location:[{required:true,message:'请输入',trigger:'blur'}],
  startTime:[{required:true,message:'请选择',trigger:'change'}],
  endTime:[{required:true,message:'请选择',trigger:'change'}]
}

onMounted(()=>{loadData();loadMyClubs();loadTypes()})

async function loadData(){
  loading.value=true
  try{const res=await request.get('/api/activity/my',{params:query});tableData.value=res.data.list||[];total.value=res.data.total||0}
  finally{loading.value=false}
}

async function loadMyClubs(){
  const roleCode = userStore.userInfo?.roleCode
  const api = roleCode === 'CLUB_LEADER' ? '/api/club/my' : '/api/club/all'
  const res = await request.get(api)
  myClubs.value = res.data || []
}
async function loadTypes(){const res=await request.get('/api/activity-type/all');types.value=res.data||[]}

function handleAdd(){
  dialogTitle.value='申请活动'
  Object.assign(form,{id:null,activityName:'',clubId:null,typeId:null,location:'',startTime:'',endTime:'',maxParticipants:0,theme:'',coverImage:'',attachment:'',description:''})
  attachList.value=[]
  dialogVisible.value=true
}

function handleEdit(row){
  dialogTitle.value='编辑活动'
  Object.assign(form,{...row})
  // 恢复附件列表
  if(row.attachment) {
    attachList.value = [{name: row.attachment.split('/').pop(), url: row.attachment}]
  } else {
    attachList.value = []
  }
  dialogVisible.value=true
}

function resetQuery(){query.activityName='';query.status=undefined;query.pageNum=1;loadData()}

function handleViewComment(row){commentRow.value=row;commentVisible.value=true}

async function handleFormSubmit(){
  const valid=await formRef.value.validate().catch(()=>false)
  if(!valid)return
  form.creatorId = userStore.userInfo?.id
  if(form.id){await request.put('/api/activity',form);ElMessage.success('更新成功')}
  else{await request.post('/api/activity',form);ElMessage.success('创建成功')}
  dialogVisible.value=false;loadData()
}

async function handleSubmit(row){
  await request.put('/api/activity/submit/'+row.id)
  ElMessage.success('已提交审批');loadData()
}

function onCoverSuccess(res){
  if(res.code===200) form.coverImage=res.data; else ElMessage.error(res.message||'上传失败')
}
function onAttachSuccess(res, file, fileList){
  if(res.code===200){ form.attachment=res.data; attachList.value=fileList } else ElMessage.error(res.message||'上传失败')
}
function onAttachRemove(){ form.attachment=''; attachList.value=[] }
</script>

<style scoped>
.page-container{background:#fff;padding:20px;border-radius:8px}
.search-area{margin-bottom:16px}
</style>
