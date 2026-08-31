import client from './axiosClient'; import type { Address, AddressRequest } from '../types/api';
const root = (id: number) => `/public/users/${id}/addresses`;
export const getAddresses = (id: number) => client.get<Address[]>(root(id)).then(r => r.data);
export const addAddress = (id: number, payload: AddressRequest) => client.post<Address>(`${root(id)}/add`, payload).then(r => r.data);
export const setDefaultAddress = (id: number, addressId: number) => client.patch<Address>(`${root(id)}/${addressId}/default`).then(r => r.data);
export const deleteAddress = (id: number, addressId: number) => client.delete(`${root(id)}/${addressId}`);
