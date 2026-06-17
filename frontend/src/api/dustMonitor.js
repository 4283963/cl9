const API_BASE = '/api'

export async function fetchAreaStatuses() {
  const res = await fetch(`${API_BASE}/monitor/status`)
  if (!res.ok) throw new Error('Failed to fetch area statuses')
  return res.json()
}

export function createSSEConnection(onMessage, onError) {
  const source = new EventSource(`${API_BASE}/monitor/stream`)

  source.addEventListener('status', (event) => {
    try {
      const data = JSON.parse(event.data)
      onMessage(data)
    } catch (e) {
      console.error('Failed to parse SSE data:', e)
    }
  })

  source.onerror = (e) => {
    console.error('SSE connection error:', e)
    if (onError) onError(e)
  }

  return source
}

export async function fetchDangerRecords(areaId = '') {
  const url = areaId
    ? `${API_BASE}/danger/records?areaId=${encodeURIComponent(areaId)}`
    : `${API_BASE}/danger/records`
  const res = await fetch(url)
  if (!res.ok) throw new Error('Failed to fetch danger records')
  return res.json()
}

export async function sendSensorData(areaId, concentration) {
  const res = await fetch(`${API_BASE}/sensor/data`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ areaId, concentration }),
  })
  if (!res.ok) throw new Error('Failed to send sensor data')
  return res.json()
}
