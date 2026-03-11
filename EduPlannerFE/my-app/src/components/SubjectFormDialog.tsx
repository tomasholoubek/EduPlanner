import React, { useState } from 'react';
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
  FormGroup,
  FormControlLabel,
  Checkbox,
} from '@mui/material';
import { Close as CloseIcon } from '@mui/icons-material';
import { SubjectDto, SubjectDtoGradesEnum } from '../api/models';
import { t, translateEnum } from '../utils';

interface SubjectFormDialogProps {
  open: boolean;
  onClose: () => void;
  onSubmit: (subject: SubjectDto) => Promise<void>;
  initialData?: SubjectDto;
}

const SubjectFormDialog: React.FC<SubjectFormDialogProps> = ({
  open,
  onClose,
  onSubmit,
  initialData,
}) => {
  const [name, setName] = useState(initialData?.name || '');
  const [selectedGrades, setSelectedGrades] = useState<SubjectDtoGradesEnum[]>(
    initialData?.grades || []
  );
  const [loading, setLoading] = useState(false);

  const handleGradeChange = (grade: SubjectDtoGradesEnum) => {
    setSelectedGrades((prev) =>
      prev.includes(grade)
        ? prev.filter((g) => g !== grade)
        : [...prev, grade]
    );
  };

  const handleSubmit = async () => {
    if (!name.trim()) return;

    setLoading(true);
    try {
      await onSubmit({
        ...initialData,
        name,
        grades: selectedGrades,
      });
      onClose();
    } catch (error) {
      console.error('Error submitting subject:', error);
    } finally {
      setLoading(false);
    }
  };

  const gradeOptions = [
    { label: translateEnum.grade(SubjectDtoGradesEnum.First), value: SubjectDtoGradesEnum.First },
    { label: translateEnum.grade(SubjectDtoGradesEnum.Second), value: SubjectDtoGradesEnum.Second },
    { label: translateEnum.grade(SubjectDtoGradesEnum.Third), value: SubjectDtoGradesEnum.Third },
    { label: translateEnum.grade(SubjectDtoGradesEnum.Fourth), value: SubjectDtoGradesEnum.Fourth },
  ];

  return (
    <Dialog open={open} onClose={onClose} fullWidth maxWidth="xs">
      <DialogTitle sx={{ m: 0, p: 2, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <Typography variant="h6" component="div" sx={{ fontWeight: 600 }}>
          {initialData ? t('subjectForm.titleEdit') : t('subjectForm.titleCreate')}
        </Typography>
        <IconButton onClick={onClose} size="small">
          <CloseIcon />
        </IconButton>
      </DialogTitle>
      <DialogContent>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
          {t('subjectForm.instruction')}
        </Typography>
        
        <Box sx={{ mb: 3 }}>
          <Typography variant="subtitle2" sx={{ mb: 1, fontWeight: 600 }}>
            {t('subjectForm.nameLabel')}
          </Typography>
          <TextField
            fullWidth
            placeholder={t('subjectForm.namePlaceholder')}
            value={name}
            onChange={(e) => setName(e.target.value)}
            variant="outlined"
            size="medium"
          />
        </Box>

        <Box sx={{ mb: 2 }}>
          <Typography variant="subtitle2" sx={{ mb: 1, fontWeight: 600 }}>
            {t('subjectForm.gradesLabel')}
          </Typography>
          <FormGroup>
            {gradeOptions.map((option) => (
              <FormControlLabel
                key={option.value}
                control={
                  <Checkbox
                    checked={selectedGrades.includes(option.value)}
                    onChange={() => handleGradeChange(option.value)}
                    sx={{
                      color: 'primary.main',
                      '&.Mui-checked': {
                        color: 'primary.main',
                      },
                    }}
                  />
                }
                label={option.label}
              />
            ))}
          </FormGroup>
        </Box>
      </DialogContent>
      <DialogActions sx={{ p: 2, pt: 0 }}>
        <Button
          fullWidth
          variant="contained"
          onClick={handleSubmit}
          disabled={loading || !name.trim()}
          sx={{
            py: 1.5,
            textTransform: 'none',
            fontWeight: 600,
            borderRadius: 2,
            boxShadow: 'none',
            '&:hover': {
              boxShadow: 'none',
            },
          }}
        >
          {loading ? t('common.saving') : initialData ? t('subjectForm.saveUpdate') : t('subjectForm.saveCreate')}
        </Button>
      </DialogActions>
    </Dialog>
  );
};

export default SubjectFormDialog;
