import React from 'react';
import {
  Drawer,
  Box,
  List,
  ListItem,
  ListItemButton,
  ListItemIcon,
  ListItemText,
  Typography,
  Divider,
  Chip,
  Avatar,
  Button,
  Badge,
} from '@mui/material';
import {
  Dashboard as DashboardIcon,
  MenuBook as MenuBookIcon,
  Assignment as AssignmentIcon,
  CheckCircle as CheckCircleIcon,
  People as PeopleIcon,
  School as SchoolIcon,
  Logout as LogoutIcon,
  Person as PersonIcon,
  LibraryBooks as LibraryBooksIcon,
} from '@mui/icons-material';
import { useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { usePendingApprovalPlans } from '../hooks/usePendingApprovalPlans';
import { UserDtoRolesEnum } from '../api/models/UserDto';
import { t } from '../utils';
const DRAWER_WIDTH = 260;

interface MenuItem {
  text: string;
  icon: React.ReactElement;
  path: string;
  roles?: UserDtoRolesEnum[];
}

const menuItems: MenuItem[] = [
  {
    text: t('navigation.dashboard'),
    icon: <DashboardIcon />,
    path: '/',
  },
  {
    text: t('navigation.subjects'),
    icon: <MenuBookIcon />,
    path: '/subjects',
  },
  {
    text: t('navigation.plans'),
    icon: <AssignmentIcon />,
    path: '/plans',
  },
  {
    text: t('navigation.approval'),
    icon: <CheckCircleIcon />,
    path: '/approval',
    roles: [UserDtoRolesEnum.Headmaster, UserDtoRolesEnum.Admin],
  },
  {
    text: t('navigation.curriculum'),
    icon: <LibraryBooksIcon />,
    path: '/curriculum',
    roles: [UserDtoRolesEnum.Headmaster, UserDtoRolesEnum.Admin],
  },
  {
    text: t('navigation.teachers'),
    icon: <SchoolIcon />,
    path: '/teachers',
    roles: [UserDtoRolesEnum.Headmaster, UserDtoRolesEnum.Admin],
  },
  {
    text: t('navigation.users'),
    icon: <PeopleIcon />,
    path: '/users',
    roles: [UserDtoRolesEnum.Admin],
  },
];

const Sidebar: React.FC = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const { user, logout } = useAuth();

  const hasRole = (roles?: string[]) => {
    if (!roles || !user) return true;
    return roles.some(role => user.roles.includes(role));
  };

  const { plans: pendingPlans } = usePendingApprovalPlans(hasRole([UserDtoRolesEnum.Headmaster, UserDtoRolesEnum.Admin]));
  const handleNavigation = (path: string) => {
    navigate(path);
  };

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <Drawer
      variant="permanent"
      sx={{
        width: DRAWER_WIDTH,
        flexShrink: 0,
        '& .MuiDrawer-paper': {
          width: DRAWER_WIDTH,
          boxSizing: 'border-box',
          bgcolor: '#f8fafc',
        },
      }}
    >
      <Box sx={{ display: 'flex', flexDirection: 'column', height: '100%' }}>
        {/* Logo and Title */}
        <Box sx={{ p: 3, display: 'flex', alignItems: 'center', gap: 1.5 }}>
          <Box
            sx={{
              width: 44,
              height: 44,
              borderRadius: 2,
              bgcolor: 'primary.main',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
            }}
          >
            <SchoolIcon sx={{ color: 'white', fontSize: 28 }} />
          </Box>
          <Box>
            <Typography variant="h6" sx={{ fontWeight: 700, color: '#1e293b', lineHeight: 1.2 }}>
              EduPlanner
            </Typography>
            <Typography variant="caption" sx={{ color: 'text.secondary', fontSize: '0.75rem' }}>
              {t('sidebar.subtitle')}
            </Typography>
          </Box>
        </Box>

        {/* Navigation Menu */}
        <Box sx={{ flexGrow: 1, px: 2 }}>
          <List sx={{ py: 0 }}>
            {menuItems.map((item) => {
              if (!hasRole(item.roles)) return null;

              const isActive = location.pathname === item.path;

              return (
                <ListItem key={item.text} disablePadding sx={{ mb: 0.5 }}>
                  <ListItemButton
                    onClick={() => handleNavigation(item.path)}
                    sx={{
                      borderRadius: 2,
                      py: 1.25,
                      px: 2,
                      bgcolor: isActive ? 'rgba(20, 184, 166, 0.08)' : 'transparent',
                      color: isActive ? 'primary.main' : 'text.secondary',
                      '&:hover': {
                        bgcolor: isActive ? 'rgba(20, 184, 166, 0.12)' : 'rgba(0, 0, 0, 0.04)',
                      },
                    }}
                  >
                    <ListItemIcon
                      sx={{
                        minWidth: 40,
                        color: isActive ? 'primary.main' : 'text.secondary',
                      }}
                    >
                      {item.path === '/approval' ? (
                        <Badge
                          badgeContent={pendingPlans.length}
                          color="error"
                          sx={{
                            '& .MuiBadge-badge': {
                              fontSize: '0.6rem',
                              height: 16,
                              minWidth: 16,
                              padding: '0 4px',
                            },
                          }}
                        >
                          {item.icon}
                        </Badge>
                      ) : item.icon}
                    </ListItemIcon>
                    <ListItemText
                      primary={item.text}
                      primaryTypographyProps={{
                        fontSize: '0.875rem',
                        fontWeight: isActive ? 600 : 500,
                      }}
                    />
                  </ListItemButton>
                </ListItem>
              );
            })}
          </List>
        </Box>

        {/* User Profile Section */}
        <Box>
          <Divider sx={{ mb: 2 }} />
          <Box sx={{ px: 3, pb: 2 }}>
            <Box sx={{ mb: 2 }}>
              <Typography variant="body2" sx={{ fontWeight: 600, color: 'text.primary', mb: 0.5 }}>
                {user?.name || t('sidebar.user')}
              </Typography>
              <Typography variant="caption" sx={{ color: 'text.secondary', display: 'block', mb: 1.5 }}>
                {user?.email || ''}
              </Typography>
              <Box sx={{ display: 'flex', gap: 0.75, flexWrap: 'wrap' }}>
                {user?.roles.map((role) => (
                  <Chip
                    key={role}
                    label={role}
                    size="small"
                    sx={{
                      height: 22,
                      fontSize: '0.6875rem',
                      fontWeight: 600,
                      bgcolor: 'primary.main',
                      color: 'white',
                      '& .MuiChip-label': {
                        px: 1,
                      },
                    }}
                  />
                ))}
              </Box>
            </Box>
            <Button
              fullWidth
              variant="outlined"
              startIcon={<PersonIcon />}
              onClick={() => navigate('/profile')}
              sx={{
                mb: 1,
                borderColor: 'divider',
                color: 'text.secondary',
                textTransform: 'none',
                fontWeight: 500,
                '&:hover': {
                  borderColor: 'primary.main',
                  color: 'primary.main',
                  bgcolor: 'rgba(20, 184, 166, 0.04)',
                },
              }}
            >
              {t('sidebar.myProfile')}
            </Button>
            <Button
              fullWidth
              variant="outlined"
              startIcon={<LogoutIcon />}
              onClick={handleLogout}
              sx={{
                borderColor: 'divider',
                color: 'text.secondary',
                textTransform: 'none',
                fontWeight: 500,
                '&:hover': {
                  borderColor: 'error.main',
                  color: 'error.main',
                  bgcolor: 'rgba(239, 68, 68, 0.04)',
                },
              }}
            >
              {t('navigation.logout')}
            </Button>
          </Box>
        </Box>
      </Box>

    </Drawer>
  );
};

export default Sidebar;
