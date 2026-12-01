import { reactive } from 'vue';
import patientData from '../data/patient-user.json';
import questionData from '../data/question-list.json';
import { doctorLogin, listDoctors } from '../api/doctors';
import type { Doctor } from '../api/doctors';
import {
  clearPatientToken,
  fetchCurrentPatient,
  getPatientToken,
  loginPatient as loginPatientApi,
  logoutPatientApi,
  registerPatient as registerPatientApi,
  setPatientToken,
} from '../api/auth';
import type { AuthUser, RegisterPayload } from '../api/auth';

export type { Doctor };

const DOCTOR_TOKEN_KEY = 'qa_doctor_token';

export interface Patient {
  id: string;
  name: string;
  birthday: string;
  phone: string;
  gender: string;
}

export interface Question {
  id: string;
  patientId: string;
  patientName: string;
  doctorId: string;
  doctorName: string;
  question: string;
  submitTime: string;
  status: 'pending' | 'answered';
  answer: string | null;
  answerTime: string | null;
}

interface State {
  doctors: Doctor[];
  doctorsLoading: boolean;
  doctorsError: string;
  patients: Patient[];
  questions: Question[];
  currentDoctor: Doctor | null;
  currentPatient: Patient | null;
}

const state = reactive<State>({
  doctors: [],
  doctorsLoading: false,
  doctorsError: '',
  patients: patientData as Patient[],
  questions: questionData as Question[],
  currentDoctor: null,
  currentPatient: null,
});

const toPatient = (user: AuthUser): Patient => ({
  id: user.id,
  name: user.displayName,
  birthday: user.birthday ?? '',
  phone: user.phone ?? '',
  gender: '',
});

export const store = {
  state,

  async loadDoctors(): Promise<void> {
    state.doctorsLoading = true;
    state.doctorsError = '';
    try {
      state.doctors = await listDoctors();
    } catch (error) {
      state.doctorsError = (error as Error).message;
    } finally {
      state.doctorsLoading = false;
    }
  },

  async restoreSession(): Promise<void> {
    if (!getPatientToken()) {
      return;
    }
    try {
      state.currentPatient = toPatient(await fetchCurrentPatient());
    } catch {
      clearPatientToken();
      state.currentPatient = null;
    }
  },

  async loginDoctor(username: string, password: string): Promise<Doctor> {
    const response = await doctorLogin(username, password);
    localStorage.setItem(DOCTOR_TOKEN_KEY, response.token);
    state.currentDoctor = response.doctor;
    return response.doctor;
  },

  logoutDoctor(): void {
    localStorage.removeItem(DOCTOR_TOKEN_KEY);
    state.currentDoctor = null;
  },

  async loginPatient(username: string, password: string): Promise<AuthUser> {
    const response = await loginPatientApi(username, password);
    setPatientToken(response.token);
    state.currentPatient = toPatient(response.user);
    return response.user;
  },

  async registerPatient(payload: RegisterPayload): Promise<AuthUser> {
    const response = await registerPatientApi(payload);
    setPatientToken(response.token);
    state.currentPatient = toPatient(response.user);
    return response.user;
  },

  verifyPatient(name: string, birthday: string): Patient {
    let patient = state.patients.find(
      p => p.name === name && p.birthday === birthday
    );

    if (!patient) {
      patient = {
        id: `patient${Date.now()}`,
        name,
        birthday,
        phone: '',
        gender: '',
      };
      state.patients.push(patient);
    }

    state.currentPatient = patient;
    return patient;
  },

  async logoutPatient(): Promise<void> {
    await logoutPatientApi();
    state.currentPatient = null;
  },

  getQuestionsByDoctor(doctorId: string): Question[] {
    return state.questions.filter(q => q.doctorId === doctorId);
  },

  getQuestionsByPatient(patientId: string): Question[] {
    return state.questions.filter(q => q.patientId === patientId);
  },

  addQuestion(question: Omit<Question, 'id' | 'submitTime' | 'status' | 'answer' | 'answerTime'>): Question {
    const newQuestion: Question = {
      ...question,
      id: `q${Date.now()}`,
      submitTime: new Date().toISOString(),
      status: 'pending',
      answer: null,
      answerTime: null,
    };
    state.questions.push(newQuestion);
    return newQuestion;
  },

  answerQuestion(questionId: string, answer: string) {
    const question = state.questions.find(q => q.id === questionId);
    if (question) {
      question.status = 'answered';
      question.answer = answer;
      question.answerTime = new Date().toISOString();
    }
  },

  markQuestionAsAnswered(questionId: string) {
    const question = state.questions.find(q => q.id === questionId);
    if (question) {
      question.status = 'answered';
      question.answer = '已口述解答';
      question.answerTime = new Date().toISOString();
    }
  },

  getDoctorByUsername(username: string): Doctor | undefined {
    return state.doctors.find(d => d.username === username);
  },

  getActiveDoctors(): Doctor[] {
    return state.doctors.filter(d => d.isActive);
  },

  getStatistics() {
    return {
      totalDoctors: state.doctors.length,
      totalQuestions: state.questions.length,
      activeSessions: state.questions.filter(q => q.status === 'pending').length,
      totalSessions: state.doctors.filter(d => d.isActive).length,
    };
  },
};
