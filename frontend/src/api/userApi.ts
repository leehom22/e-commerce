import client from './axiosClient'; import type { UserProfile } from '../types/api';
export const getProfile = (id: number) => client.get<UserProfile>(`/public/users/${id}/profile`).then(r => r.data);
export const updateAccount = (id: number, payload: { password?: string }) => client.patch<UserProfile>(`/public/users/${id}/account`, payload).then(r => r.data);
export const updateProfile = (id: number, payload: Partial<UserProfile>) => client.patch<UserProfile>(`/public/users/${id}/profile`, payload).then(r => r.data);
