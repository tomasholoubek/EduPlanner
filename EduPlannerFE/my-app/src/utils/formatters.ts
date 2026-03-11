import { t, translateEnum } from './translations';

/**
 * Formátuje ročník do českého textu
 * @param grade - Ročník enum (FIRST, SECOND, THIRD, FOURTH)
 * @returns Formátovaný text (např. "1. ročník")
 */
export function formatGrade(grade?: string): string {
  return translateEnum.grade(grade);
}

/**
 * Formátuje roli do českého textu
 * @param role - Role enum (ADMIN, HEADMASTER, TEACHER)
 * @returns Formátovaný text (např. "Administrátor")
 */
export function formatRole(role?: string): string {
  return translateEnum.role(role);
}

/**
 * Formátuje status do českého textu
 * @param status - Status enum (DRAFT, PENDING, APPROVED, REJECTED)
 * @returns Formátovaný text (např. "Čeká na schválení")
 */
export function formatStatus(status?: string): string {
  return translateEnum.status(status);
}

/**
 * Formátuje datum do českého formátu
 * @param date - Datum (Date objekt nebo ISO string)
 * @returns Formátované datum (např. "15. 1. 2024")
 */
export function formatDate(date?: Date | string): string {
  if (!date) return '-';
  const dateObj = typeof date === 'string' ? new Date(date) : date;
  return dateObj.toLocaleDateString('cs-CZ');
}

/**
 * Formátuje datum a čas do českého formátu
 * @param date - Datum (Date objekt nebo ISO string)
 * @returns Formátované datum a čas (např. "15. 1. 2024 14:30")
 */
export function formatDateTime(date?: Date | string): string {
  if (!date) return '-';
  const dateObj = typeof date === 'string' ? new Date(date) : date;
  return dateObj.toLocaleString('cs-CZ');
}

/**
 * Formátuje relativní čas (např. "před 2 hodinami")
 * @param date - Datum (Date objekt nebo ISO string)
 * @returns Relativní čas
 */
export function formatRelativeTime(date?: Date | string): string {
  if (!date) return '-';
  const dateObj = typeof date === 'string' ? new Date(date) : date;
  const now = new Date();
  const diffMs = now.getTime() - dateObj.getTime();
  const diffSec = Math.floor(diffMs / 1000);
  const diffMin = Math.floor(diffSec / 60);
  const diffHour = Math.floor(diffMin / 60);
  const diffDay = Math.floor(diffHour / 24);

  if (diffSec < 60) {
    return 'Před chvílí';
  } else if (diffMin < 60) {
    return `Před ${diffMin} ${diffMin === 1 ? 'minutou' : diffMin < 5 ? 'minutami' : 'minutami'}`;
  } else if (diffHour < 24) {
    return `Před ${diffHour} ${diffHour === 1 ? 'hodinou' : diffHour < 5 ? 'hodinami' : 'hodinami'}`;
  } else if (diffDay < 7) {
    return `Před ${diffDay} ${diffDay === 1 ? 'dnem' : 'dny'}`;
  } else if (diffDay < 30) {
    const weeks = Math.floor(diffDay / 7);
    return `Před ${weeks} ${weeks === 1 ? 'týdnem' : 'týdny'}`;
  } else if (diffDay < 365) {
    const months = Math.floor(diffDay / 30);
    return `Před ${months} ${months === 1 ? 'měsícem' : 'měsíci'}`;
  } else {
    const years = Math.floor(diffDay / 365);
    return `Před ${years} ${years === 1 ? 'rokem' : 'lety'}`;
  }
}

/**
 * Formátuje školní rok
 * @param schoolYear - Školní rok (např. 2024)
 * @returns Formátovaný školní rok (např. "2024/2025")
 */
export function formatSchoolYear(schoolYear?: number): string {
  if (!schoolYear) return '-';
  return `${schoolYear}/${schoolYear + 1}`;
}

/**
 * Formátuje Set do pole pro zobrazení
 * @param set - Set s hodnotami
 * @returns Pole hodnot
 */
export function formatSet<T>(set?: Set<T>): T[] {
  if (!set) return [];
  return Array.from(set);
}

/**
 * Formátuje boolean hodnotu do ano/ne
 * @param value - Boolean hodnota
 * @returns "Ano" nebo "Ne"
 */
export function formatBoolean(value?: boolean): string {
  return value ? t('common.labels.yes') : t('common.labels.no');
}
