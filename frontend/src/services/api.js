/* Funções que mapeiam 1:1 os endpoints do backend (ver README → seção API). */
import { http } from './http';

export const authApi = {
  register: (data) => http.post('/api/auth/register', data),
  login: (data) => http.post('/api/auth/login', data),
};

export const profileApi = {
  get: () => http.get('/api/profile'),
  updateName: (name) => http.put('/api/profile/name', { name }),
  changePassword: (currentPassword, newPassword) =>
    http.put('/api/profile/password', { currentPassword, newPassword }),
  updatePhoto: (formData) => http.putForm('/api/profile/photo', formData),
  removePhoto: () => http.del('/api/profile/photo'),
};

export const usersApi = {
  list: () => http.get('/api/users'),
  promote: (id) => http.post(`/api/users/${id}/promote`),
  demote: (id) => http.post(`/api/users/${id}/demote`),
};

export const restaurantsApi = {
  list: (q) => http.get(q ? `/api/restaurants?q=${encodeURIComponent(q)}` : '/api/restaurants'),
  get: (id) => http.get(`/api/restaurants/${id}`),
  create: (formData) => http.postForm('/api/restaurants', formData),
  update: (id, formData) => http.putForm(`/api/restaurants/${id}`, formData),
  remove: (id) => http.del(`/api/restaurants/${id}`),
};

export const reviewsApi = {
  listByRestaurant: (restaurantId) => http.get(`/api/restaurants/${restaurantId}/reviews`),
  create: (restaurantId, formData) => http.postForm(`/api/restaurants/${restaurantId}/reviews`, formData),
  remove: (id) => http.del(`/api/reviews/${id}`),
};
