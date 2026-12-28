import axiosClient from './axiosClient';

export const applicationApi = {
  apply: (jobId, payload) => axiosClient.post(`/jobs/${jobId}/apply`, payload).then((r) => r.data.data),
  getMine: (params) => axiosClient.get('/applications/me', { params }).then((r) => r.data.data),
  getForJob: (jobId, params) => axiosClient.get(`/jobs/${jobId}/applications`, { params }).then((r) => r.data.data),
  getById: (id) => axiosClient.get(`/applications/${id}`).then((r) => r.data.data),
  updateStatus: (id, payload) => axiosClient.patch(`/applications/${id}/status`, payload).then((r) => r.data.data),
};
