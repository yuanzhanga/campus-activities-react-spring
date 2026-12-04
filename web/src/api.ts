import axios from 'axios';
import type { Activity, Workspace } from './types';

interface ApiEnvelope<T> {
  code: number;
  message: string;
  data: T;
}

export const api = axios.create({
  baseURL: '/api',
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
  },
});

export async function getWorkspace() {
  const response = await api.get<ApiEnvelope<Workspace>>('/workspace');
  return response.data.data;
}

export async function login(username: string, password: string) {
  await api.post<ApiEnvelope<unknown>>('/auth/login', { username, password });
  return getWorkspace();
}

export async function logout() {
  await api.post('/auth/logout');
}

export async function createActivity(payload: Record<string, unknown>) {
  return api.post<ApiEnvelope<void>>('/activities', payload);
}

export async function projectDecision(id: number, approved: boolean, note: string) {
  return api.post(`/activities/${id}/project-approve`, { approved, note });
}

export async function venueDecision(id: number, approved: boolean, note: string) {
  return api.post(`/activities/${id}/venue-approve`, { approved, note });
}

export async function publishActivity(id: number) {
  return api.post(`/activities/${id}/publish`);
}

export async function registerActivity(id: number) {
  return api.post<ApiEnvelope<{ status: string }>>(`/activities/${id}/registrations`);
}

export async function dropActivity(id: number) {
  return api.delete(`/activities/${id}/registrations/me`);
}

export async function openCheckin(id: number) {
  const response = await api.post<ApiEnvelope<{ code: string }>>(`/activities/${id}/checkin/open`);
  return { ...response, data: response.data.data };
}

export async function checkin(id: number, code: string) {
  return api.post(`/activities/${id}/checkin`, { code });
}

export async function submitFeedback(id: number, rating: number, comment: string) {
  return api.post(`/activities/${id}/feedback`, { rating, comment });
}

export async function askActivity(id: number, question: string) {
  const response = await api.post<ApiEnvelope<{ answer: string; source: string }>>(`/activities/${id}/questions`, { question });
  return { ...response, data: response.data.data };
}

export async function markNotificationsRead() {
  return api.post('/notifications/read');
}
