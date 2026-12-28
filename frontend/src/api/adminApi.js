import axiosClient from './axiosClient';

export const adminApi = {
  getDashboard: () => axiosClient.get('/admin/dashboard').then((r) => r.data.data),
  getUsers: (params) => axiosClient.get('/admin/users', { params }).then((r) => r.data.data),
  updateUserStatus: (id, status) => axiosClient.patch(`/admin/users/${id}/status`, { status }).then((r) => r.data.data),
  getJobs: (params) => axiosClient.get('/admin/jobs', { params }).then((r) => r.data.data),
  updateJobStatus: (id, status) => axiosClient.patch(`/admin/jobs/${id}/status`, null, { params: { status } }).then((r) => r.data.data),
  deleteJob: (id) => axiosClient.delete(`/admin/jobs/${id}`).then((r) => r.data),
  getApplications: (params) => axiosClient.get('/admin/applications', { params }).then((r) => r.data.data),
  getReports: (params) => axiosClient.get('/admin/reports', { params }).then((r) => r.data.data),
  resolveReport: (id, payload) => axiosClient.patch(`/admin/reports/${id}/resolve`, payload).then((r) => r.data.data),
  getAnalytics: () => axiosClient.get('/admin/analytics').then((r) => r.data.data),
};
