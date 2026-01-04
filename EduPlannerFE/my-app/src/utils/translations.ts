import translations from '../locales/cs.json';

type TranslationPath = string;

/**
 * Získá překlad na základě cesty k překladu
 * @param path - Cesta k překladu (např. "errors.auth.INVALID_CREDENTIALS")
 * @param params - Volitelné parametry pro interpolaci (např. {min: 5, max: 20})
 * @returns Přeložený text nebo původní klíč, pokud překlad neexistuje
 */
export function t(path: TranslationPath, params?: Record<string, string | number>): string {
  const keys = path.split('.');
  let value: any = translations;

  for (const key of keys) {
    if (value && typeof value === 'object' && key in value) {
      value = value[key];
    } else {
      return path; // Vrátit klíč, pokud překlad neexistuje
    }
  }

  if (typeof value !== 'string') {
    return path;
  }

  // Interpolace parametrů
  if (params) {
    return value.replace(/\{(\w+)\}/g, (match, key) => {
      return key in params ? String(params[key]) : match;
    });
  }

  return value;
}

/**
 * Přeloží hodnotu enumu na český text
 */
export const translateEnum = {
  grade: (grade?: string): string => {
    if (!grade) return '';
    return t(`enums.grade.${grade}`) || grade;
  },

  role: (role?: string): string => {
    if (!role) return '';
    return t(`enums.role.${role}`) || role;
  },

  status: (status?: string): string => {
    if (!status) return '';
    return t(`enums.status.${status}`) || status;
  },

  activityType: (type?: string): string => {
    if (!type) return '';
    return t(`enums.activityType.${type}`) || type;
  },
};

/**
 * Získá error message na základě error kódu
 * @param errorCode - Kód chyby (např. "INVALID_CREDENTIALS")
 * @param category - Kategorie chyby (např. "auth", "user", "validation")
 * @returns Přeložená chybová zpráva
 */
export function getErrorMessage(
  errorCode: string,
  category: 'auth' | 'user' | 'subject' | 'subjectPlan' | 'subjectPlanVersion' | 'validation' | 'network' | 'generic' = 'generic'
): string {
  return t(`errors.${category}.${errorCode}`) || t('errors.generic.UNKNOWN_ERROR');
}

/**
 * Získá success message na základě action kódu
 * @param actionCode - Kód akce (např. "USER_CREATED")
 * @returns Přeložená success zpráva
 */
export function getSuccessMessage(actionCode: string): string {
  return t(`messages.success.${actionCode}`) || t('messages.success.LOGIN_SUCCESS');
}

/**
 * Formátuje HTTP error response do čitelné zprávy
 * @param error - Error objekt z API
 * @returns Přeložená chybová zpráva
 */
export function formatApiError(error: any): string {
  // If error object with error key
  if (error?.response?.data?.errorCode) {
    const errorCode = error.response.data.errorCode;
    const category = error.response.data.category || 'generic';
    return getErrorMessage(errorCode, category);
  }

  // If error message in response
  if (error?.response?.data?.message) {
    return error.response.data.message;
  }

  // HTTP status based errors
  if (error?.response?.status) {
    switch (error.response.status) {
      case 400:
        return t('errors.network.BAD_REQUEST');
      case 401:
        return t('errors.auth.UNAUTHORIZED');
      case 403:
        return t('errors.auth.UNAUTHORIZED');
      case 404:
        return t('errors.network.NOT_FOUND');
      case 500:
        return t('errors.network.SERVER_ERROR');
      default:
        return t('errors.generic.SOMETHING_WENT_WRONG');
    }
  }

  // Network error
  if (error?.message === 'Network Error') {
    return t('errors.network.NETWORK_ERROR');
  }

  // Timeout error
  if (error?.code === 'ECONNABORTED') {
    return t('errors.network.TIMEOUT');
  }

  return t('errors.generic.UNKNOWN_ERROR');
}
