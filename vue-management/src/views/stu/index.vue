<script setup>import { ref, reactive, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { getStuList, addStuApi, getStuById, updateStuApi, deleteStuApi, deleteStuBatchApi } from '@/api/stu';
import { getClazzList } from '@/api/clazz';
const tableData = ref([]);
const total = ref(0);
const page = ref(1);
const pageSize = ref(10);
const dialogFormVisible = ref(false);
const formTitle = ref('');
const clazzList = ref([]);
const selectedIds = ref([]);
const multipleTableRef = ref(null);
const statusOptions = [
  { label: '在读', value: '在读' },
  { label: '已毕业', value: '已毕业' },
  { label: '休学', value: '休学' }
];
const stu = reactive({
  id: null,
  name: '',
  gender: 1,
  phone: '',
  idCard: '',
  address: '',
  birthday: '',
  clazzId: '',
  enrollDate: '',
  status: '在读'
});
const searchForm = reactive({
  name: '',
  clazzId: '',
  status: ''
});
const rules = {
  name: [
    { required: true, message: '姓名不能为空', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '手机号不能为空', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  idCard: [
    { required: true, message: '身份证号不能为空', trigger: 'blur' },
    { pattern: /^\d{17}[\dXx]$/, message: '请输入正确的身份证号', trigger: 'blur' }
  ],
  birthday: [
    { required: true, message: '出生日期不能为空', trigger: 'blur' }
  ],
  enrollDate: [
    { required: true, message: '入学日期不能为空', trigger: 'blur' }
  ]
};
const ruleFormRef = ref(null);
const query = async () => {
  const params = {
    page: page.value,
    pageSize: pageSize.value,
    ...searchForm
  };
  const res = await getStuList(params);
  if (res.code === 1 || res.code === 200) {
    tableData.value = res.data.rows || res.data;
    total.value = res.data.total || tableData.value.length;
  }
};
const getClazzs = async () => {
  const res = await getClazzList({ page: 1, pageSize: 100 });
  if (res.code === 1 || res.code === 200) {
    const rows = res.data.rows || res.data;
    clazzList.value = rows.map(c => ({ id: c.id, name: c.name }));
  }
};
const addStu = () => {
  formTitle.value = '+新增学员';
  dialogFormVisible.value = true;
  Object.assign(stu, {
    id: null,
    name: '',
    gender: 1,
    phone: '',
    idCard: '',
    address: '',
    birthday: '',
    clazzId: '',
    enrollDate: '',
    status: '在读'
  });
  ruleFormRef.value?.clearValidate();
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
    if (stu.id) {
      res = await updateStuApi(stu);
      tipText = '修改成功';
    }
    else {
      res = await addStuApi(stu);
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
  formTitle.value = '编辑学员';
  ruleFormRef.value?.clearValidate();
  dialogFormVisible.value = true;
  const res = await getStuById(id);
  if (res.code === 1 || res.code === 200) {
    Object.assign(stu, res.data);
  }
};
const deleteById = (id) => {
  ElMessageBox.confirm('您确认删除该学员吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await deleteStuApi(id);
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
    ElMessage.warning('请先选择要删除的学员');
    return;
  }
  ElMessageBox.confirm(`您确认删除选中的 ${selectedIds.value.length} 名学员吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await deleteStuBatchApi(selectedIds.value);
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
  Object.assign(searchForm, { name: '', clazzId: '', status: '' });
  page.value = 1;
  query();
};
onMounted(() => {
  query();
  getClazzs();
});
</script>

<template>
  <div class="container">
    <h1>学员管理</h1>
    <br />

    <div class="search-form">
      <el-form :model="searchForm" inline>
        <el-form-item label="姓名">
          <el-input v-model="searchForm.name" placeholder="请输入姓名" clearable />
        </el-form-item>
        <el-form-item label="班级">
          <el-select v-model="searchForm.clazzId" placeholder="请选择班级" clearable>
            <el-option v-for="clazz in clazzList" :key="clazz.id" :label="clazz.name" :value="clazz.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option v-for="status in statusOptions" :key="status.value" :label="status.label"
              :value="status.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-tool">
      <el-button type="primary" @click="addStu">+ 新增学员</el-button>
      <el-button type="danger" @click="deleteBatch" :disabled="selectedIds.length === 0">批量删除</el-button>
    </div>

    <el-table :data="tableData" border style="width: 100%" ref="multipleTableRef"
      @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column type="index" label="序号" width="80" align="center" />
      <el-table-column prop="name" label="姓名" width="120" align="center" />
      <el-table-column prop="gender" label="性别" width="80" align="center">
        <template #default="scope">{{ scope.row.gender === 1 ? '男' : '女' }}</template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" width="200" align="center" />
      <el-table-column prop="idCard" label="身份证号" width="250" align="center" />
      <el-table-column prop="clazzName" label="班级" width="200" align="center" />
      <el-table-column prop="enrollDate" label="入学日期" width="150" align="center" />
      <el-table-column prop="status" label="状态" width="120" align="center">
        <template #default="scope">
          <el-tag :type="scope.row.status === '在读' ? 'success' : scope.row.status === '已毕业' ? 'info' : 'warning'">
            {{ scope.row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" align="center">
        <template #default="scope">
          <el-button type="primary" size="small" @click="edit(scope.row.id)">编辑</el-button>
          <el-button type="danger" size="small" @click="deleteById(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination class="pagination" @size-change="handleSizeChange" @current-change="handleCurrentChange"
      :current-page="page" :page-sizes="[5, 10, 20, 50]" :page-size="pageSize"
      layout="total, sizes, prev, pager, next, jumper" :total="total" />
  </div>

  <el-dialog v-model="dialogFormVisible" :title="formTitle" width="700px">
    <el-form :model="stu" :rules="rules" ref="ruleFormRef">
      <el-form-item label="姓名" prop="name">
        <el-input v-model="stu.name" />
      </el-form-item>
      <el-form-item label="性别">
        <el-radio-group v-model="stu.gender">
          <el-radio :value="1">男</el-radio>
          <el-radio :value="2">女</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input v-model="stu.phone" />
      </el-form-item>
      <el-form-item label="身份证号" prop="idCard">
        <el-input v-model="stu.idCard" />
      </el-form-item>
      <el-form-item label="地址">
        <el-input v-model="stu.address" type="textarea" :rows="2" />
      </el-form-item>
      <el-form-item label="出生日期" prop="birthday">
        <el-date-picker v-model="stu.birthday" type="date" placeholder="选择日期" />
      </el-form-item>
      <el-form-item label="班级">
        <el-select v-model="stu.clazzId" placeholder="请选择班级">
          <el-option v-for="clazz in clazzList" :key="clazz.id" :label="clazz.name" :value="clazz.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="入学日期" prop="enrollDate">
        <el-date-picker v-model="stu.enrollDate" type="date" placeholder="选择日期" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="stu.status">
          <el-option v-for="status in statusOptions" :key="status.value" :label="status.label" :value="status.value" />
        </el-select>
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
  padding: 20px;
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
</style>
