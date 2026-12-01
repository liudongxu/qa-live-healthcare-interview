import { ref } from 'vue';
import zh from './zh.json';
import en from './en.json';

export type Locale = 'zh' | 'en';

type MessageTree = Record<string, unknown>;

const messages: Record<Locale, MessageTree> = {
  zh: zh as MessageTree,
  en: en as MessageTree,
};

const STORAGE_KEY = 'qa_locale';

function readLocale(): Locale {
  try {
    return localStorage.getItem(STORAGE_KEY) === 'en' ? 'en' : 'zh';
  } catch {
    return 'zh';
  }
}

export const locale = ref<Locale>(readLocale());

function lookup(key: string): unknown {
  return key.split('.').reduce<unknown>((current, part) => {
    if (!current || typeof current !== 'object') {
      return undefined;
    }
    return (current as Record<string, unknown>)[part];
  }, messages[locale.value]);
}

export function t(key: string): string {
  const value = lookup(key);
  return typeof value === 'string' ? value : key;
}

export function tList(key: string): string[] {
  const value = lookup(key);
  return Array.isArray(value) ? value.filter((item): item is string => typeof item === 'string') : [];
}

export function setLocale(next: Locale): void {
  locale.value = next;
  document.documentElement.lang = next;
  try {
    localStorage.setItem(STORAGE_KEY, next);
  } catch {
    // localStorage 不可用时仍允许本次会话内切换语言
  }
}

setLocale(locale.value);

export function useI18n() {
  return { locale, setLocale, t, tList };
}
