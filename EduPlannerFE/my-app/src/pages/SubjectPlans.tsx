import React, {useCallback, useEffect, useState} from 'react';
import {useParams} from 'react-router-dom';
import Select, {SelectChangeEvent} from '@mui/material/Select';
import Grid from '@mui/material/Grid2';
import Box from '@mui/material/Box';
import Typography from '@mui/material/Typography';
import MenuItem from '@mui/material/MenuItem';
import Button from '@mui/material/Button';
import Alert from '@mui/material/Alert';
import AddIcon from '@mui/icons-material/Add';
import {
  SubjectControllerApi,
  SubjectDto,
  SubjectPlanControllerApi,
  SubjectPlanDto,
  SubjectPlanDtoGradeEnum
} from '../api';
import {CurriculumControllerApi} from '../api/apis';
import {getApiConfig, getApiConfigSilent} from '../api/apiConfig';
import SubjectPlanCard from '../components/SubjectPlanCard';
import SubjectPlanFormDialog from '../components/SubjectPlanFormDialog';
import {useAuth} from '../contexts/AuthContext';
import {t} from '../utils';

const SubjectPlans: React.FC = () => {
  const {subjectId} = useParams<{ subjectId: string }>();
  const { user } = useAuth();
  const isTeacher = user?.roles.includes('TEACHER') ?? false;
  const [hasCurriculum, setHasCurriculum] = useState<boolean | null>(null);
  const [schoolYear, setSchoolYear] = useState<number>(() => {
    // Load the year from localStorage or default to the current year
    const savedYear = localStorage.getItem('selectedSchoolYear');
    return savedYear ? Number(savedYear) : new Date().getFullYear();
  });
  const [selectedSubject, setSelectedSubject] = useState<string>(() => {
    if (subjectId) return subjectId;
    // Load the subjectId from localStorage or default to an empty string
    return localStorage.getItem('selectedSubjectId') || '';
  });
  const [subjects, setSubjects] = useState<SubjectDto[]>([]);
  const [subjectPlans, setSubjectPlans] = useState<SubjectPlanDto[]>([]);
  const [isDialogOpen, setIsDialogOpen] = useState(false);

  const checkCurriculum = useCallback(async (year: number) => {
    if (!isTeacher) return;
    try {
      const api = new CurriculumControllerApi(getApiConfigSilent());
      await api.getCurriculum({ year });
      setHasCurriculum(true);
    } catch {
      setHasCurriculum(false);
    }
  }, [isTeacher]);

  useEffect(() => {
    if (subjectId) {
      setSelectedSubject(subjectId);
      localStorage.setItem('selectedSubjectId', subjectId);
    }
  }, [subjectId]);

  const fetchSubjectPlans = () => {
    if (!selectedSubject) return;

    const subjectPlanApi = new SubjectPlanControllerApi(getApiConfig());

    // Fetch subject plans based on selectedSubject and schoolYear
    subjectPlanApi.getAllSubjectPlansBySubjectIdAndSchoolYear({
      subjectId: selectedSubject,
      schoolYear
    })
    .then((data) => {
      setSubjectPlans(data);
    })
    .catch((error) => {
      console.error('Error fetching subject plans:', error);
    });
  };

  useEffect(() => {
    const subjectApi = new SubjectControllerApi(getApiConfig());

    // Fetch all subjects
    subjectApi.getAllSubjects()
    .then((data) => {
      setSubjects(data);
      const isCurrentSubjectValid = data.some(s => s.id === selectedSubject);
      if (!isCurrentSubjectValid) {
        const defaultSubjectId = data[0]?.id ?? '';
        setSelectedSubject(defaultSubjectId);
        if (defaultSubjectId) {
          localStorage.setItem('selectedSubjectId', defaultSubjectId);
        } else {
          localStorage.removeItem('selectedSubjectId');
        }
      }
    })
    .catch((error) => {
      console.error('Error fetching subjects:', error);
    });
  }, []); // Fetch subjects only once on component mount

  useEffect(() => {
    fetchSubjectPlans();
    checkCurriculum(schoolYear);
  }, [selectedSubject, schoolYear, checkCurriculum]); // Re-fetch when selectedSubject or schoolYear changes

  const handleCreateSubjectPlan = async (subjectId: string, year: number, grade: SubjectPlanDtoGradeEnum) => {
    const subjectPlanApi = new SubjectPlanControllerApi(getApiConfig());
    try {
      await subjectPlanApi.createSubjectPlan({
        subjectId,
        schoolYear: year,
        grade: grade as any // The API uses CreateSubjectPlanGradeEnum which is identical to SubjectPlanDtoGradeEnum
      });
      fetchSubjectPlans();
    } catch (error) {
      console.error('Error creating subject plan:', error);
    }
  };

  const handleYearChange = (event: SelectChangeEvent<number>) => {
    const selectedYear = Number(event.target.value);
    setSchoolYear(selectedYear);
    localStorage.setItem('selectedSchoolYear', selectedYear.toString()); // Save the selected year to localStorage
  };

  const handleSubjectChange = (event: SelectChangeEvent<string>) => {
    const selectedSubjectId = event.target.value;
    setSelectedSubject(selectedSubjectId);
    localStorage.setItem('selectedSubjectId', selectedSubjectId); // Save the selected subject to localStorage
  };

  const years = [2024, 2025, 2026, 2027, 2028]; // Explicitly define the years

  return (
      <Box>
        {/* Header */}
        <Box sx={{display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 4}}>
          <Box>
            <Typography variant="h3" sx={{fontWeight: 600, mb: 1}}>
              {t('plans.title')}
            </Typography>
            <Typography variant="body1" color="text.secondary">
              {t('plans.subtitle')}
            </Typography>
          </Box>
          {isTeacher && hasCurriculum === false ? (
            <Alert severity="warning">
              {t('plans.noCurriculumForYear')}
            </Alert>
          ) : (
            <Button
                variant="contained"
                startIcon={<AddIcon/>}
                onClick={() => setIsDialogOpen(true)}
                sx={{textTransform: 'none', fontWeight: 600, px: 3}}
            >
              {t('plans.createButton')}
            </Button>
          )}
        </Box>

        {/* Filters */}
        <Box sx={{display: 'flex', alignItems: 'center', gap: 2, mb: 4}}>
          {/* Subject Filter */}
          <Select
              value={selectedSubject}
              onChange={handleSubjectChange}
              displayEmpty
              size="small"
              sx={{minWidth: 200}}
          >
            {subjects.map((subject) => (
                <MenuItem key={subject.id} value={subject.id}>
                  {subject.name}
                </MenuItem>
            ))}
          </Select>

          {/* Year Filter */}
          <Select
              value={schoolYear}
              onChange={handleYearChange}
              displayEmpty
              size="small"
              sx={{minWidth: 120}}
          >
            {years.map((year) => (
                <MenuItem key={year} value={year}>
                  {year}
                </MenuItem>
            ))}
          </Select>
        </Box>

        {/* Subject Plans */}
        <Grid container spacing={3}>
          {subjectPlans.map((subjectPlan) => (
              <Grid key={subjectPlan.id} size={{xs: 12, sm: 6, md: 4, lg: 3}}>
                <SubjectPlanCard subjectPlan={subjectPlan}/>
              </Grid>
          ))}
        </Grid>

        <SubjectPlanFormDialog
            open={isDialogOpen}
            onClose={() => setIsDialogOpen(false)}
            onSubmit={handleCreateSubjectPlan}
            subjects={subjects}
            initialSubjectId={selectedSubject}
            initialSchoolYear={schoolYear}
        />
      </Box>
  );
};

export default SubjectPlans;