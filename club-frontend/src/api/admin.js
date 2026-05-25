import request from './request'

export const adminApi = {
  getStats: () => request.get('/admin/stats'),
  listUsers: (params) => request.get('/admin/users', { params }),
  createUser: (data) => request.post('/admin/users', data),
  updateUser: (id, data) => request.put(`/admin/users/${id}`, data),
  toggleUserStatus: (id, status) => request.put(`/admin/users/${id}/status`, { status }),
  deleteUser: (id) => request.delete(`/admin/users/${id}`),
  listLogs: (params) => request.get('/admin/logs', { params })
}
