<script setup>import { ref, reactive, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { getClazzList, addClazzApi, getClazzById, updateClazzApi, deleteClazzApi } from '@/api/clazz';
const tableData = ref([]);
const total = ref(0);
const page = ref(1);
const pageSize = ref(10);
const dialogFormVisible = ref(false);
const formTitle = ref('');
const statusOptions = [
  { label: '在读', value: '在读' },
  { label: '结课', value: '结课' },
  { label: '未开课', value: '未开课' }
];
const clazz = reactive({
  id: null,
  name: '',
  room: '',
  teacher: '',
  beginTime: '',
  endTime: '',
  status: '在读'
});
const searchForm = reactive({
  name: '',
  begin: '',
  end: ''
});
const rules = {
  name: [
    { required: true, message: '班级名称不能为空', trigger: 'blur' }
  ],
  room: [
    { required: true, message: '教室不能为空', trigger: 'blur' }
  ],
  teacher: [
    { required: true, message: '班主任不能为空', trigger: 'blur' }
  ],
  beginTime: [
    { required: true, message: '开课时间不能为空', trigger: 'blur' }
  ],
  endTime: [
    { required: true, message: '结课时间不能为空', trigger: 'blur' }
  ]
};
const ruleFormRef = ref(null);
const query = async () => {
  const params = {
    page: page.value,
    pageSize: pageSize.value,
    ...searchForm
  };
  const res = await getClazzList(params);
  if (res.code === 1 || res.code === 200) {
    tableData.value = res.data.rows || res.data;
    total.value = res.data.total || tableData.value.length;
  }
};
const addClazz = () => {
  formTitle.value = '+新增班级';
  dialogFormVisible.value = true;
  Object.assign(clazz, {
    id: null,
    name: '',
    room: '',
    teacher: '',
    beginTime: '',
    endTime: '',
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
    if (clazz.id) {
      res = await updateClazzApi(clazz);
      tipText = '修改成功';
    }
    else {
      res = await addClazzApi(clazz);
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
  formTitle.value = '编辑班级';
  ruleFormRef.value?.clearValidate();
  dialogFormVisible.value = true;
  const res = await getClazzById(id);
  if (res.code === 1 || res.code === 200) {
    Object.assign(clazz, res.data);
  }
};
const deleteById = (id) => {
  ElMessageBox.confirm('您确认删除该班级吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await deleteClazzApi(id);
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
  Object.assign(searchForm, { name: '', begin: '', end: '' });
  page.value = 1;
  query();
};
onMounted(() => {
  query();
});
</script>

<template>
  <div class="container">
    <h1>班级管理</h1>
    <br />

    <div class="search-form">
      <el-form :model="searchForm" inline>
        <el-form-item label="班级名称">
          <el-input v-model="searchForm.name" placeholder="请输入班级名称" clearable />
        </el-form-item>
        <el-form-item label="结课时间">
          <el-date-picker v-model="searchForm.begin" type="date" placeholder="开始时间" clearable />
          <span style="margin: 0 5px">-</span>
          <el-date-picker v-model="searchForm.end" type="date" placeholder="结束时间" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-tool">
      <el-button type="primary" @click="addClazz">+ 新增班级</el-button>
    </div>

    <el-table :data="tableData" border style="width: 100%">
      <el-table-column type="index" label="序号" width="80" align="center" />
      <el-table-column prop="name" label="班级名称" width="250" align="center" />
      <el-table-column prop="room" label="教室" width="150" align="center" />
      <el-table-column prop="teacher" label="班主任" width="150" align="center" />
      <el-table-column prop="beginTime" label="开课时间" width="160" align="center" />
      <el-table-column prop="endTime" label="结课时间" width="160" align="center" />
      <el-table-column prop="status" label="状态" width="120" align="center">
        <template #default="scope">
          <el-tag :type="scope.row.status === '在读' ? 'success' : scope.row.status === '结课' ? 'info' : 'warning'">
            {{ scope.row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="300" align="center">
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

  <el-dialog v-model="dialogFormVisible" :title="formTitle" width="600px">
    <el-form :model="clazz" :rules="rules" ref="ruleFormRef" label-width="80px" label-position="right">
      <el-form-item label="班级名称" prop="name">
        <el-input v-model="clazz.name" />
      </el-form-item>
      <el-form-item label="教室" prop="room">
        <el-input v-model="clazz.room" />
      </el-form-item>
      <el-form-item label="班主任" prop="teacher">
        <el-input v-model="clazz.teacher" />
      </el-form-item>
      <el-form-item label="开课时间" prop="beginTime">
        <el-date-picker v-model="clazz.beginTime" type="date" placeholder="选择日期" />
      </el-form-item>
      <el-form-item label="结课时间" prop="endTime">
        <el-date-picker v-model="clazz.endTime" type="date" placeholder="选择日期" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="clazz.status">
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
  margin-bottom: 20px;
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
