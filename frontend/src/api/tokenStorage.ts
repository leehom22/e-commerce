import type { AuthSession } from '../types/api';
const key = 'shopee-session';
export const session = { get: (): AuthSession | null => JSON.parse(localStorage.getItem(key) || 'null') as AuthSession | null, set: (data: AuthSession) => localStorage.setItem(key, JSON.stringify(data)), clear: () => localStorage.removeItem(key) };
