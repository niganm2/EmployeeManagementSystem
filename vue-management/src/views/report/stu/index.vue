<script setup>import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue';
import * as echarts from 'echarts';
import { getStuList } from '@/api/stu';
import { getClazzList } from '@/api/clazz';
const clazzChartRef = ref(null);
const statusChartRef = ref(null);
let clazzChartInstance = null;
let statusChartInstance = null;
const stats = ref({
 total: 0,
 studying: 0,
 graduated: 0,
 suspended: 0
});
const clazzStats = ref([]);
const queryStats = async () => {
 const res = await getStuList({ page: 1, pageSize: 1000 });
 if (res.code === 1 || res.code === 200) {
 const list = res.data.rows || res.data;
 stats.value.total = list.length;
 stats.value.studying = list.filter(s => s.status === '在读').length;
 stats.value.graduated = list.filter(s => s.status === '已毕业').length;
 stats.value.suspended = list.filter(s => s.status === '休学').length;
 }
};
const queryClazzStats = async () => {
 const [stuRes, clazzRes] = await Promise.all([
 getStuList({ page: 1, pageSize: 1000 }),
 getClazzList({ page: 1, pageSize: 100 })
 ]);
 if ((stuRes.code === 1 || stuRes.code === 200) && (clazzRes.code === 1 || clazzRes.code === 200)) {
 const stuList = stuRes.data.rows || stuRes.data;
 const clazzList = clazzRes.data.rows || clazzRes.data;
 clazzStats.value = clazzList.map(clazz => ({
 name: clazz.name,
 total: stuList.filter(s => Number(s.clazzId) === Number(clazz.id)).length,
 studying: stuList.filter(s => Number(s.clazzId) === Number(clazz.id) && s.status === '在读').length,
 graduated: stuList.filter(s => Number(s.clazzId) === Number(clazz.id) && s.status === '已毕业').length
 }));
 }
};
const initClazzChart = () => {
 if (!clazzChartRef.value)
 return;
 clazzChartInstance = echarts.init(clazzChartRef.value);
 const option = {
 tooltip: {
 trigger: 'axis',
 axisPointer: {
 type: 'shadow'
 }
 },
 legend: {
 data: ['总人数', '在读', '已毕业'],
 top: '5%'
 },
 grid: {
 left: '3%',
 right: '4%',
 bottom: '3%',
 top: '15%',
 containLabel: true
 },
 xAxis: {
 type: 'category',
 data: clazzStats.value.map(item => item.name) || ['暂无数据'],
 axisLabel: {
 interval: 0,
 rotate: 30
 }
 },
 yAxis: {
 type: 'value',
 name: '人数'
 },
 series: [
 {
 name: '总人数',
 type: 'bar',
 data: clazzStats.value.map(item => item.total) || [0],
 itemStyle: {
 borderRadius: [4, 4, 0, 0],
 color: '#5470c6'
 }
 },
 {
 name: '在读',
 type: 'bar',
 data: clazzStats.value.map(item => item.studying) || [0],
 itemStyle: {
 borderRadius: [4, 4, 0, 0],
 color: '#91cc75'
 }
 },
 {
 name: '已毕业',
 type: 'bar',
 data: clazzStats.value.map(item => item.graduated) || [0],
 itemStyle: {
 borderRadius: [4, 4, 0, 0],
 color: '#fac858'
 }
 }
 ]
 };
 clazzChartInstance.setOption(option);
};
const initStatusChart = () => {
 if (!statusChartRef.value)
 return;
 statusChartInstance = echarts.init(statusChartRef.value);
 const option = {
 tooltip: {
 trigger: 'item',
 formatter: '{b}: {c}人 ({d}%)'
 },
 legend: {
 orient: 'vertical',
 right: '5%',
 top: 'center'
 },
 series: [
 {
 name: '学员状态',
 type: 'pie',
 radius: ['40%', '70%'],
 center: ['35%', '50%'],
 avoidLabelOverlap: false,
 itemStyle: {
 borderRadius: 10,
 borderColor: '#fff',
 borderWidth: 2
 },
 label: {
 show: false,
 position: 'center'
 },
 emphasis: {
 label: {
 show: true,
 fontSize: 18,
 fontWeight: 'bold'
 }
 },
 labelLine: {
 show: false
 },
 data: [
 { value: stats.value.studying, name: '在读', itemStyle: { color: '#91cc75' } },
 { value: stats.value.graduated, name: '已毕业', itemStyle: { color: '#5470c6' } },
 { value: stats.value.suspended, name: '休学', itemStyle: { color: '#fac858' } }
 ].filter(item => item.value > 0).length > 0
 ? [
 { value: stats.value.studying, name: '在读', itemStyle: { color: '#91cc75' } },
 { value: stats.value.graduated, name: '已毕业', itemStyle: { color: '#5470c6' } },
 { value: stats.value.suspended, name: '休学', itemStyle: { color: '#fac858' } }
 ]
 : [{ name: '暂无数据', value: 1 }]
 }
 ]
 };
 statusChartInstance.setOption(option);
};
const handleResize = () => {
 clazzChartInstance?.resize();
 statusChartInstance?.resize();
};
watch([stats, clazzStats], () => {
 nextTick(() => {
 initClazzChart();
 initStatusChart();
 });
}, { deep: true });
onMounted(async () => {
 await Promise.all([queryStats(), queryClazzStats()]);
 nextTick(() => {
 initClazzChart();
 initStatusChart();
 });
 window.addEventListener('resize', handleResize);
});
onUnmounted(() => {
 window.removeEventListener('resize', handleResize);
 clazzChartInstance?.dispose();
 statusChartInstance?.dispose();
});
</script>

<template>
  <div class="container">
    <h1>学员信息统计</h1>
    
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon total-icon">
          <el-icon><User /></el-icon>
        </div>
        <div class="stat-info">
          <p class="stat-value">{{ stats.total }}</p>
          <p class="stat-label">学员总数</p>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon studying-icon">
          <el-icon><BookOpen /></el-icon>
        </div>
        <div class="stat-info">
          <p class="stat-value">{{ stats.studying }}</p>
          <p class="stat-label">在读学员</p>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon graduated-icon">
          <el-icon><Trophy /></el-icon>
        </div>
        <div class="stat-info">
          <p class="stat-value">{{ stats.graduated }}</p>
          <p class="stat-label">已毕业</p>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon suspended-icon">
          <el-icon><Clock /></el-icon>
        </div>
        <div class="stat-info">
          <p class="stat-value">{{ stats.suspended }}</p>
          <p class="stat-label">休学</p>
        </div>
      </div>
    </div>

    <div class="charts-container">
      <div class="chart-card">
        <h3>各班学员统计</h3>
        <div ref="clazzChartRef" class="chart-content"></div>
      </div>

      <div class="chart-card">
        <h3>学员状态分布</h3>
        <div ref="statusChartRef" class="chart-content"></div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.container {
  padding: 20px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 12px;
  padding: 25px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  margin-right: 20px;
}

.total-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.studying-icon {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  color: #fff;
}

.graduated-icon {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
  color: #fff;
}

.suspended-icon {
  background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%);
  color: #fff;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #333;
  margin: 0;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin: 5px 0 0 0;
}

.charts-container {
  display: flex;
  gap: 20px;
}

.chart-card {
  flex: 1;
  background: #fff;
  border-radius: 12px;
  padding: 25px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.chart-card h3 {
  font-size: 18px;
  color: #333;
  margin-bottom: 20px;
}

.chart-content {
  height: 350px;
}
</style>