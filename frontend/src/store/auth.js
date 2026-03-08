const TOKEN_KEY = 'nxlgcx_token'
const USER_KEY = 'nxlgcx_user'
const ROLE_KEY = 'nxlgcx_role'

export function setAuth(token, user, role) {
  localStorage.setItem(TOKEN_KEY, token || '')
  localStorage.setItem(USER_KEY, JSON.stringify(user || {}))
  localStorage.setItem(ROLE_KEY, role || '')
}

export function clearAuth() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
  localStorage.removeItem(ROLE_KEY)
}

export function getToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

export function getUserInfo() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || '{}')
  } catch {
    return {}
  }
}

export function getLoginRole() {
  return localStorage.getItem(ROLE_KEY) || ''
}
