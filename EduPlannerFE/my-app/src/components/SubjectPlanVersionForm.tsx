import React, {useCallback, useMemo, useState} from 'react';
import {
  Accordion,
  AccordionDetails,
  AccordionSummary,
  Box,
  Button,
  IconButton,
  TextField,
  Typography,
} from '@mui/material';
import Grid from '@mui/material/Grid2';
import {
  Add as AddIcon,
  Delete as DeleteIcon,
  ExpandMore as ExpandMoreIcon,
  PictureAsPdf as PdfIcon,
} from '@mui/icons-material';
import {
  MonthlyPlan,
  MonthlyPlanMonthEnum,
  SubjectPlanVersionCreateDto,
  SubjectPlanVersionCreateDtoStatusEnum,
  Topic,
} from '../api';
import {useExport} from '../hooks';
import PdfPreviewDialog from './PdfPreviewDialog';

interface SubjectPlanVersionFormProps {
  initialData?: SubjectPlanVersionCreateDto;
  versionId?: string;
  onSubmit: (data: SubjectPlanVersionCreateDto) => Promise<void>;
  onCancel: () => void;
  loading?: boolean;
}

const MONTHS = [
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

const MonthlyPlanItem: React.FC<{
  plan: MonthlyPlan;
  index: number;
  onPlanChange: (index: number, field: keyof MonthlyPlan, value: any) => void;
  onTopicChange: (monthIndex: number, topicIndex: number, field: keyof Topic, value: any) => void;
  onAddTopic: (monthIndex: number) => void;
  onRemoveTopic: (monthIndex: number, topicIndex: number) => void;
  monthLabel: string;
}> = React.memo(({
                   plan,
                   index,
                   onPlanChange,
                   onTopicChange,
                   onAddTopic,
                   onRemoveTopic,
                   monthLabel
                 }) => {
  return (
      <Accordion sx={{
        mb: 1,
        borderRadius: 1,
        '&:before': {display: 'none'},
        boxShadow: '0 2px 4px rgba(0,0,0,0.05)',
        border: '1px solid',
        borderColor: 'divider',
      }}>
        <AccordionSummary expandIcon={<ExpandMoreIcon/>}>
          <Typography sx={{fontWeight: 600, color: 'primary.main'}}>
            {monthLabel}
          </Typography>
        </AccordionSummary>
        <AccordionDetails sx={{pt: 0}}>
          <Grid container spacing={2}>
            <Grid size={12}>
              <TextField
                  fullWidth
                  label="Očekávaný výstup"
                  multiline
                  rows={2}
                  size="small"
                  value={plan.outcome}
                  onChange={(e) => onPlanChange(index, 'outcome', e.target.value)}
                  sx={{bgcolor: 'background.paper'}}
              />
            </Grid>
            <Grid size={12}>
              <TextField
                  fullWidth
                  label="Popis / Poznámka"
                  multiline
                  rows={2}
                  size="small"
                  value={plan.description}
                  onChange={(e) => onPlanChange(index, 'description', e.target.value)}
                  sx={{bgcolor: 'background.paper'}}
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
                <Typography variant="subtitle2" color="text.secondary">Témata</Typography>
                <Button
                    startIcon={<AddIcon/>}
                    size="small"
                    onClick={() => onAddTopic(index)}
                    sx={{textTransform: 'none'}}
                >
                  Přidat téma
                </Button>
              </Box>
              {plan.topics?.map((topic, topicIndex) => (
                  <Box key={topicIndex}
                       sx={{
                         display: 'flex',
                         gap: 1,
                         mb: 1,
                         alignItems: 'center',
                         p: 1,
                         borderRadius: 1,
                         bgcolor: 'grey.50'
                       }}>
                    <TextField
                        size="small"
                        sx={{flexGrow: 1, bgcolor: 'background.paper'}}
                        placeholder="Název tématu"
                        value={topic.title}
                        onChange={(e) => onTopicChange(index, topicIndex, 'title', e.target.value)}
                    />
                    <TextField
                        size="small"
                        sx={{width: 80, bgcolor: 'background.paper'}}
                        type="number"
                        placeholder="Hodin"
                        value={topic.estimatedLessons}
                        onChange={(e) => onTopicChange(index, topicIndex, 'estimatedLessons', parseInt(e.target.value) || 0)}
                    />
                    <IconButton
                        size="small"
                        color="error"
                        onClick={() => onRemoveTopic(index, topicIndex)}
                        sx={{bgcolor: 'background.paper'}}
                    >
                      <DeleteIcon fontSize="small"/>
                    </IconButton>
                  </Box>
              ))}
              {(!plan.topics || plan.topics.length === 0) && (
                  <Typography variant="body2" color="text.disabled"
                              sx={{textAlign: 'center', py: 1, fontStyle: 'italic'}}>
                    Žádná témata nebyla přidána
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
                                                                       }) => {
  const [label, setLabel] = useState(initialData?.label || '');
  const {previewPdf, pdfUrl, clearPreview, loading: pdfLoading, error: pdfError} = useExport();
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
      />
  )), [monthlyPlans, handleMonthlyPlanChange, handleTopicChange, addTopic, removeTopic]);

  return (
      <Box sx={{display: 'flex', flexDirection: 'column', gap: 3}}>
        <TextField
            fullWidth
            label="Poznámka k verzi (např. Školní rok 2024/2025 - V1)"
            value={label}
            onChange={(e) => setLabel(e.target.value)}
            variant="outlined"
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
            Měsíční plány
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
                {pdfLoading ? 'Generování...' : 'Náhled PDF'}
              </Button>
          )}
          <Button
              onClick={onCancel}
              disabled={loading || pdfLoading}
              sx={{textTransform: 'none', fontWeight: 600}}
          >
            Zrušit
          </Button>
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
            {loading ? 'Ukládání...' : 'Uložit verzi plánu'}
          </Button>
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
