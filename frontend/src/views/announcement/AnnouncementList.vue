<template>
  <div class="page-container">
    <div class="search-area">
      <el-form :inline="true">
        <el-form-item label="标题">
          <el-input v-model="query.title" clearable placeholder="搜索公告" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="announcement-list">
      <div v-for="item in tableData" :key="item.id" class="announcement-item" @click="showDetail(item)">
        <div class="ann-title">
          <el-icon><Bell /></el-icon>
          {{ item.title }}
        </div>
        <div class="ann-meta">
          <span>{{ item.publisherName }}</span>
          <span>{{ formatTime(item.createTime) }}</span>
        </div>
      </div>
      <div v-if="tableData.length===0 && !loading" style="text-align:center;padding:40px;color:#909399">暂无公告</div>
    </div>

    <div class="pagination-wrap">
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, prev, pager, next" @current-change="loadData" />
    </div>

    <el-dialog v-model="detailVisible" width="660px" :show-close="true" class="ann-detail-dialog" destroy-on-close>
      <template #header>
        <div class="detail-header">
          <h3 class="detail-title">{{ detail.title }}</h3>
          <div class="detail-meta">
            <span class="meta-item"><el-icon><User /></el-icon>{{ detail.publisherName }}</span>
            <span class="meta-item"><el-icon><Clock /></el-icon>{{ formatTime(detail.createTime) }}</span>
          </div>
        </div>
      </template>
      <div class="detail-body">
        <el-image v-if="detail.coverImage" :src="detail.coverImage" fit="cover" class="detail-cover" :preview-src-list="[detail.coverImage]" />
        <el-divider v-if="detail.coverImage" style="margin:16px 0" />
        <div class="detail-content" v-html="detail.content?.replace(/\n/g,'<br/>')"></div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { User, Clock } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { formatTime } from '@/utils/time'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const detailVisible = ref(false)
const detail = ref({})
const query = reactive({pageNum:1,pageSize:10,title:''})

onMounted(()=>loadData())

async function loadData(){
  loading.value=true
  try{const res=await request.get('/api/announcement/published',{params:query});tableData.value=res.data.list||[];total.value=res.data.total||0}
  finally{loading.value=false}
}

function showDetail(item){detail.value=item;detailVisible.value=true}
</script>

<style scoped>
.page-container{background:#fff;padding:20px;border-radius:8px}
.search-area{margin-bottom:16px}
.announcement-list{display:flex;flex-direction:column;gap:12px}
.announcement-item{padding:16px 20px;border:1px solid #e4e7ed;border-radius:8px;cursor:pointer;transition:all .2s}
.announcement-item:hover{border-color:#2b5ce6;box-shadow:0 2px 8px rgba(43,92,230,.12)}
.ann-title{font-size:16px;font-weight:500;display:flex;align-items:center;gap:8px;margin-bottom:8px}
.ann-meta{font-size:13px;color:#909399;display:flex;gap:16px}
.detail-header{padding-right:20px}
.detail-title{font-size:18px;font-weight:600;color:#303133;margin:0 0 10px;line-height:1.4}
.detail-meta{display:flex;gap:20px;font-size:13px;color:#909399}
.meta-item{display:inline-flex;align-items:center;gap:4px}
.detail-body{max-height:60vh;overflow-y:auto}
.detail-cover{width:100%;max-height:280px;border-radius:8px;object-fit:cover}
.detail-content{line-height:1.85;color:#303133;font-size:14.5px;word-break:break-word}
.detail-content :deep(img){max-width:100%;height:auto;border-radius:6px;margin:10px 0}
.detail-content :deep(p){margin:0 0 8px}
</style>
