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

const DiffLine: React.FC<{ segments: DiffSegmentDto[]; mode: 'source' | 'target' }> = ({segments, mode}) => {
  const isSource = mode === 'source';
  const showType = isSource ? 'DELETE' : 'INSERT';
  const highlightBg = isSource ? 'rgba(211, 47, 47, 0.18)' : 'rgba(46, 125, 50, 0.18)';

  return (
    <Box
      sx={{
        bgcolor: isSource ? 'rgba(211, 47, 47, 0.06)' : 'rgba(46, 125, 50, 0.06)',
        p: 1,
        borderRadius: 1,
        whiteSpace: 'pre-wrap',
        fontSize: '0.875rem',
        lineHeight: 1.6,
        fontFamily: 'inherit',
        display: 'flex',
        gap: 1,
      }}
    >
      <Box
        component="span"
        sx={{
          fontWeight: 700,
          color: isSource ? 'error.main' : 'success.main',
          userSelect: 'none',
          flexShrink: 0,
        }}
      >
        {isSource ? '−' : '+'}
      </Box>
      <Box component="span" sx={{flex: 1}}>
        {segments.map((seg, idx) => {
          if (seg.type === 'EQUAL') {
            return <span key={idx}>{seg.text}</span>;
          }
          if (seg.type === showType) {
            return (
              <span
                key={idx}
                style={{
                  backgroundColor: highlightBg,
                  borderRadius: 2,
                  padding: '0 1px',
                  textDecoration: isSource ? 'line-through' : 'none',
                }}
              >
                {seg.text}
              </span>
            );
          }
          // Hide the opposite type (INSERT on source line, DELETE on target line)
          return null;
        })}
      </Box>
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
        <Box sx={{display: 'flex', flexDirection: 'column', gap: 0.5}}>
          <DiffLine segments={field.diffSegments} mode="source"/>
          <DiffLine segments={field.diffSegments} mode="target"/>
        </Box>
      ) : (
        <>
          {field.sourceValue && (
            <Typography
              variant="body2"
              sx={{
                textDecoration: 'line-through',
                color: 'error.main',
                bgcolor: 'rgba(211, 47, 47, 0.06)',
                p: 1,
                borderRadius: 1,
                mb: 0.5,
                whiteSpace: 'pre-wrap',
              }}
            >
              {field.sourceValue}
            </Typography>
          )}
          {field.targetValue && (
            <Typography
              variant="body2"
              sx={{
                color: 'success.dark',
                bgcolor: 'rgba(46, 125, 50, 0.06)',
                p: 1,
                borderRadius: 1,
                whiteSpace: 'pre-wrap',
              }}
            >
              {field.targetValue}
            </Typography>
          )}
        </>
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
