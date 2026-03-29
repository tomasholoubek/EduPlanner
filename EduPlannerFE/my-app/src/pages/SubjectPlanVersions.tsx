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
  Tooltip,
  Typography,
} from '@mui/material';
import {
  Add as AddIcon,
  Close as CloseIcon,
  Comment as CommentIcon,
  CompareArrows as CompareArrowsIcon,
  Edit as EditIcon,
  History as HistoryIcon,
  Lock as LockIcon,
  PictureAsPdf as PdfIcon,
  Send as SendIcon,
  Undo as UndoIcon,
  Visibility as VisibilityIcon,
} from '@mui/icons-material';
import {SubjectPlanDto, SubjectPlanVersionCreateDto, SubjectPlanVersionDto,} from '../api/models';
import {SubjectPlanVersionControllerApi} from '../api/apis/SubjectPlanVersionControllerApi';
import {SubjectPlanControllerApi} from '../api/apis/SubjectPlanControllerApi';
import {API_BASE_URL, getApiConfig} from '../api/apiConfig';
import {useParams} from 'react-router-dom';
import SubjectPlanVersionForm from '../components/SubjectPlanVersionForm';
import VersionComparisonDialog from '../components/VersionComparisonDialog';
import ConfirmDialog from '../components/ConfirmDialog';
import {useExport} from '../hooks';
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
  const [isCompareDialogOpen, setIsCompareDialogOpen] = useState(false);
  const [compareSourceId, setCompareSourceId] = useState<string>('');
  const [compareTargetId, setCompareTargetId] = useState<string>('');
  const [isViewMode, setIsViewMode] = useState(false);
  const [confirmAction, setConfirmAction] = useState<{
    type: 'submit' | 'withdraw';
    versionId: string
  } | null>(null);
  const {downloadPdf, loading: pdfLoading} = useExport();
  const [commentDialog, setCommentDialog] = useState<{ title: string; text: string } | null>(null);

  const isLocked = subjectPlanVersionDtos.some(
      (v) => v.status === 'PENDING' || v.status === 'APPROVED'
  );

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
      setError(t('errors.network.SERVER_ERROR'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, [subjectPlanId]);

  const openVersionDialog = async (id: string, readOnly: boolean) => {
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
      setIsViewMode(readOnly);
      setIsDialogOpen(true);
    } catch (error) {
      console.error('Error fetching version details:', error);
    }
  };

  const handleEdit = (id: string) => openVersionDialog(id, false);
  const handleView = (id: string) => openVersionDialog(id, true);

  const handleCreate = () => {
    setSelectedVersion(undefined);
    setSelectedVersionId(undefined);
    setIsViewMode(false);
    setIsDialogOpen(true);
  };

  const handleSubmitForApproval = (id: string) => {
    setConfirmAction({type: 'submit', versionId: id});
  };

  const handleWithdraw = (id: string) => {
    setConfirmAction({type: 'withdraw', versionId: id});
  };

  const executeVersionAction = async (type: 'submit' | 'withdraw', versionId: string) => {
    const token = localStorage.getItem('accessToken');
    const url = type === 'submit'
        ? `${API_BASE_URL}/api/subject-plan-version/${encodeURIComponent(versionId)}/submit`
        : `${API_BASE_URL}/api/subject-plan-version/${encodeURIComponent(versionId)}/withdraw`;

    const response = await fetch(url, {
      method: 'POST',
      headers: {
        ...(token ? {Authorization: `Bearer ${token}`} : {}),
      },
    });

    if (response.status === 401) {
      localStorage.removeItem('accessToken');
      localStorage.removeItem('refreshToken');
      window.location.href = '/login';
      return;
    }

    if (!response.ok) {
      const body = await response.text().catch(() => '');
      throw new Error(body || `HTTP ${response.status}`);
    }
  };

  const handleConfirmAction = async () => {
    if (!confirmAction) return;

    setActionLoading(true);
    try {
      await executeVersionAction(confirmAction.type, confirmAction.versionId);
      setConfirmAction(null);
      fetchData();
    } catch (error) {
      console.error(`Error ${confirmAction.type} approval:`, error);
      setError(t('errors.subjectPlanVersion.INVALID_STATUS_TRANSITION'));
      setConfirmAction(null);
    } finally {
      setActionLoading(false);
    }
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

  const getPreviousVersionId = (currentId: string): string | null => {
    const sorted = [...subjectPlanVersionDtos].sort(
        (a, b) => new Date(b.createdAt || 0).getTime() - new Date(a.createdAt || 0).getTime()
    );
    const currentIndex = sorted.findIndex((v) => v.id === currentId);
    if (currentIndex < 0 || currentIndex >= sorted.length - 1) return null;
    return sorted[currentIndex + 1].id ?? null;
  };

  const handleCompare = (currentId: string) => {
    const previousId = getPreviousVersionId(currentId);
    if (!previousId) return;
    setCompareSourceId(previousId);
    setCompareTargetId(currentId);
    setIsCompareDialogOpen(true);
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
                  ? `${subjectPlan.subject.name} • ${translateEnum.grade(subjectPlan.grade)} • ${t('plans.filters.schoolYear')} ${formatSchoolYear(subjectPlan.schoolYear)}`
                  : t('subjectPlanVersions.subtitle')}
            </Typography>
          </Box>
          {!isLocked && (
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
          )}
        </Box>

        {isLocked && !loading && (
            <Alert severity="info" icon={<LockIcon/>} sx={{mb: 3}}>
              {t('subjectPlanVersions.locked')}
            </Alert>
        )}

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
              overflow: 'hidden',
              mx: 'auto',
            }}>
              <Table>
                <TableHead>
                  <TableRow sx={{bgcolor: 'rgba(0, 0, 0, 0.02)'}}>
                    <TableCell align="center"
                               sx={{fontWeight: 700}}>{t('subjectPlanVersions.table.date')}</TableCell>
                    <TableCell align="center"
                               sx={{fontWeight: 700}}>{t('subjectPlanVersions.table.author')}</TableCell>
                    <TableCell align="center"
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
                        <TableCell align="center">{formatDateTime(dto.createdAt)}</TableCell>
                        <TableCell align="center">{dto.createdBy || '-'}</TableCell>
                        <TableCell align="center">{dto.label || <Typography variant="body2"
                                                                            color="text.disabled">{t('common.labels.noData')}</Typography>}</TableCell>
                        <TableCell align="center">
                          <Box sx={{display: 'inline-flex', alignItems: 'center', gap: 0.5}}>
                            {getStatusChip(dto.status)}
                            {(dto.rejectionReason || dto.approvalComment) && (
                                <IconButton
                                    size="small"
                                    onClick={() => setCommentDialog({
                                      title: dto.status === 'REJECTED'
                                          ? t('subjectPlanVersions.rejectionReason')
                                          : t('subjectPlanVersions.approvalComment'),
                                      text: (dto.rejectionReason || dto.approvalComment)!,
                                    })}
                                    sx={{color: 'text.secondary'}}
                                >
                                  <CommentIcon fontSize="small"/>
                                </IconButton>
                            )}
                          </Box>
                        </TableCell>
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
                          <Box sx={{display: 'flex', gap: 0.5, justifyContent: 'center'}}>
                            <Tooltip title={t('subjectPlanVersions.actions.compare')}>
                              <span>
                                <IconButton
                                    size="small"
                                    color="info"
                                    onClick={() => handleCompare(dto.id ?? '')}
                                    disabled={!getPreviousVersionId(dto.id ?? '')}
                                    sx={{
                                      bgcolor: 'rgba(2, 136, 209, 0.08)',
                                      '&:hover': {bgcolor: 'rgba(2, 136, 209, 0.12)'},
                                      '&.Mui-disabled': {bgcolor: 'transparent'},
                                    }}
                                >
                                  <CompareArrowsIcon fontSize="small"/>
                                </IconButton>
                              </span>
                            </Tooltip>
                            {isLocked ? (
                                <>
                                  <Tooltip title={t('subjectPlanVersions.actions.view')}>
                                    <IconButton
                                        size="small"
                                        color="default"
                                        onClick={() => handleView(dto.id ?? '')}
                                        sx={{
                                          bgcolor: 'rgba(0, 0, 0, 0.04)',
                                          '&:hover': {bgcolor: 'rgba(0, 0, 0, 0.08)'}
                                        }}
                                    >
                                      <VisibilityIcon fontSize="small"/>
                                    </IconButton>
                                  </Tooltip>
                                  {dto.status === 'PENDING' ? (
                                      <Tooltip title={t('subjectPlanVersions.actions.withdraw')}>
                                        <IconButton
                                            size="small"
                                            color="warning"
                                            onClick={() => handleWithdraw(dto.id ?? '')}
                                            disabled={actionLoading}
                                            sx={{
                                              bgcolor: 'rgba(237, 108, 2, 0.08)',
                                              '&:hover': {bgcolor: 'rgba(237, 108, 2, 0.12)'}
                                            }}
                                        >
                                          <UndoIcon fontSize="small"/>
                                        </IconButton>
                                      </Tooltip>
                                  ) : (
                                      <Box sx={{width: 34, height: 34}}/>
                                  )}
                                  {dto.status === 'APPROVED' ? (
                                      <Tooltip title={t('common.actions.download')}>
                                        <IconButton
                                            size="small"
                                            color="error"
                                            onClick={() => downloadPdf(dto.id ?? '', `${dto.label || 'plan'}.pdf`)}
                                            disabled={pdfLoading}
                                            sx={{
                                              bgcolor: 'rgba(211, 47, 47, 0.08)',
                                              '&:hover': {bgcolor: 'rgba(211, 47, 47, 0.12)'}
                                            }}
                                        >
                                          <PdfIcon fontSize="small"/>
                                        </IconButton>
                                      </Tooltip>
                                  ) : (
                                      <Box sx={{width: 34, height: 34}}/>
                                  )}
                                </>
                            ) : (
                                <>
                                  {!dto.approved && (
                                      <Tooltip title={t('common.actions.edit')}>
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
                                      </Tooltip>
                                  )}
                                  {dto.status === 'DRAFT' && (
                                      <Tooltip title={t('subjectPlanVersions.actions.submit')}>
                                        <IconButton
                                            size="small"
                                            color="warning"
                                            onClick={() => handleSubmitForApproval(dto.id ?? '')}
                                            disabled={actionLoading}
                                            sx={{
                                              bgcolor: 'rgba(237, 108, 2, 0.08)',
                                              '&:hover': {bgcolor: 'rgba(237, 108, 2, 0.12)'}
                                            }}
                                        >
                                          <SendIcon fontSize="small"/>
                                        </IconButton>
                                      </Tooltip>
                                  )}
                                </>
                            )}
                          </Box>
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
              {isViewMode
                  ? t('subjectPlanVersions.dialog.viewTitle')
                  : selectedVersion
                      ? t('subjectPlanVersions.dialog.editTitle')
                      : t('subjectPlanVersions.dialog.createTitle')}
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
                  readOnly={isViewMode}
              />
            </Box>
          </DialogContent>
        </Dialog>

        <VersionComparisonDialog
            open={isCompareDialogOpen}
            onClose={() => setIsCompareDialogOpen(false)}
            sourceVersionId={compareSourceId}
            targetVersionId={compareTargetId}
        />

        <Dialog open={!!commentDialog} onClose={() => setCommentDialog(null)} maxWidth="sm" fullWidth>
          <DialogTitle sx={{display: 'flex', justifyContent: 'space-between', alignItems: 'center'}}>
            <Typography variant="h6" sx={{fontWeight: 600}}>{commentDialog?.title}</Typography>
            <IconButton onClick={() => setCommentDialog(null)} size="small">
              <CloseIcon/>
            </IconButton>
          </DialogTitle>
          <DialogContent dividers>
            <Typography variant="body1">{commentDialog?.text}</Typography>
          </DialogContent>
        </Dialog>

        <ConfirmDialog
            open={!!confirmAction}
            title={confirmAction?.type === 'submit'
                ? t('subjectPlanVersions.submitConfirmTitle')
                : t('subjectPlanVersions.withdrawConfirmTitle')}
            message={confirmAction?.type === 'submit'
                ? t('subjectPlanVersions.submitConfirm')
                : t('subjectPlanVersions.withdrawConfirm')}
            confirmLabel={confirmAction?.type === 'submit'
                ? t('subjectPlanVersions.actions.submit')
                : t('subjectPlanVersions.actions.withdraw')}
            confirmColor={confirmAction?.type === 'submit' ? 'warning' : 'warning'}
            loading={actionLoading}
            onConfirm={handleConfirmAction}
            onCancel={() => setConfirmAction(null)}
        />
      </Box>
  );
};

export default SubjectPlanVersions;