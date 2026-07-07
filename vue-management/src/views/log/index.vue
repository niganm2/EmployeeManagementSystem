<script setup>import { ref, onMounted } from 'vue';
import { getLogList } from '@/api/log';
const tableData = ref([]);
const total = ref(0);
const page = ref(1);
const pageSize = ref(10);
const query = async () => {
 const res = await getLogList({ page: page.value, pageSize: pageSize.value });
 if (res.code === 1 || res.code === 200) {
 tableData.value = res.data.rows || res.data;
 total.value = res.data.total || tableData.value.length;
 }
};
const handleSizeChange = (val) => {
 pageSize.value = val;
 query();
};
const handleCurrentChange = (val) => {
 page.value = val;
 query();
};
onMounted(() => {
 query();
});
</script>

<template>
  <div class="container">
    <h1>操作日志</h1>
    
    <el-table :data="tableData" border style="width: 100%">
      <el-table-column type="index" label="序号" width="80" align="center" />
      <el-table-column prop="operateEmpId" label="操作人ID" width="80" align="center" />
      <el-table-column prop="operateTime" label="操作时间" width="220" align="center" />
      <el-table-column prop="className" label="操作类名" width="270" align="center" />
      <el-table-column prop="methodName" label="操作方法" width="130" align="center" />
      <el-table-column prop="methodParams" label="方法参数" width="360" align="center">
        <template #default="scope">
          <el-popover
            trigger="hover"
            placement="top"
            width="400"
          >
            <template #default>
              <pre style="white-space: pre-wrap; word-break: break-all;">{{ scope.row.methodParams }}</pre>
            </template>
            <template #reference>
              <span>{{ scope.row.methodParams?.length > 50 ? scope.row.methodParams.substring(0, 50) + '...' : scope.row.methodParams }}</span>
            </template>
          </el-popover>
        </template>
      </el-table-column>
      <el-table-column prop="returnValue" label="返回值" width="355" align="center">
        <template #default="scope">
          <el-popover
            trigger="hover"
            placement="top"
            width="400"
          >
            <template #default>
              <pre style="white-space: pre-wrap; word-break: break-all;">{{ scope.row.returnValue }}</pre>
            </template>
            <template #reference>
              <span>{{ scope.row.returnValue?.length > 50 ? scope.row.returnValue.substring(0, 50) + '...' : scope.row.returnValue }}</span>
            </template>
          </el-popover>
        </template>
      </el-table-column>
      <el-table-column prop="costTime" label="耗时(ms)" width="120" align="center" />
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

    <div v-if="tableData.length === 0" style="text-align: center; padding: 100px 0;">
      <el-empty description="暂无操作日志" />
    </div>
  </div>
</template>

<style scoped>
.container {
  padding: 20px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}
</style>
