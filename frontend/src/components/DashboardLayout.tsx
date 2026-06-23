import React from 'react';
import { useNavigate } from 'react-router-dom';
import { LogOut } from 'lucide-react';
import { useAuthStore } from '../store/authStore';
import { Button } from './Button';

export function DashboardLayout({ children }: { children: React.ReactNode }) {
    const { logout, user } = useAuthStore();
    const navigate = useNavigate();

    const handleLogout = () => {
        logout();
        navigate('/login');
    };

    return (
        <div className="min-h-screen bg-slate-50">
            <header className="sticky top-0 z-50 bg-white/80 backdrop-blur-md border-b border-slate-200 shadow-sm">
                <div className="container mx-auto px-4 h-16 flex items-center justify-between">
                    <div className="flex items-center gap-2">
                        <h1 className="text-xl font-bold text-slate-800 tracking-tight">Gestion Surveillance</h1>
                    </div>

                    <div className="flex items-center gap-6">
                        {user && (
                            <div className="flex flex-col items-end">
                                <span className="text-sm font-medium text-slate-900">
                                    {user.prenom} {user.nom}
                                </span>
                                <span className="text-xs text-slate-500 capitalize">{user.grade}</span>
                            </div>
                        )}
                        <Button
                            variant="ghost"
                            className="text-slate-600 hover:text-red-600 hover:bg-red-50 transition-all duration-200"
                            onClick={handleLogout}
                        >
                            <LogOut className="w-4 h-4 mr-2" />
                            Déconnexion
                        </Button>
                    </div>
                </div>
            </header>
            <main className="container mx-auto px-4 py-8 max-w-7xl">
                {children}
            </main>
        </div>
    );
}
