import React, { useState } from 'react';
import { useUsers } from '../hooks/useUsers';
import { formatDate, formatSet, t } from '../utils';
import {
  Box,
  Typography,
  Button,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  Chip,
  IconButton,
  Alert,
  CircularProgress,
  TextField,
  InputAdornment,
  Menu,
  MenuItem,
} from '@mui/material';
import {
  Add as AddIcon,
  Search as SearchIcon,
  MoreVert as MoreVertIcon,
  PersonAdd as PersonAddIcon,
  Edit as EditIcon,
} from '@mui/icons-material';
import UserFormDialog from '../components/UserFormDialog';
import { UserControllerApi } from '../api/apis';
import { getApiConfig } from '../api/apiConfig';
import { UserCreateDto, UserDto, UserUpdateDto } from '../api/models';


const Users: React.FC = () => {
  const [searchQuery, setSearchQuery] = useState('');
  const { users, loading, error, refetch } = useUsers({ searchQuery });
  const [anchorEl, setAnchorEl] = useState<null | HTMLElement>(null);
  const [selectedUserId, setSelectedUserId] = useState<string | null>(null);
  const [isDialogOpen, setIsDialogOpen] = useState(false);
  const [editingUser, setEditingUser] = useState<UserDto | undefined>(undefined);

  const handleMenuOpen = (event: React.MouseEvent<HTMLElement>, userId: string) => {
    setAnchorEl(event.currentTarget);
    setSelectedUserId(userId);
  };

  const handleMenuClose = () => {
    setAnchorEl(null);
    setSelectedUserId(null);
  };

  const handleCreateUser = () => {
    setEditingUser(undefined);
    setIsDialogOpen(true);
  };

  const handleEditUser = () => {
    const user = users.find(u => u.id === selectedUserId);
    setEditingUser(user);
    setIsDialogOpen(true);
    handleMenuClose();
  };

  const handleSubmit = async (user: UserCreateDto | UserUpdateDto, id?: string) => {
    const userApi = new UserControllerApi(getApiConfig());
    try {
      if (id) {
        await userApi.updateUser({ id, userUpdateDto: user as UserUpdateDto });
      } else {
        await userApi.createUser({ userCreateDto: user as UserCreateDto });
      }
      refetch();
    } catch (error) {
      console.error('Error saving user:', error);
    }
  };


  const getRoleChips = (roles?: Set<string>) => {
    const roleColors: Record<string, 'primary' | 'secondary' | 'default'> = {
      ADMIN: 'primary',
      HEADMASTER: 'secondary',
      TEACHER: 'default',
    };

    if (!roles) return null;

    return formatSet(roles).map((role) => (
      <Chip
        key={role}
        label={role}
        size="small"
        color={roleColors[role] || 'default'}
        sx={{ mr: 0.5, height: 22, fontSize: '0.6875rem', fontWeight: 600 }}
      />
    ));
  };

  return (
    <Box>
      {/* Header */}
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 4 }}>
        <Box sx={{ flexGrow: 1 }}>
          <Typography variant="h3" sx={{ fontWeight: 600, mb: 1 }}>
            {t('users.title')}
          </Typography>
          <Typography variant="body1" color="text.secondary">
            {t('users.subtitle')}
          </Typography>
        </Box>
        <Button
          variant="contained"
          startIcon={<AddIcon />}
          onClick={handleCreateUser}
          sx={{
            textTransform: 'none',
            fontWeight: 600,
            px: 3,
          }}
        >
          {t('users.createButton')}
        </Button>
      </Box>

      {/* Search */}
      <Box sx={{ mb: 3 }}>
        <TextField
          fullWidth
          placeholder={t('users.searchPlaceholder')}
          value={searchQuery}
          onChange={(e) => setSearchQuery(e.target.value)}
          InputProps={{
            startAdornment: (
              <InputAdornment position="start">
                <SearchIcon />
              </InputAdornment>
            ),
          }}
          sx={{ maxWidth: 500 }}
        />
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
      {!loading && users.length === 0 && (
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
            <PersonAddIcon sx={{ fontSize: 48, color: 'text.secondary' }} />
          </Box>
          <Typography variant="h5" sx={{ fontWeight: 600, mb: 1 }}>
            {t('users.emptyState.title')}
          </Typography>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
            {t('users.emptyState.subtitle')}
          </Typography>
          <Button
            variant="contained"
            startIcon={<AddIcon />}
            onClick={handleCreateUser}
            sx={{
              textTransform: 'none',
              fontWeight: 600,
            }}
          >
            {t('users.emptyState.createButton')}
          </Button>
        </Box>
      )}

      {/* Users Table */}
      {!loading && users.length > 0 && (
        <TableContainer component={Paper} elevation={0} sx={{ border: '1px solid', borderColor: 'divider' }}>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell sx={{ fontWeight: 600 }}>{t('users.table.name')}</TableCell>
                <TableCell sx={{ fontWeight: 600 }}>{t('users.table.email')}</TableCell>
                <TableCell sx={{ fontWeight: 600 }}>{t('users.table.username')}</TableCell>
                <TableCell sx={{ fontWeight: 600 }}>{t('users.table.roles')}</TableCell>
                <TableCell sx={{ fontWeight: 600 }}>{t('users.table.status')}</TableCell>
                <TableCell sx={{ fontWeight: 600 }}>{t('users.table.createdAt')}</TableCell>
                <TableCell align="right" sx={{ fontWeight: 600 }}>
                  {t('users.table.actions')}
                </TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {users.map((user) => (
                <TableRow key={user.id} hover>
                  <TableCell>{user.name}</TableCell>
                  <TableCell>{user.email}</TableCell>
                  <TableCell>{user.username}</TableCell>
                  <TableCell>{getRoleChips(user.roles)}</TableCell>
                  <TableCell>
                    <Chip
                      label={user.isActive ? t('common.labels.active') : t('common.labels.inactive')}
                      color={user.isActive ? 'success' : 'default'}
                      size="small"
                      sx={{ height: 22, fontSize: '0.75rem' }}
                    />
                  </TableCell>
                  <TableCell>{formatDate(user.createdAt)}</TableCell>
                  <TableCell align="right">
                    <IconButton size="small" onClick={(e) => handleMenuOpen(e, user.id ?? '')}>
                      <MoreVertIcon />
                    </IconButton>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      )}

      {/* Action Menu */}
      <Menu anchorEl={anchorEl} open={Boolean(anchorEl)} onClose={handleMenuClose}>
        <MenuItem onClick={handleEditUser}>
          <EditIcon sx={{ mr: 1, fontSize: '1.25rem' }} />
          {t('users.actions.edit')}
        </MenuItem>
        <MenuItem onClick={handleMenuClose}>{t('users.actions.resetPassword')}</MenuItem>
        <MenuItem onClick={handleMenuClose}>{t('users.actions.deactivate')}</MenuItem>
        <MenuItem onClick={handleMenuClose} sx={{ color: 'error.main' }}>
          {t('users.actions.delete')}
        </MenuItem>
      </Menu>

      <UserFormDialog
        open={isDialogOpen}
        onClose={() => setIsDialogOpen(false)}
        onSubmit={handleSubmit}
        initialData={editingUser}
      />
    </Box>
  );
};

export default Users;
