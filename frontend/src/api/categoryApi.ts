import client from './axiosClient'; import type { Category } from '../types/api';
export const getCategories = () => client.get<Category[]>('/public/categories').then(r => r.data);
export const createCategory = (payload: Pick<Category, 'categoryName'>) => client.post('/public/categories', payload);
export const deleteCategory = (id: number) => client.delete(`/public/categories/${id}`);
