import {MonthlyPlanMonthEnum} from '../api';
import { t } from '../utils';

export const MONTHS = [
  {label: t('months.SEPTEMBER'), value: MonthlyPlanMonthEnum.September},
  {label: t('months.OCTOBER'), value: MonthlyPlanMonthEnum.October},
  {label: t('months.NOVEMBER'), value: MonthlyPlanMonthEnum.November},
  {label: t('months.DECEMBER'), value: MonthlyPlanMonthEnum.December},
  {label: t('months.JANUARY'), value: MonthlyPlanMonthEnum.January},
  {label: t('months.FEBRUARY'), value: MonthlyPlanMonthEnum.February},
  {label: t('months.MARCH'), value: MonthlyPlanMonthEnum.March},
  {label: t('months.APRIL'), value: MonthlyPlanMonthEnum.April},
  {label: t('months.MAY'), value: MonthlyPlanMonthEnum.May},
  {label: t('months.JUNE'), value: MonthlyPlanMonthEnum.June},
];

export const getMonthLabel = (month?: string): string => {
  return MONTHS.find((m) => m.value === month)?.label || month || '';
};
