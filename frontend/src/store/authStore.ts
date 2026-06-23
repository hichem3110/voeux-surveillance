import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { EnseignantDto } from '../api/api';

interface AuthState {
    user: EnseignantDto | null;
    isAuthenticated: boolean;
    login: (user: EnseignantDto) => void;
    logout: () => void;
    updateUser: (updates: Partial<EnseignantDto>) => void;
}

export const useAuthStore = create<AuthState>()(
    persist(
        (set) => ({
            user: null,
            isAuthenticated: false,
            login: (user) => set({ user, isAuthenticated: true }),
            logout: () => set({ user: null, isAuthenticated: false }),
            updateUser: (updates) =>
                set((state) => ({
                    user: state.user ? { ...state.user, ...updates } : null,
                })),
        }),
        {
            name: 'auth-storage',
        }
    )
);
