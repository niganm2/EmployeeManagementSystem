<script setup>
import { addApi, getDeptList, queryByIdApi, updateApi, deleteByIdApi, deleteDeptBatchApi } from '@/api/dept';
import { ElMessage, ElMessageBox } from 'element-plus';
import { onMounted, reactive, ref } from 'vue';

// 1. 响应式变量声明，统一放在前面
const tableData = ref([])
const dialogFormVisible = ref(false)
const formTitle = ref('')
const dept = ref({ name: '' })
const ruleFormRef = ref(null)
const selectedIds = ref([])
const multipleTableRef = ref(null)

// 2. 表单校验规则
const rules = reactive({
  name: [
    { required: true, message: '部门名称是必填项', trigger: 'blur' },
    { min: 2, max: 10, message: '部门长度应该是2-10个字符', trigger: 'blur' },
  ]
})

// 3. 查询部门列表
const query = async () => {
  const res = await getDeptList();
  if (res.code === 1 || res.code === 200) {
    tableData.value = res.data;
  }
}

// 4. 新增部门按钮
const addDept = () => {
  formTitle.value = '+新增部门'
  dialogFormVisible.value = true
  dept.value = { name: '' }
  ruleFormRef.value?.clearValidate()
}

// 5. 保存部门
const save = async () => {
  if (!ruleFormRef.value) return
  try {
    const valid = await ruleFormRef.value.validate()
    if (!valid) {
      ElMessage.error('请填写正确的信息!!!')
      return
    }

    let res
    let tipText = ''
    if (dept.value.id) {
      res = await updateApi(dept.value)
      tipText = '修改成功!!!'
    } else {
      res = await addApi(dept.value)
      tipText = '添加成功!!!'
    }

    if (res.code === 1 || res.code === 200) {
      dialogFormVisible.value = false
      ElMessage.success(tipText)
      query()
    } else {
      ElMessage.error(res.message || '操作失败!!!')
    }
  } catch (err) {
    ElMessage.error('请填写正确的信息!!!')
  }
}

// 6. 编辑部门
const edit = async (id) => {
  formTitle.value = '编辑部门'
  ruleFormRef.value?.clearValidate()
  dialogFormVisible.value = true
  const res = await queryByIdApi(id)
  if (res.code) {
    dept.value = res.data
  }
}

const deleteById = (id) => {
  ElMessageBox.confirm(
    '您确认删除该部门吗？',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
      distinguishCancelAndClose: true
    }
  )
    .then(async () => {
      try {
        const res = await deleteByIdApi(id)
        console.log('res:', res)
        if (res.code) {
          ElMessage.success('删除成功!!!')
          query()
        } else {
          ElMessage.error(res.message || '删除失败!!!')
        }
      } catch (err) {
        console.error('接口请求错误:', err)
        ElMessage.error('删除失败：接口请求异常')
      }
    })
    .catch(action => {
      if (action === 'cancel' || action === 'close') {
        ElMessage.info('您已取消删除')
      }
    })
}

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

const deleteBatch = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要删除的部门')
    return
  }
  ElMessageBox.confirm(
    `您确认删除选中的 ${selectedIds.value.length} 个部门吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  )
    .then(async () => {
      try {
        const res = await deleteDeptBatchApi(selectedIds.value)
        if (res.code === 1 || res.code === 200) {
          ElMessage.success('删除成功!!!')
          multipleTableRef.value?.clearSelection()
          query()
        } else {
          ElMessage.error(res.message || '删除失败!!!')
        }
      } catch (err) {
        console.error('接口请求错误:', err)
        ElMessage.error('删除失败：接口请求异常')
      }
    })
    .catch(() => {
      ElMessage.info('您已取消删除')
    })
}

onMounted(() => {
  query();
})
</script>

<template>
  <!-- 表格 -->
  <h1>部门管理</h1>
  <div class="container">
    <el-button type="primary" @click="addDept">+ 新增部门</el-button>
    <el-button type="danger" @click="deleteBatch" :disabled="selectedIds.length === 0">批量删除</el-button>
  </div>
  <div class="tables container">
    <el-table :data="tableData" border style="width: 100%" ref="multipleTableRef" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column type="index" label="序号" width="100" align="center" />
      <el-table-column prop="name" label="部门名称" width="300" align="center" />
      <el-table-column prop="updateTime" label="最后操作时间" width="400" align="center" />
      <el-table-column label="操作" align="center">
        <template #default="scope">
          <el-button type="primary" size="small" @click="edit(scope.row.id)">编辑</el-button>
          <el-button type="danger" size="small" @click="deleteById(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>

  <!-- 对话框 -->
  <el-dialog v-model="dialogFormVisible" :title="formTitle" width="500">
    <el-form :model="dept" :rules="rules" ref="ruleFormRef">
      <el-form-item label="部门名称" :label-width="80" prop="name">
        <el-input v-model="dept.name" />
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
  margin: 20px 20px;
}

.tables {
  width: 95%;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>