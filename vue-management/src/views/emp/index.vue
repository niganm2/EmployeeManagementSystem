<script setup>import { ref, reactive, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { getEmpList, addEmpApi, getEmpById, updateEmpApi, deleteEmpApi, getDeptListApi } from '@/api/emp';
import request from '@/utils/request';
const tableData = ref([]);
const total = ref(0);
const page = ref(1);
const pageSize = ref(10);
const dialogFormVisible = ref(false);
const formTitle = ref('');
const deptList = ref([]);
const selectedIds = ref([]);
const multipleTableRef = ref(null);
const jobOptions = [
 { label: '班主任', value: 1 },
 { label: '讲师', value: 2 },
 { label: '学工主管', value: 3 },
 { label: '教研主管', value: 4 },
 { label: '咨询师', value: 5 }
];
const emp = reactive({
 id: null,
 username: '',
 password: '',
 name: '',
 gender: 1,
 phone: '',
 job: 1,
 salary: '',
 image: '',
 entryDate: '',
 deptId: ''
});
const searchForm = reactive({
 name: '',
 deptId: '',
 job: ''
});
const rules = {
 username: [
 { required: true, message: '用户名不能为空', trigger: 'blur' }
 ],
 name: [
 { required: true, message: '姓名不能为空', trigger: 'blur' }
 ],
 phone: [
 { required: true, message: '手机号不能为空', trigger: 'blur' },
 { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
 ],
 salary: [
 { required: true, message: '薪资不能为空', trigger: 'blur' }
 ],
 entryDate: [
 { required: true, message: '入职日期不能为空', trigger: 'blur' }
 ]
};
const ruleFormRef = ref(null);
const query = async () => {
 const params = {
 page: page.value,
 pageSize: pageSize.value,
 ...searchForm
 };
 const res = await getEmpList(params);
 if (res.code === 1 || res.code === 200) {
 tableData.value = res.data.rows || res.data;
 total.value = res.data.total || tableData.value.length;
 }
};
const getDepts = async () => {
 const res = await getDeptListApi();
 if (res.code === 1 || res.code === 200) {
 deptList.value = res.data;
 }
};
const addEmp = () => {
 formTitle.value = '+新增员工';
 dialogFormVisible.value = true;
 Object.assign(emp, {
 id: null,
 username: '',
 password: '',
 name: '',
 gender: 1,
 phone: '',
 job: 1,
 salary: '',
 image: '',
 entryDate: '',
 deptId: ''
 });
 ruleFormRef.value?.clearValidate();
};
const handleAvatarUpload = async (options) => {
 const formData = new FormData();
 formData.append('file', options.file);
 try {
 const res = await request.post('/upload', formData, {
 headers: { 'Content-Type': 'multipart/form-data' }
 });
 if (res.code === 1 || res.code === 200) {
 emp.image = res.data;
 options.onSuccess(res, options.file);
 } else {
 ElMessage.error('上传失败');
 options.onError(new Error('上传失败'));
 }
 } catch (err) {
 ElMessage.error('上传失败');
 options.onError(err);
 }
};
const removeAvatar = () => {
 emp.image = '';
};
const save = async () => {
 if (!ruleFormRef.value)
 return;
 try {
 const valid = await ruleFormRef.value.validate();
 if (!valid) {
 ElMessage.error('请填写正确的信息');
 return;
 }
 let res;
 let tipText = '';
 if (emp.id) {
 res = await updateEmpApi(emp);
 tipText = '修改成功';
 }
 else {
 res = await addEmpApi(emp);
 tipText = '添加成功';
 }
 if (res.code === 1 || res.code === 200) {
 dialogFormVisible.value = false;
 ElMessage.success(tipText);
 query();
 }
 else {
 ElMessage.error(res.message || '操作失败');
 }
 }
 catch (err) {
 ElMessage.error('请填写正确的信息');
 }
};
const edit = async (id) => {
 formTitle.value = '编辑员工';
 ruleFormRef.value?.clearValidate();
 dialogFormVisible.value = true;
 const res = await getEmpById(id);
 if (res.code === 1 || res.code === 200) {
 Object.assign(emp, res.data);
 emp.gender = Number(emp.gender);
 }
};
const deleteById = (id) => {
 ElMessageBox.confirm('您确认删除该员工吗？', '提示', {
 confirmButtonText: '确定',
 cancelButtonText: '取消',
 type: 'warning'
 }).then(async () => {
 const res = await deleteEmpApi([id]);
 if (res.code === 1 || res.code === 200) {
 ElMessage.success('删除成功');
 query();
 }
 else {
 ElMessage.error(res.message || '删除失败');
 }
 }).catch(() => {
 ElMessage.info('已取消删除');
 });
};
const handleSelectionChange = (selection) => {
 selectedIds.value = selection.map(item => item.id);
};
const deleteBatch = () => {
 if (selectedIds.value.length === 0) {
 ElMessage.warning('请先选择要删除的员工');
 return;
 }
 ElMessageBox.confirm(`您确认删除选中的 ${selectedIds.value.length} 名员工吗？`, '提示', {
 confirmButtonText: '确定',
 cancelButtonText: '取消',
 type: 'warning'
 }).then(async () => {
 const res = await deleteEmpApi(selectedIds.value);
 if (res.code === 1 || res.code === 200) {
 ElMessage.success('删除成功');
 multipleTableRef.value?.clearSelection();
 query();
 }
 else {
 ElMessage.error(res.message || '删除失败');
 }
 }).catch(() => {
 ElMessage.info('已取消删除');
 });
};
const handleSizeChange = (val) => {
 pageSize.value = val;
 query();
};
const handleCurrentChange = (val) => {
 page.value = val;
 query();
};
const handleSearch = () => {
 page.value = 1;
 query();
};
const resetSearch = () => {
 Object.assign(searchForm, { name: '', deptId: '', job: '' });
 page.value = 1;
 query();
};
onMounted(() => {
 query();
 getDepts();
});
</script>

<template>
  <div class="container">
    <h1>员工管理</h1>

    <div class="search-form">
      <el-form :model="searchForm" inline>
        <el-form-item label="姓名">
          <el-input v-model="searchForm.name" placeholder="请输入姓名" clearable />
        </el-form-item>
        <el-form-item label="部门">
          <el-select v-model="searchForm.deptId" placeholder="请选择部门" clearable>
            <el-option v-for="dept in deptList" :key="dept.id" :label="dept.name" :value="dept.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="职位">
          <el-select v-model="searchForm.job" placeholder="请选择职位" clearable>
            <el-option v-for="job in jobOptions" :key="job.value" :label="job.label" :value="job.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-tool">
      <el-button type="primary" @click="addEmp">+ 新增员工</el-button>
      <el-button type="danger" @click="deleteBatch" :disabled="selectedIds.length === 0">批量删除</el-button>
    </div>

    <el-table :data="tableData" border style="width: 100%" ref="multipleTableRef" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column type="index" label="序号" width="80" align="center" />
      <el-table-column label="头像" width="80" align="center">
        <template #default="scope">
          <img v-if="scope.row.image" :src="scope.row.image" class="emp-avatar" />
          <div v-else class="default-avatar">{{ scope.row.name?.slice(0, 1) || '?' }}</div>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="姓名" width="120" align="center" />
      <el-table-column prop="username" label="用户名" width="150" align="center" />
      <el-table-column prop="gender" label="性别" width="80" align="center">
        <template #default="scope">{{ scope.row.gender === 1 ? '男' : '女' }}</template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" width="160" align="center" />
      <el-table-column prop="job" label="职位" width="130" align="center">
        <template #default="scope">
          {{ jobOptions.find(j => j.value === scope.row.job)?.label || '' }}
        </template>
      </el-table-column>
      <el-table-column prop="salary" label="薪资（元）" width="120" align="center" />
      <el-table-column prop="deptName" label="部门" width="120" align="center" />
      <el-table-column prop="entryDate" label="入职日期" width="150" align="center" />
      <el-table-column label="操作" width="200" align="center">
        <template #default="scope">
          <el-button type="primary" size="small" @click="edit(scope.row.id)">编辑</el-button>
          <el-button type="danger" size="small" @click="deleteById(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      class="pagination"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="page"
      :page-sizes="[5, 10, 20, 50]"
      :page-size="pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
    />
  </div>

  <el-dialog v-model="dialogFormVisible" :title="formTitle" width="600px" append-to-body>
    <el-form :model="emp" :rules="rules" ref="ruleFormRef" label-width="80px" label-position="right">
      <el-form-item label="用户名" prop="username">
        <el-input v-model="emp.username" />
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input type="password" v-model="emp.password" :disabled="!!emp.id" placeholder="新增时必填" />
      </el-form-item>
      <el-form-item label="姓名" prop="name">
        <el-input v-model="emp.name" />
      </el-form-item>
      <el-form-item label="性别">
        <el-radio-group v-model="emp.gender">
          <el-radio :label="1">男</el-radio>
          <el-radio :label="2">女</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input v-model="emp.phone" />
      </el-form-item>
      <el-form-item label="职位">
        <el-select v-model="emp.job">
          <el-option v-for="job in jobOptions" :key="job.value" :label="job.label" :value="job.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="薪资" prop="salary">
        <el-input-number v-model="emp.salary" :min="0" :max="999999" />
      </el-form-item>
      <el-form-item label="部门">
        <el-select v-model="emp.deptId" placeholder="请选择部门">
          <el-option v-for="dept in deptList" :key="dept.id" :label="dept.name" :value="dept.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="头像">
        <el-upload
          class="avatar-uploader"
          :show-file-list="false"
          :http-request="handleAvatarUpload"
          :on-remove="removeAvatar"
          accept="image/*"
        >
          <img v-if="emp.image" :src="emp.image" class="avatar" />
          <i v-else class="el-icon-plus avatar-uploader-icon"></i>
        </el-upload>
      </el-form-item>
      <el-form-item label="入职日期" prop="entryDate">
        <el-date-picker v-model="emp.entryDate" type="date" placeholder="选择日期" />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取消</el-button>
        <el-button type="primary" @click="save">确定</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<style scoped>
.container {
  padding: 0 10px;
}

.search-form {
  margin-bottom: 20px;
}

.table-tool {
  margin-bottom: 15px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

:deep(.el-form-item__label) {
  text-align: center;
}

.avatar-uploader {
  width: 80px;
  height: 80px;
}

.avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
}

.avatar-uploader-icon {
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px dashed #d9d9d9;
  border-radius: 50%;
  font-size: 18px;
  color: #999;
}

.emp-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  border: 1px solid #f0f0f0;
}

.default-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
}
</style>
