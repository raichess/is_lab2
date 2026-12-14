const API = import.meta.env.VITE_API

export const COLORS = ['GREEN', 'BLUE', 'YELLOW', 'ORANGE', 'BROWN']
export const COUNTRIES = ['RUSSIA', 'CHINA', 'INDIA']

export class ApiError extends Error {
  constructor(status, message, fieldErrors = []) {
    super(message)
    this.status = status
    this.fieldErrors = fieldErrors
  }
}

async function request(method, path, { params, body } = {}) {
  const url = new URL(API + path, window.location.origin)
  if (params) {
    Object.entries(params).forEach(([key, value]) => {
      if (value !== '' && value !== null && value !== undefined) url.searchParams.set(key, value)
    })
  }

  let response
  try {
    const headers = { Accept: 'application/json' }
    let requestBody
    if (body instanceof FormData) {
      requestBody = body
    } else if (body) {
      headers['Content-Type'] = 'application/json'
      requestBody = JSON.stringify(body)
    }
    response = await fetch(url, {
      method,
      credentials: 'same-origin',
      headers,
      body: requestBody,
    })
  } catch {
    throw new ApiError(0, 'Сервер недоступен :(')
  }

  if (response.status === 204) return null

  let data = null
  try {
    data = await response.json()
  } catch {
  }
  if (!response.ok) {
    if (response.status === 403 && !data?.message && path !== '/login' && path !== '/register') {
      window.location.replace('#/login')
    }
    throw new ApiError(response.status, data?.message ?? `Ошибка сервера... (${response.status})`, data?.errors ?? [])
  }
  return data
}

export const authApi = {
  login: (body) => request('POST', '/login', { body }),
  register: (body) => request('POST', '/register', { body }),
  logout: () => request('POST', '/logout'),
}

export const importHistoryApi = {
  list: () => request('GET', '/import-history'),
}

export const personApi = {
  list: (params) => request('GET', '/persons', { params }),
  get: (id) => request('GET', `/persons/${id}`),
  create: (body) => request('POST', '/persons', { body }),
  update: (id, body) => request('PUT', `/persons/${id}`, { body }),
  remove: (id) => request('DELETE', `/persons/${id}`),
  importFile: (file) => {
    const body = new FormData()
    body.append('file', file)
    return request('POST', '/persons/import', { body })
  },
}

export const coordinatesApi = {
  list: () => request('GET', '/coordinates'),
  create: (body) => request('POST', '/coordinates', { body }),
  remove: (id) => request('DELETE', `/coordinates/${id}`),
}

export const locationApi = {
  list: () => request('GET', '/location'),
  create: (body) => request('POST', '/location', { body }),
  remove: (id) => request('DELETE', `/location/${id}`),
}

export const specialApi = {
  deleteByHeight: (height) => request('DELETE', '/special/by-height', { params: { height } }),
  heightSum: () => request('GET', '/special/height-sum'),
  heightLess: (height) => request('GET', '/special/height-less', { params: { height } }),
  hairPercent: (color) => request('GET', '/special/hair-percent', { params: { color } }),
  eyeCount: (color) => request('GET', '/special/eye-count', { params: { color } }),
}
