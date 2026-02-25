export interface FieldChangeDto {
  changed: boolean;
  sourceValue?: string;
  targetValue?: string;
}

export type TopicChangeType = 'ADDED' | 'REMOVED' | 'MODIFIED' | 'UNCHANGED';

export interface TopicDiffDto {
  changeType: TopicChangeType;
  title?: string;
  sourceEstimatedLessons?: number;
  targetEstimatedLessons?: number;
}

export interface MonthlyPlanDiffDto {
  month: string;
  description: FieldChangeDto;
  outcome: FieldChangeDto;
  topicDiffs: TopicDiffDto[];
  hasChanges: boolean;
}

export interface ComparisonSummaryDto {
  totalMonthsWithChanges: number;
  topicsAdded: number;
  topicsRemoved: number;
  topicsModified: number;
  topicsUnchanged: number;
}

export interface VersionComparisonDto {
  sourceVersionId: string;
  sourceVersionLabel?: string;
  sourceVersionStatus?: string;
  targetVersionId: string;
  targetVersionLabel?: string;
  targetVersionStatus?: string;
  monthlyPlanDiffs: MonthlyPlanDiffDto[];
  summary: ComparisonSummaryDto;
}
