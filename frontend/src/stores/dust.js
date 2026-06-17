import { defineStore } from 'pinia'
import { ref } from 'vue'
import { fetchAreaStatuses, createSSEConnection, fetchDangerRecords } from '../api/dustMonitor'

export const useDustStore = defineStore('dust', () => {
  const areaStatuses = ref([])
  const dangerRecords = ref([])
  const connected = ref(false)
  const sseSource = ref(null)

  async function loadStatuses() {
    try {
      areaStatuses.value = await fetchAreaStatuses()
    } catch (e) {
      console.error('Failed to load statuses:', e)
    }
  }

  function connectSSE() {
    if (sseSource.value) {
      sseSource.value.close()
    }

    sseSource.value = createSSEConnection(
      (data) => {
        areaStatuses.value = data
        connected.value = true
      },
      () => {
        connected.value = false
        setTimeout(() => {
          connectSSE()
        }, 5000)
      }
    )
  }

  function disconnectSSE() {
    if (sseSource.value) {
      sseSource.value.close()
      sseSource.value = null
    }
    connected.value = false
  }

  async function loadDangerRecords(areaId = '') {
    try {
      dangerRecords.value = await fetchDangerRecords(areaId)
    } catch (e) {
      console.error('Failed to load danger records:', e)
    }
  }

  return {
    areaStatuses,
    dangerRecords,
    connected,
    loadStatuses,
    connectSSE,
    disconnectSSE,
    loadDangerRecords,
  }
})
