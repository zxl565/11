import { defineStore } from 'pinia'
import { fetchReportPage, auditReport } from '@/api/report'

/**
 * 填报数据仓库：列表页、详情页共用分页查询结果与筛选条件
 */
export const useReportStore = defineStore('report', {
  state: () => ({
    list: [],
    total: 0,
    loading: false,
    loaded: false,
    query: { pageNum: 1, pageSize: 10, status: '' }
  }),
  actions: {
    async loadPage(extra = {}) {
      Object.assign(this.query, extra)
      this.loading = true
      try {
        const data = await fetchReportPage(this.query)
        this.list = data.list || []
        this.total = data.total || 0
        this.loaded = true
      } finally {
        this.loading = false
      }
    },
    async audit(id, status) {
      await auditReport(id, status)
      await this.loadPage()
    },
    resetQuery() {
      this.query.pageNum = 1
      this.query.status = ''
    },
    getById(id) {
      return this.list.find((item) => String(item.id) === String(id)) || null
    }
  }
})
