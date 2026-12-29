<template>
  <div v-loading="store.loading">
    <!-- 统计卡片：数据来自 /api/report/stats -->
    <el-row :gutter="14" class="stat-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">填报总量</div>
          <div class="stat-value">{{ total }} <em>条</em></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">待审核</div>
          <div class="stat-value warning">{{ statusCount[0] }} <em>条</em></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">已通过</div>
          <div class="stat-value success">{{ statusCount[1] }} <em>条</em></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">已驳回</div>
          <div class="stat-value danger">{{ statusCount[2] }} <em>条</em></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span class="card-title">填报数据列表</span>
          <div class="toolbar">
            <el-select
              v-model="statusFilter"
              placeholder="审核状态"
              clearable
              style="width: 150px"
              @change="handleFilter"
            >
              <el-option label="待审核" :value="0" />
              <el-option label="已通过" :value="1" />
              <el-option label="已驳回" :value="2" />
            </el-select>
            <el-button type="primary" :icon="Refresh" @click="handleRefresh">刷新数据</el-button>
            <el-button :icon="TrendCharts" @click="$router.push('/report/stats')">统计面板</el-button>
          </div>
        </div>
      </template>

      <el-table :data="store.list" stripe border style="width: 100%">
        <el-table-column prop="id" label="编号" width="70" align="center" />
        <el-table-column prop="title" label="填报标题" min-width="150" show-overflow-tooltip />
        <el-table-column prop="content" label="填报内容" min-width="180" show-overflow-tooltip />
        <el-table-column label="图片" width="90" align="center">
          <template #default="{ row }">
            <el-image
              v-if="row.imageUrl"
              :src="row.imageUrl"
              :preview-src-list="[row.imageUrl]"
              preview-teleported
              fit="cover"
              style="width: 56px; height: 40px; border-radius: 4px"
            />
            <el-tag v-else type="info" size="small">无</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="审核状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="STATUS_TAG[row.status]" size="small">{{ STATUS_TEXT[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="userId" label="填报人ID" width="90" align="center" />
        <el-table-column prop="createTime" label="提交时间" width="170" align="center" />
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="goDetail(row)">详情</el-button>
            <template v-if="userStore.isAdmin && row.status === 0">
              <el-button link type="success" @click="handleAudit(row, 1)">通过</el-button>
              <el-button link type="danger" @click="handleAudit(row, 2)">驳回</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!store.loading && !store.list.length" description="暂无填报数据" />

      <div class="pager">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next"
          :total="store.total"
          :current-page="store.query.pageNum"
          :page-sizes="[5, 10, 20, 50]"
          :page-size="store.query.pageSize"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, TrendCharts } from '@element-plus/icons-vue'
import { useReportStore } from '@/store/report'
import { useUserStore } from '@/store/user'
import { fetchReportStats } from '@/api/report'

const STATUS_TEXT = { 0: '待审核', 1: '已通过', 2: '已驳回' }
const STATUS_TAG = { 0: 'warning', 1: 'success', 2: 'danger' }

const router = useRouter()
const store = useReportStore()
const userStore = useUserStore()

const statusFilter = ref('')
const statusCount = ref({ 0: 0, 1: 0, 2: 0 })
const total = computed(() => statusCount.value[0] + statusCount.value[1] + statusCount.value[2])

onMounted(() => {
  store.loadPage()
  loadStats()
})

async function loadStats() {
  try {
    const data = await fetchReportStats()
    const map = { 0: 0, 1: 0, 2: 0 }
    ;(data.statusList || []).forEach((item) => {
      map[item.status] = Number(item.cnt)
    })
    statusCount.value = map
  } catch (e) {
    // 错误提示由 axios 拦截器统一处理
  }
}

function handleFilter() {
  store.loadPage({ pageNum: 1, status: statusFilter.value })
}

async function handleRefresh() {
  await store.loadPage()
  await loadStats()
  ElMessage.success('数据已刷新')
}

function handlePageChange(page) {
  store.loadPage({ pageNum: page })
}

function handleSizeChange(size) {
  store.loadPage({ pageNum: 1, pageSize: size })
}

async function handleAudit(row, status) {
  const action = status === 1 ? '通过' : '驳回'
  try {
    await ElMessageBox.confirm(`确认${action}「${row.title}」吗？`, '审核确认', { type: 'warning' })
  } catch (e) {
    return
  }
  try {
    await store.audit(row.id, status)
    ElMessage.success(`已${action}`)
    loadStats()
  } catch (e) {
    // 错误提示由拦截器处理
  }
}

function goDetail(row) {
  router.push({ name: 'ReportDetail', params: { id: row.id } })
}
</script>

<style scoped>
.stat-row {
  margin-bottom: 14px;
}
.stat-card {
  border-radius: 8px;
}
.stat-label {
  font-size: 13px;
  color: #909399;
}
.stat-value {
  margin-top: 6px;
  font-size: 26px;
  font-weight: 600;
  color: #1f2d3d;
}
.stat-value em {
  font-size: 13px;
  font-style: normal;
  font-weight: 400;
  color: #909399;
}
.stat-value.warning { color: #e6a23c; }
.stat-value.success { color: #67c23a; }
.stat-value.danger { color: #f56c6c; }
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2d3d;
}
.toolbar {
  display: flex;
  gap: 10px;
}
.pager {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
}
</style>
