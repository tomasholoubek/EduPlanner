import React, {useState} from 'react';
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
} from '@mui/icons-material';
import {
  MonthlyPlan,
  MonthlyPlanMonthEnum,
  SubjectPlanVersionCreateDto,
  SubjectPlanVersionCreateDtoStatusEnum,
  Topic,
} from '../api/models';

interface SubjectPlanVersionFormProps {
  initialData?: SubjectPlanVersionCreateDto;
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

const SubjectPlanVersionForm: React.FC<SubjectPlanVersionFormProps> = ({
                                                                         initialData,
                                                                         onSubmit,
                                                                         onCancel,
                                                                         loading = false,
                                                                       }) => {
  const [label, setLabel] = useState(initialData?.label || '');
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

  const handleMonthlyPlanChange = (index: number, field: keyof MonthlyPlan, value: any) => {
    const newPlans = [...monthlyPlans];
    newPlans[index] = {...newPlans[index], [field]: value};
    setMonthlyPlans(newPlans);
  };

  const handleTopicChange = (monthIndex: number, topicIndex: number, field: keyof Topic, value: any) => {
    const newPlans = [...monthlyPlans];
    const newTopics = [...(newPlans[monthIndex].topics || [])];
    newTopics[topicIndex] = {...newTopics[topicIndex], [field]: value};
    newPlans[monthIndex] = {...newPlans[monthIndex], topics: newTopics};
    setMonthlyPlans(newPlans);
  };

  const addTopic = (monthIndex: number) => {
    const newPlans = [...monthlyPlans];
    const newTopics = [...(newPlans[monthIndex].topics || []), {title: '', estimatedLessons: 0}];
    newPlans[monthIndex] = {...newPlans[monthIndex], topics: newTopics};
    setMonthlyPlans(newPlans);
  };

  const removeTopic = (monthIndex: number, topicIndex: number) => {
    const newPlans = [...monthlyPlans];
    const newTopics = (newPlans[monthIndex].topics || []).filter((_, i) => i !== topicIndex);
    newPlans[monthIndex] = {...newPlans[monthIndex], topics: newTopics};
    setMonthlyPlans(newPlans);
  };

  const handleSubmit = () => {
    onSubmit({
      label,
      monthlyPlans,
      status: SubjectPlanVersionCreateDtoStatusEnum.Draft,
    });
  };

  return (
      <Box sx={{display: 'flex', flexDirection: 'column', gap: 3}}>
        <TextField
            fullWidth
            label="Poznámka k verzi (např. Školní rok 2024/2025 - V1)"
            value={label}
            onChange={(e) => setLabel(e.target.value)}
        />

        <Box>
          <Typography variant="h6" sx={{mb: 2}}>Měsíční plány</Typography>
          {monthlyPlans.map((plan, index) => (
              <Accordion key={plan.month}>
                <AccordionSummary expandIcon={<ExpandMoreIcon/>}>
                  <Typography sx={{fontWeight: 600}}>
                    {MONTHS.find((m) => m.value === plan.month)?.label}
                  </Typography>
                </AccordionSummary>
                <AccordionDetails>
                  <Grid container spacing={2}>
                    <Grid size={12}>
                      <TextField
                          fullWidth
                          label="Očekávaný výstup"
                          multiline
                          rows={2}
                          value={plan.outcome}
                          onChange={(e) => handleMonthlyPlanChange(index, 'outcome', e.target.value)}
                      />
                    </Grid>
                    <Grid size={12}>
                      <TextField
                          fullWidth
                          label="Popis / Poznámka"
                          multiline
                          rows={2}
                          value={plan.description}
                          onChange={(e) => handleMonthlyPlanChange(index, 'description', e.target.value)}
                      />
                    </Grid>

                    <Grid size={12}>
                      <Box sx={{
                        display: 'flex',
                        justifyContent: 'space-between',
                        alignItems: 'center',
                        mb: 1
                      }}>
                        <Typography variant="subtitle2">Témata</Typography>
                        <Button startIcon={<AddIcon/>} size="small" onClick={() => addTopic(index)}>
                          Přidat téma
                        </Button>
                      </Box>
                      {plan.topics?.map((topic, topicIndex) => (
                          <Box key={topicIndex}
                               sx={{display: 'flex', gap: 1, mb: 1, alignItems: 'center'}}>
                            <TextField
                                size="small"
                                sx={{flexGrow: 1}}
                                placeholder="Název tématu"
                                value={topic.title}
                                onChange={(e) => handleTopicChange(index, topicIndex, 'title', e.target.value)}
                            />
                            <TextField
                                size="small"
                                sx={{width: 100}}
                                type="number"
                                placeholder="Hodin"
                                value={topic.estimatedLessons}
                                onChange={(e) => handleTopicChange(index, topicIndex, 'estimatedLessons', parseInt(e.target.value) || 0)}
                            />
                            <IconButton size="small" color="error"
                                        onClick={() => removeTopic(index, topicIndex)}>
                              <DeleteIcon/>
                            </IconButton>
                          </Box>
                      ))}
                    </Grid>
                  </Grid>
                </AccordionDetails>
              </Accordion>
          ))}
        </Box>

        <Box sx={{display: 'flex', justifyContent: 'flex-end', gap: 2, mt: 2}}>
          <Button onClick={onCancel} disabled={loading}>Zrušit</Button>
          <Button variant="contained" onClick={handleSubmit} disabled={loading}>
            {loading ? 'Ukládání...' : 'Uložit verzi plánu'}
          </Button>
        </Box>
      </Box>
  );
};

export default SubjectPlanVersionForm;
