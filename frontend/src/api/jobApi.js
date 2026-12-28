import axiosClient from './axiosClient';

export const jobApi = {
  browse: (params) => axiosClient.get('/jobs', { params }).then((r) => r.data.data),
  getById: (id) => axiosClient.get(`/jobs/${id}`).then((r) => r.data.data),
  getMine: (params) => axiosClient.get('/jobs/mine', { params }).then((r) => r.data.data),
  create: (payload) => axiosClient.post('/jobs', payload).then((r) => r.data.data),
  update: (id, payload) => axiosClient.put(`/jobs/${id}`, payload).then((r) => r.data.data),
  remove: (id) => axiosClient.delete(`/jobs/${id}`).then((r) => r.data),
  report: (id, payload) => axiosClient.post(`/jobs/${id}/report`, payload).then((r) => r.data.data),
};
