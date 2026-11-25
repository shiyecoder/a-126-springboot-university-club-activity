<template>
  <div class="page-container">
    <div class="search-area">
      <el-form :inline="true">
        <el-form-item label="标题">
          <el-input v-model="query.title" clearable placeholder="请输入" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="选择" style="width:140px">
            <el-option label="已上架" :value="1" />
            <el-option label="已下架" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    <div style="margin-bottom:16px">
      <el-button type="primary" @click="handleAdd">发布公告</el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="标题" min-width="200" />
      <el-table-column prop="publisherName" label="发布人" min-width="100" />
      <el-table-column label="状态" width="90">
        <template #default="{row}">
          <el-tag :type="row.status===1?'success':'info'">{{ row.status===1?'已上架':'已下架' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="发布时间" min-width="160">
        <template #default="{row}">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{row}">
          <el-button size="small" type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button size="small" :type="row.status===1?'warning':'success'" link @click="handleToggle(row)">{{ row.status===1?'下架':'上架' }}</el-button>
          <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
            <template #reference><el-button size="small" type="danger" link>删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-wrap">
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, sizes, prev, pager, next, jumper" :page-sizes="[10,20,50]" @size-change="loadData" @current-change="loadData" />
    </div>

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="封面图片">
          <el-upload action="/api/file/upload/image" :headers="uploadHeaders" :show-file-list="false" :on-success="onCoverSuccess" accept="image/*">
            <el-image v-if="form.coverImage" :src="form.coverImage" style="width:200px;height:112px;border-radius:4px" fit="cover" />
            <el-button v-else size="small">上传封面</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <div class="rich-editor-wrap">
            <div class="rich-toolbar">
              <el-button size="small" @click="execCmd('bold')"><b>B</b></el-button>
              <el-button size="small" @click="execCmd('italic')"><i>I</i></el-button>
              <el-button size="small" @click="execCmd('underline')"><u>U</u></el-button>
              <el-button size="small" @click="execCmd('insertOrderedList')">OL</el-button>
              <el-button size="small" @click="execCmd('insertUnorderedList')">UL</el-button>
              <el-upload action="/api/file/upload/image" :headers="uploadHeaders" :show-file-list="false" :on-success="onEditorImgSuccess" accept="image/*" style="display:inline-block">
                <el-button size="small">插入图片</el-button>
              </el-upload>
            </div>
            <div ref="editorRef" class="rich-editor" contenteditable="true" @input="onEditorInput" v-html="form.content"></div>
          </div>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">上架</el-radio>
            <el-radio :label="0">下架</el-radio>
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
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { formatTime } from '@/utils/time'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const editorRef = ref()
const uploadHeaders = { Authorization: localStorage.getItem('token') || '' }
const query = reactive({pageNum:1,pageSize:10,title:'',status:undefined})
const form = reactive({id:null,title:'',content:'',coverImage:'',status:1})
const rules = {
  title:[{required:true,message:'请输入标题',trigger:'blur'}],
  content:[{required:true,message:'请输入内容',trigger:'blur'}]
}

onMounted(()=>loadData())

async function loadData(){
  loading.value=true
  try{const res=await request.get('/api/announcement/list',{params:query});tableData.value=res.data.list||[];total.value=res.data.total||0}
  finally{loading.value=false}
}

function resetQuery(){query.title='';query.status=undefined;query.pageNum=1;loadData()}

function handleAdd(){
  dialogTitle.value='发布公告';Object.assign(form,{id:null,title:'',content:'',coverImage:'',status:1});dialogVisible.value=true
}

function handleEdit(row){
  dialogTitle.value='编辑公告';Object.assign(form,{...row});dialogVisible.value=true
}

async function handleSubmit(){
  const valid=await formRef.value.validate().catch(()=>false)
  if(!valid)return
  if(form.id){await request.put('/api/announcement',form);ElMessage.success('更新成功')}
  else{await request.post('/api/announcement',form);ElMessage.success('发布成功')}
  dialogVisible.value=false;loadData()
}

async function handleToggle(row){
  const newStatus=row.status===1?0:1
  await request.put(`/api/announcement/status/${row.id}/${newStatus}`)
  ElMessage.success(newStatus===1?'已上架':'已下架');loadData()
}

async function handleDelete(id){
  await request.delete('/api/announcement/'+id);ElMessage.success('删除成功');loadData()
}

function execCmd(cmd){ document.execCommand(cmd, false, null) }
function onEditorInput(){ form.content = editorRef.value?.innerHTML || '' }
function onCoverSuccess(res){ if(res.code===200) form.coverImage=res.data; else ElMessage.error(res.message||'上传失败') }
function onEditorImgSuccess(res){
  if(res.code===200){
    document.execCommand('insertImage', false, res.data)
    form.content = editorRef.value?.innerHTML || ''
  } else ElMessage.error(res.message||'上传失败')
}
</script>

<style scoped>
.page-container{background:#fff;padding:20px;border-radius:8px}
.search-area{margin-bottom:16px}
.rich-editor-wrap{border:1px solid #dcdfe6;border-radius:4px;overflow:hidden}
.rich-toolbar{padding:6px 10px;background:#f5f7fa;border-bottom:1px solid #dcdfe6;display:flex;gap:4px;align-items:center;flex-wrap:wrap}
.rich-editor{min-height:200px;padding:12px 14px;outline:none;font-size:14px;line-height:1.6;overflow-y:auto;max-height:400px}
.rich-editor:focus{box-shadow:inset 0 0 0 1px #409eff}
.rich-editor img{max-width:100%;height:auto;border-radius:4px;margin:8px 0}
</style>
