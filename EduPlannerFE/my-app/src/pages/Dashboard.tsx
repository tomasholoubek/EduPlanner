import React from 'react';
import {Alert, Box, Card, CardContent, CircularProgress, Typography,} from '@mui/material';
import Grid from '@mui/material/Grid2';
import {
  CalendarToday as CalendarIcon,
  CheckCircle as CheckCircleIcon,
  MenuBook as MenuBookIcon,
} from '@mui/icons-material';
import {useAuth} from '../contexts/AuthContext';
import {useNavigate} from 'react-router-dom';
import {useDashboardStats} from '../hooks/useDashboardStats';
import {t} from '../utils';

const Dashboard: React.FC = () => {
  const {user} = useAuth();
  const navigate = useNavigate();
  const {stats, loading, error} = useDashboardStats();


  const statCards = [
    {
      title: t('dashboard.stats.totalPlans'),
      value: stats?.totalPlans ?? 0,
      subtitle: t('dashboard.stats.totalPlansSubtitle'),
      icon: <MenuBookIcon sx={{fontSize: 32}}/>,
      iconBgColor: 'rgba(20, 184, 166, 0.1)',
      iconColor: 'primary.main',
    },
    {
      title: t('dashboard.stats.completedPlans'),
      value: stats?.completedPlans ?? 0,
      subtitle: t('dashboard.stats.completedPlansSubtitle'),
      icon: <CheckCircleIcon sx={{fontSize: 32}}/>,
      iconBgColor: 'rgba(20, 184, 166, 0.1)',
      iconColor: 'primary.main',
    },
    {
      title: t('dashboard.stats.incompletePlans'),
      value: stats?.incompletePlans ?? 0,
      subtitle: t('dashboard.stats.incompletePlansSubtitle'),
      icon: <CalendarIcon sx={{fontSize: 32}}/>,
      iconBgColor: 'rgba(20, 184, 166, 0.1)',
      iconColor: 'primary.main',
    },
  ];

  const quickActions = [
    {
      icon: <CalendarIcon/>,
      title: t('dashboard.quickActions.createPlan'),
      subtitle: t('dashboard.quickActions.createPlanSubtitle'),
      action: () => navigate('/plans'),
    },
    {
      icon: <MenuBookIcon/>,
      title: t('dashboard.quickActions.manageSubjects'),
      subtitle: t('dashboard.quickActions.manageSubjectsSubtitle'),
      action: () => navigate('/subjects'),
    },
  ];

  return (
      <Box>
        {/* Header */}
        <Box sx={{mb: 4}}>
          <Typography variant="h3" sx={{fontWeight: 600, mb: 1}}>
            {t('dashboard.title')}
          </Typography>
          <Typography variant="body1" color="text.secondary">
            {t('dashboard.welcome', {name: user?.name || 'Uživatel'})}
          </Typography>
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

        {/* Stats Cards */}
        {!loading && (
            <>
              <Grid container spacing={3} sx={{mb: 4}}>
                {statCards.map((card, index) => (
                    <Grid size={{xs: 12, sm: 6, md: 3}} key={index}>
                      <Card sx={{height: '100%'}}>
                        <CardContent>
                          <Box sx={{
                            display: 'flex',
                            justifyContent: 'space-between',
                            alignItems: 'flex-start',
                            mb: 2
                          }}>
                            <Typography variant="body2" color="text.secondary"
                                        sx={{fontWeight: 500}}>
                              {card.title}
                            </Typography>
                            <Box
                                sx={{
                                  width: 48,
                                  height: 48,
                                  borderRadius: 2,
                                  bgcolor: card.iconBgColor,
                                  display: 'flex',
                                  alignItems: 'center',
                                  justifyContent: 'center',
                                  color: card.iconColor,
                                }}
                            >
                              {card.icon}
                            </Box>
                          </Box>
                          <Typography variant="h3" sx={{fontWeight: 700, mb: 0.5}}>
                            {card.value}
                          </Typography>
                          <Typography variant="caption" color="text.secondary">
                            {card.subtitle}
                          </Typography>
                        </CardContent>
                      </Card>
                    </Grid>
                ))}
              </Grid>

              {/* Quick Actions */}
              <Grid container spacing={3}>
                <Grid size={{xs: 12, md: 6}}>
                  <Card>
                    <CardContent>
                      <Typography variant="h5" sx={{fontWeight: 600, mb: 1}}>
                        {t('dashboard.quickActions.title')}
                      </Typography>
                      <Typography variant="body2" color="text.secondary" sx={{mb: 3}}>
                        {t('dashboard.quickActions.subtitle')}
                      </Typography>
                      <Box sx={{display: 'flex', flexDirection: 'column', gap: 2}}>
                        {quickActions.map((action, index) => (
                            <Box
                                key={index}
                                onClick={action.action}
                                sx={{
                                  display: 'flex',
                                  alignItems: 'center',
                                  gap: 2,
                                  p: 2,
                                  borderRadius: 2,
                                  bgcolor: 'background.default',
                                  cursor: 'pointer',
                                  transition: 'all 0.2s',
                                  '&:hover': {
                                    bgcolor: 'rgba(20, 184, 166, 0.04)',
                                    transform: 'translateY(-2px)',
                                  },
                                }}
                            >
                              <Box
                                  sx={{
                                    width: 44,
                                    height: 44,
                                    borderRadius: 2,
                                    bgcolor: 'primary.main',
                                    display: 'flex',
                                    alignItems: 'center',
                                    justifyContent: 'center',
                                    color: 'white',
                                  }}
                              >
                                {action.icon}
                              </Box>
                              <Box sx={{flexGrow: 1}}>
                                <Typography variant="body2" sx={{fontWeight: 600, mb: 0.25}}>
                                  {action.title}
                                </Typography>
                                <Typography variant="caption" color="text.secondary">
                                  {action.subtitle}
                                </Typography>
                              </Box>
                            </Box>
                        ))}
                      </Box>
                    </CardContent>
                  </Card>
                </Grid>
              </Grid>
            </>
        )}
      </Box>
  );
};

export default Dashboard;
