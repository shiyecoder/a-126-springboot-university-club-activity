<template>
  <div class="dashboard">
    <!-- ============ 学生首页 ============ -->
    <template v-if="isStudent">
      <div class="stu-welcome">
        <div class="stu-welcome-text">
          <h2>{{ greetingText }}，{{ userStore.userInfo?.name || userStore.userInfo?.username }}</h2>
          <p>欢迎回到广科大社团活动平台，快来看看今天有什么精彩活动吧</p>
        </div>
        <div class="stu-welcome-date">{{ todayStr }}</div>
      </div>

      <!-- 快捷入口 -->
      <div class="stu-shortcuts">
        <div class="shortcut-card" @click="$router.push('/activity-available')">
          <el-icon class="shortcut-icon" style="background:#eef3ff;color:#2b5ce6"><Calendar /></el-icon>
          <div class="shortcut-info">
            <strong>活动报名</strong>
            <span>{{ availableCount }} 个活动可报名</span>
          </div>
        </div>
        <div class="shortcut-card" @click="$router.push('/my-activities')">
          <el-icon class="shortcut-icon" style="background:#f0f9eb;color:#52c41a"><List /></el-icon>
          <div class="shortcut-info">
            <strong>我的活动</strong>
            <span>{{ myActivityCount }} 条报名记录</span>
          </div>
        </div>
        <div class="shortcut-card" @click="$router.push('/my-checkin')">
          <el-icon class="shortcut-icon" style="background:#fff7e6;color:#faad14"><CircleCheck /></el-icon>
          <div class="shortcut-info">
            <strong>我的签到</strong>
            <span>{{ myCheckinCount }} 次签到</span>
          </div>
        </div>
        <div class="shortcut-card" @click="$router.push('/announcement-list')">
          <el-icon class="shortcut-icon" style="background:#e8f7ff;color:#1890ff"><Bell /></el-icon>
          <div class="shortcut-info">
            <strong>校园公告</strong>
            <span>查看最新通知</span>
          </div>
        </div>
      </div>

      <!-- 下方两栏：最近活动 + 最新公告 -->
      <el-row :gutter="20" class="stu-panels">
        <el-col :span="14">
          <div class="panel-card">
            <div class="panel-head">
              <span class="panel-title">近期可报名活动</span>
              <el-link type="primary" @click="$router.push('/activity-available')">查看全部</el-link>
            </div>
            <div v-if="recentActivities.length === 0" class="panel-empty">暂无可报名活动</div>
            <div v-for="item in recentActivities" :key="item.id" class="activity-row" @click="$router.push('/activity-available')">
              <div class="activity-content">
                <div class="activity-name">{{ item.activityName }}</div>
                <div class="activity-meta">
                  <el-tag size="small" type="success" effect="plain" round>报名中</el-tag>
                  <span><el-icon><Calendar /></el-icon> {{ item.startTime?.substring(0, 10) }}</span>
                  <span><el-icon><Location /></el-icon> {{ item.location }}</span>
                </div>
              </div>
              <div class="activity-action">
                <el-button type="primary" plain circle><el-icon><ArrowRight /></el-icon></el-button>
              </div>
            </div>
          </div>
        </el-col>
        <el-col :span="10">
          <div class="panel-card">
            <div class="panel-head">
              <span class="panel-title">最新公告</span>
              <el-link type="primary" @click="$router.push('/announcement-list')">查看全部</el-link>
            </div>
            <div v-if="recentAnnouncements.length === 0" class="panel-empty">暂无公告</div>
            <div v-for="item in recentAnnouncements" :key="item.id" class="announce-row">
              <div class="announce-title">{{ item.title }}</div>
              <div class="announce-time">{{ item.createTime?.substring(0, 10) }}</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </template>

    <!-- ============ 管理端首页 ============ -->
    <template v-else>
      <div class="role-banner" :class="roleClass">
        <div>
          <p class="role-caption">{{ roleCaption }}</p>
          <h2>{{ roleTitle }}</h2>
          <span>{{ roleDesc }}</span>
        </div>
      </div>

      <!-- 统计卡片 -->
      <el-row :gutter="16" class="stat-cards">
        <el-col :span="6">
          <div class="stat-card" style="border-left: 4px solid #2b5ce6">
            <div class="stat-info">
              <div class="stat-value">{{ totalActivities }}</div>
              <div class="stat-label">活动总数</div>
            </div>
            <el-icon class="stat-icon" style="color:#2b5ce6"><Calendar /></el-icon>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card" style="border-left: 4px solid #52c41a">
            <div class="stat-info">
              <div class="stat-value">{{ totalClubs }}</div>
              <div class="stat-label">社团数量</div>
            </div>
            <el-icon class="stat-icon" style="color:#52c41a"><OfficeBuilding /></el-icon>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card" style="border-left: 4px solid #faad14">
            <div class="stat-info">
              <div class="stat-value">{{ totalStudents }}</div>
              <div class="stat-label">总学生数</div>
            </div>
            <el-icon class="stat-icon" style="color:#faad14"><User /></el-icon>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card" style="border-left: 4px solid #1890ff">
            <div class="stat-info">
              <div class="stat-value">{{ thisMonthActivities }}</div>
              <div class="stat-label">本月活动数</div>
            </div>
            <el-icon class="stat-icon" style="color:#1890ff"><UserFilled /></el-icon>
          </div>
        </el-col>
      </el-row>

      <!-- 图表第一行 -->
      <el-row :gutter="16" style="margin-top:16px">
        <el-col :span="12">
          <div class="chart-card">
            <div class="chart-title">每月活动数量趋势</div>
            <div ref="chartMonthRef" class="chart-body"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-card">
            <div class="chart-title">活动类型分布</div>
            <div ref="chartTypeRef" class="chart-body"></div>
          </div>
        </el-col>
      </el-row>

      <!-- 图表第二行 -->
      <el-row :gutter="16" style="margin-top:16px">
        <el-col :span="8">
          <div class="chart-card">
            <div class="chart-title">活动状态统计</div>
            <div ref="chartStatusRef" class="chart-body"></div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="chart-card">
            <div class="chart-title">各社团活动数量</div>
            <div ref="chartClubActivityRef" class="chart-body"></div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="chart-card">
            <div class="chart-title">各社团成员数量</div>
            <div ref="chartClubMemberRef" class="chart-body"></div>
          </div>
        </el-col>
      </el-row>

      <!-- 图表第三行 -->
      <el-row :gutter="16" style="margin-top:16px">
        <el-col :span="24">
          <div class="chart-card">
            <div class="chart-title">每月参与人次趋势</div>
            <div ref="chartParticipantRef" class="chart-body-sm"></div>
          </div>
        </el-col>
      </el-row>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick, computed } from 'vue'
import * as echarts from 'echarts'
import request from '@/utils/request'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const chartMonthRef = ref()
const chartTypeRef = ref()
const chartStatusRef = ref()
const chartClubActivityRef = ref()
const chartClubMemberRef = ref()
const chartParticipantRef = ref()

const totalActivities = ref(0)
const totalClubs = ref(0)
const totalStudents = ref(0)
const thisMonthActivities = ref(0)
const isStudent = computed(() => userStore.userInfo?.roleName === '学生')
const isTeacher = computed(() => userStore.userInfo?.roleName === '社团管理中心老师')
const isLeader = computed(() => userStore.userInfo?.roleName === '社团负责人')
const roleClass = computed(() => isTeacher.value ? 'teacher' : isLeader.value ? 'leader' : 'admin')
const roleCaption = computed(() => isTeacher.value ? 'Approval Center' : isLeader.value ? 'Club Workspace' : 'System Console')
const roleTitle = computed(() => isTeacher.value ? '活动审批与运行总览' : isLeader.value ? '社团运营与活动申请面板' : '系统运行与数据总览')
const roleDesc = computed(() => isTeacher.value ? '重点关注审批状态、社团活跃度和参与趋势。' : isLeader.value ? '重点查看社团活动推进、成员规模和报名转化。' : '重点查看全校社团活动总体运行情况和关键统计数据。')

// ===== 学生首页数据 =====
const availableCount = ref(0)
const myActivityCount = ref(0)
const myCheckinCount = ref(0)
const recentActivities = ref([])
const recentAnnouncements = ref([])

const greetingText = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '深夜好'
  if (h < 12) return '上午好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

const todayStr = computed(() => {
  const d = new Date()
  const weekDay = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六'][d.getDay()]
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日 ${weekDay}`
})

let charts = []

const statusMap = { 0: '草稿', 1: '待审批', 2: '已通过', 3: '已拒绝', 4: '报名中', 5: '进行中', 6: '已结束' }

onMounted(async () => {
  if (isStudent.value) {
    loadStudentData()
  } else {
    loadAdminData()
  }
})

async function loadStudentData() {
  try {
    const [actRes, myRes, checkinRes, announceRes] = await Promise.all([
      request.get('/api/activity/available', { params: { pageNum: 1, pageSize: 5 } }),
      request.get('/api/registration/my', { params: { pageNum: 1, pageSize: 5 } }),
      request.get('/api/checkin/my', { params: { pageNum: 1, pageSize: 5 } }),
      request.get('/api/announcement/published', { params: { pageNum: 1, pageSize: 5 } })
    ])
    recentActivities.value = actRes.data?.list || []
    availableCount.value = actRes.data?.total || 0
    myActivityCount.value = myRes.data?.total || 0
    myCheckinCount.value = checkinRes.data?.total || 0
    recentAnnouncements.value = announceRes.data?.list || []
  } catch (e) {
    console.error(e)
  }
}

async function loadAdminData() {
  try {
    const res = await request.get('/api/dashboard/stats')
    const data = res.data
    renderCharts(data)
  } catch (e) {
    console.error(e)
  }
}

function renderCharts(data) {
  nextTick(() => {
    totalActivities.value = data.summary?.totalActivities || (data.activityByMonth || []).reduce((s, i) => s + Number(i.count || i.value || 0), 0)
    totalClubs.value = data.totalClubs || (data.activityByClub || []).length
    totalStudents.value = data.totalStudents || 0
    thisMonthActivities.value = data.summary?.thisMonthActivities || 0

    const c1 = echarts.init(chartMonthRef.value)
    charts.push(c1)
    c1.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 40, right: 20, top: 20, bottom: 30 },
      xAxis: { type: 'category', data: (data.activityByMonth || []).map(i => i.month) },
      yAxis: { type: 'value', minInterval: 1 },
      series: [{ data: (data.activityByMonth || []).map(i => i.count ?? i.value ?? 0), type: 'line', smooth: true, areaStyle: { color: 'rgba(43,92,230,0.15)' }, itemStyle: { color: '#2b5ce6' } }]
    })

    const c2 = echarts.init(chartTypeRef.value)
    charts.push(c2)
    c2.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: 0, type: 'scroll' },
      series: [{
        type: 'pie', radius: ['35%', '60%'], center: ['50%', '45%'],
        data: (data.activityByType || []).map(i => ({ name: i.typeName || i.name, value: i.count ?? i.value ?? 0 })),
        label: { formatter: '{b}: {c}' }
      }]
    })

    const c3 = echarts.init(chartStatusRef.value)
    charts.push(c3)
    c3.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: 0, type: 'scroll' },
      series: [{
        type: 'pie', radius: ['40%', '65%'], center: ['50%', '42%'],
        data: (data.activityByStatus || []).map(i => ({ name: i.name || statusMap[i.status] || ('状态' + i.status), value: i.count ?? i.value ?? 0 })),
        label: { formatter: '{b}: {c}' }
      }]
    })

    const c4 = echarts.init(chartClubActivityRef.value)
    charts.push(c4)
    const clubNames1 = (data.activityByClub || []).map(i => i.clubName || i.name)
    c4.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: 80, right: 20, top: 10, bottom: 20 },
      xAxis: { type: 'value', minInterval: 1 },
      yAxis: { type: 'category', data: clubNames1 },
      series: [{ data: (data.activityByClub || []).map(i => i.count ?? i.value ?? 0), type: 'bar', itemStyle: { color: '#2b5ce6' }, barMaxWidth: 20 }]
    })

    const c5 = echarts.init(chartClubMemberRef.value)
    charts.push(c5)
    const clubNames2 = (data.memberByClub || []).map(i => i.clubName || i.name)
    c5.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: 80, right: 20, top: 10, bottom: 20 },
      xAxis: { type: 'value', minInterval: 1 },
      yAxis: { type: 'category', data: clubNames2 },
      series: [{ data: (data.memberByClub || []).map(i => i.count ?? i.value ?? 0), type: 'bar', itemStyle: { color: '#52c41a' }, barMaxWidth: 20 }]
    })

    const c6 = echarts.init(chartParticipantRef.value)
    charts.push(c6)
    c6.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 50, right: 20, top: 20, bottom: 30 },
      xAxis: { type: 'category', data: (data.participantsByMonth || []).map(i => i.month) },
      yAxis: { type: 'value', minInterval: 1 },
      series: [{ data: (data.participantsByMonth || []).map(i => i.count ?? i.value ?? 0), type: 'bar', itemStyle: { color: '#1890ff' }, barMaxWidth: 30 }]
    })
  })

  window.addEventListener('resize', handleResize)
}

function handleResize() {
  charts.forEach(c => c.resize())
}

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(c => c.dispose())
})
</script>

<style scoped>
.dashboard {
  min-height: 100%;
}

/* ========== 学生首页样式 ========== */
.stu-welcome {
  position: relative;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 40px 48px;
  border-radius: 20px;
  background: linear-gradient(135deg, #1d4ed8 0%, #0096ff 100%);
  color: #fff;
  margin-bottom: 24px;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(29, 78, 216, 0.2);
}
.stu-welcome::before {
  content: '';
  position: absolute;
  top: -60px;
  right: -20px;
  width: 250px;
  height: 250px;
  background: radial-gradient(circle, rgba(255,255,255,0.15) 0%, rgba(255,255,255,0) 70%);
  border-radius: 50%;
  pointer-events: none;
}
.stu-welcome::after {
  content: '';
  position: absolute;
  bottom: -80px;
  right: 180px;
  width: 180px;
  height: 180px;
  background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0) 70%);
  border-radius: 50%;
  pointer-events: none;
}
.stu-welcome-text {
  position: relative;
  z-index: 1;
}
.stu-welcome h2 {
  margin: 0 0 12px;
  font-size: 28px;
  font-weight: 600;
  letter-spacing: 1px;
}
.stu-welcome p {
  margin: 0;
  opacity: 0.9;
  font-size: 15px;
  letter-spacing: 0.5px;
}
.stu-welcome-date {
  position: relative;
  z-index: 1;
  background: rgba(255,255,255,0.15);
  backdrop-filter: blur(8px);
  padding: 8px 16px;
  border-radius: 30px;
  font-size: 14px;
  font-weight: 500;
  border: 1px solid rgba(255,255,255,0.2);
}

.stu-shortcuts {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}
.shortcut-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 18px;
  cursor: pointer;
  border: 1px solid transparent;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  box-shadow: 0 4px 16px rgba(0,0,0,0.02);
}
.shortcut-card:hover {
  transform: translateY(-4px);
  border-color: rgba(43, 92, 230, 0.3);
  box-shadow: 0 12px 24px rgba(43, 92, 230, 0.08);
}
.shortcut-icon {
  font-size: 28px;
  width: 56px;
  height: 56px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.shortcut-info strong {
  display: block;
  font-size: 16px;
  font-weight: 600;
  color: #1f2329;
  margin-bottom: 4px;
}
.shortcut-info span {
  font-size: 13px;
  color: #8f959e;
}

.stu-panels {
  margin-bottom: 24px;
}
.panel-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px 28px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.02);
  min-height: 380px;
  border: 1px solid #f0f2f5;
  transition: box-shadow 0.3s;
}
.panel-card:hover {
  box-shadow: 0 12px 30px rgba(0,0,0,0.05);
}
.panel-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f2f5;
}
.panel-title {
  font-size: 18px;
  font-weight: 600;
  color: #1f2329;
  position: relative;
  padding-left: 12px;
}
.panel-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 18px;
  background: #2b5ce6;
  border-radius: 2px;
}
.panel-empty {
  text-align: center;
  color: #c0c4cc;
  padding: 60px 0;
  font-size: 14px;
}

.activity-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 0;
  border-bottom: 1px dashed #f0f2f5;
  cursor: pointer;
  transition: background 0.2s;
  border-radius: 8px;
  margin: 0 -12px;
  padding-left: 12px;
  padding-right: 12px;
}
.activity-row:last-child {
  border-bottom: none;
}
.activity-row:hover {
  background: #f7f9fc;
}
.activity-row:hover .activity-name {
  color: var(--primary-color);
}
.activity-name {
  font-size: 15px;
  font-weight: 500;
  color: #1f2329;
  margin-bottom: 8px;
  transition: color 0.2s;
}
.activity-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 13px;
  color: #8f959e;
}
.activity-action {
  opacity: 0;
  transform: translateX(10px);
  transition: all 0.2s;
}
.activity-row:hover .activity-action {
  opacity: 1;
  transform: translateX(0);
}

.announce-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px dashed #f0f2f5;
  cursor: pointer;
  transition: background 0.2s;
  border-radius: 8px;
  margin: 0 -12px;
  padding-left: 12px;
  padding-right: 12px;
}
.announce-row:last-child {
  border-bottom: none;
}
.announce-row:hover {
  background: #f7f9fc;
}
.announce-row:hover .announce-title {
  color: var(--primary-color);
}
.announce-title {
  font-size: 15px;
  font-weight: 500;
  color: #1f2329;
  margin-bottom: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.2s;
  flex: 1;
  padding-right: 20px;
}
.announce-time {
  font-size: 13px;
  color: #8f959e;
}

/* ========== 管理端样式 ========== */
.role-banner {
  margin-bottom: 16px;
  padding: 24px 28px;
  border-radius: 18px;
  color: #fff;
  background: linear-gradient(135deg, #0f5f98, #5ba9d7);
}
.role-banner.teacher {
  background: linear-gradient(135deg, #1d6f6a, #5ec3aa);
}
.role-banner.leader {
  background: linear-gradient(135deg, #1a5da8, #6bb0ff);
}
.role-caption {
  margin: 0 0 8px;
  font-size: 12px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  opacity: 0.88;
}
.role-banner h2 {
  margin: 0 0 8px;
  font-size: 28px;
}
.role-banner span {
  opacity: 0.9;
}
.stat-cards .stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}
.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}
.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}
.stat-icon {
  font-size: 40px;
  opacity: 0.8;
}
.chart-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}
.chart-title {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 8px;
}
.chart-body {
  height: 260px;
}
.chart-body-sm {
  height: 200px;
}
</style>
