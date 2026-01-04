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
} from '@mui/material';
import { Close as CloseIcon } from '@mui/icons-material';
import { ProfileControllerApi } from '../api/apis';
import { getApiConfig } from '../api/apiConfig';
import { UserDto, ProfileUpdateDto } from '../api/models';

interface ProfileFormDialogProps {
  open: boolean;
  onClose: () => void;
  onProfileUpdated?: (user: UserDto) => void;
}

const ProfileFormDialog: React.FC<ProfileFormDialogProps> = ({
  open,
  onClose,
  onProfileUpdated,
}) => {
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [phone, setPhone] = useState('');
  const [loading, setLoading] = useState(false);
  const [fetching, setFetching] = useState(false);

  useEffect(() => {
    if (open) {
      fetchProfile();
    }
  }, [open]);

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

  const handleSubmit = async () => {
    setLoading(true);
    const profileApi = new ProfileControllerApi(getApiConfig());
    try {
      const updateDto: ProfileUpdateDto = {
        name,
        email,
        phone,
      };
      const updatedUser = await profileApi.updateProfile({ profileUpdateDto: updateDto });
      if (onProfileUpdated) {
        onProfileUpdated(updatedUser);
      }
      onClose();
    } catch (error) {
      console.error('Error updating profile:', error);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Dialog open={open} onClose={onClose} fullWidth maxWidth="xs">
      <DialogTitle sx={{ m: 0, p: 2, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <Typography variant="h6" component="div" sx={{ fontWeight: 600 }}>
          Můj profil
        </Typography>
        <IconButton onClick={onClose} size="small">
          <CloseIcon />
        </IconButton>
      </DialogTitle>
      <DialogContent>
        <Box sx={{ mt: 1, display: 'flex', flexDirection: 'column', gap: 2 }}>
          <TextField
            fullWidth
            label="Celé jméno"
            value={name}
            onChange={(e) => setName(e.target.value)}
            disabled={fetching}
          />
          <TextField
            fullWidth
            label="Email"
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            disabled={fetching}
          />
          <TextField
            fullWidth
            label="Telefon"
            value={phone}
            onChange={(e) => setPhone(e.target.value)}
            disabled={fetching}
          />
        </Box>
      </DialogContent>
      <DialogActions sx={{ p: 2 }}>
        <Button
          fullWidth
          variant="contained"
          onClick={handleSubmit}
          disabled={loading || fetching || !name || !email}
          sx={{ py: 1.5, fontWeight: 600, borderRadius: 2 }}
        >
          {loading ? 'Ukládání...' : 'Uložit změny'}
        </Button>
      </DialogActions>
    </Dialog>
  );
};

export default ProfileFormDialog;
