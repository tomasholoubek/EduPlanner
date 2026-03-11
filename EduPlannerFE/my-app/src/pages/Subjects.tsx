import React, {useEffect, useState} from 'react';
import {useNavigate} from 'react-router-dom';
import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  CircularProgress,
  IconButton,
  Typography,
} from '@mui/material';
import Grid from '@mui/material/Grid2';
import {Add as AddIcon, Edit as EditIcon, MenuBook as MenuBookIcon,} from '@mui/icons-material';
import {SubjectControllerApi} from '../api/apis';
import {SubjectDto} from '../api/models';
import {getApiConfig} from '../api/apiConfig';
import SubjectFormDialog from '../components/SubjectFormDialog';
import {t, translateEnum} from '../utils';
import {useAuth} from '../contexts/AuthContext';

const Subjects: React.FC = () => {
  const navigate = useNavigate();
  const { user } = useAuth();
  const canManage = user?.roles.some(r => ['ADMIN', 'HEADMASTER'].includes(r)) ?? false;
  const [subjects, setSubjects] = useState<SubjectDto[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [isDialogOpen, setIsDialogOpen] = useState(false);
  const [selectedSubject, setSelectedSubject] = useState<SubjectDto | undefined>(undefined);

  const fetchSubjects = async () => {
    try {
      setLoading(true);
      const subjectApi = new SubjectControllerApi(getApiConfig());
      const data = await subjectApi.getAllSubjects();
      setSubjects(data);
      setError(null);
    } catch (err) {
      console.error('Error fetching subjects:', err);
      setError(t('subjects.errors.loadFailed'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchSubjects();
  }, []);

  const handleCreateSubject = () => {
    setSelectedSubject(undefined);
    setIsDialogOpen(true);
  };

  const handleEditSubject = (subject: SubjectDto) => {
    setSelectedSubject(subject);
    setIsDialogOpen(true);
  };

  const handleSubmit = async (subject: SubjectDto) => {
    const subjectApi = new SubjectControllerApi(getApiConfig());
    if (subject.id) {
      await subjectApi.updateSubject({id: subject.id, subjectDto: subject});
    } else {
      await subjectApi.createSubject({subjectDto: subject});
    }
    await fetchSubjects();
  };

  return (
      <Box>
        {/* Header */}
        <Box sx={{display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 4}}>
          <Box>
            <Typography variant="h3" sx={{fontWeight: 600, mb: 1}}>
              {t('subjects.title')}
            </Typography>
            <Typography variant="body1" color="text.secondary">
              {t('subjects.subtitle')}
            </Typography>
          </Box>
          {canManage && (
            <Button
                variant="contained"
                startIcon={<AddIcon/>}
                onClick={handleCreateSubject}
                sx={{
                  textTransform: 'none',
                  fontWeight: 600,
                  px: 3,
                }}
            >
              {t('subjects.createButton')}
            </Button>
          )}
        </Box>

        {/* Error Alert */}
        {error && (
            <Alert severity="error" sx={{mb: 3}}>
              {error}
            </Alert>
        )}

        {/* Loading State */}
        {loading && (
            <Box sx={{display: 'flex', justifyContent: 'center', py: 8}}>
              <CircularProgress/>
            </Box>
        )}

        {/* Empty State */}
        {!loading && subjects.length === 0 && (
            <Box
                sx={{
                  textAlign: 'center',
                  py: 8,
                  px: 3,
                }}
            >
              <Box
                  sx={{
                    width: 80,
                    height: 80,
                    borderRadius: 3,
                    bgcolor: 'rgba(20, 184, 166, 0.1)',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    mx: 'auto',
                    mb: 3,
                  }}
              >
                <MenuBookIcon sx={{fontSize: 48, color: 'text.secondary'}}/>
              </Box>
              <Typography variant="h5" sx={{fontWeight: 600, mb: 1}}>
                {t('subjects.emptyState.title')}
              </Typography>
              <Typography variant="body2" color="text.secondary" sx={{mb: 3}}>
                {t('subjects.emptyState.subtitle')}
              </Typography>
              {canManage && (
                <Button
                    variant="contained"
                    startIcon={<AddIcon/>}
                    onClick={handleCreateSubject}
                    sx={{
                      textTransform: 'none',
                      fontWeight: 600,
                    }}
                >
                  {t('subjects.emptyState.createButton')}
                </Button>
              )}
            </Box>
        )}

        {/* Subjects Grid */}
        {!loading && subjects.length > 0 && (
            <Grid container spacing={3}>
              {subjects.map((subject) => (
                  <Grid key={subject.id} size={{xs: 12, sm: 6, md: 4, lg: 3}}>
                    <Card
                        onClick={() => navigate(`/subjects/${subject.id}/plans`)}
                        sx={{
                          height: '100%',
                          cursor: 'pointer',
                          position: 'relative',
                          transition: 'all 0.2s',
                          '&:hover': {
                            transform: 'translateY(-4px)',
                            boxShadow: '0 8px 24px rgba(0, 0, 0, 0.12)',
                          },
                        }}
                    >
                      <CardContent>
                        <Box
                            sx={{
                              width: 48,
                              height: 48,
                              borderRadius: 2,
                              bgcolor: 'rgba(20, 184, 166, 0.1)',
                              display: 'flex',
                              alignItems: 'center',
                              justifyContent: 'center',
                              mb: 2,
                            }}
                        >
                          <MenuBookIcon sx={{color: 'primary.main', fontSize: 28}}/>
                        </Box>
                        <Typography variant="h6" sx={{fontWeight: 600, mb: 1}}>
                          {subject.name}
                        </Typography>
                        <Typography variant="body2" color="text.secondary">
                          {subject.grades && subject.grades.length > 0
                              ? `${t('subjects.gradesLabel')} ${subject.grades.map(g => translateEnum.grade(g)).join(', ')}`
                              : t('subjects.noGrades')}
                        </Typography>
                        {canManage && (
                          <IconButton
                              size="small"
                              onClick={(e) => {
                                e.stopPropagation();
                                handleEditSubject(subject);
                              }}
                              sx={{
                                position: 'absolute',
                                bottom: 8,
                                right: 8,
                                bgcolor: 'rgba(0, 0, 0, 0.04)',
                                '&:hover': {
                                  bgcolor: 'rgba(20, 184, 166, 0.1)',
                                  color: 'primary.main',
                                },
                              }}
                          >
                            <EditIcon fontSize="small"/>
                          </IconButton>
                        )}
                      </CardContent>
                    </Card>
                  </Grid>
              ))}
            </Grid>
        )}

        <SubjectFormDialog
            key={selectedSubject?.id ?? 'new'}
            open={isDialogOpen}
            onClose={() => setIsDialogOpen(false)}
            onSubmit={handleSubmit}
            initialData={selectedSubject}
        />
      </Box>
  );
};

export default Subjects;
