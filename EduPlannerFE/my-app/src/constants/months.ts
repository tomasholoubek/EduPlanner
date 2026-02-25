import {MonthlyPlanMonthEnum} from '../api';

export const MONTHS = [
  {label: 'Září', value: MonthlyPlanMonthEnum.September},
  {label: 'Říjen', value: MonthlyPlanMonthEnum.October},
  {label: 'Listopad', value: MonthlyPlanMonthEnum.November},
  {label: 'Prosinec', value: MonthlyPlanMonthEnum.December},
  {label: 'Leden', value: MonthlyPlanMonthEnum.January},
  {label: 'Únor', value: MonthlyPlanMonthEnum.February},
  {label: 'Březen', value: MonthlyPlanMonthEnum.March},
  {label: 'Duben', value: MonthlyPlanMonthEnum.April},
  {label: 'Květen', value: MonthlyPlanMonthEnum.May},
  {label: 'Červen', value: MonthlyPlanMonthEnum.June},
];

export const getMonthLabel = (month?: string): string => {
  return MONTHS.find((m) => m.value === month)?.label || month || '';
};
