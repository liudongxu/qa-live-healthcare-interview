import { apiRequest } from './client';

export interface Doctor {
  id: string;
  username: string;
  name: string;
  nameEn: string;
  title: string;
  titleEn: string;
  department: string;
  departmentEn: string;
  avatar: string;
  experience: string;
  experienceEn: string;
  specialties: string[];
  specialtiesEn: string[];
  isActive: boolean;
}

interface DoctorLoginResponse {
  token: string;
  doctor: Doctor;
}

export function listDoctors(): Promise<Doctor[]> {
  return apiRequest<Doctor[]>('/api/doctors');
}

export function listActiveDoctors(): Promise<Doctor[]> {
  return apiRequest<Doctor[]>('/api/doctors/active');
}

export function doctorLogin(username: string, password: string): Promise<DoctorLoginResponse> {
  return apiRequest<DoctorLoginResponse>('/api/doctors/login', {
    method: 'POST',
    body: JSON.stringify({ username, password }),
  });
}
