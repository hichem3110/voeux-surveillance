import axios from 'axios';

// --- Types ---

export interface HoraireDto {
    id: number;
    hDebut: string;
    hFin: string;
}

export interface MatiereDto {
    id: number;
    nom: string;
    nbpaquet: number;
}

export interface EnseignantDto {
    id: number;
    nom: string;
    prenom: string;
    email: string;
    grade: string;
    matieres: string[]; // Set<String> in backend -> string[] in frontend
    quotaHebdo: number;
    seanceId: number;
    valide: boolean;
    dateVoeu: string;
}

export interface SeanceDto {
    id: number;
    date: string | number[];
    horaire: HoraireDto;
    matieres: MatiereDto[];
    chosen: boolean;
    nbVoeux?: number;
}

export interface VoeuDto {
    id: number;
    enseignantId: number;
    seanceId: number;
    valide: boolean;
    dateVoeu: string;
}

export interface LoginRequest {
    email: string;
    mdp: string;
}

export interface CreateVoeuDto {
    enseignantId: number;
    seanceId: number;
}

export interface ChangeVoeuDto {
    voeuId: number;
    newSeanceId: number;
}

// --- Axios Instance ---

const api = axios.create({
    baseURL: 'http://localhost:8080/api', // Assuming /api prefix based on user request, though controllers have /enseignants etc. User said "baseURL: http://localhost:8080/api".
    // Wait, the controllers have @RequestMapping("/enseignants") etc.
    // If the user says baseURL is /api, then the full URL would be /api/enseignants.
    // I should check if there is a global prefix.
    // The user said "baseURL: http://localhost:8080/api".
    // I will respect that.
});

// Add a response interceptor for error handling
api.interceptors.response.use(
    (response) => response,
    (error) => {
        console.error('API Error:', error.response?.data || error.message);
        return Promise.reject(error);
    }
);

// --- API Calls ---

export const EnseignantApi = {
    login: async (credentials: LoginRequest): Promise<EnseignantDto> => {
        const response = await api.post<EnseignantDto>('/enseignants/login', credentials);
        return response.data;
    },
    getById: async (id: number): Promise<EnseignantDto> => {
        const response = await api.get<EnseignantDto>(`/enseignants/${id}`);
        return response.data;
    },
    getMatieres: async (id: number): Promise<MatiereDto[]> => {
        const response = await api.get<MatiereDto[]>(`/enseignants/${id}/matieres`);
        return response.data;
    },
    getEmploi: async (id: number): Promise<EmploiDto> => {
        const response = await api.get<EmploiDto>(`/enseignants/${id}/emploi`);
        return response.data;
    },
};

export interface SeanceEmploiDto {
    id: number;
    date: string;
    horaire: string;
    matiere: string;
    valide: boolean;
}

export interface EmploiDto {
    enseignant: EnseignantDto;
    matieres: SeanceEmploiDto[];
    surveillances: SeanceEmploiDto[];
}

export const SeanceApi = {
    getAll: async (): Promise<SeanceDto[]> => {
        const response = await api.get<SeanceDto[]>('/seances');
        return response.data;
    },
    getAvailableForEnseignant: async (enseignantId: number): Promise<SeanceDto[]> => {
        const response = await api.get<SeanceDto[]>(`/seances/disponible/${enseignantId}`);
        return response.data;
    },
    getById: async (id: number): Promise<SeanceDto> => {
        const response = await api.get<SeanceDto>(`/seances/${id}`);
        return response.data;
    },
};

export const VoeuApi = {
    create: async (dto: CreateVoeuDto): Promise<any> => {
        const response = await api.post('/voeux/create', dto);
        return response.data;
    },
    delete: async (voeuId: number): Promise<string> => {
        const response = await api.delete<string>(`/voeux/delete/${voeuId}`);
        return response.data;
    },
    change: async (dto: ChangeVoeuDto): Promise<any> => {
        const response = await api.put('/voeux/change', dto);
        return response.data;
    },
    validateAll: async (enseignantId: number): Promise<string> => {
        const response = await api.put(`/voeux/validateAll/${enseignantId}`);
        return response.data;
    },
    getByEnseignant: async (enseignantId: number): Promise<VoeuDto[]> => {
        const response = await api.get<VoeuDto[]>(`/voeux/enseignant/${enseignantId}`);
        return response.data;
    },
};

export default api;
