export type DiffSegmentType = 'EQUAL' | 'INSERT' | 'DELETE';

export interface DiffSegmentDto {
  type: DiffSegmentType;
  text: string;
}

export interface FieldChangeDto {
  changed: boolean;
  sourceValue?: string;
  targetValue?: string;
  diffSegments?: DiffSegmentDto[];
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
  topicsAdded: number;
  topicsRemoved: number;
  topicsModified: number;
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
