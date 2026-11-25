<template>
  <div class="analysis-page">
    <div class="analysis-toolbar">
      <div>
        <h2 class="page-title">数据分析看板</h2>
        <p class="page-subtitle">在一屏内查看参与率、活跃度与活动效果</p>
      </div>
      <el-button type="warning" @click="handleExport">导出分析报表</el-button>
    </div>

    <div class="analysis-grid">
      <section class="chart-card card-trend">
        <div class="chart-head">
          <div class="chart-title">月度报名数与签到数趋势</div>
          <span class="chart-tag">参与率分析</span>
        </div>
        <div ref="chart3Ref" class="chart-canvas"></div>
      </section>

      <section class="chart-card card-club">
        <div class="chart-head">
          <div class="chart-title">各社团活动参与率</div>
          <span class="chart-tag">参与率分析</span>
        </div>
        <div ref="chart1Ref" class="chart-canvas"></div>
      </section>

      <section class="chart-card card-rank">
        <div class="chart-head">
          <div class="chart-title">学生参与频次排名 TOP20</div>
          <span class="chart-tag">活跃度分析</span>
        </div>
        <div ref="chart4Ref" class="chart-canvas"></div>
      </section>

      <section class="chart-card card-major">
        <div class="chart-head">
          <div class="chart-title">按专业参与频次</div>
          <span class="chart-tag">活跃度分析</span>
        </div>
        <div ref="chart5Ref" class="chart-canvas"></div>
      </section>

      <section class="chart-card card-grade">
        <div class="chart-head">
          <div class="chart-title">按年级参与频次</div>
          <span class="chart-tag">活跃度分析</span>
        </div>
        <div ref="chart6Ref" class="chart-canvas"></div>
      </section>

      <section class="chart-card card-time">
        <div class="chart-head">
          <div class="chart-title">按举办时段参与人数分布</div>
          <span class="chart-tag">活动效果分析</span>
        </div>
        <div ref="chart7Ref" class="chart-canvas"></div>
      </section>

      <section class="chart-card card-quality">
        <div class="chart-head">
          <div class="chart-title">活动质量评估</div>
          <span class="chart-tag">活动效果分析</span>
        </div>
        <div ref="chart8Ref" class="chart-canvas"></div>
      </section>

      <section class="chart-card card-type">
        <div class="chart-head">
          <div class="chart-title">各活动类型参与率</div>
          <span class="chart-tag">参与率分析</span>
        </div>
        <div ref="chart2Ref" class="chart-canvas"></div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import axios from 'axios'
import request from '@/utils/request'

const chart1Ref = ref()
const chart2Ref = ref()
const chart3Ref = ref()
const chart4Ref = ref()
const chart5Ref = ref()
const chart6Ref = ref()
const chart7Ref = ref()
const chart8Ref = ref()

let charts = []

function baseGrid(left = 56, right = 24, top = 30, bottom = 34) {
  return { left, right, top, bottom, containLabel: true }
}

onMounted(async () => {
  try {
    const res = await request.get('/api/analysis/stats')
    renderCharts(res.data)
  } catch(e) { console.error(e) }
})

function renderCharts(data) {
  nextTick(() => {
    // 1. 各社团参与率
    const c1 = echarts.init(chart1Ref.value)
    charts.push(c1)
    const clubData = data.participationByClub || []
    c1.setOption({
      tooltip:{trigger:'axis',axisPointer:{type:'shadow'}},
      grid: baseGrid(110, 28, 22, 18),
      xAxis:{type:'value',max:100,name:'%',nameGap:12},
      yAxis:{type:'category',data:clubData.map(i=>i.clubName),axisLabel:{fontSize:11,overflow:'truncate',width:88}},
      series:[{
        data:clubData.map(i=>i.totalSlots>0?Math.round(i.totalReg/i.totalSlots*1000)/10:0),
        type:'bar',itemStyle:{color:'#2b5ce6'},barMaxWidth:18,
        label:{show:true,position:'right',formatter:'{c}%'}
      }]
    })

    // 2. 各类型参与率
    const c2 = echarts.init(chart2Ref.value)
    charts.push(c2)
    const typeData = data.participationByType || []
    c2.setOption({
      tooltip:{trigger:'item',formatter:'{b}: {c}%'},
      legend:{bottom:4,type:'scroll',itemWidth:10,itemHeight:10,textStyle:{fontSize:11}},
      series:[{
        type:'pie',radius:['30%','55%'],center:['50%','42%'],
        data:typeData.map(i=>({name:i.typeName,value:i.totalSlots>0?Math.round(i.totalReg/i.totalSlots*1000)/10:0})),
        label:{formatter:'{b}\n{c}%',fontSize:11}
      }]
    })

    // 3. 月度报名+签到趋势
    const c3 = echarts.init(chart3Ref.value)
    charts.push(c3)
    const monthData = data.monthlyRegAndCheckin || []
    c3.setOption({
      tooltip:{trigger:'axis'},
      legend:{data:['报名数','签到数'],top:2,right:12,textStyle:{fontSize:11}},
      grid: baseGrid(42, 18, 42, 26),
      xAxis:{type:'category',data:monthData.map(i=>i.month),axisLabel:{fontSize:11}},
      yAxis:{type:'value',minInterval:1},
      series:[
        {name:'报名数',data:monthData.map(i=>i.regCount),type:'line',smooth:true,itemStyle:{color:'#2b5ce6'},areaStyle:{color:'rgba(43,92,230,0.1)'}},
        {name:'签到数',data:monthData.map(i=>i.checkinCount),type:'line',smooth:true,itemStyle:{color:'#52c41a'},areaStyle:{color:'rgba(82,196,26,0.1)'}}
      ]
    })

    // 4. 学生排名
    const c4 = echarts.init(chart4Ref.value)
    charts.push(c4)
    const rankData = (data.studentRanking || []).reverse()
    c4.setOption({
      tooltip:{trigger:'axis',axisPointer:{type:'shadow'}},
      grid: baseGrid(128, 22, 24, 16),
      xAxis:{type:'value',minInterval:1},
      yAxis:{type:'category',data:rankData.map(i=>i.studentName+'('+i.studentNo+')'),axisLabel:{fontSize:10,overflow:'truncate',width:118}},
      series:[{data:rankData.map(i=>i.participationCount),type:'bar',itemStyle:{color:'#1890ff'},barMaxWidth:14}]
    })

    // 5. 按专业
    const c5 = echarts.init(chart5Ref.value)
    charts.push(c5)
    const majorData = data.byMajor || []
    c5.setOption({
      tooltip:{trigger:'axis',axisPointer:{type:'shadow'}},
      grid: baseGrid(112, 18, 22, 16),
      xAxis:{type:'value',minInterval:1},
      yAxis:{type:'category',data:majorData.map(i=>i.major),axisLabel:{fontSize:10,overflow:'truncate',width:98}},
      series:[{data:majorData.map(i=>i.count),type:'bar',itemStyle:{color:'#faad14'},barMaxWidth:14}]
    })

    // 6. 按年级
    const c6 = echarts.init(chart6Ref.value)
    charts.push(c6)
    const gradeData = data.byGrade || []
    c6.setOption({
      tooltip:{trigger:'axis'},
      grid: baseGrid(40, 16, 22, 20),
      xAxis:{type:'category',data:gradeData.map(i=>i.grade),axisLabel:{fontSize:11}},
      yAxis:{type:'value',minInterval:1},
      series:[{data:gradeData.map(i=>i.count),type:'bar',itemStyle:{color:'#722ed1'},barMaxWidth:30}]
    })

    // 7. 按时段
    const c7 = echarts.init(chart7Ref.value)
    charts.push(c7)
    const timeData = data.byTimeSlot || []
    c7.setOption({
      tooltip:{trigger:'axis'},
      grid: baseGrid(44, 18, 28, 24),
      xAxis:{type:'category',data:timeData.map(i=>i.timeSlot),name:'时段',nameGap:12,axisLabel:{fontSize:11}},
      yAxis:{type:'value',minInterval:1,name:'人次',nameGap:12},
      series:[{data:timeData.map(i=>i.count),type:'bar',itemStyle:{color:'#13c2c2'},barMaxWidth:25}]
    })

    // 8. 活动质量（报名率vs签到率散点图）
    const c8 = echarts.init(chart8Ref.value)
    charts.push(c8)
    const qualityData = data.qualityAnalysis || []
    const scatterData = qualityData.filter(i=>i.maxParticipants>0).map(i=>({
      value:[
        Math.round(i.regCount/i.maxParticipants*1000)/10,
        i.checkinTotal>0?Math.round(i.checkinDone/i.checkinTotal*1000)/10:0
      ],
      name:i.activityName
    }))
    c8.setOption({
      tooltip:{trigger:'item',formatter:p=>`${p.data.name}<br/>报名率: ${p.data.value[0]}%<br/>签到率: ${p.data.value[1]}%`},
      grid: baseGrid(46, 18, 26, 26),
      xAxis:{type:'value',name:'报名率(%)',max:100,nameGap:12},
      yAxis:{type:'value',name:'签到率(%)',max:100,nameGap:12},
      series:[{type:'scatter',data:scatterData,symbolSize:12,itemStyle:{color:'#2b5ce6'}}]
    })

    window.addEventListener('resize', handleResize)
  })
}

function handleResize() { charts.forEach(c=>c.resize()) }

async function handleExport(){
  const res = await axios.get('/api/analysis/export', {
    responseType: 'blob',
    headers: { Authorization: localStorage.getItem('token') || '' }
  })
  const link = document.createElement('a')
  const url = window.URL.createObjectURL(new Blob([res.data]))
  link.href = url
  link.download = '数据分析报表.xlsx'
  link.click()
  window.URL.revokeObjectURL(url)
}

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(c=>c.dispose())
})
</script>

<style scoped>
.analysis-page{
  height:calc(100vh - 112px);
  display:flex;
  flex-direction:column;
  gap:14px;
  overflow:hidden;
}
.analysis-toolbar{
  display:flex;
  align-items:center;
  justify-content:space-between;
  gap:16px;
}
.page-title{
  margin:0;
  font-size:22px;
  line-height:1.2;
  color:#1f2937;
}
.page-subtitle{
  margin:4px 0 0;
  font-size:13px;
  color:#6b7280;
}
.analysis-grid{
  flex:1;
  min-height:0;
  display:grid;
  grid-template-columns:repeat(12, minmax(0, 1fr));
  grid-template-rows:repeat(4, minmax(0, 1fr));
  gap:14px;
}
.chart-card{
  min-width:0;
  min-height:0;
  display:flex;
  flex-direction:column;
  background:linear-gradient(180deg, #ffffff 0%, #f8fbff 100%);
  border:1px solid #e6eef8;
  border-radius:14px;
  padding:12px 14px;
  box-shadow:0 10px 30px rgba(15, 23, 42, 0.06);
  overflow:hidden;
}
.chart-head{
  display:flex;
  align-items:center;
  justify-content:space-between;
  gap:10px;
  margin-bottom:6px;
}
.chart-title{
  min-width:0;
  font-size:14px;
  font-weight:600;
  color:#0f172a;
  white-space:nowrap;
  overflow:hidden;
  text-overflow:ellipsis;
}
.chart-tag{
  flex-shrink:0;
  padding:2px 8px;
  border-radius:999px;
  background:#edf4ff;
  color:#2b5ce6;
  font-size:11px;
}
.chart-canvas{
  flex:1;
  min-height:0;
}
.card-trend{grid-column:span 7;grid-row:span 1}
.card-club{grid-column:span 5;grid-row:span 1}
.card-rank{grid-column:span 6;grid-row:span 2}
.card-major{grid-column:span 6;grid-row:span 1}
.card-grade{grid-column:span 3;grid-row:span 1}
.card-time{grid-column:span 3;grid-row:span 1}
.card-quality{grid-column:span 6;grid-row:span 1}
.card-type{grid-column:span 3;grid-row:span 1}

@media (max-width: 1400px) {
  .analysis-page{height:auto;overflow:visible}
  .analysis-grid{grid-template-columns:repeat(2, minmax(0, 1fr));grid-template-rows:none;auto-rows:300px}
  .card-trend,.card-club,.card-rank,.card-major,.card-grade,.card-time,.card-quality,.card-type{grid-column:span 1;grid-row:span 1}
}

@media (max-width: 900px) {
  .analysis-toolbar{flex-direction:column;align-items:flex-start}
  .analysis-grid{grid-template-columns:1fr;auto-rows:280px}
}
</style>
