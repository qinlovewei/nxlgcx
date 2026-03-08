import http from './http'

export function getMyInfo() {
  return http.get('/v1/auth/me')
}

export function getActivities(params) {
  return http.get('/v1/student/activities', { params })
}

export function registerActivity(activityId, data) {
  return http.post(`/v1/student/activities/${activityId}/register`, data)
}

export function getRegistrations(params) {
  return http.get('/v1/student/registrations', { params })
}

export function getProjects(params) {
  return http.get('/v1/student/projects', { params })
}

export function createProject(data) {
  return http.post('/v1/student/projects', data)
}

export function updateProject(projectId, data) {
  return http.put(`/v1/student/projects/${projectId}`, data)
}

export function getProjectTeachers(params) {
  return http.get('/v1/student/project-teachers', { params })
}

export function createCompetitionAchievement(data) {
  return http.post('/v1/student/achievements/competition', data)
}

export function getMyAchievements(params) {
  return http.get('/v1/student/achievements', { params })
}
