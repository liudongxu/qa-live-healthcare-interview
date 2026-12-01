import { apiRequest } from './client';

const TOKEN_KEY = 'qa_patient_token';

export interface AuthUser {
  id: string;
  username: string;
  displayName: string;
  birthday: string | null;
  phone: string | null;
}

export interface AuthResponse {
  token: string;
  user: AuthUser;
}

export interface RegisterPayload {
  username: string;
  password: string;
  displayName: string;
  birthday?: string;
  phone?: string;
}

export function getPatientToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function setPatientToken(token: string): void {
  localStorage.setItem(TOKEN_KEY, token);
}

export function clearPatientToken(): void {
  localStorage.removeItem(TOKEN_KEY);
}

export function loginPatient(username: string, password: string): Promise<AuthResponse> {
  return apiRequest<AuthResponse>('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify({ username, password }),
  });
}

export function registerPatient(payload: RegisterPayload): Promise<AuthResponse> {
  return apiRequest<AuthResponse>('/api/auth/register', {
    method: 'POST',
    body: JSON.stringify(payload),
  });
}

export function fetchCurrentPatient(): Promise<AuthUser> {
  return apiRequest<AuthUser>('/api/auth/me');
}

export async function logoutPatientApi(): Promise<void> {
  if (!getPatientToken()) {
    return;
  }
  try {
    await apiRequest('/api/auth/logout', { method: 'POST' });
  } finally {
    clearPatientToken();
  }
}
