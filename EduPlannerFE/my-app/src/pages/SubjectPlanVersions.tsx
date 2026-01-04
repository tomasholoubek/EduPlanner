import React, {useEffect, useState} from 'react';
import {
  Alert,
  Box,
  Button,
  Chip,
  CircularProgress,
  Dialog,
  DialogContent,
  DialogTitle,
  IconButton,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Typography,
} from '@mui/material';
import {
  Add as AddIcon,
  Close as CloseIcon,
  Edit as EditIcon,
  History as HistoryIcon,
} from '@mui/icons-material';
import {SubjectPlanDto, SubjectPlanVersionCreateDto, SubjectPlanVersionDto,} from '../api/models';
import {SubjectPlanVersionControllerApi} from '../api/apis/SubjectPlanVersionControllerApi';
import {SubjectPlanControllerApi} from '../api/apis/SubjectPlanControllerApi';
import {getApiConfig} from '../api/apiConfig';
import {useParams} from 'react-router-dom';
import SubjectPlanVersionForm from '../components/SubjectPlanVersionForm';
import {formatDateTime, formatSchoolYear, t, translateEnum} from '../utils';

const SubjectPlanVersions: React.FC = () => {
  const {subjectPlanId} = useParams<{ subjectPlanId: string }>();
  const [subjectPlan, setSubjectPlan] = useState<SubjectPlanDto | null>(null);
  const [subjectPlanVersionDtos, setSubjectPlanVersionDtos] = useState<SubjectPlanVersionDto[]>([]);
  const [isDialogOpen, setIsDialogOpen] = useState(false);
  const [selectedVersion, setSelectedVersion] = useState<SubjectPlanVersionCreateDto | undefined>(undefined);
  const [selectedVersionId, setSelectedVersionId] = useState<string | undefined>(undefined);
  const [loading, setLoading] = useState(true);
  const [actionLoading, setActionLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const fetchData = async () => {
    if (!subjectPlanId) return;

    setLoading(true);
    setError(null);
    const config = getApiConfig();
    const subjectPlanVersionApi = new SubjectPlanVersionControllerApi(config);
    const subjectPlanApi = new SubjectPlanControllerApi(config);

    try {
      const [versions, plan] = await Promise.all([
        subjectPlanVersionApi.getAllSubjectPlanVersionsBySubjectPlanId({subjectPlanId}),
        subjectPlanApi.getSubjectPlanById({id: subjectPlanId})
      ]);
      setSubjectPlanVersionDtos(versions);
      setSubjectPlan(plan);
    } catch (error) {
      console.error('Error fetching data:', error);
      setError('Nepodařilo se načíst data verze plánu');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, [subjectPlanId]);

  const handleEdit = async (id: string) => {
    const subjectPlanVersionApi = new SubjectPlanVersionControllerApi(getApiConfig());
    try {
      const version = await subjectPlanVersionApi.getSubjectPlanVersionById({id});
      setSelectedVersion({
        label: version.label,
        status: version.status as any,
        approved: version.approved,
        monthlyPlans: version.monthlyPlans,
        subjectPlanId: version.subjectPlan?.id,
      });
      setSelectedVersionId(id);
      setIsDialogOpen(true);
    } catch (error) {
      console.error('Error fetching version details:', error);
    }
  };

  const handleCreate = () => {
    setSelectedVersion(undefined);
    setSelectedVersionId(undefined);
    setIsDialogOpen(true);
  };

  const handleSubmit = async (data: SubjectPlanVersionCreateDto) => {
    if (!subjectPlanId) return;

    setActionLoading(true);
    const subjectPlanVersionApi = new SubjectPlanVersionControllerApi(getApiConfig());
    try {
      await subjectPlanVersionApi.createSubjectPlanVersion({
        subjectPlanVersionCreateDto: {
          ...data,
          subjectPlanId
        }
      });
      setIsDialogOpen(false);
      fetchData();
    } catch (error) {
      console.error('Error saving subject plan version:', error);
    } finally {
      setActionLoading(false);
    }
  };

  const getStatusChip = (status?: string) => {
    const statusColors: Record<string, 'default' | 'primary' | 'success' | 'error' | 'warning'> = {
      DRAFT: 'default',
      PENDING: 'warning',
      APPROVED: 'success',
      REJECTED: 'error',
    };

    return (
        <Chip
            label={translateEnum.status(status)}
            size="small"
            color={statusColors[status || ''] || 'default'}
            sx={{fontWeight: 600, fontSize: '0.75rem'}}
        />
    );
  };

  return (
      <Box>
        {/* Header */}
        <Box sx={{display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 4}}>
          <Box>
            <Typography variant="h3" sx={{fontWeight: 600, mb: 1}}>
              {t('subjectPlanVersions.title')}
            </Typography>
            <Typography variant="body1" color="text.secondary">
              {subjectPlan
                  ? `${subjectPlan.subject.name} • ${translateEnum.grade(subjectPlan.grade)} • Školní rok ${formatSchoolYear(subjectPlan.schoolYear)}`
                  : t('subjectPlanVersions.subtitle')}
            </Typography>
          </Box>
          <Button
              variant="contained"
              startIcon={<AddIcon/>}
              onClick={handleCreate}
              sx={{
                textTransform: 'none',
                fontWeight: 600,
                px: 3,
              }}
          >
            {t('subjectPlanVersions.createButton')}
          </Button>
        </Box>

        {error && (
            <Alert severity="error" sx={{mb: 3}}>
              {error}
            </Alert>
        )}

        {loading ? (
            <Box sx={{display: 'flex', justifyContent: 'center', py: 8}}>
              <CircularProgress/>
            </Box>
        ) : subjectPlanVersionDtos.length === 0 ? (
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
                <HistoryIcon sx={{fontSize: 48, color: 'text.secondary'}}/>
              </Box>
              <Typography variant="h5" sx={{fontWeight: 600, mb: 1}}>
                {t('subjectPlanVersions.emptyState.title')}
              </Typography>
              <Typography variant="body2" color="text.secondary" sx={{mb: 3}}>
                {t('subjectPlanVersions.emptyState.subtitle')}
              </Typography>
              <Button
                  variant="contained"
                  startIcon={<AddIcon/>}
                  onClick={handleCreate}
                  sx={{
                    textTransform: 'none',
                    fontWeight: 600,
                  }}
              >
                {t('subjectPlanVersions.emptyState.createButton')}
              </Button>
            </Box>
        ) : (
            <TableContainer component={Paper} sx={{
              borderRadius: 2,
              boxShadow: '0 4px 12px rgba(0,0,0,0.05)',
              overflow: 'hidden'
            }}>
              <Table>
                <TableHead>
                  <TableRow sx={{bgcolor: 'rgba(0, 0, 0, 0.02)'}}>
                    <TableCell
                        sx={{fontWeight: 700}}>{t('subjectPlanVersions.table.date')}</TableCell>
                    <TableCell
                        sx={{fontWeight: 700}}>{t('subjectPlanVersions.table.author')}</TableCell>
                    <TableCell
                        sx={{fontWeight: 700}}>{t('subjectPlanVersions.table.label')}</TableCell>
                    <TableCell align="center"
                               sx={{fontWeight: 700}}>{t('subjectPlanVersions.table.status')}</TableCell>
                    <TableCell align="center"
                               sx={{fontWeight: 700}}>{t('subjectPlanVersions.table.approved')}</TableCell>
                    <TableCell align="center"
                               sx={{fontWeight: 700}}>{t('subjectPlanVersions.table.actions')}</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {subjectPlanVersionDtos.map((dto) => (
                      <TableRow key={dto.id} hover
                                sx={{'&:last-child td, &:last-child th': {border: 0}}}>
                        <TableCell>{formatDateTime(dto.createdAt)}</TableCell>
                        <TableCell>{dto.createdBy || '-'}</TableCell>
                        <TableCell>{dto.label || <Typography variant="body2"
                                                             color="text.disabled">{t('common.labels.noData')}</Typography>}</TableCell>
                        <TableCell align="center">{getStatusChip(dto.status)}</TableCell>
                        <TableCell align="center">
                          <Chip
                              label={dto.approved ? t('common.labels.yes') : t('common.labels.no')}
                              size="small"
                              variant="outlined"
                              color={dto.approved ? 'success' : 'default'}
                              sx={{fontWeight: 500}}
                          />
                        </TableCell>
                        <TableCell align="center">
                          {!dto.approved && (
                              <IconButton
                                  size="small"
                                  color="primary"
                                  onClick={() => handleEdit(dto.id ?? '')}
                                  sx={{
                                    bgcolor: 'rgba(20, 184, 166, 0.08)',
                                    '&:hover': {bgcolor: 'rgba(20, 184, 166, 0.12)'}
                                  }}
                              >
                                <EditIcon fontSize="small"/>
                              </IconButton>
                          )}
                        </TableCell>
                      </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
        )}

        <Dialog open={isDialogOpen} onClose={() => setIsDialogOpen(false)} fullWidth maxWidth="lg">
          <DialogTitle sx={{
            m: 0,
            p: 2,
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center'
          }}>
            <Typography variant="h6" component="div" sx={{fontWeight: 600}}>
              {selectedVersion ? t('subjectPlanVersions.dialog.editTitle') : t('subjectPlanVersions.dialog.createTitle')}
            </Typography>
            <IconButton onClick={() => setIsDialogOpen(false)} size="small">
              <CloseIcon/>
            </IconButton>
          </DialogTitle>
          <DialogContent dividers>
            <Box sx={{mt: 1}}>
              <SubjectPlanVersionForm
                  initialData={selectedVersion}
                  versionId={selectedVersionId}
                  onSubmit={handleSubmit}
                  onCancel={() => setIsDialogOpen(false)}
                  loading={actionLoading}
              />
            </Box>
          </DialogContent>
        </Dialog>
      </Box>
  );
};

export default SubjectPlanVersions;