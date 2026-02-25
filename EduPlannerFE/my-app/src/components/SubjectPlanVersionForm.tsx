import React, {useCallback, useMemo, useRef, useState} from 'react';
import {
  Accordion,
  AccordionDetails,
  AccordionSummary,
  Box,
  Button,
  Chip,
  IconButton,
  TextField,
  Tooltip,
  Typography,
} from '@mui/material';
import Grid from '@mui/material/Grid2';
import {
  Add as AddIcon,
  Delete as DeleteIcon,
  ExpandMore as ExpandMoreIcon,
  FiberNew as NewIcon,
  PictureAsPdf as PdfIcon,
} from '@mui/icons-material';
import {
  MonthlyPlan,
  SubjectPlanVersionCreateDto,
  SubjectPlanVersionCreateDtoStatusEnum,
  Topic,
} from '../api';
import {useExport} from '../hooks';
import PdfPreviewDialog from './PdfPreviewDialog';
import {MONTHS} from '../constants/months';
import {t} from '../utils';

interface SubjectPlanVersionFormProps {
  initialData?: SubjectPlanVersionCreateDto;
  versionId?: string;
  onSubmit: (data: SubjectPlanVersionCreateDto) => Promise<void>;
  onCancel: () => void;
  loading?: boolean;
  readOnly?: boolean;
}

interface MonthChangeInfo {
  isDirty: boolean;
  outcomeChanged: boolean;
  descriptionChanged: boolean;
  topicStatuses: Array<'unchanged' | 'modified' | 'added'>;
}

const CHANGED_FIELD_SX = {
  '& .MuiOutlinedInput-root': {
    '& fieldset': {borderColor: 'warning.main', borderWidth: 2},
  },
};

const MonthlyPlanItem: React.FC<{
  plan: MonthlyPlan;
  index: number;
  onPlanChange: (index: number, field: keyof MonthlyPlan, value: any) => void;
  onTopicChange: (monthIndex: number, topicIndex: number, field: keyof Topic, value: any) => void;
  onAddTopic: (monthIndex: number) => void;
  onRemoveTopic: (monthIndex: number, topicIndex: number) => void;
  monthLabel: string;
  changeInfo?: MonthChangeInfo;
  readOnly?: boolean;
}> = React.memo(({
                   plan,
                   index,
                   onPlanChange,
                   onTopicChange,
                   onAddTopic,
                   onRemoveTopic,
                   monthLabel,
                   changeInfo,
                   readOnly,
                 }) => {
  return (
      <Accordion sx={{
        mb: 1,
        borderRadius: 1,
        '&:before': {display: 'none'},
        boxShadow: '0 2px 4px rgba(0,0,0,0.05)',
        border: '1px solid',
        borderColor: 'divider',
        ...(changeInfo?.isDirty && {
          borderLeft: '4px solid',
          borderLeftColor: 'warning.main',
        }),
      }}>
        <AccordionSummary expandIcon={<ExpandMoreIcon/>}>
          <Box sx={{display: 'flex', alignItems: 'center', gap: 1}}>
            <Typography sx={{fontWeight: 600, color: changeInfo?.isDirty ? 'warning.main' : 'primary.main'}}>
              {monthLabel}
            </Typography>
            {changeInfo?.isDirty && (
                <Chip
                    label={t('subjectPlanVersions.form.modified')}
                    size="small"
                    color="warning"
                    variant="outlined"
                    sx={{fontWeight: 500, fontSize: '0.7rem', height: 22}}
                />
            )}
          </Box>
        </AccordionSummary>
        <AccordionDetails sx={{pt: 0}}>
          <Grid container spacing={2}>
            <Grid size={12}>
              <TextField
                  fullWidth
                  label={t('subjectPlanVersions.form.outcome')}
                  multiline
                  rows={2}
                  size="small"
                  value={plan.outcome}
                  onChange={(e) => onPlanChange(index, 'outcome', e.target.value)}
                  slotProps={{input: {readOnly: !!readOnly}}}
                  sx={{
                    bgcolor: changeInfo?.outcomeChanged ? 'rgba(237, 108, 2, 0.04)' : 'background.paper',
                    ...(changeInfo?.outcomeChanged && CHANGED_FIELD_SX),
                  }}
              />
            </Grid>
            <Grid size={12}>
              <TextField
                  fullWidth
                  label={t('subjectPlanVersions.form.description')}
                  multiline
                  rows={2}
                  size="small"
                  value={plan.description}
                  onChange={(e) => onPlanChange(index, 'description', e.target.value)}
                  slotProps={{input: {readOnly: !!readOnly}}}
                  sx={{
                    bgcolor: changeInfo?.descriptionChanged ? 'rgba(237, 108, 2, 0.04)' : 'background.paper',
                    ...(changeInfo?.descriptionChanged && CHANGED_FIELD_SX),
                  }}
              />
            </Grid>

            <Grid size={12}>
              <Box sx={{
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center',
                mb: 1,
                mt: 1
              }}>
                <Typography variant="subtitle2" color="text.secondary">{t('subjectPlanVersions.form.topics')}</Typography>
                {!readOnly && (
                    <Button
                        startIcon={<AddIcon/>}
                        size="small"
                        onClick={() => onAddTopic(index)}
                        sx={{textTransform: 'none'}}
                    >
                      {t('subjectPlanVersions.form.addTopic')}
                    </Button>
                )}
              </Box>
              {plan.topics?.map((topic, topicIndex) => {
                const topicStatus = changeInfo?.topicStatuses[topicIndex];
                const isNewTopic = topicStatus === 'added';
                const isModifiedTopic = topicStatus === 'modified';
                return (
                    <Box key={topicIndex}
                         sx={{
                           display: 'flex',
                           gap: 1,
                           mb: 1,
                           alignItems: 'center',
                           p: 1,
                           borderRadius: 1,
                           bgcolor: isNewTopic
                               ? 'rgba(46, 125, 50, 0.06)'
                               : isModifiedTopic
                                   ? 'rgba(237, 108, 2, 0.06)'
                                   : 'grey.50',
                           ...(isNewTopic && {
                             borderLeft: '3px solid',
                             borderLeftColor: 'success.main',
                           }),
                           ...(isModifiedTopic && {
                             borderLeft: '3px solid',
                             borderLeftColor: 'warning.main',
                           }),
                         }}>
                      <TextField
                          size="small"
                          sx={{flexGrow: 1, bgcolor: 'background.paper'}}
                          placeholder={t('subjectPlanVersions.form.topicPlaceholder')}
                          value={topic.title}
                          onChange={(e) => onTopicChange(index, topicIndex, 'title', e.target.value)}
                          slotProps={{input: {readOnly: !!readOnly}}}
                      />
                      <TextField
                          size="small"
                          sx={{width: 80, bgcolor: 'background.paper'}}
                          type="number"
                          placeholder={t('subjectPlanVersions.form.topicHoursPlaceholder')}
                          value={topic.estimatedLessons}
                          onChange={(e) => onTopicChange(index, topicIndex, 'estimatedLessons', parseInt(e.target.value) || 0)}
                          slotProps={{input: {readOnly: !!readOnly}}}
                      />
                      {isNewTopic && (
                          <Tooltip title={t('subjectPlanVersions.form.newTopic')}>
                            <NewIcon fontSize="small" sx={{color: 'success.main'}}/>
                          </Tooltip>
                      )}
                      {!readOnly && (
                          <IconButton
                              size="small"
                              color="error"
                              onClick={() => onRemoveTopic(index, topicIndex)}
                              sx={{bgcolor: 'background.paper'}}
                          >
                            <DeleteIcon fontSize="small"/>
                          </IconButton>
                      )}
                    </Box>
                );
              })}
              {(!plan.topics || plan.topics.length === 0) && (
                  <Typography variant="body2" color="text.disabled"
                              sx={{textAlign: 'center', py: 1, fontStyle: 'italic'}}>
                    {t('subjectPlanVersions.form.noTopics')}
                  </Typography>
              )}
            </Grid>
          </Grid>
        </AccordionDetails>
      </Accordion>
  );
});

const SubjectPlanVersionForm: React.FC<SubjectPlanVersionFormProps> = ({
                                                                         initialData,
                                                                         versionId,
                                                                         onSubmit,
                                                                         onCancel,
                                                                         loading = false,
                                                                         readOnly = false,
                                                                       }) => {
  const [label, setLabel] = useState(initialData?.label || '');
  const {previewPdf, pdfUrl, clearPreview, loading: pdfLoading, error: pdfError} = useExport();
  const isEditing = !!initialData?.monthlyPlans && initialData.monthlyPlans.length > 0;
  const initialSnapshot = useRef<MonthlyPlan[]>(
    initialData?.monthlyPlans && initialData.monthlyPlans.length > 0
      ? initialData.monthlyPlans.map(p => ({
          ...p,
          topics: p.topics?.map(t => ({...t})) || [],
        }))
      : []
  );
  const [monthlyPlans, setMonthlyPlans] = useState<MonthlyPlan[]>(() => {
    if (initialData?.monthlyPlans && initialData.monthlyPlans.length > 0) {
      return initialData.monthlyPlans;
    }
    return MONTHS.map((m) => ({
      month: m.value,
      description: '',
      outcome: '',
      topics: [],
    }));
  });

  const handleMonthlyPlanChange = useCallback((index: number, field: keyof MonthlyPlan, value: any) => {
    setMonthlyPlans(prev => {
      const newPlans = [...prev];
      newPlans[index] = {...newPlans[index], [field]: value};
      return newPlans;
    });
  }, []);

  const handleTopicChange = useCallback((monthIndex: number, topicIndex: number, field: keyof Topic, value: any) => {
    setMonthlyPlans(prev => {
      const newPlans = [...prev];
      const newTopics = [...(newPlans[monthIndex].topics || [])];
      newTopics[topicIndex] = {...newTopics[topicIndex], [field]: value};
      newPlans[monthIndex] = {...newPlans[monthIndex], topics: newTopics};
      return newPlans;
    });
  }, []);

  const addTopic = useCallback((monthIndex: number) => {
    setMonthlyPlans(prev => {
      const newPlans = [...prev];
      const newTopics = [...(newPlans[monthIndex].topics || []), {title: '', estimatedLessons: 0}];
      newPlans[monthIndex] = {...newPlans[monthIndex], topics: newTopics};
      return newPlans;
    });
  }, []);

  const removeTopic = useCallback((monthIndex: number, topicIndex: number) => {
    setMonthlyPlans(prev => {
      const newPlans = [...prev];
      const newTopics = (newPlans[monthIndex].topics || []).filter((_, i) => i !== topicIndex);
      newPlans[monthIndex] = {...newPlans[monthIndex], topics: newTopics};
      return newPlans;
    });
  }, []);

  const handleFormSubmit = () => {
    onSubmit({
      label,
      monthlyPlans,
      status: SubjectPlanVersionCreateDtoStatusEnum.Draft,
    });
  };

  const handlePdfPreview = async () => {
    if (versionId) {
      await previewPdf(versionId);
    }
  };

  const getMonthChangeInfo = useCallback((plan: MonthlyPlan, index: number): MonthChangeInfo | undefined => {
    if (!isEditing || !initialSnapshot.current.length) return undefined;
    const original = initialSnapshot.current[index];
    if (!original) return undefined;

    const outcomeChanged = (plan.outcome || '') !== (original.outcome || '');
    const descriptionChanged = (plan.description || '') !== (original.description || '');

    const originalTopics = original.topics || [];
    const currentTopics = plan.topics || [];

    const topicStatuses: MonthChangeInfo['topicStatuses'] = currentTopics.map((topic, ti) => {
      if (ti >= originalTopics.length) return 'added';
      const orig = originalTopics[ti];
      if ((topic.title || '') !== (orig.title || '') ||
          (topic.estimatedLessons ?? 0) !== (orig.estimatedLessons ?? 0)) {
        return 'modified';
      }
      return 'unchanged';
    });

    const topicsRemoved = originalTopics.length > currentTopics.length;
    const isDirty = outcomeChanged || descriptionChanged || topicsRemoved ||
        topicStatuses.some(s => s !== 'unchanged');

    return {isDirty, outcomeChanged, descriptionChanged, topicStatuses};
  }, [isEditing]);

  const monthlyPlanItems = useMemo(() => monthlyPlans.map((plan, index) => (
      <MonthlyPlanItem
          key={plan.month}
          plan={plan}
          index={index}
          onPlanChange={handleMonthlyPlanChange}
          onTopicChange={handleTopicChange}
          onAddTopic={addTopic}
          onRemoveTopic={removeTopic}
          monthLabel={MONTHS.find((m) => m.value === plan.month)?.label || ''}
          changeInfo={getMonthChangeInfo(plan, index)}
          readOnly={readOnly}
      />
  )), [monthlyPlans, handleMonthlyPlanChange, handleTopicChange, addTopic, removeTopic, getMonthChangeInfo, readOnly]);

  return (
      <Box sx={{display: 'flex', flexDirection: 'column', gap: 3}}>
        <TextField
            fullWidth
            label={t('subjectPlanVersions.form.labelPlaceholder')}
            value={label}
            onChange={(e) => setLabel(e.target.value)}
            variant="outlined"
            slotProps={{input: {readOnly}}}
            sx={{bgcolor: 'background.paper', borderRadius: 1}}
        />

        <Box sx={{
          maxHeight: '60vh',
          overflowY: 'auto',
          pr: 1,
          '&::-webkit-scrollbar': {width: '8px'},
          '&::-webkit-scrollbar-track': {bg: 'transparent'},
          '&::-webkit-scrollbar-thumb': {bg: 'divider', borderRadius: '4px'}
        }}>
          <Typography variant="h6" sx={{
            mb: 2,
            fontWeight: 600,
            color: 'text.primary',
            display: 'flex',
            alignItems: 'center',
            gap: 1
          }}>
            {t('subjectPlanVersions.form.monthlyPlans')}
          </Typography>
          {monthlyPlanItems}
        </Box>

        <Box sx={{
          display: 'flex',
          justifyContent: 'flex-end',
          gap: 2,
          mt: 1,
          pt: 2,
          borderTop: '1px solid',
          borderColor: 'divider'
        }}>
          {versionId && (
              <Button
                  variant="outlined"
                  startIcon={<PdfIcon/>}
                  onClick={handlePdfPreview}
                  disabled={pdfLoading || loading}
                  sx={{
                    mr: 'auto',
                    textTransform: 'none',
                    fontWeight: 600,
                    borderRadius: 2
                  }}
              >
                {pdfLoading ? t('subjectPlanVersions.form.pdfGenerating') : t('subjectPlanVersions.form.pdfPreview')}
              </Button>
          )}
          <Button
              onClick={onCancel}
              disabled={loading || pdfLoading}
              sx={{textTransform: 'none', fontWeight: 600}}
          >
            {readOnly ? t('common.actions.close') : t('common.actions.cancel')}
          </Button>
          {!readOnly && (
              <Button
                  variant="contained"
                  onClick={handleFormSubmit}
                  disabled={loading || pdfLoading}
                  sx={{
                    textTransform: 'none',
                    fontWeight: 600,
                    px: 4,
                    borderRadius: 2,
                    boxShadow: 2
                  }}
              >
                {loading ? t('subjectPlanVersions.form.saving') : t('subjectPlanVersions.form.save')}
              </Button>
          )}
        </Box>

        <PdfPreviewDialog
            open={!!pdfUrl || !!pdfError}
            url={pdfUrl}
            onClose={clearPreview}
            loading={pdfLoading}
            error={pdfError}
        />
      </Box>
  );
};

export default SubjectPlanVersionForm;
