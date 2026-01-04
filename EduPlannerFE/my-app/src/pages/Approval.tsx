import React, { useState } from 'react';
import { usePendingApprovalPlans } from '../hooks/usePendingApprovalPlans';
import { usePlanApproval } from '../hooks/usePlanApproval';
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
} from '@mui/material';
import {
  CheckCircle as CheckCircleIcon,
  Cancel as CancelIcon,
  Assignment as AssignmentIcon,
  Person as PersonIcon,
  CalendarToday as CalendarIcon,
} from '@mui/icons-material';

const Approval: React.FC = () => {
  const { plans: pendingPlans, loading, error, refetch } = usePendingApprovalPlans();
  const { approvePlan, rejectPlan, loading: actionLoading } = usePlanApproval();

  const handleApprove = async (planId: string) => {
    const result = await approvePlan(planId);
    if (result) {
      await refetch();
    }
  };

  const handleReject = async (planId: string) => {
    // TODO: Add dialog for rejection reason
    const reason = prompt(t('approval.rejectionDialog.reasonLabel'));
    if (reason) {
      const result = await rejectPlan(planId, reason);
      if (result) {
        await refetch();
      }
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
          <CardContent sx={{ p: 0 }}>
            <List sx={{ py: 0 }}>
              {pendingPlans.map((plan, index) => (
                <React.Fragment key={plan.id}>
                  <ListItem
                    sx={{
                      py: 3,
                      px: 3,
                      display: 'flex',
                      flexDirection: { xs: 'column', md: 'row' },
                      alignItems: { xs: 'flex-start', md: 'center' },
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
                          {plan.subjectPlan?.subject?.name || 'Neznámý předmět'}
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
                        color="error"
                        startIcon={<CancelIcon />}
                        onClick={() => plan.id && handleReject(plan.id)}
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
                        onClick={() => plan.id && handleApprove(plan.id)}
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
    </Box>
  );
};

export default Approval;
