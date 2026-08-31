import { Navigate, Outlet } from 'react-router-dom'; import { useAuth } from '../context/AuthContext'; import type { ReactNode } from 'react';
export function ProtectedRoute() { return useAuth().isAuthenticated ? <Outlet /> : <Navigate to="/login" replace />; }
export function RoleGuard({ roles }: { roles: string[] }) { const { hasRole } = useAuth(); return roles.some(hasRole) ? <Outlet /> : <Navigate to="/dashboard" replace />; }
export function PermissionGuard({ permission, children }: { permission: string; children: ReactNode }) { return useAuth().hasPermission(permission) ? <>{children}</> : null; }
