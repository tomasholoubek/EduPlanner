import React, { useState, useEffect } from 'react';
import {
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  Button,
  Box,
  Typography,
  IconButton,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Checkbox,
  ListItemText,
} from '@mui/material';
import { Close as CloseIcon } from '@mui/icons-material';
import { UserDto, UserCreateDto, UserUpdateDto, UserDtoRolesEnum } from '../api/models';
import { t } from '../utils';

interface UserFormDialogProps {
  open: boolean;
  onClose: () => void;
  onSubmit: (user: UserCreateDto | UserUpdateDto, id?: string) => Promise<void>;
  initialData?: UserDto;
}

const ROLES = [
  { label: t('enums.role.ADMIN'), value: UserDtoRolesEnum.Admin },
  { label: t('enums.role.HEADMASTER'), value: UserDtoRolesEnum.Headmaster },
  { label: t('enums.role.TEACHER'), value: UserDtoRolesEnum.Teacher },
];

const UserFormDialog: React.FC<UserFormDialogProps> = ({
  open,
  onClose,
  onSubmit,
  initialData,
}) => {
  const [username, setUsername] = useState('');
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [phone, setPhone] = useState('');
  const [password, setPassword] = useState('');
  const [roles, setRoles] = useState<UserDtoRolesEnum[]>([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (initialData) {
      setUsername(initialData.username || '');
      setName(initialData.name || '');
      setEmail(initialData.email || '');
      setPhone(initialData.phone || '');
      setRoles(Array.from(initialData.roles || []));
      setPassword('');
    } else {
      setUsername('');
      setName('');
      setEmail('');
      setPhone('');
      setRoles([]);
      setPassword('');
    }
  }, [initialData, open]);

  const handleSubmit = async () => {
    setLoading(true);
    try {
      if (initialData) {
        const updateDto: UserUpdateDto = {
          username,
          name,
          email,
          phone,
        };
        // Note: API might not support updating roles via UserUpdateDto based on the model I saw,
        // but UserCreateDto has roles. If roles need to be updated, it might be a different endpoint
        // or the model was incomplete. For now I'll follow the model.
        await onSubmit(updateDto, initialData.id);
      } else {
        const createDto: UserCreateDto = {
          username,
          name,
          email,
          phone,
          password,
          roles: new Set(roles),
        };
        await onSubmit(createDto);
      }
      onClose();
    } catch (error) {
      console.error('Error submitting user:', error);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Dialog open={open} onClose={onClose} fullWidth maxWidth="xs">
      <DialogTitle sx={{ m: 0, p: 2, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <Typography variant="h6" component="div" sx={{ fontWeight: 600 }}>
          {initialData ? t('userForm.titleEdit') : t('userForm.titleCreate')}
        </Typography>
        <IconButton onClick={onClose} size="small">
          <CloseIcon />
        </IconButton>
      </DialogTitle>
      <DialogContent>
        <Box sx={{ mt: 1, display: 'flex', flexDirection: 'column', gap: 2 }}>
          <TextField
            fullWidth
            label={t('userForm.usernameLabel')}
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            disabled={!!initialData}
          />
          <TextField
            fullWidth
            label={t('userForm.fullNameLabel')}
            value={name}
            onChange={(e) => setName(e.target.value)}
          />
          <TextField
            fullWidth
            label={t('userForm.emailLabel')}
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
          />
          <TextField
            fullWidth
            label={t('userForm.phoneLabel')}
            value={phone}
            onChange={(e) => setPhone(e.target.value)}
          />
          {!initialData && (
            <TextField
              fullWidth
              label={t('userForm.passwordLabel')}
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
            />
          )}
          <FormControl fullWidth>
            <InputLabel>{t('userForm.rolesLabel')}</InputLabel>
            <Select
              multiple
              value={roles}
              onChange={(e) => setRoles(e.target.value as UserDtoRolesEnum[])}
              renderValue={(selected) =>
                selected.map(role => ROLES.find(r => r.value === role)?.label).join(', ')
              }
              label={t('userForm.rolesLabel')}
            >
              {ROLES.map((role) => (
                <MenuItem key={role.value} value={role.value}>
                  <Checkbox checked={roles.indexOf(role.value) > -1} />
                  <ListItemText primary={role.label} />
                </MenuItem>
              ))}
            </Select>
          </FormControl>
        </Box>
      </DialogContent>
      <DialogActions sx={{ p: 2 }}>
        <Button
          fullWidth
          variant="contained"
          onClick={handleSubmit}
          disabled={loading || !username || !name || !email || (!initialData && !password)}
          sx={{ py: 1.5, fontWeight: 600, borderRadius: 2 }}
        >
          {loading ? t('common.saving') : initialData ? t('userForm.saveUpdate') : t('userForm.saveCreate')}
        </Button>
      </DialogActions>
    </Dialog>
  );
};

export default UserFormDialog;
