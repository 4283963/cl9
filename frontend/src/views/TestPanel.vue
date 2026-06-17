<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useDustStore } from '../stores/dust'
import { sendSensorData } from '../api/dustMonitor'

const dustStore = useDustStore()

const selectedArea = ref('A1')
const concentration = ref(55)
const autoMode = ref(false)
const autoInterval = ref(null)
const sendLog = ref([])
const safetyThreshold = 50

const areaOptions = computed(() => {
  return dustStore.areaStatuses
    .map(a => ({ id: a.areaId, name: a.areaName }))
    .sort((a, b) => a.id.localeCompare(b.id))
})

function addLog(message, type = 'info') {
  sendLog.value.unshift({
    time: new Date().toLocaleTimeString('zh-CN'),
    message,
    type,
  })
  if (sendLog.value.length > 50) {
    sendLog.value.pop()
  }
}

async function manualSend() {
  try {
    const result = await sendSensorData(selectedArea.value, concentration.value)
    const isOver = concentration.value > safetyThreshold
    addLog(
      `发送 ${selectedArea.value}: ${concentration.value.toFixed(1)} mg/m³ ${isOver ? '⚠️ 超标' : '✓ 正常'}`,
      isOver ? 'warning' : 'success'
    )
  } catch (e) {
    addLog(`发送失败: ${e.message}`, 'error')
  }
}

function toggleAutoMode() {
  if (autoMode.value) {
    if (autoInterval.value) {
      clearInterval(autoInterval.value)
      autoInterval.value = null
    }
    autoMode.value = false
    addLog('自动模拟已停止', 'info')
  } else {
    autoMode.value = true
    addLog('自动模拟已启动 - 每 2 秒发送一次震荡数据', 'info')

    let counter = 0
    autoInterval.value = setInterval(() => {
      const randomArea = areaOptions.value[Math.floor(Math.random() * areaOptions.value.length)].id

      const baseValue = safetyThreshold + Math.sin(counter * 0.8) * 8 + (Math.random() - 0.5) * 4
      const value = Math.max(0, baseValue)

      sendSensorData(randomArea, value)
        .then(() => {
          const isOver = value > safetyThreshold
          addLog(
            `自动 ${randomArea}: ${value.toFixed(1)} mg/m³ ${isOver ? '⚠️' : '✓'}`,
            isOver ? 'warning' : 'success'
          )
        })
        .catch(e => {
          addLog(`自动发送失败 ${randomArea}: ${e.message}`, 'error')
        })

      counter++
    }, 2000)
  }
}

function sendBatchOverLimit() {
  const area = selectedArea.value
  addLog(`开始发送连续超标数据到 ${area}...`, 'info')

  let count = 0
  const sendNext = () => {
    if (count >= 5) {
      addLog(`连续超标数据发送完成`, 'success')
      return
    }

    const value = safetyThreshold + 5 + Math.random() * 10
    sendSensorData(area, value)
      .then(() => {
        addLog(`发送 ${area}: ${value.toFixed(1)} mg/m³ (${count + 1}/5)`, 'warning')
        count++
        setTimeout(sendNext, 500)
      })
      .catch(e => {
        addLog(`发送失败: ${e.message}`, 'error')
      })
  }
  sendNext()
}

function sendNormalData() {
  const value = 10 + Math.random() * 15
  sendSensorData(selectedArea.value, value)
    .then(() => {
      addLog(`发送 ${selectedArea.value}: ${value.toFixed(1)} mg/m³ ✓ 正常`, 'success')
    })
    .catch(e => {
      addLog(`发送失败: ${e.message}`, 'error')
    })
}

function sendWarningData() {
  const value = 30 + Math.random() * 15
  sendSensorData(selectedArea.value, value)
    .then(() => {
      addLog(`发送 ${selectedArea.value}: ${value.toFixed(1)} mg/m³ ⚠️ 注意`, 'info')
    })
    .catch(e => {
      addLog(`发送失败: ${e.message}`, 'error')
    })
}

onMounted(() => {
  dustStore.loadStatuses()
})

onUnmounted(() => {
  if (autoInterval.value) {
    clearInterval(autoInterval.value)
  }
})
</script>

<template>
  <div class="test-panel">
    <div class="panel-grid">
      <div class="control-panel">
        <h2 class="section-title">
          <span class="section-icon">🧪</span>
          数据模拟器
        </h2>

        <div class="control-section">
          <label class="control-label">
            目标区域
            <select v-model="selectedArea" class="control-select">
              <option v-for="area in areaOptions" :key="area.id" :value="area.id">
                {{ area.id }} - {{ area.name }}
              </option>
            </select>
          </label>
        </div>

        <div class="control-section">
          <label class="control-label">
            浓度值 (mg/m³)
            <input
              v-model.number="concentration"
              type="range"
              min="0"
              max="100"
              step="0.5"
              class="control-slider"
            />
            <div class="slider-values">
              <span>0</span>
              <span class="threshold" :style="{ left: `${safetyThreshold}%` }">
                {{ safetyThreshold }} (安全阈值)
              </span>
              <span>100</span>
            </div>
            <div class="current-value">
              {{ concentration.toFixed(1) }} mg/m³
              <span
                class="status-tag"
                :class="{
                  normal: concentration <= safetyThreshold * 0.5,
                  warning: concentration > safetyThreshold * 0.5 && concentration <= safetyThreshold,
                  danger: concentration > safetyThreshold,
                }"
              >
                {{ concentration <= safetyThreshold * 0.5 ? '正常' : concentration <= safetyThreshold ? '注意' : '超标' }}
              </span>
            </div>
          </label>
        </div>

        <div class="button-group">
          <button class="action-btn normal" @click="sendNormalData">
            🟢 发送正常数据
          </button>
          <button class="action-btn warning" @click="sendWarningData">
            🟡 发送注意数据
          </button>
          <button class="action-btn send" @click="manualSend">
            📤 手动发送
          </button>
          <button class="action-btn danger" @click="sendBatchOverLimit">
            ⚠️ 连续5次超标
          </button>
          <button
            class="action-btn"
            :class="autoMode ? 'stop' : 'auto'"
            @click="toggleAutoMode"
          >
            {{ autoMode ? '⏹️ 停止自动模拟' : '▶️ 启动自动模拟' }}
          </button>
        </div>

        <div class="threshold-info">
          <h4>当前设置</h4>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">安全阈值</span>
              <span class="info-value">{{ safetyThreshold }} mg/m³</span>
            </div>
            <div class="info-item">
              <span class="info-label">连续超标次数</span>
              <span class="info-value">3 次触发报警</span>
            </div>
            <div class="info-item">
              <span class="info-label">报警冷却</span>
              <span class="info-value">60 秒</span>
            </div>
            <div class="info-item">
              <span class="info-label">迟滞区间</span>
              <span class="info-value">±10%</span>
            </div>
          </div>
        </div>
      </div>

      <div class="log-panel">
        <h2 class="section-title">
          <span class="section-icon">📋</span>
          发送日志
        </h2>

        <div class="log-list">
          <div
            v-for="(log, idx) in sendLog"
            :key="idx"
            class="log-item"
            :class="log.type"
          >
            <span class="log-time">{{ log.time }}</span>
            <span class="log-message">{{ log.message }}</span>
          </div>
          <div v-if="sendLog.length === 0" class="log-empty">
            暂无发送记录
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.test-panel {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.panel-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.5rem;
}

@media (max-width: 1024px) {
  .panel-grid {
    grid-template-columns: 1fr;
  }
}

.control-panel,
.log-panel {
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

.control-section {
  margin-bottom: 1.5rem;
}

.control-label {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  font-size: 0.9rem;
  color: #94a3b8;
  font-weight: 500;
}

.control-select {
  background: #0f172a;
  border: 1px solid #334155;
  color: #e2e8f0;
  padding: 0.75rem 1rem;
  border-radius: 8px;
  font-size: 1rem;
  cursor: pointer;
}

.control-select:focus {
  outline: none;
  border-color: #3b82f6;
}

.control-slider {
  width: 100%;
  height: 6px;
  border-radius: 3px;
  background: #334155;
  outline: none;
  cursor: pointer;
}

.control-slider::-webkit-slider-thumb {
  appearance: none;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: #3b82f6;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.4);
}

.slider-values {
  display: flex;
  justify-content: space-between;
  font-size: 0.75rem;
  color: #64748b;
  margin-top: 0.5rem;
  position: relative;
}

.slider-values .threshold {
  position: absolute;
  transform: translateX(-50%);
  color: #ef4444;
  font-weight: 600;
}

.current-value {
  margin-top: 1rem;
  padding: 1rem;
  background: #0f172a;
  border-radius: 8px;
  font-size: 1.75rem;
  font-weight: 800;
  color: #e2e8f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.status-tag {
  font-size: 0.875rem;
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-weight: 600;
}

.status-tag.normal {
  background: rgba(16, 185, 129, 0.15);
  color: #10b981;
}

.status-tag.warning {
  background: rgba(245, 158, 11, 0.15);
  color: #f59e0b;
}

.status-tag.danger {
  background: rgba(239, 68, 68, 0.15);
  color: #ef4444;
}

.button-group {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  margin-bottom: 1.5rem;
}

.action-btn {
  padding: 0.875rem 1.25rem;
  border: none;
  border-radius: 8px;
  font-size: 0.95rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
  color: white;
}

.action-btn:hover {
  transform: translateY(-1px);
}

.action-btn:active {
  transform: translateY(0);
}

.action-btn.normal {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
}

.action-btn.warning {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
}

.action-btn.send {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
}

.action-btn.danger {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
}

.action-btn.auto {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
}

.action-btn.stop {
  background: linear-gradient(135deg, #6b7280 0%, #4b5563 100%);
}

.threshold-info {
  background: #0f172a;
  border-radius: 8px;
  padding: 1rem;
}

.threshold-info h4 {
  margin: 0 0 1rem 0;
  font-size: 0.875rem;
  color: #94a3b8;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.75rem;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.info-label {
  font-size: 0.8rem;
  color: #64748b;
}

.info-value {
  font-size: 0.8rem;
  color: #e2e8f0;
  font-weight: 600;
}

.log-list {
  max-height: 500px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.log-item {
  display: flex;
  gap: 1rem;
  padding: 0.75rem 1rem;
  border-radius: 8px;
  font-size: 0.85rem;
  font-family: 'SF Mono', Consolas, monospace;
}

.log-item.info {
  background: rgba(59, 130, 246, 0.1);
  border-left: 3px solid #3b82f6;
  color: #93c5fd;
}

.log-item.success {
  background: rgba(16, 185, 129, 0.1);
  border-left: 3px solid #10b981;
  color: #6ee7b7;
}

.log-item.warning {
  background: rgba(245, 158, 11, 0.1);
  border-left: 3px solid #f59e0b;
  color: #fcd34d;
}

.log-item.error {
  background: rgba(239, 68, 68, 0.1);
  border-left: 3px solid #ef4444;
  color: #fca5a5;
}

.log-time {
  color: #64748b;
  flex-shrink: 0;
}

.log-message {
  flex: 1;
}

.log-empty {
  text-align: center;
  padding: 3rem 1rem;
  color: #64748b;
  font-size: 0.9rem;
}
</style>
