<script setup>import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue';
import * as echarts from 'echarts';
import { getEmpJobData, getEmpGenderData, getEmpDeptData, getEmpEntryData } from '@/api/report';
const jobChartRef = ref(null);
const genderChartRef = ref(null);
const deptChartRef = ref(null);
const entryChartRef = ref(null);
let jobChartInstance = null;
let genderChartInstance = null;
let deptChartInstance = null;
let entryChartInstance = null;
const jobData = ref([]);
const genderData = ref([]);
const deptData = ref([]);
const entryData = ref([]);
const jobChartData = ref([]);
const queryJobData = async () => {
 const res = await getEmpJobData();
 if (res.code === 1 || res.code === 200) {
 jobData.value = res.data;
 if (res.data && res.data.jobList && res.data.dataList && res.data.jobList.length > 0) {
 jobChartData.value = res.data.jobList.map((name, index) => ({
 name,
 value: res.data.dataList[index] || 0
 }));
 } else {
 jobChartData.value = [
 { name: '班主任', value: 0 },
 { name: '讲师', value: 0 },
 { name: '学工主管', value: 0 },
 { name: '教研主管', value: 0 },
 { name: '咨询师', value: 0 }
 ];
 }
 }
};
const queryGenderData = async () => {
 const res = await getEmpGenderData();
 if (res.code === 1 || res.code === 200) {
 if (res.data && res.data.length > 0) {
 genderData.value = res.data;
 } else {
 genderData.value = [
 { name: '男性员工', value: 0 },
 { name: '女性员工', value: 0 }
 ];
 }
 }
};
const queryDeptData = async () => {
 const res = await getEmpDeptData();
 if (res.code === 1 || res.code === 200) {
 if (res.data && res.data.length > 0) {
 deptData.value = res.data;
 } else {
 deptData.value = [
 { name: '研发部', value: 0 },
 { name: '市场部', value: 0 },
 { name: '人事部', value: 0 },
 { name: '财务部', value: 0 }
 ];
 }
 }
};
const queryEntryData = async () => {
 const res = await getEmpEntryData();
 if (res.code === 1 || res.code === 200) {
 if (res.data && res.data.length > 0) {
 entryData.value = res.data;
 } else {
 const now = new Date();
 entryData.value = [
 { name: `${now.getFullYear()}-01`, value: 0 },
 { name: `${now.getFullYear()}-02`, value: 0 },
 { name: `${now.getFullYear()}-03`, value: 0 },
 { name: `${now.getFullYear()}-04`, value: 0 },
 { name: `${now.getFullYear()}-05`, value: 0 },
 { name: `${now.getFullYear()}-06`, value: 0 }
 ];
 }
 }
};
const initJobChart = () => {
 if (!jobChartRef.value) return;
 if (jobChartInstance) jobChartInstance.dispose();
 jobChartInstance = echarts.init(jobChartRef.value);
 const option = {
 tooltip: { trigger: 'item', formatter: '{b}: {c}人 ({d}%)' },
 legend: { orient: 'vertical', right: '5%', top: 'center', itemWidth: 12, itemHeight: 12, textStyle: { fontSize: 12 } },
 series: [{
 name: '职位分布', type: 'pie', radius: ['45%', '75%'], center: ['35%', '50%'],
 itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
 label: { show: false },
 emphasis: { label: { show: true, fontSize: 16, fontWeight: 'bold' } },
 labelLine: { show: false },
 data: jobChartData.value.length > 0 ? jobChartData.value : [{ name: '暂无数据', value: 1 }]
 }]
 };
 jobChartInstance.setOption(option);
};
const initGenderChart = () => {
 if (!genderChartRef.value) return;
 if (genderChartInstance) genderChartInstance.dispose();
 genderChartInstance = echarts.init(genderChartRef.value);
 const option = {
 tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
 grid: { left: '6%', right: '6%', bottom: '8%', top: '15%', containLabel: true },
 xAxis: { type: 'category', data: genderData.value.map(item => item.name) || ['暂无数据'], axisLabel: { fontSize: 12 } },
 yAxis: { type: 'value', name: '人数', nameTextStyle: { fontSize: 12 }, axisLabel: { fontSize: 12 } },
 series: [{
 name: '人数', type: 'bar', barWidth: '50%',
 data: genderData.value.map(item => item.value) || [0],
 itemStyle: { borderRadius: [6, 6, 0, 0], color: (params) => ['#5470c6', '#91cc75'][params.dataIndex % 2] }
 }]
 };
 genderChartInstance.setOption(option);
};
const initDeptChart = () => {
 if (!deptChartRef.value) return;
 if (deptChartInstance) deptChartInstance.dispose();
 deptChartInstance = echarts.init(deptChartRef.value);
 const option = {
 tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
 grid: { left: '8%', right: '6%', bottom: '15%', top: '12%', containLabel: true },
 xAxis: { type: 'category', data: deptData.value.map(item => item.name) || ['暂无数据'], axisLabel: { fontSize: 11, rotate: 20 } },
 yAxis: { type: 'value', name: '人数', nameTextStyle: { fontSize: 12 }, axisLabel: { fontSize: 12 } },
 series: [{
 name: '人数', type: 'bar', barWidth: '45%',
 data: deptData.value.map(item => item.value) || [0],
 itemStyle: { borderRadius: [6, 6, 0, 0], color: '#fac858' }
 }]
 };
 deptChartInstance.setOption(option);
};
const initEntryChart = () => {
 if (!entryChartRef.value) return;
 if (entryChartInstance) entryChartInstance.dispose();
 entryChartInstance = echarts.init(entryChartRef.value);
 const option = {
 tooltip: { trigger: 'axis' },
 grid: { left: '8%', right: '6%', bottom: '18%', top: '12%', containLabel: true },
 xAxis: { type: 'category', boundaryGap: false, data: entryData.value.map(item => item.name) || ['暂无数据'], axisLabel: { fontSize: 11, rotate: 30 } },
 yAxis: { type: 'value', name: '人数', nameTextStyle: { fontSize: 12 }, axisLabel: { fontSize: 12 } },
 series: [{
 name: '入职人数', type: 'line', smooth: true,
 data: entryData.value.map(item => item.value) || [0],
 lineStyle: { color: '#91cc75', width: 2.5 },
 areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(145, 204, 117, 0.4)' }, { offset: 1, color: 'rgba(145, 204, 117, 0.05)' }]) },
 symbol: 'circle', symbolSize: 6
 }]
 };
 entryChartInstance.setOption(option);
};
const handleResize = () => {
 jobChartInstance?.resize();
 genderChartInstance?.resize();
 deptChartInstance?.resize();
 entryChartInstance?.resize();
};
watch([jobChartData, genderData, deptData, entryData], () => {
 nextTick(() => {
 initJobChart();
 initGenderChart();
 initDeptChart();
 initEntryChart();
 });
}, { deep: true });
onMounted(async () => {
 await Promise.all([queryJobData(), queryGenderData(), queryDeptData(), queryEntryData()]);
 nextTick(() => {
 initJobChart();
 initGenderChart();
 initDeptChart();
 initEntryChart();
 });
 window.addEventListener('resize', handleResize);
});
onUnmounted(() => {
 window.removeEventListener('resize', handleResize);
 jobChartInstance?.dispose();
 genderChartInstance?.dispose();
 deptChartInstance?.dispose();
 entryChartInstance?.dispose();
});
</script>

<template>
  <div class="container">
    <h1>员工信息统计</h1>
    
    <div class="charts-grid">
      <div class="chart-card">
        <h3>职位分布统计</h3>
        <div ref="jobChartRef" class="chart-content"></div>
      </div>

      <div class="chart-card">
        <h3>性别分布统计</h3>
        <div ref="genderChartRef" class="chart-content"></div>
      </div>

      <div class="chart-card">
        <h3>部门分布统计</h3>
        <div ref="deptChartRef" class="chart-content"></div>
      </div>

      <div class="chart-card">
        <h3>入职时间统计</h3>
        <div ref="entryChartRef" class="chart-content"></div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.container {
  padding: 15px;
  box-sizing: border-box;
  width: 100%;
  min-width: 0;
}

.charts-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
  margin-top: 15px;
  width: 100%;
  box-sizing: border-box;
}

.chart-card {
  background: #fff;
  border-radius: 10px;
  padding: 15px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  box-sizing: border-box;
  min-width: 0;
  margin-bottom: 10px;
}

.chart-card h3 {
  margin-bottom: 12px;
  font-size: 15px;
  color: #333;
}

.chart-content {
  height: 250px;
  width: 100%;
}
</style>
