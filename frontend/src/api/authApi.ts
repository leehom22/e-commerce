import client from './axiosClient'; import type { AuthSession, LoginRequest, RegisterRequest } from '../types/api';
export const login = (payload: LoginRequest) => client.post<AuthSession>('/public/auth/login', payload).then(r => r.data);
export const register = (payload: RegisterRequest) => client.post('/public/auth/register', payload);
