import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuthStore } from '../store/authStore';
import { EnseignantApi, type EmploiDto } from '../api/api';
import { Button } from '../components/Button';
import { Printer, ArrowLeft } from 'lucide-react';

export function PrintSchedule() {
    const { user } = useAuthStore();
    const navigate = useNavigate();
    const [emploi, setEmploi] = useState<EmploiDto | null>(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        if (user) {
            fetchEmploi();
        }
    }, [user?.id]);

    const fetchEmploi = async () => {
        if (!user) return;
        try {
            const data = await EnseignantApi.getEmploi(user.id);
            setEmploi(data);
        } catch (error) {
            console.error('Failed to fetch emploi', error);
        } finally {
            setLoading(false);
        }
    };

    const handlePrint = () => {
        window.print();
    };

    const parseDate = (dateInput: string | number[]): string => {
        if (Array.isArray(dateInput)) {
            const [year, month, day] = dateInput;
            return `${String(day).padStart(2, '0')}/${String(month).padStart(2, '0')}/${year}`;
        }
        const date = new Date(dateInput);
        return date.toLocaleDateString('fr-FR');
    };

    if (loading) {
        return (
            <div className="min-h-screen flex items-center justify-center">
                <p className="text-gray-500">Chargement...</p>
            </div>
        );
    }

    if (!emploi) {
        return (
            <div className="min-h-screen flex items-center justify-center">
                <p className="text-gray-500">Aucune donnée disponible</p>
            </div>
        );
    }

    return (
        <div className="min-h-screen bg-white">
            {/* Print buttons - hidden when printing */}
            <div className="print:hidden fixed top-4 right-4 flex gap-2 z-10">
                <Button
                    onClick={() => navigate('/dashboard')}
                    className="bg-gray-600 hover:bg-gray-700 text-white flex items-center gap-2"
                >
                    <ArrowLeft size={16} />
                    Retour
                </Button>
                <Button
                    onClick={handlePrint}
                    className="bg-indigo-600 hover:bg-indigo-700 text-white flex items-center gap-2"
                >
                    <Printer size={16} />
                    Imprimer
                </Button>
            </div>

            {/* Printable content */}
            <div className="max-w-4xl mx-auto p-8">
                {/* Header */}
                <div className="text-center mb-8 border-b-2 border-gray-300 pb-6">
                    <h1 className="text-3xl font-bold text-gray-900 mb-2">Emploi du Temps</h1>
                    <h2 className="text-xl text-gray-700">
                        {emploi.enseignant.prenom} {emploi.enseignant.nom}
                    </h2>
                    <p className="text-gray-600 mt-1">Grade: {emploi.enseignant.grade}</p>
                    <p className="text-gray-600">Email: {emploi.enseignant.email}</p>
                </div>

                {/* Matières Enseignées */}
                <div className="mb-8">
                    <h3 className="text-2xl font-bold text-gray-900 mb-4 border-b border-gray-300 pb-2">
                        Matières Enseignées
                    </h3>
                    {emploi.matieres.length > 0 ? (
                        <table className="w-full border-collapse border border-gray-300">
                            <thead>
                                <tr className="bg-gray-100">
                                    <th className="border border-gray-300 px-4 py-2 text-left">Date</th>
                                    <th className="border border-gray-300 px-4 py-2 text-left">Horaire</th>
                                    <th className="border border-gray-300 px-4 py-2 text-left">Matière</th>
                                </tr>
                            </thead>
                            <tbody>
                                {emploi.matieres
                                    .sort((a, b) => new Date(a.date).getTime() - new Date(b.date).getTime())
                                    .map((seance, index) => (
                                        <tr key={index} className="hover:bg-gray-50">
                                            <td className="border border-gray-300 px-4 py-2">
                                                {parseDate(seance.date)}
                                            </td>
                                            <td className="border border-gray-300 px-4 py-2">
                                                {seance.horaire}
                                            </td>
                                            <td className="border border-gray-300 px-4 py-2 font-medium">
                                                {seance.matiere}
                                            </td>
                                        </tr>
                                    ))}
                            </tbody>
                        </table>
                    ) : (
                        <p className="text-gray-500 italic">Aucune matière enseignée</p>
                    )}
                </div>

                {/* Vœux de Surveillance */}
                <div className="mb-8">
                    <h3 className="text-2xl font-bold text-gray-900 mb-4 border-b border-gray-300 pb-2">
                        Vœux de Surveillance
                    </h3>
                    {emploi.surveillances.length > 0 ? (
                        <table className="w-full border-collapse border border-gray-300">
                            <thead>
                                <tr className="bg-gray-100">
                                    <th className="border border-gray-300 px-4 py-2 text-left">Date</th>
                                    <th className="border border-gray-300 px-4 py-2 text-left">Horaire</th>
                                    <th className="border border-gray-300 px-4 py-2 text-left">Matière</th>
                                    <th className="border border-gray-300 px-4 py-2 text-center">Statut</th>
                                </tr>
                            </thead>
                            <tbody>
                                {emploi.surveillances
                                    .sort((a, b) => new Date(a.date).getTime() - new Date(b.date).getTime())
                                    .map((seance, index) => (
                                        <tr key={index} className="hover:bg-gray-50">
                                            <td className="border border-gray-300 px-4 py-2">
                                                {parseDate(seance.date)}
                                            </td>
                                            <td className="border border-gray-300 px-4 py-2">
                                                {seance.horaire}
                                            </td>
                                            <td className="border border-gray-300 px-4 py-2">
                                                {seance.matiere}
                                            </td>
                                            <td className="border border-gray-300 px-4 py-2 text-center">
                                                <span className={`px-2 py-1 rounded text-sm ${seance.valide
                                                        ? 'bg-green-100 text-green-800'
                                                        : 'bg-yellow-100 text-yellow-800'
                                                    }`}>
                                                    {seance.valide ? 'Validé' : 'En attente'}
                                                </span>
                                            </td>
                                        </tr>
                                    ))}
                            </tbody>
                        </table>
                    ) : (
                        <p className="text-gray-500 italic">Aucun vœu de surveillance</p>
                    )}
                </div>

                {/* Footer */}
                <div className="mt-12 text-center text-sm text-gray-500 border-t border-gray-300 pt-4">
                    <p>Document généré le {new Date().toLocaleDateString('fr-FR')} à {new Date().toLocaleTimeString('fr-FR')}</p>
                </div>
            </div>
        </div>
    );
}
