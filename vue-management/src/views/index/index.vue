<script setup>import { ref, onMounted } from 'vue';
import { getDeptList } from '@/api/dept';
import { getEmpList } from '@/api/emp';
import { getClazzList } from '@/api/clazz';
import { getLogList } from '@/api/log';
import GlowCard from '@/components/animated/GlowCard.vue';
import FadeIn from '@/components/animated/FadeIn.vue';
const stats = ref({
 empCount: 0,
 deptCount: 0,
 clazzCount: 0,
 logCount: 0
});
const quickStats = async () => {
 const [deptRes, empRes, clazzRes, logRes] = await Promise.all([
 getDeptList(),
 getEmpList({ page: 1, pageSize: 1 }),
 getClazzList({ page: 1, pageSize: 1 }),
 getLogList()
 ]);
 if (deptRes.code === 1 || deptRes.code === 200) {
 stats.value.deptCount = deptRes.data.length || 0;
 }
 if (empRes.code === 1 || empRes.code === 200) {
 stats.value.empCount = empRes.data.total || (empRes.data.length || 0);
 }
 if (clazzRes.code === 1 || clazzRes.code === 200) {
 stats.value.clazzCount = clazzRes.data.total || (clazzRes.data.length || 0);
 }
 if (logRes.code === 1 || logRes.code === 200) {
 stats.value.logCount = logRes.data.length || 0;
 }
};
onMounted(() => {
 quickStats();
});
</script>

<template>
  <div class="dashboard">
    <div class="welcome-section">
      <h1>欢迎来到企业员工管理系统</h1>
      <p>高效管理企业员工信息，提升工作效率</p>
    </div>
    
    <div class="stats-grid">
      <FadeIn :delay="100">
        <GlowCard color="purple">
          <div class="stat-card-inner">
            <div class="stat-icon emp-icon">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ stats.empCount }}</p>
              <p class="stat-label">员工总数</p>
            </div>
          </div>
        </GlowCard>
      </FadeIn>
      
      <FadeIn :delay="200">
        <GlowCard color="pink">
          <div class="stat-card-inner">
            <div class="stat-icon dept-icon">
              <el-icon><OfficeBuilding /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ stats.deptCount }}</p>
              <p class="stat-label">部门数量</p>
            </div>
          </div>
        </GlowCard>
      </FadeIn>
      
      <FadeIn :delay="300">
        <GlowCard color="blue">
          <div class="stat-card-inner">
            <div class="stat-icon clazz-icon">
              <el-icon><School /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ stats.clazzCount }}</p>
              <p class="stat-label">班级数量</p>
            </div>
          </div>
        </GlowCard>
      </FadeIn>
      
      <FadeIn :delay="400">
        <GlowCard color="green">
          <div class="stat-card-inner">
            <div class="stat-icon log-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ stats.logCount }}</p>
              <p class="stat-label">操作日志</p>
            </div>
          </div>
        </GlowCard>
      </FadeIn>
    </div>

    <div class="quick-links">
      <h3>快捷操作</h3>
      <div class="links-grid">
        <router-link to="/emp" class="link-card">
          <el-icon><UserFilled /></el-icon>
          <span>员工管理</span>
        </router-link>
        <router-link to="/dept" class="link-card">
          <el-icon><HelpFilled /></el-icon>
          <span>部门管理</span>
        </router-link>
        <router-link to="/clazz" class="link-card">
          <el-icon><HomeFilled /></el-icon>
          <span>班级管理</span>
        </router-link>
        <router-link to="/empReport" class="link-card">
          <el-icon><Histogram /></el-icon>
          <span>数据统计</span>
        </router-link>
      </div>
    </div>
  </div>
</template>

<style scoped>
.dashboard {
  padding: 30px;
}

.welcome-section {
  text-align: center;
  margin-bottom: 40px;
}

.welcome-section h1 {
  font-size: 36px;
  color: #333;
  margin-bottom: 10px;
}

.welcome-section p {
  font-size: 16px;
  color: #666;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 40px;
}

.stat-card-inner {
  display: flex;
  align-items: center;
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

.emp-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.dept-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: #fff;
}

.clazz-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: #fff;
}

.log-icon {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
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

.quick-links {
  background: #fff;
  border-radius: 12px;
  padding: 25px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.quick-links h3 {
  font-size: 18px;
  color: #333;
  margin-bottom: 20px;
}

.links-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 15px;
}

.link-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 25px;
  background: #f8f9fa;
  border-radius: 10px;
  text-decoration: none;
  color: #333;
  transition: all 0.3s;
}

.link-card:hover {
  background: #e9ecef;
  transform: translateY(-3px);
}

.link-card el-icon {
  font-size: 32px;
  margin-bottom: 10px;
  color: #409eff;
}

.link-card span {
  font-size: 14px;
}
</style>
