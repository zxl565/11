<template>
  <div class="operlog-page">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>操作日志</span>
          <el-tag type="info" size="small">只读审计 · 不可修改删除</el-tag>
        </div>
      </template>

      <!-- 查询条件 -->
      <el-form :inline="true" :model="query" class="query-form">
        <el-form-item label="操作人">
          <el-input v-model="query.username" placeholder="如 admin" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="操作描述">
          <el-input v-model="query.operation" placeholder="如 登录 / 审核" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 日志表格：只读，无操作列 -->
      <el-table :data="rows" v-loading="loading" border stripe size="small">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="操作人" width="100" />
        <el-table-column prop="operation" label="操作描述" width="120" />
        <el-table-column label="请求" min-width="220">
          <template #default="{ row }">
            <el-tag size="small" type="info">{{ row.requestMethod }}</el-tag>
            <span class="url">{{ row.requestUrl }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tooltip :content="row.errorMsg || '操作成功'" placement="top">
              <el-tag size="small" :type="row.status === 1 ? 'success' : 'danger'">
                {{ row.status === 1 ? '成功' : '失败' }}
              </el-tag>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="ip" label="IP" width="120" />
        <el-table-column prop="costMs" label="耗时(ms)" width="90" align="right" />
        <el-table-column prop="createTime" label="操作时间" width="165" />
        <el-table-column label="参数" min-width="180">
          <template #default="{ row }">
            <el-tooltip :content="row.params || '无'" placement="top" :show-after="300">
              <span class="params">{{ row.params || '-' }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        class="pagination"
        background
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        :current-page="query.pageNum"
        :page-size="query.pageSize"
        :page-sizes="[10, 20, 50]"
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
      />
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { fetchOperLogPage } from '@/api/operlog'

const loading = ref(false)
const rows = ref([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  username: '',
  operation: ''
})

async function loadData() {
  loading.value = true
  try {
    const data = await fetchOperLogPage(query)
    rows.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.pageNum = 1
  loadData()
}

function handleReset() {
  query.username = ''
  query.operation = ''
  query.pageNum = 1
  loadData()
}

function handlePageChange(page) {
  query.pageNum = page
  loadData()
}

function handleSizeChange(size) {
  query.pageSize = size
  query.pageNum = 1
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.query-form {
  margin-bottom: 4px;
}
.url {
  margin-left: 6px;
  font-size: 12px;
  color: #606266;
}
.params {
  display: inline-block;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  vertical-align: bottom;
  font-size: 12px;
  color: #909399;
  cursor: default;
}
.pagination {
  margin-top: 14px;
  justify-content: flex-end;
}
</style>
