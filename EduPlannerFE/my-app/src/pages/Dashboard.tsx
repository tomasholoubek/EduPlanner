import React, { useEffect, useState } from 'react';
import {
  Box,
  Typography,
  Grid,
  Card,
  CardContent,
  List,
  ListItem,
  ListItemIcon,
  ListItemText,
  Button,
} from '@mui/material';
import {
  MenuBook as MenuBookIcon,
  Assignment as AssignmentIcon,
  CheckCircle as CheckCircleIcon,
  People as PeopleIcon,
  CalendarToday as CalendarIcon,
  Add as AddIcon,
} from '@mui/icons-material';
import { useAuth } from '../contexts/AuthContext';
import { useNavigate } from 'react-router-dom';

interface DashboardStats {
  totalPlans: number;
  completedPlans: number;
  incompletePlans: number;
}

interface Activity {
  id: string;
  icon: React.ReactElement;
  title: string;
  subtitle: string;
  iconBgColor: string;
}

const Dashboard: React.FC = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [stats, setStats] = useState<DashboardStats>({
    totalPlans: 5,
    completedPlans: 3,
    incompletePlans: 2,
  });

  const recentActivities: Activity[] = [
    {
      id: '1',
      icon: <MenuBookIcon sx={{ color: 'primary.main' }} />,
      title: 'Matematika - Plán aktualizován',
      subtitle: 'Před 2 hodinami',
      iconBgColor: 'rgba(20, 184, 166, 0.1)',
    },
    {
      id: '2',
      icon: <CheckCircleIcon sx={{ color: 'primary.main' }} />,
      title: 'Český jazyk - Plán schválen',
      subtitle: 'Před 5 hodinami',
      iconBgColor: 'rgba(20, 184, 166, 0.1)',
    },
    {
      id: '3',
      icon: <CalendarIcon sx={{ color: 'primary.main' }} />,
      title: 'Přírodověda - Nový plán vytvořen',
      subtitle: 'Včera',
      iconBgColor: 'rgba(20, 184, 166, 0.1)',
    },
  ];

  useEffect(() => {
    // TODO: Fetch dashboard stats from API
    // const fetchStats = async () => {
    //   const response = await dashboardApi.getDashboardStats();
    //   setStats(response);
    // };
    // fetchStats();
  }, []);

  const statCards = [
    {
      title: 'Moje předměty',
      value: stats.totalPlans,
      subtitle: 'Aktivní předměty',
      icon: <MenuBookIcon sx={{ fontSize: 32 }} />,
      iconBgColor: 'rgba(20, 184, 166, 0.1)',
      iconColor: 'primary.main',
    },
    {
      title: 'Rozpracované plány',
      value: stats.incompletePlans,
      subtitle: 'Plány ke zpracování',
      icon: <CalendarIcon sx={{ fontSize: 32 }} />,
      iconBgColor: 'rgba(20, 184, 166, 0.1)',
      iconColor: 'primary.main',
    },
    {
      title: 'Ke schválení',
      value: 2,
      subtitle: 'Čekající na schválení',
      icon: <CheckCircleIcon sx={{ fontSize: 32 }} />,
      iconBgColor: 'rgba(20, 184, 166, 0.1)',
      iconColor: 'primary.main',
    },
    {
      title: 'Uživatelé',
      value: 12,
      subtitle: 'Aktivní učitelé',
      icon: <PeopleIcon sx={{ fontSize: 32 }} />,
      iconBgColor: 'rgba(20, 184, 166, 0.1)',
      iconColor: 'primary.main',
    },
  ];

  const quickActions = [
    {
      icon: <CalendarIcon />,
      title: 'Vytvořit nový plán',
      subtitle: 'Začněte nový plán výuky',
      action: () => navigate('/plans'),
    },
    {
      icon: <MenuBookIcon />,
      title: 'Spravovat předměty',
      subtitle: 'Přidat nebo upravit předměty',
      action: () => navigate('/subjects'),
    },
  ];

  return (
    <Box>
      {/* Header */}
      <Box sx={{ mb: 4 }}>
        <Typography variant="h3" sx={{ fontWeight: 600, mb: 1 }}>
          Dashboard
        </Typography>
        <Typography variant="body1" color="text.secondary">
          Vítejte zpět, <strong>{user?.name || 'Uživatel'}</strong>
        </Typography>
      </Box>

      {/* Stats Cards */}
      <Grid container spacing={3} sx={{ mb: 4 }}>
        {statCards.map((card, index) => (
          <Grid item xs={12} sm={6} md={3} key={index}>
            <Card sx={{ height: '100%' }}>
              <CardContent>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 2 }}>
                  <Typography variant="body2" color="text.secondary" sx={{ fontWeight: 500 }}>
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
                <Typography variant="h3" sx={{ fontWeight: 700, mb: 0.5 }}>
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

      {/* Activity and Quick Actions */}
      <Grid container spacing={3}>
        {/* Recent Activity */}
        <Grid item xs={12} md={7}>
          <Card>
            <CardContent>
              <Typography variant="h5" sx={{ fontWeight: 600, mb: 1 }}>
                Nedávné aktivity
              </Typography>
              <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
                Přehled posledních změn ve vašich plánech
              </Typography>
              <List>
                {recentActivities.map((activity, index) => (
                  <ListItem
                    key={activity.id}
                    sx={{
                      px: 0,
                      py: 1.5,
                      borderBottom: index < recentActivities.length - 1 ? '1px solid' : 'none',
                      borderColor: 'divider',
                    }}
                  >
                    <ListItemIcon>
                      <Box
                        sx={{
                          width: 40,
                          height: 40,
                          borderRadius: 2,
                          bgcolor: activity.iconBgColor,
                          display: 'flex',
                          alignItems: 'center',
                          justifyContent: 'center',
                        }}
                      >
                        {activity.icon}
                      </Box>
                    </ListItemIcon>
                    <ListItemText
                      primary={activity.title}
                      secondary={activity.subtitle}
                      primaryTypographyProps={{
                        fontWeight: 500,
                        fontSize: '0.875rem',
                      }}
                      secondaryTypographyProps={{
                        fontSize: '0.8125rem',
                      }}
                    />
                  </ListItem>
                ))}
              </List>
            </CardContent>
          </Card>
        </Grid>

        {/* Quick Actions */}
        <Grid item xs={12} md={5}>
          <Card>
            <CardContent>
              <Typography variant="h5" sx={{ fontWeight: 600, mb: 1 }}>
                Rychlé akce
              </Typography>
              <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
                Často používané funkce systému
              </Typography>
              <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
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
                    <Box sx={{ flexGrow: 1 }}>
                      <Typography variant="body2" sx={{ fontWeight: 600, mb: 0.25 }}>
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
    </Box>
  );
};

export default Dashboard;
