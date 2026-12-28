import axiosClient from './axiosClient';

export const notificationApi = {
  getMine: (params) => axiosClient.get('/notifications/me', { params }).then((r) => r.data.data),
  getUnreadCount: () => axiosClient.get('/notifications/unread-count').then((r) => r.data.data.unreadCount),
  markAsRead: (id) => axiosClient.patch(`/notifications/${id}/read`).then((r) => r.data.data),
  markAllAsRead: () => axiosClient.patch('/notifications/read-all').then((r) => r.data.data),
};
