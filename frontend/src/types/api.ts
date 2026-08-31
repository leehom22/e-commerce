export interface AuthSession { accessToken: string; refreshToken: string; userId: number; email: string; roles: string[]; }
export interface LoginRequest { email: string; password: string; }
export interface RegisterRequest { email: string; password: string; firstName: string; lastName: string; phone: string; dob: string; avatarUrl: string; }
export interface Address { id: number; receiverName: string; phone: string; country: string; state: string; city: string; postcode: string; addressLine1: string; addressLine2?: string; defaultAddress: boolean; }
export type AddressRequest = Omit<Address, 'id' | 'defaultAddress'>;
export interface UserProfile { id: number; email: string; enabled: boolean; locked: boolean; firstName?: string; lastName?: string; phone?: string; dob?: string; avatarUrl?: string; addresses: Address[]; }
export interface Category { categoryId: number; categoryName: string; }
