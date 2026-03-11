import React, { useState } from 'react';
import { usePendingApprovalPlans } from '../hooks/usePendingApprovalPlans';
import { usePlanApproval } from '../hooks/usePlanApproval';
import { useExport } from '../hooks/useExport';
import { formatGrade, formatDate, t } from '../utils';
import {
  Box,
  Typography,
  Card,
  CardContent,
  Chip,
  Button,
  Alert,
  CircularProgress,
  List,
  ListItem,
  Divider,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
} from '@mui/material';
import {
  CheckCircle as CheckCircleIcon,
  Cancel as CancelIcon,
  Assignment as AssignmentIcon,
  Person as PersonIcon,
  CalendarToday as CalendarIcon,
  PictureAsPdf as PdfIcon,
} from '@mui/icons-material';
import PdfPreviewDialog from '../components/PdfPreviewDialog';

const Approval: React.FC = () => {
  const { plans: pendingPlans, loading, error, refetch } = usePendingApprovalPlans();
  const { approvePlan, rejectPlan, loading: actionLoading } = usePlanApproval();
  const { previewPdf, pdfUrl, clearPreview, loading: pdfLoading, error: pdfError } = useExport();

  const [pdfPreviewOpen, setPdfPreviewOpen] = useState(false);

  const handlePdfPreview = (versionId: string) => {
    setPdfPreviewOpen(true);
    previewPdf(versionId);
  };

  const handlePdfClose = () => {
    setPdfPreviewOpen(false);
    clearPreview();
  };

  const [approveDialogPlanId, setApproveDialogPlanId] = useState<string | null>(null);
  const [approveComment, setApproveComment] = useState('');

  const [rejectDialogPlanId, setRejectDialogPlanId] = useState<string | null>(null);
  const [rejectionReason, setRejectionReason] = useState('');
  const [rejectionError, setRejectionError] = useState(false);

  const handleApproveOpen = (planId: string) => {
    setApproveComment('');
    setApproveDialogPlanId(planId);
  };

  const handleApproveConfirm = async () => {
    if (!approveDialogPlanId) return;
    const result = await approvePlan(approveDialogPlanId, approveComment || undefined);
    if (result) {
      setApproveDialogPlanId(null);
      await refetch();
    }
  };

  const handleRejectOpen = (planId: string) => {
    setRejectionReason('');
    setRejectionError(false);
    setRejectDialogPlanId(planId);
  };

  const handleRejectConfirm = async () => {
    if (!rejectDialogPlanId) return;
    if (!rejectionReason.trim()) {
      setRejectionError(true);
      return;
    }
    const result = await rejectPlan(rejectDialogPlanId, rejectionReason.trim());
    if (result) {
      setRejectDialogPlanId(null);
      await refetch();
    }
  };

  return (
    <Box>
      {/* Header */}
      <Box sx={{ mb: 4 }}>
        <Typography variant="h3" sx={{ fontWeight: 600, mb: 1 }}>
          {t('approval.title')}
        </Typography>
        <Typography variant="body1" color="text.secondary">
          {t('approval.subtitle')}
        </Typography>
      </Box>

      {/* Error Alert */}
      {error && (
        <Alert severity="error" sx={{ mb: 3 }}>
          {error}
        </Alert>
      )}

      {/* Loading State */}
      {loading && (
        <Box sx={{ display: 'flex', justifyContent: 'center', py: 8 }}>
          <CircularProgress />
        </Box>
      )}

      {/* Empty State */}
      {!loading && pendingPlans.length === 0 && (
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
            <CheckCircleIcon sx={{ fontSize: 48, color: 'text.secondary' }} />
          </Box>
          <Typography variant="h5" sx={{ fontWeight: 600, mb: 1 }}>
            {t('approval.emptyState.title')}
          </Typography>
          <Typography variant="body2" color="text.secondary">
            {t('approval.emptyState.subtitle')}
          </Typography>
        </Box>
      )}

      {/* Pending Plans List */}
      {!loading && pendingPlans.length > 0 && (
        <Card>
          <CardContent sx={{ p: 0, '&:last-child': { pb: 0 } }}>
            <List sx={{ py: 0 }}>
              {pendingPlans.map((plan, index) => (
                <React.Fragment key={plan.id}>
                  <ListItem
                    sx={{
                      py: 1.5,
                      px: 3,
                      display: 'flex',
                      flexDirection: { xs: 'column', md: 'row' },
                      alignItems: 'center',
                      gap: 2,
                    }}
                  >
                    {/* Plan Icon */}
                    <Box
                      sx={{
                        width: 56,
                        height: 56,
                        borderRadius: 2,
                        bgcolor: 'rgba(20, 184, 166, 0.1)',
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        flexShrink: 0,
                      }}
                    >
                      <AssignmentIcon sx={{ color: 'primary.main', fontSize: 32 }} />
                    </Box>

                    {/* Plan Info */}
                    <Box sx={{ flexGrow: 1, minWidth: 0 }}>
                      <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.5, mb: 1 }}>
                        <Typography variant="h6" sx={{ fontWeight: 600 }}>
                          {plan.subjectPlan?.subject?.name || t('approval.unknownSubject')}
                        </Typography>
                        <Chip
                          label={plan.label || 'Verze'}
                          size="small"
                          sx={{ height: 22, fontSize: '0.75rem' }}
                        />
                      </Box>
                      <Typography variant="body2" color="text.secondary" sx={{ mb: 1.5 }}>
                        {formatGrade(plan.subjectPlan?.grade)} • {plan.subjectPlan?.schoolYear}/{(plan.subjectPlan?.schoolYear ?? 0) + 1}
                      </Typography>
                      <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 2 }}>
                        <Box sx={{ display: 'flex', alignItems: 'center', gap: 0.5 }}>
                          <PersonIcon sx={{ fontSize: 16, color: 'text.secondary' }} />
                          <Typography variant="caption" color="text.secondary">
                            {plan.createdBy || t('common.labels.author')}
                          </Typography>
                        </Box>
                        <Box sx={{ display: 'flex', alignItems: 'center', gap: 0.5 }}>
                          <CalendarIcon sx={{ fontSize: 16, color: 'text.secondary' }} />
                          <Typography variant="caption" color="text.secondary">
                            {t('approval.submittedAt', { date: formatDate(plan.createdAt) })}
                          </Typography>
                        </Box>
                      </Box>
                    </Box>

                    {/* Actions */}
                    <Box
                      sx={{
                        display: 'flex',
                        gap: 1.5,
                        flexShrink: 0,
                        width: { xs: '100%', md: 'auto' },
                      }}
                    >
                      <Button
                        variant="outlined"
                        startIcon={<PdfIcon />}
                        onClick={() => plan.id && handlePdfPreview(plan.id)}
                        disabled={!plan.id}
                        sx={{
                          textTransform: 'none',
                          fontWeight: 600,
                          flex: { xs: 1, md: 'none' },
                        }}
                      >
                        {t('approval.actions.previewPdf')}
                      </Button>
                      <Button
                        variant="outlined"
                        color="error"
                        startIcon={<CancelIcon />}
                        onClick={() => plan.id && handleRejectOpen(plan.id)}
                        disabled={actionLoading || !plan.id}
                        sx={{
                          textTransform: 'none',
                          fontWeight: 600,
                          flex: { xs: 1, md: 'none' },
                        }}
                      >
                        {t('approval.actions.reject')}
                      </Button>
                      <Button
                        variant="contained"
                        color="primary"
                        startIcon={<CheckCircleIcon />}
                        onClick={() => plan.id && handleApproveOpen(plan.id)}
                        disabled={actionLoading || !plan.id}
                        sx={{
                          textTransform: 'none',
                          fontWeight: 600,
                          flex: { xs: 1, md: 'none' },
                        }}
                      >
                        {t('approval.actions.approve')}
                      </Button>
                    </Box>
                  </ListItem>
                  {index < pendingPlans.length - 1 && <Divider />}
                </React.Fragment>
              ))}
            </List>
          </CardContent>
        </Card>
      )}

      {/* PDF Preview Dialog */}
      <PdfPreviewDialog
        open={pdfPreviewOpen}
        url={pdfUrl}
        onClose={handlePdfClose}
        loading={pdfLoading}
        error={pdfError}
        title={t('approval.actions.previewPdf')}
      />

      {/* Approve Dialog */}
      <Dialog
        open={Boolean(approveDialogPlanId)}
        onClose={() => !actionLoading && setApproveDialogPlanId(null)}
        maxWidth="sm"
        fullWidth
      >
        <DialogTitle sx={{ fontWeight: 600 }}>
          {t('approval.approveDialog.title')}
        </DialogTitle>
        <DialogContent>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
            {t('approval.approveDialog.message')}
          </Typography>
          <TextField
            label={t('approval.approveDialog.commentLabel')}
            placeholder={t('approval.approveDialog.commentPlaceholder')}
            value={approveComment}
            onChange={(e) => setApproveComment(e.target.value)}
            fullWidth
            multiline
            rows={3}
            variant="outlined"
          />
        </DialogContent>
        <DialogActions sx={{ px: 3, pb: 2 }}>
          <Button
            onClick={() => setApproveDialogPlanId(null)}
            disabled={actionLoading}
            sx={{ textTransform: 'none', fontWeight: 600 }}
          >
            {t('common.actions.cancel')}
          </Button>
          <Button
            variant="contained"
            color="primary"
            onClick={handleApproveConfirm}
            disabled={actionLoading}
            sx={{ textTransform: 'none', fontWeight: 600 }}
          >
            {actionLoading ? t('common.labels.loading') : t('approval.actions.approve')}
          </Button>
        </DialogActions>
      </Dialog>

      {/* Reject Dialog */}
      <Dialog
        open={Boolean(rejectDialogPlanId)}
        onClose={() => !actionLoading && setRejectDialogPlanId(null)}
        maxWidth="sm"
        fullWidth
      >
        <DialogTitle sx={{ fontWeight: 600 }}>
          {t('approval.rejectionDialog.title')}
        </DialogTitle>
        <DialogContent>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
            {t('approval.rejectionDialog.message')}
          </Typography>
          <TextField
            label={t('approval.rejectionDialog.reasonLabel')}
            placeholder={t('approval.rejectionDialog.reasonPlaceholder')}
            value={rejectionReason}
            onChange={(e) => {
              setRejectionReason(e.target.value);
              if (e.target.value.trim()) setRejectionError(false);
            }}
            fullWidth
            multiline
            rows={3}
            variant="outlined"
            error={rejectionError}
            helperText={rejectionError ? t('approval.rejectionDialog.reasonRequired') : undefined}
          />
        </DialogContent>
        <DialogActions sx={{ px: 3, pb: 2 }}>
          <Button
            onClick={() => setRejectDialogPlanId(null)}
            disabled={actionLoading}
            sx={{ textTransform: 'none', fontWeight: 600 }}
          >
            {t('common.actions.cancel')}
          </Button>
          <Button
            variant="contained"
            color="error"
            onClick={handleRejectConfirm}
            disabled={actionLoading}
            sx={{ textTransform: 'none', fontWeight: 600 }}
          >
            {actionLoading ? t('common.labels.loading') : t('approval.actions.reject')}
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default Approval;
