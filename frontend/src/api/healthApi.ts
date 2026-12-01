import { apiClient } from './apiClient';
import type { HealthResponse } from '../types/api';

export const healthApi = {
  checkBackendHealth: async (): Promise<HealthResponse> => {
    return apiClient<HealthResponse>('/health');
  },
};
