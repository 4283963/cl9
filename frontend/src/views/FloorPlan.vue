<script setup>
import { onMounted, onUnmounted, ref, computed } from 'vue'
import { useDustStore } from '../stores/dust'

const dustStore = useDustStore()

const selectedArea = ref(null)

const statusColors = {
  NORMAL: { bg: 'rgba(16, 185, 129, 0.9)', border: '#10b981', glow: 'rgba(16, 185, 129, 0.5)' },
  WARNING: { bg: 'rgba(245, 158, 11, 0.9)', border: '#f59e0b', glow: 'rgba(245, 158, 11, 0.5)' },
  PENDING: { bg: 'rgba(245, 158, 11, 0.95)', border: '#f59e0b', glow: 'rgba(245, 158, 11, 0.7)' },
  ALERT: { bg: 'rgba(239, 68, 68, 0.7)', border: '#ef4444', glow: 'rgba(239, 68, 68, 0.5)' },
  DANGER: { bg: 'rgba(220, 38, 38, 0.95)', border: '#dc2626', glow: 'rgba(220, 38, 38, 0.6)' },
}

const statusLabels = {
  NORMAL: '正常',
  WARNING: '注意',
  PENDING: '待确认',
  ALERT: '警戒',
  DANGER: '危险',
}

const floorRows = computed(() => {
  const rows = new Map()
  for (const area of dustStore.areaStatuses) {
    if (!rows.has(area.row)) {
      rows.set(area.row, [])
    }
    rows.get(area.row).push(area)
  }
  return Array.from(rows.values()).map(row =>
    row.sort((a, b) => a.col - b.col)
  )
})

const stats = computed(() => {
  const total = dustStore.areaStatuses.length
  const normal = dustStore.areaStatuses.filter(a => a.status === 'NORMAL').length
  const warning = dustStore.areaStatuses.filter(a => a.status === 'WARNING').length
  const pending = dustStore.areaStatuses.filter(a => a.status === 'PENDING').length
  const alert = dustStore.areaStatuses.filter(a => a.status === 'ALERT').length
  const danger = dustStore.areaStatuses.filter(a => a.status === 'DANGER').length
  return { total, normal, warning, pending, alert, danger }
})

function selectArea(area) {
  selectedArea.value = selectedArea.value?.areaId === area.areaId ? null : area
}

function formatTime(dt) {
  if (!dt) return '--'
  const d = new Date(dt)
  return d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' })
}

function formatDate(dt) {
  if (!dt) return '--'
  const d = new Date(dt)
  return d.toLocaleString('zh-CN')
}

onMounted(() => {
  dustStore.loadStatuses()
  dustStore.connectSSE()
})

onUnmounted(() => {
  dustStore.disconnectSSE()
})
</script>

<template>
  <div class="floor-plan-page">
    <div class="status-bar">
      <div class="status-item">
        <span class="status-label">实时连接</span>
        <span class="status-value" :class="{ connected: dustStore.connected, disconnected: !dustStore.connected }">
          <span class="dot"></span>
          {{ dustStore.connected ? '已连接' : '已断开' }}
        </span>
      </div>
      <div class="status-item">
        <span class="status-label">监控区域</span>
        <span class="status-value">{{ stats.total }} 个</span>
      </div>
      <div class="status-item">
        <span class="status-label">正常</span>
        <span class="status-value normal">{{ stats.normal }}</span>
      </div>
      <div class="status-item">
        <span class="status-label">注意</span>
        <span class="status-value warning">{{ stats.warning }}</span>
      </div>
      <div class="status-item">
        <span class="status-label">待确认</span>
        <span class="status-value pending">{{ stats.pending }}</span>
      </div>
      <div class="status-item">
        <span class="status-label">警戒</span>
        <span class="status-value alert">{{ stats.alert }}</span>
      </div>
      <div class="status-item">
        <span class="status-label">危险</span>
        <span class="status-value danger">{{ stats.danger }}</span>
      </div>
    </div>

    <div class="main-content">
      <div class="floor-plan-container">
        <h2 class="section-title">
          <span class="section-icon">🏭</span>
          车间粉尘浓度分布平面图
        </h2>
        <div class="floor-plan">
          <div
            v-for="(row, rowIdx) in floorRows"
            :key="rowIdx"
            class="floor-row"
          >
            <div
              v-for="area in row"
              :key="area.areaId"
              class="area-cell"
              :class="{
                selected: selectedArea?.areaId === area.areaId,
                blinking: area.status === 'DANGER' && area.inCooldown,
                'pending-pulse': area.status === 'PENDING'
              }"
              :style="{
                background: statusColors[area.status].bg,
                borderColor: statusColors[area.status].border,
                boxShadow: `0 0 20px ${statusColors[area.status].glow}`,
              }"
              @click="selectArea(area)"
            >
              <div class="area-header">
                <span class="area-id">{{ area.areaId }}</span>
                <span
                  v-if="area.status === 'PENDING'"
                  class="pending-badge"
                  title="确认倒计时中"
                >
                  ❓
                </span>
                <span
                  v-else-if="area.inCooldown"
                  class="cooldown-badge"
                  title="冷却中，排风机已启动"
                >
                  🌬️
                </span>
              </div>
              <div class="area-name">{{ area.areaName }}</div>
              <div class="area-concentration">
                {{ area.currentConcentration?.toFixed(1) || '0.0' }}
                <span class="unit">mg/m³</span>
              </div>
              <div v-if="area.status === 'PENDING'" class="countdown-display">
                <span class="countdown-number">{{ area.countdownSeconds || 0 }}</span>
                <span class="countdown-label">秒后确认</span>
              </div>
              <div class="area-status-badge" :style="{ background: statusColors[area.status].border }">
                {{ statusLabels[area.status] }}
              </div>
            </div>
          </div>
        </div>

        <div class="legend">
          <div class="legend-item">
            <span class="legend-color" style="background: #10b981"></span>
            <span>正常 (≤25 mg/m³)</span>
          </div>
          <div class="legend-item">
            <span class="legend-color" style="background: #f59e0b"></span>
            <span>注意 (25~50 mg/m³)</span>
          </div>
          <div class="legend-item">
            <span class="legend-color" style="background: #f59e0b">❓</span>
            <span>待确认 (30秒倒计时)</span>
          </div>
          <div class="legend-item">
            <span class="legend-color" style="background: rgba(239, 68, 68, 0.7)"></span>
            <span>警戒 (>50 mg/m³)</span>
          </div>
          <div class="legend-item">
            <span class="legend-color" style="background: #dc2626"></span>
            <span>危险 (已开排风机)</span>
          </div>
          <div class="legend-item">
            <span class="legend-icon">🌬️</span>
            <span>排风机运行中</span>
          </div>
        </div>
      </div>

      <div class="detail-panel" :class="{ visible: selectedArea }">
        <div v-if="selectedArea" class="detail-content">
          <div class="detail-header">
            <h3>{{ selectedArea.areaName }}</h3>
            <span class="area-tag">{{ selectedArea.areaId }}</span>
          </div>

          <div class="detail-grid">
            <div class="detail-item">
              <span class="detail-label">当前浓度</span>
              <span class="detail-value concentration" :class="selectedArea.status">
                {{ selectedArea.currentConcentration?.toFixed(2) || '0.00' }}
                <small>mg/m³</small>
              </span>
            </div>
            <div class="detail-item">
              <span class="detail-label">状态</span>
              <span
                class="detail-value status-pill"
                :style="{ background: statusColors[selectedArea.status].bg, borderColor: statusColors[selectedArea.status].border }"
              >
                {{ statusLabels[selectedArea.status] }}
              </span>
            </div>
            <div class="detail-item">
              <span class="detail-label">确认倒计时</span>
              <span class="detail-value countdown-big" :class="{ active: selectedArea.pending }">
                {{ selectedArea.pending ? selectedArea.countdownSeconds + ' 秒' : '--' }}
              </span>
            </div>
            <div class="detail-item">
              <span class="detail-label">冷却状态</span>
              <span class="detail-value" :class="selectedArea.inCooldown ? 'active' : 'inactive'">
                {{ selectedArea.inCooldown ? '运行中 🌬️' : '就绪' }}
              </span>
            </div>
            <div class="detail-item">
              <span class="detail-label">最后更新</span>
              <span class="detail-value">{{ formatTime(selectedArea.lastUpdate) }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">最后报警</span>
              <span class="detail-value">{{ formatDate(selectedArea.lastAlertTime) }}</span>
            </div>
          </div>

          <div class="safety-info">
            <h4>安全阈值</h4>
            <div class="threshold-bar">
              <div class="threshold-segment" style="width: 50%; background: #10b981"></div>
              <div class="threshold-segment" style="width: 50%; background: #f59e0b"></div>
              <div class="threshold-marker" style="left: 100%">
                <span class="marker-label">50 mg/m³</span>
                <span class="marker-line"></span>
              </div>
            </div>
            <div class="threshold-labels">
              <span>0</span>
              <span>25</span>
              <span>50 (安全上限)</span>
              <span>75+</span>
            </div>
          </div>
        </div>
        <div v-else class="detail-placeholder">
          <span class="placeholder-icon">👆</span>
          <p>点击左侧区域方块查看详细信息</p>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.floor-plan-page {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.status-bar {
  display: flex;
  gap: 2rem;
  background: #1e293b;
  padding: 1rem 1.5rem;
  border-radius: 12px;
  border: 1px solid #334155;
  flex-wrap: wrap;
}

.status-item {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.status-label {
  font-size: 0.75rem;
  color: #94a3b8;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.status-value {
  font-size: 1.25rem;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.status-value .dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  display: inline-block;
}

.status-value.connected .dot {
  background: #10b981;
  animation: pulse 2s infinite;
}

.status-value.disconnected .dot {
  background: #ef4444;
}

.status-value.connected { color: #10b981; }
.status-value.normal { color: #10b981; }
.status-value.warning { color: #f59e0b; }
.status-value.pending { color: #f59e0b; }
.status-value.alert { color: #f97316; }
.status-value.danger { color: #ef4444; }

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.4; }
}

.main-content {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 1.5rem;
  align-items: start;
}

@media (max-width: 1200px) {
  .main-content {
    grid-template-columns: 1fr;
  }
}

.floor-plan-container {
  background: #1e293b;
  border: 1px solid #334155;
  border-radius: 12px;
  padding: 1.5rem;
}

.section-title {
  margin: 0 0 1.5rem 0;
  font-size: 1.25rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #e2e8f0;
}

.section-icon {
  font-size: 1.5rem;
}

.floor-plan {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.floor-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
}

.area-cell {
  aspect-ratio: 1.5;
  border: 3px solid;
  border-radius: 12px;
  padding: 1rem;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-height: 150px;
  position: relative;
  overflow: hidden;
}

.area-cell:hover {
  transform: translateY(-4px) scale(1.02);
}

.area-cell.selected {
  transform: scale(1.05);
  outline: 4px solid #fff;
  outline-offset: 2px;
}

.area-cell.blinking {
  animation: danger-blink 1s infinite;
}

.area-cell.pending-pulse {
  animation: pending-pulse 1.5s ease-in-out infinite;
}

@keyframes danger-blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

@keyframes pending-pulse {
  0%, 100% {
    transform: scale(1);
    box-shadow: 0 0 20px rgba(245, 158, 11, 0.5);
  }
  50% {
    transform: scale(1.03);
    box-shadow: 0 0 35px rgba(245, 158, 11, 0.8);
  }
}

.area-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.area-id {
  font-weight: 800;
  font-size: 1.25rem;
  color: white;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.cooldown-badge {
  font-size: 1.25rem;
  animation: spin 3s linear infinite;
}

.pending-badge {
  font-size: 1.5rem;
  animation: bounce 1s ease-in-out infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-4px); }
}

.countdown-display {
  display: flex;
  align-items: baseline;
  gap: 0.25rem;
  margin: 0.25rem 0;
}

.countdown-number {
  font-size: 1.5rem;
  font-weight: 800;
  color: white;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.4);
}

.countdown-label {
  font-size: 0.7rem;
  color: rgba(255, 255, 255, 0.9);
  font-weight: 500;
}

.area-name {
  font-size: 0.875rem;
  color: rgba(255, 255, 255, 0.9);
  font-weight: 500;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.3);
}

.area-concentration {
  font-size: 1.75rem;
  font-weight: 800;
  color: white;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: baseline;
  gap: 0.25rem;
}

.area-concentration .unit {
  font-size: 0.75rem;
  font-weight: 500;
  opacity: 0.8;
}

.area-status-badge {
  display: inline-block;
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-size: 0.75rem;
  font-weight: 600;
  color: white;
  align-self: flex-start;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.legend {
  display: flex;
  gap: 1.5rem;
  margin-top: 1.5rem;
  padding-top: 1.5rem;
  border-top: 1px solid #334155;
  flex-wrap: wrap;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.875rem;
  color: #94a3b8;
}

.legend-color {
  width: 16px;
  height: 16px;
  border-radius: 4px;
}

.legend-icon {
  font-size: 1rem;
}

.detail-panel {
  background: #1e293b;
  border: 1px solid #334155;
  border-radius: 12px;
  padding: 1.5rem;
  position: sticky;
  top: 90px;
  transition: all 0.3s ease;
}

.detail-panel:not(.visible) {
  opacity: 0.6;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.detail-header h3 {
  margin: 0;
  font-size: 1.25rem;
  color: #e2e8f0;
}

.area-tag {
  background: #334155;
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-size: 0.75rem;
  font-weight: 600;
  color: #94a3b8;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.detail-label {
  font-size: 0.75rem;
  color: #64748b;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.detail-value {
  font-size: 1rem;
  font-weight: 600;
  color: #e2e8f0;
}

.detail-value.concentration {
  font-size: 1.5rem;
  font-weight: 800;
}

.detail-value.concentration small {
  font-size: 0.75rem;
  font-weight: 500;
  color: #64748b;
}

.detail-value.concentration.NORMAL { color: #10b981; }
.detail-value.concentration.WARNING { color: #f59e0b; }
.detail-value.concentration.PENDING { color: #f59e0b; }
.detail-value.concentration.ALERT { color: #f97316; }
.detail-value.concentration.DANGER { color: #ef4444; }

.detail-value.status-pill {
  display: inline-block;
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-size: 0.75rem;
  color: white;
  border: 1px solid;
}

.detail-value.countdown-big {
  font-size: 1.25rem;
  font-weight: 700;
  color: #64748b;
}

.detail-value.countdown-big.active {
  color: #f59e0b;
  animation: countdown-pulse 1s ease-in-out infinite;
}

@keyframes countdown-pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

.detail-value.active {
  color: #10b981;
}

.detail-value.inactive {
  color: #64748b;
}

.safety-info h4 {
  margin: 0 0 0.75rem 0;
  font-size: 0.875rem;
  color: #94a3b8;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.threshold-bar {
  position: relative;
  height: 8px;
  border-radius: 4px;
  background: #334155;
  display: flex;
  overflow: visible;
  margin-bottom: 0.75rem;
}

.threshold-segment {
  height: 100%;
}

.threshold-marker {
  position: absolute;
  top: -4px;
  transform: translateX(-50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.marker-label {
  font-size: 0.7rem;
  color: #ef4444;
  font-weight: 600;
  white-space: nowrap;
}

.marker-line {
  width: 2px;
  height: 16px;
  background: #ef4444;
}

.threshold-labels {
  display: flex;
  justify-content: space-between;
  font-size: 0.7rem;
  color: #64748b;
}

.detail-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 3rem 1rem;
  color: #64748b;
  text-align: center;
}

.placeholder-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
}

.detail-placeholder p {
  margin: 0;
  font-size: 0.9rem;
}
</style>
