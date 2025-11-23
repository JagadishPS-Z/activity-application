import axios from "axios";

const API_URL = 'http://localhost:8086/api';

const api = axios.create({
    baseURL:API_URL
});

api.interceptors.request.use((config) => {
    const userId = localStorage.getItem('userId');
    const token = localStorage.getItem('token');

    if (token) {
        config.headers['Authorization'] = `Bearer ${token}`;
    }

    if (userId) {
        config.headers['X-User-ID'] = userId;
    }
    return config;
}
);


export const getActivities = () => api.get('/activity/all');
export const addActivity = (activity) => api.post('/activity/create', activity);
export const getActivityDetail = (id) => api.get(`/recommendations/activity/${id}`);
export const syncStrava = () => api.post(`/strava/sync?userId=${localStorage.getItem('userId')}`,{});

