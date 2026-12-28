import axiosClient from './axiosClient';

export const recruiterApi = {
  getProfile: () => axiosClient.get('/recruiters/profile').then((r) => r.data.data),
  updateProfile: (payload) => axiosClient.put('/recruiters/profile', payload).then((r) => r.data.data),
  getDashboard: () => axiosClient.get('/recruiters/dashboard').then((r) => r.data.data),
  getAllApplicants: (params) => axiosClient.get('/recruiters/applications', { params }).then((r) => r.data.data),
};
