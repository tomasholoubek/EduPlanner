import React, {useEffect} from 'react';
import {
  Accordion,
  AccordionDetails,
  AccordionSummary,
  Alert,
  Box,
  Chip,
  CircularProgress,
  Dialog,
  DialogContent,
  DialogTitle,
  IconButton,
  Typography,
} from '@mui/material';
import {
  Add as AddIcon,
  Close as CloseIcon,
  Edit as ModifiedIcon,
  ExpandMore as ExpandMoreIcon,
  Remove as RemoveIcon,
} from '@mui/icons-material';
import {useVersionComparison} from '../hooks';
import {getMonthLabel} from '../constants/months';
import {DiffSegmentDto, MonthlyPlanDiffDto, TopicDiffDto} from '../types/versionComparison';
import {t} from '../utils';

interface VersionComparisonDialogProps {
  open: boolean;
  onClose: () => void;
  sourceVersionId: string;
  targetVersionId: string;
}

type GroupedSegment =
  | { type: 'equal'; text: string }
  | { type: 'change'; deletes: string[]; inserts: string[] };

function groupDiffSegments(segments: DiffSegmentDto[]): GroupedSegment[] {
  // First pass: group consecutive non-EQUAL segments
  const initial: GroupedSegment[] = [];
  let i = 0;
  while (i < segments.length) {
    const seg = segments[i];
    if (seg.type === 'EQUAL') {
      initial.push({type: 'equal', text: seg.text});
      i++;
    } else {
      const deletes: string[] = [];
      const inserts: string[] = [];
      while (i < segments.length && segments[i].type !== 'EQUAL') {
        if (segments[i].type === 'DELETE') deletes.push(segments[i].text);
        else if (segments[i].type === 'INSERT') inserts.push(segments[i].text);
        i++;
      }
      initial.push({type: 'change', deletes, inserts});
    }
  }

  // Second pass: merge change groups separated only by whitespace-only EQUAL segments
  // e.g. [~~first second~~][new1 new2] instead of [~~first~~][new1] [~~second~~][new2]
  const result: GroupedSegment[] = [];
  let j = 0;
  while (j < initial.length) {
    const curr = initial[j];
    if (
      curr.type === 'equal' &&
      /^\s+$/.test(curr.text) &&
      result.length > 0 &&
      result[result.length - 1].type === 'change' &&
      j + 1 < initial.length &&
      initial[j + 1].type === 'change'
    ) {
      const prev = result[result.length - 1] as {type: 'change'; deletes: string[]; inserts: string[]};
      const next = initial[j + 1] as {type: 'change'; deletes: string[]; inserts: string[]};
      prev.deletes.push(curr.text, ...next.deletes);
      prev.inserts.push(curr.text, ...next.inserts);
      j += 2;
    } else {
      result.push(curr);
      j++;
    }
  }

  return result;
}

const InlineDiff: React.FC<{ segments: DiffSegmentDto[] }> = ({segments}) => {
  const grouped = groupDiffSegments(segments);

  return (
    <Box
      sx={{
        p: 1,
        borderRadius: 1,
        bgcolor: 'rgba(0, 0, 0, 0.02)',
        whiteSpace: 'pre-wrap',
        fontSize: '0.875rem',
        lineHeight: 1.6,
        fontFamily: 'inherit',
      }}
    >
      {grouped.map((group, idx) => {
        if (group.type === 'equal') {
          return <span key={idx}>{group.text}</span>;
        }
        return (
          <React.Fragment key={idx}>
            {group.deletes.length > 0 && (
              <span
                style={{
                  backgroundColor: 'rgba(211, 47, 47, 0.2)',
                  textDecoration: 'line-through',
                  color: '#d32f2f',
                  borderRadius: 2,
                  padding: '0 1px',
                }}
              >
                {group.deletes.join('')}
              </span>
            )}
            {group.inserts.length > 0 && (
              <span
                style={{
                  backgroundColor: 'rgba(46, 125, 50, 0.2)',
                  color: '#2e7d32',
                  borderRadius: 2,
                  padding: '0 1px',
                }}
              >
                {group.inserts.join('')}
              </span>
            )}
          </React.Fragment>
        );
      })}
    </Box>
  );
};

const FieldDiff: React.FC<{ label: string; field: { changed: boolean; sourceValue?: string; targetValue?: string; diffSegments?: DiffSegmentDto[] } }> = ({
  label,
  field,
}) => {
  if (!field.changed) return null;

  return (
    <Box sx={{mb: 2}}>
      <Typography variant="subtitle2" color="text.secondary" sx={{mb: 0.5}}>
        {label}
      </Typography>
      {field.diffSegments ? (
        <InlineDiff segments={field.diffSegments}/>
      ) : (
        <Box
          sx={{
            p: 1,
            borderRadius: 1,
            bgcolor: 'rgba(0, 0, 0, 0.02)',
            whiteSpace: 'pre-wrap',
            fontSize: '0.875rem',
            lineHeight: 1.6,
          }}
        >
          {field.sourceValue && (
            <span
              style={{
                backgroundColor: 'rgba(211, 47, 47, 0.2)',
                textDecoration: 'line-through',
                color: '#d32f2f',
                borderRadius: 2,
                padding: '0 1px',
              }}
            >
              {field.sourceValue}
            </span>
          )}
          {field.sourceValue && field.targetValue && ' '}
          {field.targetValue && (
            <span
              style={{
                backgroundColor: 'rgba(46, 125, 50, 0.2)',
                color: '#2e7d32',
                borderRadius: 2,
                padding: '0 1px',
              }}
            >
              {field.targetValue}
            </span>
          )}
        </Box>
      )}
    </Box>
  );
};

const TopicDiffRow: React.FC<{ topic: TopicDiffDto }> = ({topic}) => {
  const styleMap: Record<string, { bgcolor: string; icon: React.ReactNode; textDecoration?: string }> = {
    ADDED: {
      bgcolor: 'rgba(46, 125, 50, 0.08)',
      icon: <AddIcon fontSize="small" sx={{color: 'success.main'}}/>,
    },
    REMOVED: {
      bgcolor: 'rgba(211, 47, 47, 0.08)',
      icon: <RemoveIcon fontSize="small" sx={{color: 'error.main'}}/>,
      textDecoration: 'line-through',
    },
    MODIFIED: {
      bgcolor: 'rgba(237, 108, 2, 0.08)',
      icon: <ModifiedIcon fontSize="small" sx={{color: 'warning.main'}}/>,
    },
    UNCHANGED: {
      bgcolor: 'rgba(0, 0, 0, 0.02)',
      icon: null,
    },
  };

  const style = styleMap[topic.changeType] || styleMap.UNCHANGED;

  return (
    <Box
      sx={{
        display: 'flex',
        alignItems: 'center',
        gap: 1,
        p: 1,
        borderRadius: 1,
        bgcolor: style.bgcolor,
        mb: 0.5,
      }}
    >
      {style.icon && <Box sx={{display: 'flex', alignItems: 'center'}}>{style.icon}</Box>}
      <Typography
        variant="body2"
        sx={{
          flexGrow: 1,
          textDecoration: style.textDecoration,
          fontWeight: topic.changeType !== 'UNCHANGED' ? 500 : 400,
        }}
      >
        {topic.title}
      </Typography>
      {topic.changeType === 'MODIFIED' && (
        <Typography variant="body2" color="warning.main" sx={{fontWeight: 500, whiteSpace: 'nowrap'}}>
          {topic.sourceEstimatedLessons} &rarr; {topic.targetEstimatedLessons} {t('subjectPlanVersions.comparison.topic.lessons')}
        </Typography>
      )}
      {topic.changeType === 'ADDED' && topic.targetEstimatedLessons != null && (
        <Typography variant="body2" color="success.main" sx={{fontWeight: 500, whiteSpace: 'nowrap'}}>
          {topic.targetEstimatedLessons} {t('subjectPlanVersions.comparison.topic.lessons')}
        </Typography>
      )}
      {topic.changeType === 'REMOVED' && topic.sourceEstimatedLessons != null && (
        <Typography variant="body2" color="error.main" sx={{fontWeight: 500, whiteSpace: 'nowrap'}}>
          {topic.sourceEstimatedLessons} {t('subjectPlanVersions.comparison.topic.lessons')}
        </Typography>
      )}
      {topic.changeType === 'UNCHANGED' && topic.targetEstimatedLessons != null && (
        <Typography variant="body2" color="text.secondary" sx={{whiteSpace: 'nowrap'}}>
          {topic.targetEstimatedLessons} {t('subjectPlanVersions.comparison.topic.lessons')}
        </Typography>
      )}
    </Box>
  );
};

const MonthDiff: React.FC<{ diff: MonthlyPlanDiffDto }> = ({diff}) => {
  const borderColor = diff.hasChanges ? 'warning.main' : 'divider';

  return (
    <Accordion
      defaultExpanded={diff.hasChanges}
      sx={{
        mb: 1,
        borderRadius: 1,
        '&:before': {display: 'none'},
        boxShadow: '0 2px 4px rgba(0,0,0,0.05)',
        border: '1px solid',
        borderColor: 'divider',
        borderLeft: '4px solid',
        borderLeftColor: borderColor,
      }}
    >
      <AccordionSummary expandIcon={<ExpandMoreIcon/>}>
        <Box sx={{display: 'flex', alignItems: 'center', gap: 1, width: '100%'}}>
          <Typography sx={{fontWeight: 600, color: diff.hasChanges ? 'warning.main' : 'text.secondary'}}>
            {getMonthLabel(diff.month)}
          </Typography>
          {diff.hasChanges ? (
            <Chip
              label={t('subjectPlanVersions.comparison.hasChanges')}
              size="small"
              color="warning"
              variant="outlined"
              sx={{fontWeight: 500, fontSize: '0.7rem'}}
            />
          ) : (
            <Chip
              label={t('subjectPlanVersions.comparison.noChanges')}
              size="small"
              variant="outlined"
              sx={{fontWeight: 500, fontSize: '0.7rem', color: 'text.disabled'}}
            />
          )}
        </Box>
      </AccordionSummary>
      <AccordionDetails sx={{pt: 0}}>
        <FieldDiff
          label={t('subjectPlanVersions.comparison.field.description')}
          field={diff.description}
        />
        <FieldDiff
          label={t('subjectPlanVersions.comparison.field.outcome')}
          field={diff.outcome}
        />

        {diff.topicDiffs.length > 0 && (
          <Box sx={{mt: 1}}>
            <Typography variant="subtitle2" color="text.secondary" sx={{mb: 1}}>
              {t('subjectPlanVersions.form.topics')}
            </Typography>
            {diff.topicDiffs.map((topic, idx) => (
              <TopicDiffRow key={idx} topic={topic}/>
            ))}
          </Box>
        )}
      </AccordionDetails>
    </Accordion>
  );
};

const VersionComparisonDialog: React.FC<VersionComparisonDialogProps> = ({
  open,
  onClose,
  sourceVersionId,
  targetVersionId,
}) => {
  const {compare, data, clear, loading, error} = useVersionComparison();

  useEffect(() => {
    if (open && sourceVersionId && targetVersionId) {
      compare(sourceVersionId, targetVersionId);
    }
    return () => {
      clear();
    };
  }, [open, sourceVersionId, targetVersionId]);

  const handleClose = () => {
    clear();
    onClose();
  };

  return (
    <Dialog open={open} onClose={handleClose} fullWidth maxWidth="lg">
      <DialogTitle
        sx={{
          m: 0,
          p: 2,
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
        }}
      >
        <Box>
          <Typography variant="h6" component="div" sx={{fontWeight: 600}}>
            {t('subjectPlanVersions.comparison.title')}
          </Typography>
          {data && (
            <Typography variant="body2" color="text.secondary">
              {data.sourceVersionLabel || t('subjectPlanVersions.comparison.source')}
              {' \u2192 '}
              {data.targetVersionLabel || t('subjectPlanVersions.comparison.target')}
            </Typography>
          )}
        </Box>
        <IconButton onClick={handleClose} size="small">
          <CloseIcon/>
        </IconButton>
      </DialogTitle>
      <DialogContent dividers>
        {loading && (
          <Box sx={{display: 'flex', justifyContent: 'center', py: 8}}>
            <CircularProgress/>
          </Box>
        )}

        {error && (
          <Alert severity="error" sx={{mb: 2}}>
            {t('subjectPlanVersions.comparison.error')}
          </Alert>
        )}

        {data && !loading && (
          <Box sx={{mt: 1}}>
            {/* Summary chips */}
            <Box sx={{display: 'flex', gap: 1, flexWrap: 'wrap', mb: 3}}>
              <Chip
                label={`${t('subjectPlanVersions.comparison.summary.added')}: ${data.summary.topicsAdded}`}
                size="small"
                sx={{
                  fontWeight: 600,
                  bgcolor: 'rgba(46, 125, 50, 0.1)',
                  color: 'success.dark',
                }}
              />
              <Chip
                label={`${t('subjectPlanVersions.comparison.summary.modified')}: ${data.summary.topicsModified}`}
                size="small"
                sx={{
                  fontWeight: 600,
                  bgcolor: 'rgba(237, 108, 2, 0.1)',
                  color: 'warning.dark',
                }}
              />
              <Chip
                label={`${t('subjectPlanVersions.comparison.summary.removed')}: ${data.summary.topicsRemoved}`}
                size="small"
                sx={{
                  fontWeight: 600,
                  bgcolor: 'rgba(211, 47, 47, 0.1)',
                  color: 'error.dark',
                }}
              />
            </Box>

            {/* Monthly plan diffs */}
            <Box
              sx={{
                maxHeight: '60vh',
                overflowY: 'auto',
                pr: 1,
                '&::-webkit-scrollbar': {width: '8px'},
                '&::-webkit-scrollbar-track': {bg: 'transparent'},
                '&::-webkit-scrollbar-thumb': {bg: 'divider', borderRadius: '4px'},
              }}
            >
              {data.monthlyPlanDiffs.map((diff, idx) => (
                <MonthDiff key={idx} diff={diff}/>
              ))}
            </Box>
          </Box>
        )}
      </DialogContent>
    </Dialog>
  );
};

export default VersionComparisonDialog;
