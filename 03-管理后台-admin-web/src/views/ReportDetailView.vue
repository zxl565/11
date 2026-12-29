<template>
  <div v-loading="loading">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span class="card-title">填报详情</span>
          <el-button :icon="Back" @click="$router.push('/report/list')">返回列表</el-button>
        </div>
      </template>

      <el-empty v-if="!record && !loading" description="未找到该填报记录">
        <el-button type="primary" @click="$router.push('/report/list')">返回列表</el-button>
      </el-empty>

      <template v-else-if="record">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="编号">{{ record.id }}</el-descriptions-item>
          <el-descriptions-item label="审核状态">
            <el-tag :type="STATUS_TAG[record.status]" size="small">
              {{ STATUS_TEXT[record.status] }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="填报标题" :span="2">{{ record.title }}</el-descriptions-item>
          <el-descriptions-item label="填报内容" :span="2">
            {{ record.content || '（无）' }}
          </el-descriptions-item>
          <el-descriptions-item label="填报人ID">{{ record.userId }}</el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ record.createTime }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ record.updateTime }}</el-descriptions-item>
          <el-descriptions-item label="图片">
            <el-image
              v-if="record.imageUrl"
              :src="record.imageUrl"
              :preview-src-list="[record.imageUrl]"
              preview-teleported
              fit="contain"
              style="max-width: 220px; border-radius: 6px"
            />
            <span v-else>未上传</span>
          </el-descriptions-item>
        </el-descriptions>

        <div v-if="userStore.isAdmin && record.status === 0" class="audit-bar">
          <el-button type="success" @click="handleAudit(1)">审核通过</el-button>
          <el-button type="danger" @click="handleAudit(2)">驳回</el-button>
        </div>
      </template>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Back } from '@element-plus/icons-vue'
import { useReportStore } from '@/store/report'
import { useUserStore } from '@/store/user'
import { fetchReportPage, auditReport } from '@/api/report'

const STATUS_TEXT = { 0: '待审核', 1: '已通过', 2: '已驳回' }
const STATUS_TAG = { 0: 'warning', 1: 'success', 2: 'danger' }

const props = defineProps({
  id: { type: [String, Number], required: true }
})

const store = useReportStore()
const userStore = useUserStore()
const record = ref(null)
const loading = ref(false)

onMounted(load)

async function load() {
  loading.value = true
  try {
    // 优先使用列表页已加载的数据；刷新页面时按 id 重新请求分页数据查找
    let hit = store.getById(props.id)
    if (!hit) {
      const data = await fetchReportPage({ pageNum: 1, pageSize: 100 })
      store.list = data.list || []
      store.total = data.total || 0
      hit = store.getById(props.id)
    }
    record.value = hit
  } catch (e) {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
}

async function handleAudit(status) {
  const action = status === 1 ? '通过' : '驳回'
  try {
    await ElMessageBox.confirm(`确认${action}「${record.value.title}」吗？`, '审核确认', {
      type: 'warning'
    })
  } catch (e) {
    return
  }
  try {
    await auditReport(record.value.id, status)
    record.value = { ...record.value, status }
    const cached = store.getById(record.value.id)
    if (cached) cached.status = status
    ElMessage.success(`已${action}`)
  } catch (e) {
    // 拦截器已提示
  }
}
</script>

<style scoped>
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
.audit-bar {
  margin-top: 18px;
  display: flex;
  gap: 12px;
}
</style>
