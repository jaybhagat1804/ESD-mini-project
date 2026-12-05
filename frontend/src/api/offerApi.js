import { apiRequest } from './client.js';

export const getOffers = () => apiRequest('/offers');
export const getOffer = (id) => apiRequest(`/offers/${id}`);
export const createOffer = (offer) => apiRequest('/offers', { method: 'POST', body: offer });
export const updateOffer = (id, offer) => apiRequest(`/offers/${id}`, { method: 'PUT', body: offer });
export const deleteOffer = (id) => apiRequest(`/offers/${id}`, { method: 'DELETE' });

export const getOrganisations = () => apiRequest('/organisations');
export const getDomains = () => apiRequest('/domains');
export const getSpecialisations = () => apiRequest('/specialisations');
