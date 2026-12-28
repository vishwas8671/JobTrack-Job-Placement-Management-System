import axiosClient from './axiosClient';

export const interviewApi = {
  schedule: (payload) => axiosClient.post('/interviews', payload).then((r) => r.data.data),
  getMine: (params) => axiosClient.get('/interviews/me', { params }).then((r) => r.data.data),
  update: (id, payload) => axiosClient.put(`/interviews/${id}`, payload).then((r) => r.data.data),
};
