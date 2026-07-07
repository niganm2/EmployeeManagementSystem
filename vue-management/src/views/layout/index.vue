<script setup>import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import ParticleBackground from '@/components/animated/ParticleBackground.vue';
import AiAssistant from '@/components/AiAssistant.vue';
const router = useRouter();
const passwordDialogVisible = ref(false);
const passwordForm = ref({
 oldPassword: '',
 newPassword: '',
 confirmPassword: ''
});
const logout = () => {
 ElMessageBox.confirm('确定要退出登录吗？', '提示', {
 confirmButtonText: '确定',
 cancelButtonText: '取消',
 type: 'warning'
 }).then(() => {
 localStorage.removeItem('user');
 ElMessage.success('退出成功');
 router.push('/login');
 }).catch(() => {
 });
};
const showChangePassword = () => {
 passwordDialogVisible.value = true;
 passwordForm.value = {
 oldPassword: '',
 newPassword: '',
 confirmPassword: ''
 };
};
const changePassword = () => {
 if (!passwordForm.value.oldPassword) {
 ElMessage.error('请输入旧密码');
 return;
 }
 if (!passwordForm.value.newPassword) {
 ElMessage.error('请输入新密码');
 return;
 }
 if (passwordForm.value.newPassword.length < 6) {
 ElMessage.error('新密码长度不能少于6位');
 return;
 }
 if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
 ElMessage.error('两次输入的密码不一致');
 return;
 }
 ElMessage.success('密码修改成功，请重新登录');
 localStorage.removeItem('user');
 passwordDialogVisible.value = false;
 router.push('/login');
};
</script>

<template>
  <div class="common-layout">
    <ParticleBackground />
    <el-container>
      <el-header class="header">
        <span class="title">企业员工管理系统</span>
        <span class="right_tool">
          <a href="#" @click.prevent="showChangePassword">
            <el-icon><EditPen /></el-icon> 修改密码
          </a>
          <span class="divider">|</span>
          <a href="#" @click.prevent="logout">
            <el-icon><SwitchButton /></el-icon> 退出登录
          </a>
        </span>
      </el-header>

      <el-container>
        <el-aside width="220px" class="aside">
          <el-menu router :default-active="$route.path">
            <el-menu-item index="/index">
              <el-icon><HomeFilled /></el-icon> 首页
            </el-menu-item>

            <el-sub-menu index="/manage">
              <template #title>
                <el-icon><Menu /></el-icon> 班级学员管理
              </template>
              <el-menu-item index="/clazz">
                <el-icon><HomeFilled /></el-icon>班级管理
              </el-menu-item>
              <el-menu-item index="/stu">
                <el-icon><UserFilled /></el-icon>学员管理
              </el-menu-item>
            </el-sub-menu>

            <el-sub-menu index="/system">
              <template #title>
                <el-icon><Tools /></el-icon>系统信息管理
              </template>
              <el-menu-item index="/dept">
                <el-icon><HelpFilled /></el-icon>部门管理
              </el-menu-item>
              <el-menu-item index="/emp">
                <el-icon><Avatar /></el-icon>员工管理
              </el-menu-item>
            </el-sub-menu>

            <el-sub-menu index="/report">
              <template #title>
                <el-icon><Histogram /></el-icon>数据统计管理
              </template>
              <el-menu-item index="/empReport">
                <el-icon><InfoFilled /></el-icon>员工信息统计
              </el-menu-item>
              <el-menu-item index="/stuReport">
                <el-icon><Share /></el-icon>学员信息统计
              </el-menu-item>
              <el-menu-item index="/log">
                <el-icon><Document /></el-icon>日志信息统计
              </el-menu-item>
            </el-sub-menu>
          </el-menu>
        </el-aside>

        <el-main class="main-content">
          <router-view></router-view>
        </el-main>
      </el-container>

    </el-container>

    <el-dialog v-model="passwordDialogVisible" title="修改密码" width="400px">
      <el-form :model="passwordForm">
        <el-form-item label="旧密码">
          <el-input type="password" v-model="passwordForm.oldPassword" placeholder="请输入旧密码" />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input type="password" v-model="passwordForm.newPassword" placeholder="请输入新密码（至少6位）" />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input type="password" v-model="passwordForm.confirmPassword" placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="passwordDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="changePassword">确定</el-button>
        </div>
      </template>
    </el-dialog>
    
    <AiAssistant />
  </div>
</template>

<style scoped>
.common-layout {
  position: relative;
  height: 100vh;
  background: #f5f7fa;
}

.header {
  background-image: linear-gradient(135deg, #1a365d 0%, #2c5282 50%, #3182ce 100%);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.15);
  position: relative;
  z-index: 10;
}

.title {
  color: white;
  font-size: 24px;
  font-family: 'Microsoft YaHei', sans-serif;
  line-height: 60px;
  font-weight: 600;
  letter-spacing: 3px;
}

.right_tool {
  float: right;
  line-height: 60px;
}

a {
  color: white;
  text-decoration: none;
  margin-left: 20px;
}

.divider {
  color: white;
  margin: 0 20px;
}

.aside {
  width: 220px;
  border-right: 1px solid #ccc;
  height: calc(100vh - 60px);
  overflow-y: auto;
  background: #fff;
  position: relative;
  z-index: 10;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.main-content {
  height: calc(100vh - 60px);
  overflow-y: auto;
  background: transparent;
}

:deep(.el-container) {
  background: transparent;
}

:deep(.el-main) {
  background: transparent;
  padding: 20px;
}
</style>
