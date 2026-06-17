<script setup>
import { ref, onMounted, computed } from 'vue'
import { useDustStore } from '../stores/dust'

const dustStore = useDustStore()

const filterArea = ref('')
const pageSize = 20
const currentPage = ref(1)

const areaOptions = computed(() => {
  const areas = new Set()
  dustStore.areaStatuses.forEach(a => areas.add(a.areaId))
  return Array.from(areas).sort()
})

const filteredRecords = computed(() => {
  let records = dustStore.dangerRecords
  if (filterArea.value) {
    records = records.filter(r => r.areaId === filterArea.value)
  }
  return records
})

const paginatedRecords = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  const end = start + pageSize
  return filteredRecords.value.slice(start, end)
})

const totalPages = computed(() => {
  return Math.max(1, Math.ceil(filteredRecords.value.length / pageSize))
})

function formatDate(dt) {
  if (!dt) return '--'
  const d = new Date(dt)
  return d.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  })
}

function getStatusColor(fanActivated, fanResponse) {
  if (!fanActivated) return 'gray'
  if (fanResponse?.startsWith('ERROR')) return 'red'
  if (fanResponse?.startsWith('SKIPPED')) return 'yellow'
  return 'green'
}

function getStatusText(fanActivated, fanResponse) {
  if (!fanActivated) return '未启动'
  if (fanResponse?.startsWith('ERROR')) return '启动失败'
  if (fanResponse?.startsWith('SKIPPED')) return '限流跳过'
  return '已启动'
}

function changePage(delta) {
  const newPage = currentPage.value + delta
  if (newPage >= 1 && newPage <= totalPages.value) {
    currentPage.value = newPage
  }
}

onMounted(() => {
  dustStore.loadDangerRecords()
})
</script>

<template>
  <div class="records-page">
    <div class="page-header">
      <h2 class="section-title">
        <span class="section-icon">⚠️</span>
        危险记录查询
      </h2>
      <div class="filter-bar">
        <label class="filter-label">
          筛选区域：
          <select v-model="filterArea" class="filter-select" @change="currentPage = 1">
            <option value="">全部区域</option>
            <option v-for="area in areaOptions" :key="area" :value="area">
              {{ area }}
            </option>
          </select>
        </label>
        <button class="refresh-btn" @click="dustStore.loadDangerRecords(filterArea)">
          🔄 刷新
        </button>
      </div>
    </div>

    <div class="stats-summary">
      <div class="stat-card">
        <span class="stat-label">总记录数</span>
        <span class="stat-value">{{ filteredRecords.length }}</span>
      </div>
      <div class="stat-card success">
        <span class="stat-label">排风机启动成功</span>
        <span class="stat-value">
          {{ dustStore.dangerRecords.filter(r => r.fanActivated && !r.fanResponse?.startsWith('ERROR')).length }}
        </span>
      </div>
      <div class="stat-card danger">
        <span class="stat-label">启动失败</span>
        <span class="stat-value">
          {{ dustStore.dangerRecords.filter(r => r.fanResponse?.startsWith('ERROR')).length }}
        </span>
      </div>
    </div>

    <div class="table-container">
      <table class="records-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>区域</th>
            <th>峰值浓度 (mg/m³)</th>
            <th>连续超标次数</th>
            <th>排风机状态</th>
            <th>触发时间</th>
            <th>响应信息</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="record in paginatedRecords" :key="record.id" class="record-row">
            <td class="record-id">#{{ record.id }}</td>
            <td>
              <span class="area-badge">{{ record.areaId }}</span>
            </td>
            <td class="peak-concentration">
              {{ record.peakConcentration?.toFixed(2) }}
            </td>
            <td>
              <span class="count-badge">{{ record.consecutiveOverCount }}</span>
            </td>
            <td>
              <span
                class="fan-status"
                :class="getStatusColor(record.fanActivated, record.fanResponse)"
              >
                {{ getStatusText(record.fanActivated, record.fanResponse) }}
              </span>
            </td>
            <td class="time-cell">{{ formatDate(record.triggeredAt) }}</td>
            <td class="response-cell">{{ record.fanResponse || '-' }}</td>
          </tr>
          <tr v-if="paginatedRecords.length === 0">
            <td colspan="7" class="empty-state">
              <span class="empty-icon">📭</span>
              <p>暂无危险记录</p>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="totalPages > 1" class="pagination">
      <button
        class="page-btn"
        :disabled="currentPage === 1"
        @click="changePage(-1)"
      >
        ← 上一页
      </button>
      <span class="page-info">
        第 {{ currentPage }} / {{ totalPages }} 页
      </span>
      <button
        class="page-btn"
        :disabled="currentPage === totalPages"
        @click="changePage(1)"
      >
        下一页 →
      </button>
    </div>
  </div>
</template>

<style scoped>
.records-page {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 1rem;
}

.section-title {
  margin: 0;
  font-size: 1.25rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #e2e8f0;
}

.section-icon {
  font-size: 1.5rem;
}

.filter-bar {
  display: flex;
  gap: 1rem;
  align-items: center;
  flex-wrap: wrap;
}

.filter-label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.9rem;
  color: #94a3b8;
}

.filter-select {
  background: #1e293b;
  border: 1px solid #334155;
  color: #e2e8f0;
  padding: 0.5rem 1rem;
  border-radius: 8px;
  font-size: 0.9rem;
  cursor: pointer;
}

.filter-select:focus {
  outline: none;
  border-color: #3b82f6;
}

.refresh-btn {
  background: #3b82f6;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 8px;
  font-size: 0.9rem;
  cursor: pointer;
  transition: background 0.2s;
}

.refresh-btn:hover {
  background: #2563eb;
}

.stats-summary {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
}

@media (max-width: 768px) {
  .stats-summary {
    grid-template-columns: 1fr;
  }
}

.stat-card {
  background: #1e293b;
  border: 1px solid #334155;
  border-radius: 12px;
  padding: 1.25rem;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.stat-card.success {
  border-color: #10b981;
}

.stat-card.danger {
  border-color: #ef4444;
}

.stat-label {
  font-size: 0.8rem;
  color: #64748b;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.stat-value {
  font-size: 1.75rem;
  font-weight: 800;
  color: #e2e8f0;
}

.stat-card.success .stat-value {
  color: #10b981;
}

.stat-card.danger .stat-value {
  color: #ef4444;
}

.table-container {
  background: #1e293b;
  border: 1px solid #334155;
  border-radius: 12px;
  overflow: hidden;
}

.records-table {
  width: 100%;
  border-collapse: collapse;
}

.records-table thead {
  background: #0f172a;
}

.records-table th {
  padding: 1rem;
  text-align: left;
  font-size: 0.75rem;
  font-weight: 600;
  color: #64748b;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  border-bottom: 1px solid #334155;
}

.records-table td {
  padding: 1rem;
  border-bottom: 1px solid #334155;
  font-size: 0.9rem;
  color: #cbd5e1;
}

.records-table tbody tr:last-child td {
  border-bottom: none;
}

.record-row:hover {
  background: rgba(59, 130, 246, 0.05);
}

.record-id {
  font-family: 'SF Mono', Consolas, monospace;
  color: #64748b;
  font-size: 0.85rem;
}

.area-badge {
  background: #334155;
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 600;
  color: #94a3b8;
}

.peak-concentration {
  font-weight: 700;
  color: #ef4444;
  font-family: 'SF Mono', Consolas, monospace;
}

.count-badge {
  background: rgba(239, 68, 68, 0.15);
  color: #ef4444;
  padding: 0.25rem 0.6rem;
  border-radius: 6px;
  font-weight: 700;
  font-size: 0.85rem;
}

.fan-status {
  display: inline-block;
  padding: 0.3rem 0.75rem;
  border-radius: 20px;
  font-size: 0.75rem;
  font-weight: 600;
}

.fan-status.green {
  background: rgba(16, 185, 129, 0.15);
  color: #10b981;
}

.fan-status.red {
  background: rgba(239, 68, 68, 0.15);
  color: #ef4444;
}

.fan-status.yellow {
  background: rgba(245, 158, 11, 0.15);
  color: #f59e0b;
}

.fan-status.gray {
  background: rgba(100, 116, 139, 0.15);
  color: #64748b;
}

.time-cell {
  font-family: 'SF Mono', Consolas, monospace;
  font-size: 0.85rem;
  color: #94a3b8;
}

.response-cell {
  font-size: 0.8rem;
  color: #64748b;
  max-width: 250px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.empty-state {
  text-align: center;
  padding: 3rem;
  color: #64748b;
}

.empty-icon {
  font-size: 3rem;
  display: block;
  margin-bottom: 0.5rem;
}

.empty-state p {
  margin: 0;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 1.5rem;
  padding: 1rem;
}

.page-btn {
  background: #334155;
  color: #e2e8f0;
  border: none;
  padding: 0.5rem 1.25rem;
  border-radius: 8px;
  font-size: 0.9rem;
  cursor: pointer;
  transition: background 0.2s;
}

.page-btn:hover:not(:disabled) {
  background: #475569;
}

.page-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.page-info {
  font-size: 0.9rem;
  color: #94a3b8;
}
</style>
