import axios, { type InternalAxiosRequestConfig } from 'axios';
import { session } from './tokenStorage';
import type { AuthSession } from '../types/api';
const client = axios.create({ baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api', headers: { 'Content-Type': 'application/json' } });
client.interceptors.request.use((config: InternalAxiosRequestConfig) => { const token = session.get()?.accessToken; if (token) config.headers.Authorization = `Bearer ${token}`; return config; });
let refreshPromise: Promise<{ data: AuthSession }> | undefined;
client.interceptors.response.use(response => response, async error => { const original = error.config as InternalAxiosRequestConfig & { _retry?: boolean }; if (!original || error.response?.status !== 401 || original._retry || original.url?.includes('/public/auth/refresh')) return Promise.reject(error); const current = session.get(); if (!current?.refreshToken) return Promise.reject(error); original._retry = true; try { refreshPromise ??= axios.post<AuthSession>(`${client.defaults.baseURL}/public/auth/refresh`, { refreshToken: current.refreshToken }); const { data } = await refreshPromise; session.set({ ...current, ...data, refreshToken: data.refreshToken || current.refreshToken }); original.headers.Authorization = `Bearer ${data.accessToken}`; return client(original); } catch (refreshError) { session.clear(); window.dispatchEvent(new Event('shopee:logout')); return Promise.reject(refreshError); } finally { refreshPromise = undefined; } });
export default client;
