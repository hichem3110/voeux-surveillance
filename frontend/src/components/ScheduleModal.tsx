import { useEffect, useState } from 'react';
import { useAuthStore } from '../store/authStore';
import { EnseignantApi, type EmploiDto, type SeanceEmploiDto } from '../api/api';
import { X } from 'lucide-react';

interface ScheduleModalProps {
    isOpen: boolean;
    onClose: () => void;
}

export function ScheduleModal({ isOpen, onClose }: ScheduleModalProps) {
    const { user } = useAuthStore();
    const [emploi, setEmploi] = useState<EmploiDto | null>(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        if (isOpen && user) {
            fetchEmploi();
        }
    }, [isOpen, user?.id]);

    const fetchEmploi = async () => {
        if (!user) return;
        try {
            console.log('Fetching emploi for user:', user.id);
            const data = await EnseignantApi.getEmploi(user.id);
            console.log('Emploi data received:', data);
            console.log('Matieres:', data.matieres);
            console.log('Surveillances:', data.surveillances);
            setEmploi(data);
            setError(null);
        } catch (error: any) {
            console.error('Failed to fetch emploi', error);
            console.error('Error response:', error.response?.data);
            setError(error.message || 'Erreur de chargement');
        } finally {
            setLoading(false);
        }
    };

    const handlePrint = () => {
        window.print();
    };

    if (!isOpen) return null;

    // Define days and time slots
    const daysOfWeek = ['Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi', 'Samedi'];
    const timeSlots = ['08:00 - 10:00', '11:00 - 13:00', '14:00 - 16:00'];

    // Parse date to get day name
    const parseDate = (dateInput: string | number[]): Date => {
        if (Array.isArray(dateInput)) {
            const [year, month, day] = dateInput;
            return new Date(year, month - 1, day);
        }
        return new Date(dateInput);
    };

    const getDayName = (date: Date): string => {
        const dayNames = ['Dimanche', 'Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi', 'Samedi'];
        return dayNames[date.getDay()];
    };

    // Build schedule grid
    const scheduleGrid: { [key: string]: { [key: string]: { matiere: string; role: string }[] } } = {};

    if (emploi) {
        // Initialize grid
        daysOfWeek.forEach(day => {
            scheduleGrid[day] = {};
            timeSlots.forEach(slot => {
                scheduleGrid[day][slot] = [];
            });
        });

        // Add taught subjects (Responsable)
        emploi.matieres.forEach(seance => {
            const date = parseDate(seance.date);
            const day = getDayName(date);
            const slot = seance.horaire;

            if (scheduleGrid[day] && scheduleGrid[day][slot]) {
                scheduleGrid[day][slot].push({
                    matiere: seance.matiere,
                    role: 'Responsable'
                });
            }
        });

        // Add surveillance wishes
        emploi.surveillances.forEach(seance => {
            const date = parseDate(seance.date);
            const day = getDayName(date);
            const slot = seance.horaire;

            if (scheduleGrid[day] && scheduleGrid[day][slot]) {
                scheduleGrid[day][slot].push({
                    matiere: seance.matiere,
                    role: 'Surveillance'
                });
            }
        });
    }

    return (
        <div className="fixed inset-0 bg-black bg-opacity-50 z-50 flex items-center justify-center p-4">
            <div className="bg-white rounded-lg shadow-xl w-full max-w-6xl max-h-[90vh] overflow-hidden flex flex-col">
                {/* Header */}
                <div className="flex items-center justify-between p-4 border-b print:hidden">
                    <h2 className="text-xl font-bold text-gray-900">Emploi du Temps</h2>
                    <div className="flex gap-2">
                        <button
                            onClick={handlePrint}
                            className="px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 flex items-center gap-2"
                        >
                            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                                <polyline points="6 9 6 2 18 2 18 9"></polyline>
                                <path d="M6 18H4a2 2 0 0 1-2-2v-5a2 2 0 0 1 2-2h16a2 2 0 0 1 2 2v5a2 2 0 0 1-2 2h-2"></path>
                                <rect x="6" y="14" width="12" height="8"></rect>
                            </svg>
                            Imprimer
                        </button>
                        <button
                            onClick={onClose}
                            className="p-2 hover:bg-gray-100 rounded-lg"
                        >
                            <X size={20} />
                        </button>
                    </div>
                </div>

                {/* Content */}
                <div className="flex-1 overflow-auto p-6">
                    {loading ? (
                        <div className="flex items-center justify-center h-full">
                            <p className="text-gray-500">Chargement...</p>
                        </div>
                    ) : emploi ? (
                        <div>
                            {/* Teacher Info */}
                            <div className="text-center mb-6 print:mb-4">
                                <h3 className="text-2xl font-bold text-gray-900">
                                    {emploi.enseignant.prenom} {emploi.enseignant.nom}
                                </h3>
                                <p className="text-gray-600">Grade: {emploi.enseignant.grade}</p>
                            </div>

                            {/* Schedule Grid */}
                            <div className="overflow-x-auto">
                                <table className="w-full border-collapse border-2 border-gray-400">
                                    <thead>
                                        <tr className="bg-gray-200">
                                            <th className="border-2 border-gray-400 px-4 py-3 text-left font-bold">
                                                Horaire
                                            </th>
                                            {daysOfWeek.map(day => (
                                                <th key={day} className="border-2 border-gray-400 px-4 py-3 text-center font-bold">
                                                    {day}
                                                </th>
                                            ))}
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {timeSlots.map(slot => (
                                            <tr key={slot}>
                                                <td className="border-2 border-gray-400 px-4 py-3 font-semibold bg-gray-50 whitespace-nowrap">
                                                    {slot}
                                                </td>
                                                {daysOfWeek.map(day => (
                                                    <td key={`${day}-${slot}`} className="border-2 border-gray-400 px-2 py-2">
                                                        {scheduleGrid[day]?.[slot]?.length > 0 ? (
                                                            <div className="space-y-1">
                                                                {scheduleGrid[day][slot].map((item, idx) => (
                                                                    <div
                                                                        key={idx}
                                                                        className={`p-2 rounded text-sm ${item.role === 'Responsable'
                                                                            ? 'bg-blue-100 border border-blue-300'
                                                                            : 'bg-green-100 border border-green-300'
                                                                            }`}
                                                                    >
                                                                        <div className={`font-semibold ${item.role === 'Responsable'
                                                                            ? 'text-blue-700'
                                                                            : 'text-green-700'
                                                                            }`}>
                                                                            {item.role === 'Responsable' ? <>Responsable - <span className="font-normal">{item.matiere}</span></> : item.role}
                                                                        </div>
                                                                    </div>
                                                                ))}
                                                            </div>
                                                        ) : (
                                                            <div className="text-gray-300 text-center">-</div>
                                                        )}
                                                    </td>
                                                ))}
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                            </div>

                            {/* Footer */}
                            <div className="mt-6 text-center text-sm text-gray-500 print:mt-4">
                                <p>Document généré le {new Date().toLocaleDateString('fr-FR')} à {new Date().toLocaleTimeString('fr-FR')}</p>
                            </div>
                        </div>
                    ) : (
                        <div className="flex items-center justify-center h-full">
                            <p className="text-gray-500">Aucune donnée disponible</p>
                        </div>
                    )}
                </div>
            </div>
        </div>
    );
}
