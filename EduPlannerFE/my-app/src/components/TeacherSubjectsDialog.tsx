import React, { useState, useEffect } from 'react';
import {
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Button,
  Box,
  Typography,
  IconButton,
  CircularProgress,
  Autocomplete,
  TextField,
  Alert,
} from '@mui/material';
import { Close as CloseIcon } from '@mui/icons-material';
import { UserDto, SubjectDto } from '../api/models';
import { t } from '../utils';

interface TeacherSubjectsDialogProps {
  open: boolean;
  teacher: UserDto | null;
  allSubjects: SubjectDto[];
  onClose: () => void;
  onSave: (teacherId: string, toAdd: string[], toRemove: string[]) => Promise<void>;
}

const TeacherSubjectsDialog: React.FC<TeacherSubjectsDialogProps> = ({
  open,
  teacher,
  allSubjects,
  onClose,
  onSave,
}) => {
  const [selectedSubjects, setSelectedSubjects] = useState<SubjectDto[]>([]);
  const [loading, setLoading] = useState(false);
  const [saveError, setSaveError] = useState<string | null>(null);

  useEffect(() => {
    if (open && teacher) {
      setSelectedSubjects(teacher.subjects ?? []);
      setSaveError(null);
    } else {
      setSelectedSubjects([]);
      setSaveError(null);
    }
  }, [open, teacher]);

  const handleSave = async () => {
    if (!teacher?.id) return;

    const currentIds = new Set((teacher.subjects ?? []).map((s) => s.id).filter(Boolean) as string[]);
    const selectedIds = new Set(selectedSubjects.map((s) => s.id).filter(Boolean) as string[]);

    const toAdd = Array.from(selectedIds).filter((id) => !currentIds.has(id));
    const toRemove = Array.from(currentIds).filter((id) => !selectedIds.has(id));

    setLoading(true);
    try {
      await onSave(teacher.id, toAdd, toRemove);
      onClose();
    } catch (error) {
      console.error('Error saving teacher subjects:', error);
      setSaveError(t('common.labels.error'));
    } finally {
      setLoading(false);
    }
  };

  return (
    <Dialog open={open} onClose={onClose} fullWidth maxWidth="sm">
      <DialogTitle
        sx={{ m: 0, p: 2, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}
      >
        <Typography variant="h6" component="div" sx={{ fontWeight: 600 }}>
          {t('teachers.assignDialog.title')}
        </Typography>
        <IconButton onClick={onClose} size="small" disabled={loading}>
          <CloseIcon />
        </IconButton>
      </DialogTitle>

      <DialogContent>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
          {t('teachers.assignDialog.subtitle').replace('{name}', teacher?.name ?? '')}
        </Typography>
        {saveError && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {saveError}
          </Alert>
        )}

        <Box>
          <Typography variant="subtitle2" sx={{ mb: 1, fontWeight: 600 }}>
            {t('teachers.assignDialog.subjectsLabel')}
          </Typography>
          <Autocomplete
            multiple
            options={allSubjects}
            value={selectedSubjects}
            onChange={(_event, newValue) => setSelectedSubjects(newValue)}
            getOptionLabel={(option) => option.name}
            isOptionEqualToValue={(option, value) => option.id === value.id}
            renderInput={(params) => (
              <TextField
                {...params}
                placeholder={selectedSubjects.length === 0 ? t('teachers.assignDialog.subjectsLabel') : ''}
                variant="outlined"
              />
            )}
            disabled={loading}
          />
        </Box>
      </DialogContent>

      <DialogActions sx={{ p: 2 }}>
        <Button
          onClick={onClose}
          disabled={loading}
          sx={{ textTransform: 'none', fontWeight: 600 }}
        >
          {t('common.actions.cancel')}
        </Button>
        <Button
          variant="contained"
          onClick={handleSave}
          disabled={loading || !teacher?.id}
          sx={{
            textTransform: 'none',
            fontWeight: 600,
            minWidth: 140,
          }}
          startIcon={loading ? <CircularProgress size={16} color="inherit" /> : undefined}
        >
          {loading ? t('common.labels.loading') : t('teachers.assignDialog.saveButton')}
        </Button>
      </DialogActions>
    </Dialog>
  );
};

export default TeacherSubjectsDialog;
