import React, { useState, useEffect } from 'react';
import {
  Box,
  Card,
  CardContent,
  TextField,
  Button,
  Typography,
  CircularProgress,
  Alert,
  Divider,
  InputAdornment,
  IconButton,
} from '@mui/material';
import {
  Visibility as VisibilityIcon,
  VisibilityOff as VisibilityOffIcon,
} from '@mui/icons-material';
import { ProfileControllerApi } from '../api/apis';
import { getApiConfig } from '../api/apiConfig';
import { ProfileUpdateDto, ChangePasswordDto } from '../api/models';
import { useAuth } from '../contexts/AuthContext';
import { t } from '../utils';

const Profile: React.FC = () => {
  const { refreshUser } = useAuth();

  // Profile form state
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [phone, setPhone] = useState('');
  const [profileLoading, setProfileLoading] = useState(false);
  const [fetching, setFetching] = useState(true);
  const [profileSuccess, setProfileSuccess] = useState('');

  // Password form state
  const [currentPassword, setCurrentPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [passwordLoading, setPasswordLoading] = useState(false);
  const [passwordSuccess, setPasswordSuccess] = useState('');
  const [showCurrentPassword, setShowCurrentPassword] = useState(false);
  const [showNewPassword, setShowNewPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);

  useEffect(() => {
    fetchProfile();
  }, []);

  const fetchProfile = async () => {
    setFetching(true);
    const profileApi = new ProfileControllerApi(getApiConfig());
    try {
      const profile = await profileApi.getProfile();
      setName(profile.name || '');
      setEmail(profile.email || '');
      setPhone(profile.phone || '');
    } catch (error) {
      console.error('Error fetching profile:', error);
    } finally {
      setFetching(false);
    }
  };

  const handleProfileSubmit = async () => {
    setProfileLoading(true);
    setProfileSuccess('');
    const profileApi = new ProfileControllerApi(getApiConfig());
    try {
      const updateDto: ProfileUpdateDto = { name, email, phone };
      await profileApi.updateProfile({ profileUpdateDto: updateDto });
      await refreshUser();
      setProfileSuccess(t('messages.success.PROFILE_UPDATED'));
    } catch (error) {
      console.error('Error updating profile:', error);
    } finally {
      setProfileLoading(false);
    }
  };

  const handlePasswordSubmit = async () => {
    setPasswordLoading(true);
    setPasswordSuccess('');
    const profileApi = new ProfileControllerApi(getApiConfig());
    try {
      const changePasswordDto: ChangePasswordDto = {
        currentPassword,
        newPassword,
        confirmPassword,
      };
      await profileApi.changePassword({ changePasswordDto });
      setPasswordSuccess(t('messages.success.PASSWORD_CHANGED'));
      setCurrentPassword('');
      setNewPassword('');
      setConfirmPassword('');
    } catch (error) {
      console.error('Error changing password:', error);
    } finally {
      setPasswordLoading(false);
    }
  };

  if (fetching) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', py: 8 }}>
        <CircularProgress />
      </Box>
    );
  }

  return (
    <Box>
      {/* Header */}
      <Box sx={{ mb: 4 }}>
        <Typography variant="h3" sx={{ fontWeight: 600, mb: 1 }}>
          {t('profile.title')}
        </Typography>
        <Typography variant="body1" color="text.secondary">
          {t('profile.subtitle')}
        </Typography>
      </Box>

      {/* Personal Info Section */}
      <Card sx={{ mb: 3 }}>
        <CardContent sx={{ p: 3 }}>
          <Typography variant="h6" sx={{ fontWeight: 600, mb: 3 }}>
            {t('profile.sections.personalInfo')}
          </Typography>
          <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2, maxWidth: 480 }}>
            <TextField
              fullWidth
              label={t('profile.fields.name')}
              value={name}
              onChange={(e) => { setName(e.target.value); setProfileSuccess(''); }}
            />
            <TextField
              fullWidth
              label={t('profile.fields.email')}
              type="email"
              value={email}
              onChange={(e) => { setEmail(e.target.value); setProfileSuccess(''); }}
            />
            <TextField
              fullWidth
              label={t('profile.fields.phone')}
              value={phone}
              onChange={(e) => { setPhone(e.target.value); setProfileSuccess(''); }}
            />
          </Box>
          {profileSuccess && (
            <Alert severity="success" sx={{ mt: 2, maxWidth: 480 }}>
              {profileSuccess}
            </Alert>
          )}
          <Box sx={{ mt: 3 }}>
            <Button
              variant="contained"
              onClick={handleProfileSubmit}
              disabled={profileLoading || !name || !email}
              sx={{ py: 1.25, px: 4, fontWeight: 600, borderRadius: 2 }}
            >
              {profileLoading ? t('common.labels.loading') : t('profile.buttons.saveChanges')}
            </Button>
          </Box>
        </CardContent>
      </Card>

      {/* Change Password Section */}
      <Card>
        <CardContent sx={{ p: 3 }}>
          <Typography variant="h6" sx={{ fontWeight: 600, mb: 3 }}>
            {t('profile.sections.security')}
          </Typography>
          <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2, maxWidth: 480 }}>
            <TextField
              fullWidth
              label={t('profile.fields.currentPassword')}
              type={showCurrentPassword ? 'text' : 'password'}
              value={currentPassword}
              onChange={(e) => { setCurrentPassword(e.target.value); setPasswordSuccess(''); }}
              slotProps={{
                input: {
                  endAdornment: (
                    <InputAdornment position="end">
                      <IconButton onClick={() => setShowCurrentPassword(!showCurrentPassword)} edge="end">
                        {showCurrentPassword ? <VisibilityOffIcon /> : <VisibilityIcon />}
                      </IconButton>
                    </InputAdornment>
                  ),
                },
              }}
            />
            <TextField
              fullWidth
              label={t('profile.fields.newPassword')}
              type={showNewPassword ? 'text' : 'password'}
              value={newPassword}
              onChange={(e) => { setNewPassword(e.target.value); setPasswordSuccess(''); }}
              slotProps={{
                input: {
                  endAdornment: (
                    <InputAdornment position="end">
                      <IconButton onClick={() => setShowNewPassword(!showNewPassword)} edge="end">
                        {showNewPassword ? <VisibilityOffIcon /> : <VisibilityIcon />}
                      </IconButton>
                    </InputAdornment>
                  ),
                },
              }}
            />
            <TextField
              fullWidth
              label={t('profile.fields.confirmPassword')}
              type={showConfirmPassword ? 'text' : 'password'}
              value={confirmPassword}
              onChange={(e) => { setConfirmPassword(e.target.value); setPasswordSuccess(''); }}
              error={confirmPassword !== '' && newPassword !== confirmPassword}
              helperText={confirmPassword !== '' && newPassword !== confirmPassword ? t('profile.passwordMismatch') : ''}
              slotProps={{
                input: {
                  endAdornment: (
                    <InputAdornment position="end">
                      <IconButton onClick={() => setShowConfirmPassword(!showConfirmPassword)} edge="end">
                        {showConfirmPassword ? <VisibilityOffIcon /> : <VisibilityIcon />}
                      </IconButton>
                    </InputAdornment>
                  ),
                },
              }}
            />
          </Box>
          {passwordSuccess && (
            <Alert severity="success" sx={{ mt: 2, maxWidth: 480 }}>
              {passwordSuccess}
            </Alert>
          )}
          <Box sx={{ mt: 3 }}>
            <Button
              variant="contained"
              onClick={handlePasswordSubmit}
              disabled={passwordLoading || !currentPassword || !newPassword || !confirmPassword || newPassword !== confirmPassword}
              sx={{ py: 1.25, px: 4, fontWeight: 600, borderRadius: 2 }}
            >
              {passwordLoading ? t('common.labels.loading') : t('profile.buttons.changePassword')}
            </Button>
          </Box>
        </CardContent>
      </Card>
    </Box>
  );
};

export default Profile;
