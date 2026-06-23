import { useEffect, useState } from 'react';
import { useAuthStore } from '../store/authStore';
import { DashboardLayout } from '../components/DashboardLayout';
import { Card, CardContent, CardHeader, CardTitle } from '../components/Card';
import { SeanceApi, VoeuApi, type SeanceDto, type VoeuDto, EnseignantApi } from '../api/api';
import { Button } from '../components/Button';
import { CheckCircle, User, BookOpen, Calendar, Trash2 } from 'lucide-react';
import { cn } from '../lib/utils';
import { ScheduleModal } from '../components/ScheduleModal';

export function Dashboard() {
    const { user } = useAuthStore();
    const [seances, setSeances] = useState<SeanceDto[]>([]);
    const [voeux, setVoeux] = useState<VoeuDto[]>([]);
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [message, setMessage] = useState<{ type: 'success' | 'error', text: string } | null>(null);
    const [fetchError, setFetchError] = useState<string | null>(null);
    const [isScheduleModalOpen, setIsScheduleModalOpen] = useState(false);

    // Local state for the fresh user data to ensure validation is correct
    const [currentUser, setCurrentUser] = useState(user);

    useEffect(() => {
        if (user) {
            fetchData();
        }
    }, [user?.id]);

    const fetchData = async () => {
        if (!user) return;
        try {
            const [allSeances, myVoeux, freshUser] = await Promise.all([
                SeanceApi.getAll(),
                VoeuApi.getByEnseignant(user.id),
                EnseignantApi.getById(user.id)
            ]);

            // Update local user state with fresh data from backend
            setCurrentUser(freshUser);

            // Filter out seances with missing data
            const validSeances = allSeances.filter(s => s.horaire && s.horaire.hDebut && s.horaire.hFin);

            setSeances(validSeances);
            setVoeux(myVoeux);
        } catch (error: any) {
            console.error('Failed to fetch data', error);
            setFetchError(error.message || 'Erreur de chargement des données');
        } finally {
            setLoading(false);
        }
    };

    const handleToggleSeance = async (seance: SeanceDto) => {
        if (!user) return;

        const existingVoeu = voeux.find(v => v.seanceId === seance.id);

        // Optimistic update
        if (existingVoeu) {
            // Remove voeu
            const newVoeux = voeux.filter(v => v.id !== existingVoeu.id);
            setVoeux(newVoeux);

            // Update seance count
            setSeances(prev => prev.map(s =>
                s.id === seance.id
                    ? { ...s, nbVoeux: Math.max((s.nbVoeux || 0) - 1, 0) }
                    : s
            ));

            try {
                console.log('Deleting voeu with ID:', existingVoeu.id);
                await VoeuApi.delete(existingVoeu.id);
                console.log('Voeu deleted successfully');
                setMessage({ type: 'success', text: 'Voeu supprimé avec succès' });
                setTimeout(() => setMessage(null), 3000);
            } catch (error) {
                // Revert on error
                setVoeux(voeux);
                // Revert seance count
                setSeances(prev => prev.map(s =>
                    s.id === seance.id
                        ? { ...s, nbVoeux: (s.nbVoeux || 0) + 1 }
                        : s
                ));
                console.error('Error deleting voeu', error);
            }
        } else {
            // Add voeu
            // Check if session is already full
            const totalNbPaquets = seance.matieres.reduce((acc, m) => acc + m.nbpaquet, 0);
            const totalPlaces = Math.floor(totalNbPaquets * 1.5);
            if ((seance.nbVoeux || 0) >= totalPlaces) {
                setMessage({ type: 'error', text: 'Séance saturée - places complètes' });
                setTimeout(() => setMessage(null), 3000);
                return;
            }

            // Check quota
            const effectiveQuota = calculateEffectiveQuota();
            if (voeux.length >= effectiveQuota) {
                setMessage({ type: 'error', text: 'Séance atteint !' });
                setTimeout(() => setMessage(null), 3000);
                return;
            }

            const tempId = Date.now(); // Temporary ID
            const newVoeu: VoeuDto = {
                id: tempId,
                enseignantId: user.id,
                seanceId: seance.id,
                valide: false,
                dateVoeu: new Date().toISOString()
            };

            setVoeux([...voeux, newVoeu]);

            // Update seance count
            setSeances(prev => prev.map(s =>
                s.id === seance.id
                    ? { ...s, nbVoeux: (s.nbVoeux || 0) + 1 }
                    : s
            ));

            try {
                const created = await VoeuApi.create({
                    enseignantId: user.id,
                    seanceId: seance.id
                });
                console.log('Voeu created response:', created);
                // Update with real ID
                setVoeux(prev => prev.map(v => v.id === tempId ? { ...v, id: created.id } : v));
                setMessage({ type: 'success', text: 'Voeu choisi avec succès' });
                setTimeout(() => setMessage(null), 3000);
            } catch (error) {
                setVoeux(voeux);
                // Revert seance count
                setSeances(prev => prev.map(s =>
                    s.id === seance.id
                        ? { ...s, nbVoeux: Math.max((s.nbVoeux || 0) - 1, 0) }
                        : s
                ));
                console.error('Error creating voeu', error);
            }
        }
    };

    const handleValidate = async () => {
        if (!user) return;

        if (quotaChoisi < effectiveQuota) {
            setMessage({ type: 'error', text: `Tu dois choisir le reste des séances (${effectiveQuota - quotaChoisi})` });
            setTimeout(() => setMessage(null), 3000);
            return;
        }

        setSaving(true);
        try {
            await VoeuApi.validateAll(user.id);
            setMessage({ type: 'success', text: 'Modifications validées avec succès !' });
            // Refresh data to be sure
            await fetchData();
        } catch (error: any) {
            const errorMsg = error.response?.data?.message || error.response?.data || 'Erreur lors de la validation.';
            setMessage({ type: 'error', text: typeof errorMsg === 'string' ? errorMsg : 'Erreur lors de la validation.' });
        } finally {
            setSaving(false);
            setTimeout(() => setMessage(null), 3000);
        }
    };

    // Helper to parse date from backend (handles string "YYYY-MM-DD" or array [Y, M, D])
    const parseDate = (dateInput: string | number[]): string => {
        if (Array.isArray(dateInput)) {
            const [year, month, day] = dateInput;
            return `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
        }
        return dateInput;
    };

    // --- Grid Logic ---

    const daysOfWeek = ['Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi', 'Samedi'];

    // Helper to get day name from date string (YYYY-MM-DD)
    const getDayNameFromDate = (dateStr: string) => {
        const date = new Date(dateStr);
        return date.toLocaleDateString('fr-FR', { weekday: 'long' });
    };

    // Get unique time slots from all sessions
    const timeSlots = Array.from(new Set(seances.map(s =>
        `${s.horaire.hDebut.substring(0, 5)} - ${s.horaire.hFin.substring(0, 5)}`
    ))).sort();

    // Group sessions by Day -> TimeSlot
    // Map: DayName -> { TimeSlot -> Seance }
    const scheduleMap = new Map<string, Map<string, SeanceDto>>();

    seances.forEach(s => {
        const dateStr = parseDate(s.date);
        const dayName = getDayNameFromDate(dateStr);
        // Capitalize first letter
        const dayNameCap = dayName.charAt(0).toUpperCase() + dayName.slice(1);

        // Only process if it's one of our target days (ignore Sunday if not needed, or handle it)
        if (daysOfWeek.includes(dayNameCap)) {
            if (!scheduleMap.has(dayNameCap)) {
                scheduleMap.set(dayNameCap, new Map());
            }
            const timeSlot = `${s.horaire.hDebut.substring(0, 5)} - ${s.horaire.hFin.substring(0, 5)}`;
            scheduleMap.get(dayNameCap)?.set(timeSlot, s);
        }
    });

    const isChosen = (seanceId: number) => voeux.some(v => v.seanceId === seanceId);

    // Calculate effective quota: (Charge * 1.5) - (Sessions containing teacher's subjects)
    const calculateEffectiveQuota = () => {
        if (!currentUser || !seances.length) return 0;

        // Count sessions that contain any of the teacher's subjects
        const sessionsWithMySubjects = seances.filter(s =>
            s.matieres.some(m => currentUser.matieres.includes(m.nom))
        ).length;

        // Formula: Charge * 1.5 - SessionsOfTheirSubjects
        const rawQuota = currentUser.quotaHebdo || 0;
        return Math.floor((rawQuota * 1.5) - sessionsWithMySubjects);
    };

    const effectiveQuota = calculateEffectiveQuota();
    const quotaChoisi = voeux.length;
    const quotaRestant = effectiveQuota - quotaChoisi;

    return (
        <DashboardLayout>
            {/* Header Info Card */}
            <Card className="mb-8 border-none shadow-sm bg-white">
                <CardContent className="p-6">
                    <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
                        <div className="flex items-start gap-3">
                            <div className="p-2 bg-slate-100 rounded-lg text-slate-600">
                                <User size={24} />
                            </div>
                            <div>
                                <p className="text-sm text-slate-500">Enseignant</p>
                                <p className="font-medium text-slate-900">{currentUser?.nom} {currentUser?.prenom}</p>
                            </div>
                        </div>

                        <div className="flex items-start gap-3">
                            <div className="p-2 bg-slate-100 rounded-lg text-slate-600">
                                <CheckCircle size={24} />
                            </div>
                            <div>
                                <p className="text-sm text-slate-500">Grade</p>
                                <p className="font-medium text-slate-900">{currentUser?.grade}</p>
                            </div>
                        </div>

                        <div className="flex items-start gap-3">
                            <div className="p-2 bg-slate-100 rounded-lg text-slate-600">
                                <Calendar size={24} />
                            </div>
                            <div>
                                <p className="text-sm text-slate-500">Charge</p>
                                <p className="font-medium text-slate-900">{effectiveQuota} séances</p>
                            </div>
                        </div>

                        <div className="flex items-start gap-3">
                            <div className="p-2 bg-slate-100 rounded-lg text-slate-600">
                                <BookOpen size={24} />
                            </div>
                            <div>
                                <p className="text-sm text-slate-500">Matières Enseignées</p>
                                <div className="flex flex-wrap gap-1">
                                    {currentUser?.matieres.map((m, i) => (
                                        <span key={i} className="text-xs font-medium text-slate-600 bg-slate-100 px-2 py-0.5 rounded border border-slate-200">
                                            {m}
                                        </span>
                                    ))}
                                </div>
                            </div>
                        </div>
                    </div>
                </CardContent>
            </Card>

            {/* Sessions Grouped by Day */}
            <div className="mb-24 space-y-8">
                {daysOfWeek.map((day) => {
                    const daySessions = seances.filter(s => {
                        const dateStr = parseDate(s.date);
                        const dayName = getDayNameFromDate(dateStr);
                        const dayNameCap = dayName.charAt(0).toUpperCase() + dayName.slice(1);
                        return dayNameCap === day;
                    }).sort((a, b) => {
                        // Sort by time
                        return a.horaire.hDebut.localeCompare(b.horaire.hDebut);
                    });

                    if (daySessions.length === 0) return null;

                    return (
                        <Card key={day} className="border-none shadow-md overflow-hidden">
                            <CardHeader className="bg-slate-50 border-b border-slate-100 py-4">
                                <CardTitle className="text-lg font-bold text-slate-800 flex items-center gap-2">
                                    <Calendar className="w-5 h-5 text-indigo-500" />
                                    {day}
                                    <span className="text-sm font-normal text-slate-500 ml-2">
                                        ({daySessions.length} séances)
                                    </span>
                                </CardTitle>
                            </CardHeader>
                            <CardContent className="p-0">
                                <div className="overflow-x-auto">
                                    <table className="w-full text-sm text-left">
                                        <thead className="text-xs text-slate-500 uppercase bg-white border-b border-slate-100">
                                            <tr>
                                                <th className="px-6 py-3 font-semibold w-32">Heure</th>
                                                <th className="px-6 py-3 font-semibold text-center w-24">Paquets</th>
                                                <th className="px-6 py-3 font-semibold text-center w-32">Places</th>
                                                <th className="px-6 py-3 font-semibold text-center w-32">Statut</th>
                                                <th className="px-6 py-3 font-semibold text-right w-32">Action</th>
                                            </tr>
                                        </thead>
                                        <tbody className="divide-y divide-slate-50 bg-white">
                                            {daySessions.map((seance) => {
                                                const timeSlot = `${seance.horaire.hDebut.substring(0, 5)} - ${seance.horaire.hFin.substring(0, 5)}`;
                                                const selected = isChosen(seance.id);

                                                // Calculate raw packets (Sum of nbpaquet)
                                                const totalNbPaquets = seance.matieres.reduce((acc, m) => acc + m.nbpaquet, 0);
                                                // Calculate places (Packets * 1.5)
                                                const totalPlaces = Math.floor(totalNbPaquets * 1.5);

                                                const hasMySubject = seance.matieres.some(m => currentUser?.matieres.includes(m.nom));
                                                const isComplete = (seance.nbVoeux || 0) >= totalPlaces;
                                                const isInvalidSelection = selected && hasMySubject;

                                                return (
                                                    <tr
                                                        key={seance.id}
                                                        className={cn(
                                                            "transition-colors hover:bg-slate-50/80",
                                                            selected ? "bg-indigo-50/40" : ""
                                                        )}
                                                    >
                                                        <td className="px-6 py-4">
                                                            <span className="font-bold text-slate-700">{timeSlot}</span>
                                                        </td>
                                                        <td className="px-6 py-4 text-center">
                                                            <span className="text-slate-600 font-medium">{totalNbPaquets}</span>
                                                        </td>
                                                        <td className="px-6 py-4 text-center">
                                                            <div className="flex items-center justify-center gap-1">
                                                                <span className={cn(
                                                                    "font-bold",
                                                                    isComplete ? "text-red-600" : "text-green-600"
                                                                )}>
                                                                    {seance.nbVoeux || 0}
                                                                </span>
                                                                <span className="text-slate-400">/ {totalPlaces}</span>
                                                            </div>
                                                        </td>
                                                        <td className="px-6 py-4 text-center">
                                                            {isInvalidSelection ? (
                                                                <span className="inline-flex items-center gap-1 text-red-600 font-medium text-xs bg-red-50 px-2 py-1 rounded-full">
                                                                    Invalide
                                                                </span>
                                                            ) : selected ? (
                                                                <span className="inline-flex items-center gap-1 text-indigo-600 font-medium text-xs bg-indigo-50 px-2 py-1 rounded-full">
                                                                    <CheckCircle className="w-3 h-3" /> Choisi
                                                                </span>
                                                            ) : hasMySubject ? (
                                                                <span className="text-orange-500 text-xs font-medium">Votre matière</span>
                                                            ) : isComplete ? (
                                                                <span className="text-red-500 text-xs font-medium">Complet</span>
                                                            ) : (
                                                                <span className="text-green-600 text-xs font-medium">Disponible</span>
                                                            )}
                                                        </td>
                                                        <td className="px-6 py-4 text-right">
                                                            {selected ? (
                                                                <Button
                                                                    variant="danger"
                                                                    size="sm"
                                                                    onClick={() => handleToggleSeance(seance)}
                                                                    className="h-8 w-8 p-0 rounded-full bg-white border border-red-200 text-red-500 hover:bg-red-50 hover:text-red-600 shadow-sm"
                                                                    title="Retirer"
                                                                >
                                                                    <Trash2 size={14} />
                                                                </Button>
                                                            ) : (
                                                                <Button
                                                                    variant="primary"
                                                                    size="sm"
                                                                    onClick={() => {
                                                                        if (hasMySubject) {
                                                                            setMessage({ type: 'error', text: 'Séance contient votre matière enseignée' });
                                                                            setTimeout(() => setMessage(null), 3000);
                                                                            return;
                                                                        }
                                                                        if (isComplete) {
                                                                            setMessage({ type: 'error', text: 'Séance complète' });
                                                                            setTimeout(() => setMessage(null), 3000);
                                                                            return;
                                                                        }
                                                                        handleToggleSeance(seance);
                                                                    }}
                                                                    disabled={hasMySubject || isComplete}
                                                                    className={cn(
                                                                        "h-8 px-3 text-xs font-medium rounded-lg shadow-sm transition-all",
                                                                        (hasMySubject || isComplete)
                                                                            ? "opacity-50 cursor-not-allowed bg-slate-100 text-slate-400"
                                                                            : "bg-indigo-600 hover:bg-indigo-700 text-white hover:shadow-md"
                                                                    )}
                                                                >
                                                                    Choisir
                                                                </Button>
                                                            )}
                                                        </td>
                                                    </tr>
                                                );
                                            })}
                                        </tbody>
                                    </table>
                                </div>
                            </CardContent>
                        </Card>
                    );
                })}

                {seances.length === 0 && !loading && (
                    <div className="text-center py-12 bg-white rounded-xl border border-dashed border-slate-200">
                        <p className="text-slate-400">Aucune séance disponible pour le moment.</p>
                    </div>
                )}
            </div>

            {/* Footer Actions */}
            <div className="fixed bottom-0 left-0 right-0 bg-white border-t border-gray-200 p-4 shadow-lg">
                <div className="container mx-auto flex justify-between items-center">
                    <div className="flex items-center gap-2">
                        <span className="text-gray-600">Séances choisies :</span>
                        <span className="font-bold text-blue-600">{quotaChoisi}</span>
                        <span className="text-gray-400">/</span>
                        <span className="text-gray-600">Charge :</span>
                        <span className="font-bold text-gray-900">{effectiveQuota}</span>
                    </div>

                    {message && (
                        <div className={cn(
                            "px-4 py-2 rounded-full text-sm font-medium animate-fade-in",
                            message.type === 'success' ? "bg-green-100 text-green-700" : "bg-red-100 text-red-700"
                        )}>
                            {message.text}
                        </div>
                    )}

                    <div className="flex items-center gap-3">
                        <Button
                            onClick={() => setIsScheduleModalOpen(true)}
                            disabled={quotaChoisi !== effectiveQuota}
                            title={quotaChoisi !== effectiveQuota ? `Vous devez compléter votre charge (${effectiveQuota} séances) pour imprimer` : "Imprimer l'emploi du temps"}
                            className="bg-slate-600 hover:bg-slate-700 text-white flex items-center gap-2"
                        >
                            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                                <polyline points="6 9 6 2 18 2 18 9"></polyline>
                                <path d="M6 18H4a2 2 0 0 1-2-2v-5a2 2 0 0 1 2-2h16a2 2 0 0 1 2 2v5a2 2 0 0 1-2 2h-2"></path>
                                <rect x="6" y="14" width="12" height="8"></rect>
                            </svg>
                            Imprimer emploi
                        </Button>
                        <Button
                            onClick={handleValidate}
                            disabled={saving}
                            className="bg-green-600 hover:bg-green-700 text-white"
                        >
                            {saving ? 'Validation...' : 'ENREGISTRER LES VOEUX'}
                        </Button>
                    </div>
                </div>
            </div>

            {/* Spacer for fixed footer */}
            <div className="h-20" />

            {/* Schedule Modal */}
            <ScheduleModal
                isOpen={isScheduleModalOpen}
                onClose={() => setIsScheduleModalOpen(false)}
            />
        </DashboardLayout>
    );
}
