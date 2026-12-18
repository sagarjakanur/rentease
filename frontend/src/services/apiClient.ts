const RAW_BASE_URL = import.meta.env.VITE_API_BASE_URL || "/api"
const API_BASE_URL = RAW_BASE_URL.replace(/\/+$/, "")

const TOKEN_STORAGE_KEY = "rentease_token"
const REQUEST_TIMEOUT_MS = 65_000

export function getAuthToken(): string | null {
  return localStorage.getItem(TOKEN_STORAGE_KEY)
}

export function setAuthToken(token: string): void {
  localStorage.setItem(TOKEN_STORAGE_KEY, token)
}

export function clearAuthToken(): void {
  localStorage.removeItem(TOKEN_STORAGE_KEY)
}

export interface ApiEnvelope<T> {
  success: boolean
  message: string
  data: T
  timestamp: string
}

export async function apiRequest<T>(
  path: string,
  options: RequestInit = {}
): Promise<ApiEnvelope<T>> {
  const token = getAuthToken()
  const headers = new Headers(options.headers)

  if (!headers.has("Content-Type") && options.body) {
    headers.set("Content-Type", "application/json")
  }
  if (token) {
    headers.set("Authorization", `Bearer ${token}`)
  }

  const controller = new AbortController()
  const timeoutId = window.setTimeout(() => controller.abort(), REQUEST_TIMEOUT_MS)

  let response: Response
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      ...options,
      headers,
      signal: options.signal ?? controller.signal,
    })
  } catch (err) {
    if (err instanceof DOMException && err.name === "AbortError") {
      throw new Error(
        "Server took too long to respond. If the backend was asleep, please wait a few seconds and try again."
      )
    }
    throw new Error(
      "Unable to reach the server. Please check your internet connection or live API configuration."
    )
  } finally {
    window.clearTimeout(timeoutId)
  }

  if (response.status === 401) {
    clearAuthToken()
  }

  const rawBody = await response.text()
  let payload: ApiEnvelope<T> | null = null
  if (rawBody) {
    try {
      payload = JSON.parse(rawBody) as ApiEnvelope<T>
    } catch {
      payload = null
    }
  }

  if (!response.ok || !payload?.success) {
    throw new Error(
      payload?.message || `Server returned an unexpected response (HTTP ${response.status})`
    )
  }

  return payload
}
