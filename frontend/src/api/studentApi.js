import axiosClient from './axiosClient';

export const studentApi = {
  getProfile: () => axiosClient.get('/students/profile').then((r) => r.data.data),
  updateProfile: (payload) => axiosClient.put('/students/profile', payload).then((r) => r.data.data),
  getDashboard: () => axiosClient.get('/students/dashboard').then((r) => r.data.data),
  listResumes: () => axiosClient.get('/students/resume').then((r) => r.data.data),
  uploadResume: (file) => {
    const formData = new FormData();
    formData.append('file', file);
    return axiosClient.post('/students/resume', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    }).then((r) => r.data.data);
  },
  setActiveResume: (resumeId) => axiosClient.patch(`/students/resumes/${resumeId}/active`).then((r) => r.data.data),
  deleteResume: (resumeId) => axiosClient.delete(`/students/resumes/${resumeId}`).then((r) => r.data),
  downloadResume: async (resumeId, filename = 'resume.pdf') => {
    const res = await axiosClient.get(`/students/resumes/${resumeId}/download`, { responseType: 'blob' });
    const url = window.URL.createObjectURL(new Blob([res.data], { type: 'application/pdf' }));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', filename);
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
  },
  viewStudentProfile: (studentProfileId) => axiosClient.get(`/students/${studentProfileId}`).then((r) => r.data.data),
};
