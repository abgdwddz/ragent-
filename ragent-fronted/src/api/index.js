import axios from 'axios'

const apiClient = axios.create({
  baseURL: '/api',
  timeout: 300000,
  headers: { 'Content-Type': 'application/json' }
})

/**
 * 生成 SSE 连接的 URL
 */
export function buildSseUrl(path, params) {
  const url = new URL(path, window.location.origin)
  Object.entries(params).forEach(([key, value]) => {
    if (value != null) {
      url.searchParams.append(key, value)
    }
  })
  // 将 /api 前缀替换到 origin 和 pathname 之间
  // 实际上直接用拼接会更简单
  const queryString = Object.entries(params)
    .filter(([, v]) => v != null)
    .map(([k, v]) => `${encodeURIComponent(k)}=${encodeURIComponent(v)}`)
    .join('&')
  return `/api${path}?${queryString}`
}

/**
 * 使用 EventSource 连接 SSE 并处理消息
 * @param {string} path - 接口路径，如 /ai/love_app/chat/sse
 * @param {object} params - 查询参数
 * @param {function} onMessage - 收到消息的回调
 * @param {function} onError - 错误回调
 * @param {function} onComplete - 完成回调
 * @returns {EventSource}
 */
export function connectSSE(path, params, { onMessage, onError, onComplete }) {
  const url = buildSseUrl(path, params)
  const eventSource = new EventSource(url)

  eventSource.onmessage = (event) => {
    if (event.data) {
      onMessage && onMessage(event.data)
    }
  }

  eventSource.addEventListener('error', () => {
    if (eventSource.readyState === EventSource.CLOSED) {
      onComplete && onComplete()
    } else {
      onError && onError(new Error('SSE 连接错误'))
    }
    eventSource.close()
  })

  eventSource.addEventListener('complete', () => {
    onComplete && onComplete()
    eventSource.close()
  })

  return eventSource
}

export default apiClient
